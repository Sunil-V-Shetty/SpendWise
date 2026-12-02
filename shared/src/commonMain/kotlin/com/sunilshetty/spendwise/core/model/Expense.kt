package com.sunilshetty.spendwise.core.model

import com.sunilshetty.spendwise.core.AppPolicy

data class Expense(
    val id: Long,
    val amountPaise: Long,
    val category: ExpenseCategory,
    val note: String,
    val timestampMillis: Long,
    val monthKey: String,
)

data class DeletedExpense(
    val expense: Expense,
    val deletedAtMillis: Long,
)

data class ArchivedExpense(
    val expense: Expense,
    val archivedAtMillis: Long,
)

enum class ExpenseCategory(val mark: String) {
    FOOD("F"),
    TRANSPORT("T"),
    BILLS("B"),
    SHOPPING("S"),
    HEALTH("H"),
    OTHER("•"),
}

data class SpendWiseData(
    val monthlyBudgetPaise: Long = AppPolicy.DefaultMonthlyBudgetPaise,
    val monthlyBudgetsPaise: Map<String, Long> = emptyMap(),
    val expenses: List<Expense> = emptyList(),
    val deletedExpenses: List<DeletedExpense> = emptyList(),
    val archivedExpenses: List<ArchivedExpense> = emptyList(),
) {
    fun budgetFor(monthKey: String): Long = monthlyBudgetsPaise[monthKey] ?: monthlyBudgetPaise
}
