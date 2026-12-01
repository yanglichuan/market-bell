package com.marketbell.hours

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marketbell.hours.ui.MarketBellApp
import com.marketbell.hours.ui.MarketClockViewModel
import com.marketbell.hours.ui.theme.MarketBellTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarketBellTheme {
                val viewModel: MarketClockViewModel = viewModel()
                MarketBellApp(viewModel)
            }
        }
    }
}
