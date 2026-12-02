package com.sunilshetty.spendwise

import androidx.compose.ui.window.ComposeUIViewController
import com.sunilshetty.spendwise.platform.initializeLocalStorage

fun MainViewController() = ComposeUIViewController {
    initializeLocalStorage(null)
    App()
}
