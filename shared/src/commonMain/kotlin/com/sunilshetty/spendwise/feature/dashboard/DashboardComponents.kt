package com.sunilshetty.spendwise.feature.dashboard

import com.sunilshetty.spendwise.generated.resources.*
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sunilshetty.spendwise.core.model.Expense
import com.sunilshetty.spendwise.core.model.DeletedExpense
import com.sunilshetty.spendwise.core.model.ArchivedExpense
import com.sunilshetty.spendwise.core.AppPolicy
import com.sunilshetty.spendwise.core.time.shiftMonthKey
import com.sunilshetty.spendwise.platform.formatExpenseDate
import com.sunilshetty.spendwise.platform.formatMonthLabel
import kotlin.math.roundToLong
import kotlin.math.roundToInt

@Composable
internal fun MonthSelector(monthKey: String, currentMonth: String, onMonthChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            TextButton(onClick = { onMonthChange(shiftMonthKey(monthKey, -1)) }) {
                Text(stringResource(Res.string.previous_month), color = Green)
            }
            Text(
                formatMonthLabel(monthKey),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = { onMonthChange(shiftMonthKey(monthKey, 1)) },
                enabled = monthKey < currentMonth,
            ) {
                Text(stringResource(Res.string.next_month), color = if (monthKey < currentMonth) Green else Muted)
            }
        }
        if (monthKey != currentMonth) {
            val backToCurrentMonthLabel = stringResource(Res.string.back_to_this_month)
            Box(
                modifier = Modifier.fillMaxWidth().height(48.dp).clickable(
                    onClickLabel = backToCurrentMonthLabel,
                    role = Role.Button,
                    onClick = { onMonthChange(currentMonth) },
                ),
                contentAlignment = Alignment.TopCenter,
            ) {
                Text(
                    backToCurrentMonthLabel,
                    color = Green,
                    fontSize = 11.sp,
                    modifier = Modifier.offset(y = (-8).dp),
                )
            }
        }
    }
}

@Composable
internal fun BudgetCard(spent: Long, budget: Long, remaining: Long, progress: Float, isCurrentMonth: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Green),
    ) {
        Column(
            modifier = Modifier.background(Brush.linearGradient(listOf(GreenDark, GreenLight)))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.monthly_budget), color = BudgetLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(7.dp))
                    Text(formatRupees(budget), color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(99.dp), color = Color.White.copy(alpha = 0.15f)) {
                    Text(
                        stringResource(if (isCurrentMonth) Res.string.current_month else Res.string.history_month),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(Res.string.spent_amount, formatRupees(spent)), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    val percentageLabel = if (budget > 0L && spent > 0L && (progress * 100).roundToLong() == 0L) {
                        "<1%"
                    } else {
                        "${(progress * 100).roundToLong()}%"
                    }
                    Text(percentageLabel, color = BudgetPercentage, fontSize = 13.sp)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = BudgetProgress,
                    trackColor = Color.White.copy(alpha = 0.2f),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(if (remaining >= 0) BudgetProgress else OverBudget, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (remaining >= 0) stringResource(Res.string.remaining_amount, formatRupees(remaining)) else stringResource(Res.string.over_budget_amount, formatRupees(-remaining)),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
internal fun EmptyExpenses(monthLabel: String, isCurrentMonth: Boolean, onAdd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(54.dp).background(PaleGreen, CircleShape), contentAlignment = Alignment.Center) {
                Text(AppPolicy.CurrencySymbol, color = Green, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                if (isCurrentMonth) stringResource(Res.string.no_expenses_this_month) else stringResource(Res.string.no_expenses_in_month, monthLabel),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (isCurrentMonth) stringResource(Res.string.first_expense_hint) else stringResource(Res.string.past_expense_hint),
                color = Muted,
                fontSize = 13.sp,
            )
            TextButton(onClick = onAdd) { Text(stringResource(Res.string.add_an_expense), color = Green, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
internal fun ExpenseRow(expense: Expense, onArchive: () -> Unit, onDelete: () -> Unit) {
    val category = expense.category
    val categoryColor = CategoryColors[category.ordinal % CategoryColors.size]
    val density = LocalDensity.current
    val revealWidth = with(density) { 64.dp.toPx() }
    var dragOffset by remember(expense.id) { mutableFloatStateOf(0f) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.align(Alignment.CenterStart).size(width = 64.dp, height = 72.dp)
                .clip(RoundedCornerShape(18.dp)).background(ArchiveSurface)
                .clickable(onClickLabel = stringResource(Res.string.archive_accessibility), role = Role.Button, onClick = onArchive),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(20.dp)) {
                val blue = Archive
                val stroke = 1.8.dp.toPx()
                drawRoundRect(blue, topLeft = Offset(size.width * 0.16f, size.height * 0.36f), size = Size(size.width * 0.68f, size.height * 0.48f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(stroke))
                drawLine(blue, Offset(size.width * 0.16f, size.height * 0.5f), Offset(size.width * 0.84f, size.height * 0.5f), stroke, StrokeCap.Round)
                drawLine(blue, Offset(size.width * 0.5f, size.height * 0.12f), Offset(size.width * 0.5f, size.height * 0.48f), stroke, StrokeCap.Round)
                drawLine(blue, Offset(size.width * 0.34f, size.height * 0.34f), Offset(size.width * 0.5f, size.height * 0.5f), stroke, StrokeCap.Round)
                drawLine(blue, Offset(size.width * 0.66f, size.height * 0.34f), Offset(size.width * 0.5f, size.height * 0.5f), stroke, StrokeCap.Round)
            }
        }
        Box(
            modifier = Modifier.align(Alignment.CenterEnd).size(width = 64.dp, height = 72.dp)
                .clip(RoundedCornerShape(18.dp)).background(DangerSurface)
                .clickable(onClickLabel = stringResource(Res.string.delete_accessibility), role = Role.Button, onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(20.dp)) {
                val stroke = 1.8.dp.toPx()
                val left = size.width * 0.28f
                val right = size.width * 0.72f
                drawLine(Danger, Offset(size.width * 0.2f, size.height * 0.25f), Offset(size.width * 0.8f, size.height * 0.25f), stroke, StrokeCap.Round)
                drawLine(Danger, Offset(size.width * 0.4f, size.height * 0.14f), Offset(size.width * 0.6f, size.height * 0.14f), stroke, StrokeCap.Round)
                drawRoundRect(Danger, topLeft = Offset(left, size.height * 0.32f), size = Size(right - left, size.height * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(stroke))
                drawLine(Danger, Offset(size.width * 0.44f, size.height * 0.42f), Offset(size.width * 0.44f, size.height * 0.74f), stroke, StrokeCap.Round)
                drawLine(Danger, Offset(size.width * 0.56f, size.height * 0.42f), Offset(size.width * 0.56f, size.height * 0.74f), stroke, StrokeCap.Round)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().offset { IntOffset(dragOffset.roundToInt(), 0) }
                .pointerInput(expense.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragOffset = (dragOffset + amount).coerceIn(-revealWidth, revealWidth)
                        },
                        onDragEnd = { dragOffset = when {
                            dragOffset < -revealWidth / 2f -> -revealWidth
                            dragOffset > revealWidth / 2f -> revealWidth
                            else -> 0f
                        } },
                        onDragCancel = { dragOffset = when {
                            dragOffset < -revealWidth / 2f -> -revealWidth
                            dragOffset > revealWidth / 2f -> revealWidth
                            else -> 0f
                        } },
                    )
                },
            shape = RoundedCornerShape(19.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp).background(categoryColor, CircleShape), contentAlignment = Alignment.Center) {
                    Text(category.mark, color = Green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(expense.note.ifBlank { expenseCategoryName(category) }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(stringResource(Res.string.expense_meta, expenseCategoryName(category), formatExpenseDate(expense.timestampMillis)), color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text("−${formatRupees(expense.amountPaise)}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun ArchivedExpenseRow(archived: ArchivedExpense, onRestore: () -> Unit) {
    val expense = archived.expense
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(expense.note.ifBlank { expenseCategoryName(expense.category) }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(stringResource(Res.string.expense_meta, expenseCategoryName(expense.category), formatExpenseDate(expense.timestampMillis)), color = Muted, fontSize = 12.sp)
                }
                Text("−${formatRupees(expense.amountPaise)}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(stringResource(Res.string.archived_on, formatExpenseDate(archived.archivedAtMillis)), color = Muted, fontSize = 11.sp)
            TextButton(onClick = onRestore, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Text(stringResource(Res.string.move_back_to_expenses), color = Green, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun DeletedExpenseRow(
    deleted: DeletedExpense,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
) {
    val expense = deleted.expense
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(expense.note.ifBlank { expenseCategoryName(expense.category) }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(stringResource(Res.string.expense_meta, expenseCategoryName(expense.category), formatExpenseDate(expense.timestampMillis)), color = Muted, fontSize = 12.sp)
                }
                Text("−${formatRupees(expense.amountPaise)}", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(stringResource(Res.string.deleted_on, formatExpenseDate(deleted.deletedAtMillis), AppPolicy.DeletedExpenseRetentionDays), color = Muted, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRestore, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(stringResource(Res.string.restore), color = Green, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onDeleteForever, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(stringResource(Res.string.delete_forever), color = Danger, fontSize = 12.sp)
                }
            }
        }
    }
}

internal fun formatRupees(amountPaise: Long): String {
    val rupees = (amountPaise / 100).coerceAtLeast(0)
    val digits = rupees.toString()
    val grouped = if (digits.length <= 3) digits else {
        val lastThree = digits.takeLast(3)
        val prefix = digits.dropLast(3).reversed().chunked(2).map { it.reversed() }.asReversed().joinToString(",")
        "$prefix,$lastThree"
    }
    val paise = (amountPaise % 100).toString().padStart(2, '0')
    return if (paise == "00") "${AppPolicy.CurrencySymbol}$grouped" else "${AppPolicy.CurrencySymbol}$grouped.$paise"
}
