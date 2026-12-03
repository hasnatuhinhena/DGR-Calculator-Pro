package com.example.domain.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

sealed interface EvaluationResult {
  data class Success(val value: Double, val formatted: String) : EvaluationResult

  data class Error(val message: String) : EvaluationResult
}

class EvalException(message: String) : RuntimeException(message)

/**
 * Recursive-descent scientific expression parser and evaluator.
 *
 * Supports:
 * - Basic arithmetic: +, -, −, ×, *, ÷, /
 * - Powers & roots: ^, √(...), ∛(...)
 * - Postfix operators: %, ! (factorial), ² (square)
 * - Scientific functions: sin, cos, tan, asin, acos, atan, sinh, cosh, tanh, ln, log, exp, abs
 * - Constants & variables: π, e, Ans
 * - Scientific notation: 1.5E6, 2E-3
 * - Implicit multiplication: 2π, 2(3+4), (2)(3), 3sin(30)
 */
object ScientificEvaluator {

  private sealed interface Token {
    data class Number(val value: Double) : Token

    data class Constant(val name: String) : Token

    data class Function(val name: String) : Token

    data class Operator(val symbol: Char) : Token

    data object LeftParen : Token

    data object RightParen : Token

    data class Postfix(val symbol: Char) : Token
  }

  fun evaluate(
    rawExpression: String,
    angleMode: AngleMode,
    ansValue: Double = 0.0,
    autoCloseParens: Boolean = true,
  ): EvaluationResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) {
      return EvaluationResult.Error("Empty expression")
    }

    return try {
      val balanced = if (autoCloseParens) autoBalanceParentheses(trimmed) else trimmed
      val tokens = insertImplicitMultiplication(tokenize(balanced))
      if (tokens.isEmpty()) {
        return EvaluationResult.Error("Syntax error")
      }
      val parser = Parser(tokens, angleMode, ansValue)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        throw EvalException("Unexpected token")
      }
      if (value.isNaN()) {
        return EvaluationResult.Error("Domain error")
      }
      if (value.isInfinite()) {
        return EvaluationResult.Error("Overflow")
      }
      EvaluationResult.Success(value = value, formatted = formatNumber(value))
    } catch (e: EvalException) {
      EvaluationResult.Error(e.message ?: "Syntax error")
    } catch (_: Exception) {
      EvaluationResult.Error("Syntax error")
    }
  }

  fun countUnclosedParentheses(expression: String): Int {
    var depth = 0
    for (ch in expression) {
      when (ch) {
        '(' -> depth++
        ')' -> if (depth > 0) depth--
      }
    }
    return depth
  }

  fun autoBalanceParentheses(expression: String): String {
    val unclosed = countUnclosedParentheses(expression)
    return if (unclosed > 0) {
      expression + ")".repeat(unclosed)
    } else {
      expression
    }
  }

  fun formatNumber(value: Double): String {
    if (value.isNaN()) return "Error"
    if (value.isInfinite()) return "Overflow"

    val snapped = if (abs(value) < 1e-13) 0.0 else value
    if (snapped == 0.0) return "0"

    val absVal = abs(snapped)
    // Snap values very close to integers (e.g., sin(30°) * 2 = 1.0, cos(60°) * 2 = 1.0)
    val nearestInt = round(snapped)
    if (absVal < 1e12 && abs(snapped - nearestInt) <= 1e-12 * maxOf(1.0, absVal)) {
      return BigDecimal.valueOf(nearestInt.toLong()).toPlainString()
    }

    if (absVal >= 1e12 || absVal < 1e-7) {
      val bd = BigDecimal.valueOf(snapped).round(MathContext(10, RoundingMode.HALF_UP))
      return bd.toString().replace("E+", "E")
    }

    val bd =
      BigDecimal.valueOf(snapped)
        .round(MathContext(12, RoundingMode.HALF_UP))
        .stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    val len = input.length

    while (i < len) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var hasDot = false
          while (i < len && (input[i].isDigit() || input[i] == '.')) {
            if (input[i] == '.') {
              if (hasDot) throw EvalException("Invalid number")
              hasDot = true
            }
            i++
          }
          // Check scientific notation E / e followed by optional +/- and digits
          if (i < len && input[i] == 'E') {
            var expEnd = i + 1
            if (expEnd < len && (input[expEnd] == '+' || input[expEnd] == '-' || input[expEnd] == '−')) {
              expEnd++
            }
            val digitStart = expEnd
            while (expEnd < len && input[expEnd].isDigit()) {
              expEnd++
            }
            if (expEnd > digitStart) {
              val rawNum = input.substring(start, expEnd).replace('−', '-')
              val parsed = rawNum.toDoubleOrNull() ?: throw EvalException("Invalid number")
              tokens.add(Token.Number(parsed))
              i = expEnd
              continue
            } else {
              throw EvalException("Invalid exponent")
            }
          }
          val raw = input.substring(start, i)
          if (raw == ".") throw EvalException("Invalid number")
          val parsed = raw.toDoubleOrNull() ?: throw EvalException("Invalid number")
          tokens.add(Token.Number(parsed))
        }
        ch == 'π' -> {
          tokens.add(Token.Constant("π"))
          i++
        }
        ch == '√' -> {
          tokens.add(Token.Function("sqrt"))
          i++
        }
        ch == '∛' -> {
          tokens.add(Token.Function("cbrt"))
          i++
        }
        ch == '(' -> {
          tokens.add(Token.LeftParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RightParen)
          i++
        }
        ch == '+' -> {
          tokens.add(Token.Operator('+'))
          i++
        }
        ch == '-' || ch == '−' -> {
          tokens.add(Token.Operator('-'))
          i++
        }
        ch == '×' || ch == '*' -> {
          tokens.add(Token.Operator('*'))
          i++
        }
        ch == '÷' || ch == '/' -> {
          tokens.add(Token.Operator('/'))
          i++
        }
        ch == '^' -> {
          tokens.add(Token.Operator('^'))
          i++
        }
        ch == '%' || ch == '!' || ch == '²' || ch == '³' -> {
          tokens.add(Token.Postfix(ch))
          i++
        }
        ch.isLetter() -> {
          val start = i
          while (i < len && input[i].isLetter()) {
            i++
          }
          val word = input.substring(start, i)
          when (word) {
            "e" -> tokens.add(Token.Constant("e"))
            "Ans" -> tokens.add(Token.Constant("Ans"))
            "pi" -> tokens.add(Token.Constant("π"))
            "log" -> {
              if (i + 1 < len && input[i] == '₁' && input[i + 1] == '₀') {
                i += 2
              }
              tokens.add(Token.Function("log"))
            }
            "sin",
            "cos",
            "tan",
            "asin",
            "acos",
            "atan",
            "sinh",
            "cosh",
            "tanh",
            "ln",
            "sqrt",
            "cbrt",
            "exp",
            "abs" -> tokens.add(Token.Function(word))
            else -> throw EvalException("Unknown symbol: $word")
          }
        }
        else -> throw EvalException("Unexpected character: $ch")
      }
    }
    return tokens
  }

  private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
    if (tokens.isEmpty()) return tokens
    val result = mutableListOf<Token>()
    for (i in tokens.indices) {
      val current = tokens[i]
      if (i > 0) {
        val prev = tokens[i - 1]
        val prevCanEndFactor =
          prev is Token.Number ||
            prev is Token.Constant ||
            prev is Token.RightParen ||
            prev is Token.Postfix
        val currentCanStartFactor =
          current is Token.Number ||
            current is Token.Constant ||
            current is Token.Function ||
            current is Token.LeftParen

        if (prevCanEndFactor && currentCanStartFactor) {
          result.add(Token.Operator('*'))
        }
      }
      result.add(current)
    }
    return result
  }

  private class Parser(
    private val tokens: List<Token>,
    private val angleMode: AngleMode,
    private val ansValue: Double,
  ) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun advance(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val op = (peek() as? Token.Operator)?.symbol
        if (op == '+' || op == '-') {
          advance()
          val right = parseTerm()
          left = if (op == '+') left + right else left - right
        } else {
          break
        }
      }
      return left
    }

    private fun parseTerm(): Double {
      var left = parseUnary()
      while (true) {
        val op = (peek() as? Token.Operator)?.symbol
        if (op == '*' || op == '/') {
          advance()
          val right = parseUnary()
          if (op == '/') {
            if (right == 0.0) throw EvalException("Divide by zero")
            left /= right
          } else {
            left *= right
          }
        } else {
          break
        }
      }
      return left
    }

    private fun parseUnary(): Double {
      val op = (peek() as? Token.Operator)?.symbol
      if (op == '+' || op == '-') {
        advance()
        val operand = parseUnary()
        return if (op == '-') -operand else operand
      }
      return parsePower()
    }

    private fun parsePower(): Double {
      val base = parsePostfix()
      val op = (peek() as? Token.Operator)?.symbol
      if (op == '^') {
        advance()
        // Exponentiation is right-associative and binds looser than unary on the exponent (e.g. 2^-3)
        val exponent = parseUnary()
        val res = base.pow(exponent)
        if (res.isNaN()) throw EvalException("Domain error")
        return res
      }
      return base
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (peek() is Token.Postfix) {
        val sym = (advance() as Token.Postfix).symbol
        value =
          when (sym) {
            '%' -> value / 100.0
            '²' -> value * value
            '³' -> value * value * value
            '!' -> factorial(value)
            else -> throw EvalException("Unknown postfix")
          }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val token = peek() ?: throw EvalException("Incomplete expression")
      return when (token) {
        is Token.Number -> {
          advance()
          token.value
        }
        is Token.Constant -> {
          advance()
          when (token.name) {
            "π" -> PI
            "e" -> Math.E
            "Ans" -> ansValue
            else -> throw EvalException("Unknown constant")
          }
        }
        is Token.LeftParen -> {
          advance()
          if (peek() is Token.RightParen) throw EvalException("Empty parentheses")
          val inside = parseExpression()
          val closing = peek()
          if (closing !is Token.RightParen) throw EvalException("Missing )")
          advance()
          inside
        }
        is Token.Function -> {
          advance()
          val arg =
            if (peek() is Token.LeftParen) {
              advance()
              if (peek() is Token.RightParen) throw EvalException("Missing argument")
              val expr = parseExpression()
              if (peek() !is Token.RightParen) throw EvalException("Missing )")
              advance()
              expr
            } else {
              // Allow shorthand like √9 or sin 30
              parseUnary()
            }
          applyFunction(token.name, arg)
        }
        else -> throw EvalException("Syntax error")
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      return when (name) {
        "sin" -> {
          val rad = toRadians(arg)
          val res = sin(rad)
          if (abs(res) < 1e-15) 0.0 else res
        }
        "cos" -> {
          val rad = toRadians(arg)
          val res = cos(rad)
          if (abs(res) < 1e-15) 0.0 else res
        }
        "tan" -> {
          if (angleMode == AngleMode.DEG) {
            val mod = ((arg % 180.0) + 180.0) % 180.0
            if (abs(mod - 90.0) < 1e-12) throw EvalException("Undefined")
          } else {
            if (abs(cos(arg)) < 1e-15) throw EvalException("Undefined")
          }
          val res = tan(toRadians(arg))
          if (abs(res) < 1e-15) 0.0 else res
        }
        "asin" -> {
          if (arg < -1.0 || arg > 1.0) throw EvalException("Domain error")
          fromRadians(asin(arg))
        }
        "acos" -> {
          if (arg < -1.0 || arg > 1.0) throw EvalException("Domain error")
          fromRadians(acos(arg))
        }
        "atan" -> fromRadians(atan(arg))
        "sinh" -> sinh(arg)
        "cosh" -> cosh(arg)
        "tanh" -> tanh(arg)
        "ln" -> {
          if (arg <= 0.0) throw EvalException("Domain error")
          ln(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw EvalException("Domain error")
          log10(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw EvalException("Domain error")
          sqrt(arg)
        }
        "cbrt" -> cbrt(arg)
        "exp" -> exp(arg)
        "abs" -> abs(arg)
        else -> throw EvalException("Unknown function: $name")
      }
    }

    private fun toRadians(value: Double): Double =
      if (angleMode == AngleMode.DEG) Math.toRadians(value) else value

    private fun fromRadians(value: Double): Double =
      if (angleMode == AngleMode.DEG) Math.toDegrees(value) else value

    private fun factorial(n: Double): Double {
      if (n < 0.0 || n != round(n)) throw EvalException("Domain error")
      if (n > 170.0) throw EvalException("Overflow")
      var result = 1.0
      for (k in 2..n.toInt()) {
        result *= k.toDouble()
      }
      return result
    }
  }
}
