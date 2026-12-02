package com.sunilshetty.spendwise.feature.dashboard

import com.sunilshetty.spendwise.generated.resources.*
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.sunilshetty.spendwise.core.model.ExpenseCategory
import com.sunilshetty.spendwise.core.AppPolicy
import com.sunilshetty.spendwise.core.time.daysInMonth
import kotlin.math.roundToLong

@Composable
internal fun ExpenseDialog(
    monthKey: String,
    monthLabel: String,
    isCurrentMonth: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long, ExpenseCategory, String, Int?) -> Unit,
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var dayText by remember { mutableStateOf("1") }
    val amountPaise = amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }?.let { (it * 100).roundToLong() }
    val dayOfMonth = if (isCurrentMonth) null else dayText.toIntOrNull()
        ?.takeIf { it in 1..(daysInMonth(monthKey) ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        title = { Text(stringResource(Res.string.add_expense_title), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (isCurrentMonth) monthLabel else stringResource(Res.string.for_month, monthLabel), color = Muted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                TextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() || char == '.' }.take(AppPolicy.MaximumAmountInputLength) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.amount_in_currency, AppPolicy.CurrencySymbol)) },
                    singleLine = true,
                    textStyle = TextStyle(textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = FieldSurface, unfocusedContainerColor = FieldSurface, focusedIndicatorColor = Green, unfocusedIndicatorColor = Color.Transparent, focusedLabelColor = Green, unfocusedLabelColor = Muted),
                )
                if (!isCurrentMonth) {
                    TextField(
                        value = dayText,
                        onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(Res.string.day_in_month, daysInMonth(monthKey) ?: 31)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(focusedContainerColor = FieldSurface, unfocusedContainerColor = FieldSurface, focusedIndicatorColor = Green, unfocusedIndicatorColor = Color.Transparent, focusedLabelColor = Green, unfocusedLabelColor = Muted),
                    )
                }
                Text(stringResource(Res.string.category_heading), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExpenseCategory.entries) { option ->
                        FilterChip(selected = category == option, onClick = { category = option }, label = { Text(expenseCategoryName(option)) })
                    }
                }
                TextField(
                    value = note,
                    onValueChange = { note = it.take(AppPolicy.MaximumNoteLength) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.note_optional)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = FieldSurface, unfocusedContainerColor = FieldSurface, focusedIndicatorColor = Green, unfocusedIndicatorColor = Color.Transparent, focusedLabelColor = Green, unfocusedLabelColor = Muted),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { amountPaise?.let { onSave(it, category, note, dayOfMonth) } },
                enabled = amountPaise != null && amountPaise > 0 && (isCurrentMonth || dayOfMonth != null),
            ) {
                Text(stringResource(Res.string.save_expense))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
    )
}

@Composable
internal fun BudgetDialog(budgetPaise: Long, monthLabel: String, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var amountText by remember(budgetPaise) { mutableStateOf(formatPaiseForInput(budgetPaise)) }
    val amountPaise = amountText.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }?.let { (it * 100).roundToLong() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.budget_for_month, monthLabel), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(Res.string.budget_helper, monthLabel), color = Muted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                TextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() || char == '.' }.take(AppPolicy.MaximumAmountInputLength) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(Res.string.amount_in_currency, AppPolicy.CurrencySymbol)) },
                    singleLine = true,
                    textStyle = TextStyle(textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = FieldSurface, unfocusedContainerColor = FieldSurface, focusedIndicatorColor = Green, unfocusedIndicatorColor = Color.Transparent, focusedLabelColor = Green, unfocusedLabelColor = Muted),
                )
            }
        },
        confirmButton = { Button(onClick = { amountPaise?.let(onSave) }, enabled = amountPaise != null && amountPaise > 0) { Text(stringResource(Res.string.save_budget)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
    )
}

private fun formatPaiseForInput(amountPaise: Long): String {
    val rupees = amountPaise / 100
    val paise = (amountPaise % 100).toInt()
    return if (paise == 0) rupees.toString() else "$rupees.${paise.toString().padStart(2, '0')}"
}
