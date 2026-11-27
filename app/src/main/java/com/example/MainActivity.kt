package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CalculatorDatabase
import com.example.data.repository.CalculatorRepository
import com.example.ui.calculator.CalculatorScreen
import com.example.ui.calculator.CalculatorViewModel
import com.example.ui.theme.PrismCalcTheme

class MainActivity : ComponentActivity() {

  private val viewModel: CalculatorViewModel by viewModels {
    val db = CalculatorDatabase.getInstance(applicationContext)
    val repo = CalculatorRepository(applicationContext, db.calculationHistoryDao())
    CalculatorViewModel.Factory(repo)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      PrismCalcTheme(themeMode = uiState.themeMode) { CalculatorScreen(viewModel = viewModel) }
    }
  }
}
