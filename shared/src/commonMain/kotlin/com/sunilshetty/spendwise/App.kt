package com.sunilshetty.spendwise

import androidx.compose.runtime.Composable
import com.sunilshetty.spendwise.feature.dashboard.SpendWiseScreen
import com.sunilshetty.spendwise.feature.dashboard.SpendWiseTheme

@Composable
fun App() {
    SpendWiseTheme {
        SpendWiseScreen()
    }
}
