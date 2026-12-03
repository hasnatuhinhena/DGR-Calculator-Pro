package com.example

import com.example.domain.engine.AngleMode
import com.example.domain.engine.EvaluationResult
import com.example.domain.engine.ScientificEvaluator
import kotlin.math.PI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScientificEvaluatorTest {

  private fun eval(expr: String, mode: AngleMode = AngleMode.DEG, ans: Double = 0.0): String {
    val result = ScientificEvaluator.evaluate(expr, mode, ansValue = ans)
    assertTrue("Expected Success for '$expr', got $result", result is EvaluationResult.Success)
    return (result as EvaluationResult.Success).formatted
  }

  private fun evalError(expr: String, mode: AngleMode = AngleMode.DEG): String {
    val result = ScientificEvaluator.evaluate(expr, mode)
    assertTrue("Expected Error for '$expr', got $result", result is EvaluationResult.Error)
    return (result as EvaluationResult.Error).message
  }

  @Test
  fun `floating point precision cleanup`() {
    assertEquals("0.3", eval("0.1+0.2"))
    assertEquals("0.1", eval("1.0−0.9"))
    assertEquals("3.6", eval("1.2×3"))
  }

  @Test
  fun `arithmetic precedence and associativity`() {
    assertEquals("14", eval("2+3×4"))
    assertEquals("20", eval("(2+3)×4"))
    assertEquals("512", eval("2^3^2"))
    assertEquals("-9", eval("−3^2"))
    assertEquals("9", eval("(−3)^2"))
    assertEquals("0.125", eval("2^−3"))
  }

  @Test
  fun `trigonometric functions in DEG and RAD`() {
    assertEquals("0.5", eval("sin(30)", AngleMode.DEG))
    assertEquals("0", eval("cos(90)", AngleMode.DEG))
    assertEquals("1", eval("tan(45)", AngleMode.DEG))
    assertEquals("30", eval("asin(0.5)", AngleMode.DEG))
    assertEquals("60", eval("acos(0.5)", AngleMode.DEG))
    assertEquals("45", eval("atan(1)", AngleMode.DEG))

    assertEquals("1", eval("sin(π÷2)", AngleMode.RAD))
    assertEquals("-1", eval("cos(π)", AngleMode.RAD))
    assertEquals("0", eval("sin(π)", AngleMode.RAD))
  }

  @Test
  fun `logarithms powers roots factorials and implicit multiplication`() {
    assertEquals("2", eval("log(100)"))
    assertEquals("3", eval("log₁₀(1000)"))
    assertEquals("1", eval("ln(e)"))
    assertEquals("3", eval("√(9)"))
    assertEquals("-2", eval("∛(−8)"))
    assertEquals("25", eval("5²"))
    assertEquals("125", eval("5³"))
    assertEquals("120", eval("5!"))
    assertEquals("0.5", eval("50%"))
    assertEquals("1.5", eval("3sin(30)", AngleMode.DEG))
    assertEquals("45", eval("(2+3)(4+5)"))
    assertEquals("3", eval("27^(1÷3)"))
    assertEquals("1500", eval("1.5E3"))
    assertEquals("42", eval("Ans×2", ans = 21.0))
    assertEquals(ScientificEvaluator.formatNumber(2 * PI), eval("2π"))
  }

  @Test
  fun `hyperbolic and inverse trig domain errors`() {
    assertEquals("0", eval("sinh(0)"))
    assertEquals("1", eval("cosh(0)"))
    assertEquals("0", eval("tanh(0)"))

    assertEquals("Divide by zero", evalError("5÷0"))
    assertEquals("Domain error", evalError("√(−4)"))
    assertEquals("Domain error", evalError("ln(0)"))
    assertEquals("Domain error", evalError("log(−5)"))
    assertEquals("Domain error", evalError("asin(2)"))
    assertEquals("Undefined", evalError("tan(90)", AngleMode.DEG))
    assertEquals("Domain error", evalError("2.5!"))
  }
}
