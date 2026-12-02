package com.sunilshetty.spendwise.feature.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val Ink = Color(0xFF18231E)
internal val Muted = Color(0xFF718078)
internal val Green = Color(0xFF176B4D)
internal val BudgetLabel = Color(0xFFC9E7D7)
internal val BudgetPercentage = Color(0xFFD6EFE1)
internal val BudgetProgress = Color(0xFFB7E6CA)
internal val OverBudget = Color(0xFFFFC2B8)
internal val GreenDark = Color(0xFF155B43)
internal val GreenLight = Color(0xFF24815C)
internal val PaleGreen = Color(0xFFE6F4EC)
internal val CanvasColor = Color(0xFFF5F7F5)
internal val FieldSurface = Color(0xFFF1F4F2)
internal val Danger = Color(0xFFB3261E)
internal val DangerSurface = Color(0xFFFFE8E6)
internal val Archive = Color(0xFF315E9E)
internal val ArchiveSurface = Color(0xFFE7F0FF)
internal val CategoryColors = listOf(
    Color(0xFFE5F2EA), Color(0xFFE8EFFB), Color(0xFFFFF0DD),
    Color(0xFFF4EAF8), Color(0xFFFFE9E5), Color(0xFFEAF0EF),
)

@Composable
internal fun SpendWiseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD8F1E5),
            onPrimaryContainer = Color(0xFF124C37),
            secondary = Green,
            onSecondary = Color.White,
            secondaryContainer = PaleGreen,
            onSecondaryContainer = Color(0xFF124C37),
            tertiary = Green,
            onTertiary = Color.White,
            tertiaryContainer = PaleGreen,
            onTertiaryContainer = Color(0xFF124C37),
            background = CanvasColor,
            surface = Color.White,
            surfaceTint = Green,
            onSurface = Ink,
            surfaceVariant = Color(0xFFF0F3F1),
            onSurfaceVariant = Color(0xFF64736B),
            outline = Color(0xFF87958D),
            outlineVariant = Color(0xFFD8DFDA),
            error = Color(0xFFBA3F3F),
        ),
        content = content,
    )
}
