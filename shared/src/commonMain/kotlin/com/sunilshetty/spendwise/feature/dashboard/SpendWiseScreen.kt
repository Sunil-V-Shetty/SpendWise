package com.sunilshetty.spendwise.feature.dashboard

import com.sunilshetty.spendwise.generated.resources.*
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sunilshetty.spendwise.core.model.DeletedExpense
import com.sunilshetty.spendwise.core.AppPolicy
import com.sunilshetty.spendwise.platform.formatMonthLabel
import com.sunilshetty.spendwise.data.ExpenseRepository
import com.sunilshetty.spendwise.generated.resources.spendwise_logo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private enum class SpendWiseDestination { Overview, Archive, RecentlyDeleted }

@Composable
fun SpendWiseScreen() {
    val menuAccessibilityLabel = stringResource(Res.string.menu_accessibility)
    var data by remember { mutableStateOf(ExpenseRepository.load()) }
    var showExpenseForm by remember { mutableStateOf(false) }
    var showBudgetForm by remember { mutableStateOf(false) }
    var expensePendingPermanentDelete by remember { mutableStateOf<DeletedExpense?>(null) }
    var destination by remember { mutableStateOf(SpendWiseDestination.Overview) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentMonth = ExpenseRepository.currentMonth()
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    val monthExpenses = ExpenseRepository.expensesForMonth(data, selectedMonth)
    val monthLabel = formatMonthLabel(selectedMonth)
    val isCurrentMonth = selectedMonth == currentMonth
    val spent = ExpenseRepository.spentForMonth(data, selectedMonth)
    val budget = data.budgetFor(selectedMonth)
    val remaining = budget - spent
    val progress = if (budget > 0L) (spent.toFloat() / budget).coerceIn(0f, 1f) else 0f

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 320.dp), drawerContainerColor = Color.White) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(Res.drawable.spendwise_logo),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)),
                        )
                        Text(stringResource(Res.string.app_name), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(stringResource(Res.string.nav_your_finances), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), textAlign = TextAlign.Center)
                }
                NavigationDrawerItem(
                    label = { Text(stringResource(Res.string.nav_overview)) },
                    selected = destination == SpendWiseDestination.Overview,
                    onClick = {
                        destination = SpendWiseDestination.Overview
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = PaleGreen, selectedTextColor = Green, unselectedTextColor = Ink),
                )
                NavigationDrawerItem(
                    label = { Text(if (data.archivedExpenses.isEmpty()) stringResource(Res.string.nav_archive) else stringResource(Res.string.drawer_archive_count, data.archivedExpenses.size)) },
                    selected = destination == SpendWiseDestination.Archive,
                    onClick = {
                        destination = SpendWiseDestination.Archive
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = PaleGreen, selectedTextColor = Green, unselectedTextColor = Ink),
                )
                NavigationDrawerItem(
                    label = { Text(if (data.deletedExpenses.isEmpty()) stringResource(Res.string.nav_recently_deleted) else stringResource(Res.string.drawer_deleted_count, data.deletedExpenses.size)) },
                    selected = destination == SpendWiseDestination.RecentlyDeleted,
                    onClick = {
                        destination = SpendWiseDestination.RecentlyDeleted
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = PaleGreen, selectedTextColor = Green, unselectedTextColor = Ink),
                )
                Spacer(Modifier.weight(1f))
                Text(stringResource(Res.string.nav_deleted_retention, AppPolicy.DeletedExpenseRetentionDays), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp))
            }
        },
    ) {
        Scaffold(
            containerColor = CanvasColor,
            floatingActionButton = {
                if (destination == SpendWiseDestination.Overview) {
                    FloatingActionButton(
                        onClick = { showExpenseForm = true },
                        containerColor = Green,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text("+  " + stringResource(Res.string.add_expense), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp))
                    }
                }
            },
        ) { insets ->
            if (destination == SpendWiseDestination.Overview) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = insets.calculateTopPadding() + 16.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            TextButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.semantics { contentDescription = menuAccessibilityLabel }.offset(x = (-8).dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) { Text("☰", color = Ink, fontSize = 22.sp) }
                            Image(
                                painter = painterResource(Res.drawable.spendwise_logo),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp).offset(x = (-4).dp).clip(RoundedCornerShape(11.dp)),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(Res.string.app_name), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.tagline), color = Muted, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { showBudgetForm = true }) { Text(stringResource(Res.string.edit_budget), color = Green) }
                        }
                    }
                    item {
                        MonthSelector(monthKey = selectedMonth, currentMonth = currentMonth, onMonthChange = { selectedMonth = it })
                    }
                    item {
                        BudgetCard(spent = spent, budget = budget, remaining = remaining, progress = progress, isCurrentMonth = isCurrentMonth)
                    }
                    item {
                        Column {
                            Text(if (isCurrentMonth) stringResource(Res.string.recent_expenses) else stringResource(Res.string.month_expenses, monthLabel), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(if (monthExpenses.size == 1) stringResource(Res.string.one_expense) else stringResource(Res.string.expense_count, monthExpenses.size), color = Muted, fontSize = 13.sp)
                        }
                    }
                    if (monthExpenses.isEmpty()) {
                        item { EmptyExpenses(monthLabel = monthLabel, isCurrentMonth = isCurrentMonth, onAdd = { showExpenseForm = true }) }
                    } else {
                        items(monthExpenses, key = { it.id }) { expense ->
                            ExpenseRow(
                                expense = expense,
                                onArchive = { data = ExpenseRepository.archive(data, expense.id).also(ExpenseRepository::save) },
                                onDelete = { data = ExpenseRepository.remove(data, expense.id).also(ExpenseRepository::save) },
                            )
                        }
                    }
                    item {
                        Text(stringResource(Res.string.stored_offline), color = Muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
                    }
                }
            } else if (destination == SpendWiseDestination.RecentlyDeleted) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = insets.calculateTopPadding() + 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.semantics { contentDescription = menuAccessibilityLabel }, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("☰", color = Ink, fontSize = 22.sp) }
                            Column(Modifier.padding(start = 8.dp)) {
                                Text(stringResource(Res.string.nav_recently_deleted), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.recover_for_days, AppPolicy.DeletedExpenseRetentionDays), color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                    if (data.deletedExpenses.isEmpty()) {
                        item {
                            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(Res.string.nothing_deleted), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(Res.string.deleted_empty_help, AppPolicy.DeletedExpenseRetentionDays), color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(data.deletedExpenses.sortedByDescending { it.deletedAtMillis }, key = { it.expense.id }) { deleted ->
                            DeletedExpenseRow(
                                deleted = deleted,
                                onRestore = { data = ExpenseRepository.restore(data, deleted.expense.id).also(ExpenseRepository::save) },
                                onDeleteForever = { expensePendingPermanentDelete = deleted },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = insets.calculateTopPadding() + 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.semantics { contentDescription = menuAccessibilityLabel }, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("☰", color = Ink, fontSize = 22.sp) }
                            Column(Modifier.padding(start = 8.dp)) {
                                Text(stringResource(Res.string.nav_archive), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(Res.string.archive_subtitle), color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                    if (data.archivedExpenses.isEmpty()) {
                        item {
                            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(stringResource(Res.string.nothing_archived), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text(stringResource(Res.string.archive_empty_help), color = Muted, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(data.archivedExpenses.sortedByDescending { it.archivedAtMillis }, key = { it.expense.id }) { archived ->
                            ArchivedExpenseRow(
                                archived = archived,
                                onRestore = { data = ExpenseRepository.restoreArchived(data, archived.expense.id).also(ExpenseRepository::save) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExpenseForm) {
        ExpenseDialog(
            monthKey = selectedMonth,
            monthLabel = monthLabel,
            isCurrentMonth = isCurrentMonth,
            onDismiss = { showExpenseForm = false },
            onSave = { amount, category, note, dayOfMonth ->
                data = ExpenseRepository.add(data, amount, category, note, selectedMonth, dayOfMonth)
                    .also(ExpenseRepository::save)
                showExpenseForm = false
            },
        )
    }
    if (showBudgetForm) {
        BudgetDialog(
            budgetPaise = budget,
            monthLabel = monthLabel,
            onDismiss = { showBudgetForm = false },
            onSave = { amount ->
                data = ExpenseRepository.setBudget(data, selectedMonth, amount).also(ExpenseRepository::save)
                showBudgetForm = false
            },
        )
    }

    expensePendingPermanentDelete?.let { deleted ->
        AlertDialog(
            onDismissRequest = { expensePendingPermanentDelete = null },
            title = { Text(stringResource(Res.string.delete_permanently_title)) },
            text = { Text(stringResource(Res.string.delete_permanently_message, expenseCategoryName(deleted.expense.category), formatRupees(deleted.expense.amountPaise))) },
            confirmButton = {
                TextButton(
                    onClick = {
                        data = ExpenseRepository.permanentlyDelete(data, deleted.expense.id).also(ExpenseRepository::save)
                        expensePendingPermanentDelete = null
                    },
                ) {
                    Text(stringResource(Res.string.delete), color = Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { expensePendingPermanentDelete = null }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}
