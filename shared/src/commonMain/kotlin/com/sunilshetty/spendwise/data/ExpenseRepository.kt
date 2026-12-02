package com.sunilshetty.spendwise.data

import com.sunilshetty.spendwise.core.model.Expense
import com.sunilshetty.spendwise.core.model.ExpenseCategory
import com.sunilshetty.spendwise.core.model.SpendWiseData
import com.sunilshetty.spendwise.core.model.DeletedExpense
import com.sunilshetty.spendwise.core.model.ArchivedExpense
import com.sunilshetty.spendwise.core.AppPolicy
import com.sunilshetty.spendwise.platform.currentMonthKey
import com.sunilshetty.spendwise.platform.currentTimestampMillis
import com.sunilshetty.spendwise.platform.readLocalState
import com.sunilshetty.spendwise.platform.timestampForMonthDay
import com.sunilshetty.spendwise.platform.writeLocalState

object ExpenseRepository {
    private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1_000

    fun load(): SpendWiseData {
        val decoded = decode(readLocalState().orEmpty())
        val validData = purgeExpired(decoded, currentTimestampMillis())
        if (validData != decoded) writeLocalState(encode(validData))
        return validData
    }

    fun save(data: SpendWiseData) = writeLocalState(encode(purgeExpired(data, currentTimestampMillis())))

    fun currentMonth(): String = currentMonthKey()

    fun expensesForMonth(data: SpendWiseData, monthKey: String): List<Expense> =
        data.expenses.filter { it.monthKey == monthKey }

    fun spentForMonth(data: SpendWiseData, monthKey: String): Long =
        data.expenses.asSequence().filter { it.monthKey == monthKey }.sumOf { it.amountPaise } +
            data.archivedExpenses.asSequence().map { it.expense }.filter { it.monthKey == monthKey }.sumOf { it.amountPaise }

    fun setBudget(data: SpendWiseData, monthKey: String, amountPaise: Long): SpendWiseData =
        data.copy(monthlyBudgetsPaise = data.monthlyBudgetsPaise + (monthKey to amountPaise))

    fun add(
        data: SpendWiseData,
        amountPaise: Long,
        category: ExpenseCategory,
        note: String,
        monthKey: String,
        dayOfMonth: Int?,
    ): SpendWiseData {
        val timestamp = dayOfMonth?.let { timestampForMonthDay(monthKey, it) } ?: currentTimestampMillis()
        val nextId = (
            data.expenses.asSequence().map { it.id } +
                data.deletedExpenses.asSequence().map { it.expense.id } +
                data.archivedExpenses.asSequence().map { it.expense.id }
            ).maxOrNull()?.plus(1L) ?: 1L
        return data.copy(
            expenses = listOf(
                Expense(nextId, amountPaise, category, note.trim(), timestamp, monthKey),
            ) + data.expenses,
        )
    }

    fun remove(data: SpendWiseData, expenseId: Long): SpendWiseData {
        val expense = data.expenses.firstOrNull { it.id == expenseId } ?: return data
        val now = currentTimestampMillis()
        val validData = purgeExpired(data, now)
        return validData.copy(
            expenses = validData.expenses.filterNot { it.id == expenseId },
            deletedExpenses = validData.deletedExpenses + DeletedExpense(expense, now),
        )
    }

    fun archive(data: SpendWiseData, expenseId: Long): SpendWiseData {
        val expense = data.expenses.firstOrNull { it.id == expenseId } ?: return data
        return data.copy(
            expenses = data.expenses.filterNot { it.id == expenseId },
            archivedExpenses = data.archivedExpenses + ArchivedExpense(expense, currentTimestampMillis()),
        )
    }

    fun restoreArchived(data: SpendWiseData, expenseId: Long): SpendWiseData {
        val archived = data.archivedExpenses.firstOrNull { it.expense.id == expenseId } ?: return data
        return data.copy(
            expenses = (data.expenses + archived.expense).sortedByDescending { it.timestampMillis },
            archivedExpenses = data.archivedExpenses.filterNot { it.expense.id == expenseId },
        )
    }

    fun restore(data: SpendWiseData, expenseId: Long): SpendWiseData {
        val validData = purgeExpired(data, currentTimestampMillis())
        val deleted = validData.deletedExpenses.firstOrNull { it.expense.id == expenseId } ?: return validData
        return validData.copy(
            expenses = (validData.expenses + deleted.expense).sortedByDescending { it.timestampMillis },
            deletedExpenses = validData.deletedExpenses.filterNot { it.expense.id == expenseId },
        )
    }

    fun permanentlyDelete(data: SpendWiseData, expenseId: Long): SpendWiseData =
        data.copy(deletedExpenses = data.deletedExpenses.filterNot { it.expense.id == expenseId })

    private fun purgeExpired(data: SpendWiseData, now: Long): SpendWiseData = data.copy(
        deletedExpenses = data.deletedExpenses.filter {
            now - it.deletedAtMillis < AppPolicy.DeletedExpenseRetentionDays * MILLIS_PER_DAY
        },
    )

    private fun encode(data: SpendWiseData): String = buildString {
        append("budget|").append(data.monthlyBudgetPaise)
        data.monthlyBudgetsPaise.entries.sortedBy { it.key }.forEach { entry ->
            append('\n').append("budgetMonth|").append(entry.key).append('|').append(entry.value)
        }
        data.expenses.forEach { expense ->
            append('\n').append("expense|")
                .append(expense.id).append('|')
                .append(expense.amountPaise).append('|')
                .append(expense.category.name).append('|')
                .append(expense.timestampMillis).append('|')
                .append(escape(expense.monthKey)).append('|')
                .append(escape(expense.note))
        }
        data.deletedExpenses.forEach { deleted ->
            val expense = deleted.expense
            append('\n').append("deleted|")
                .append(deleted.deletedAtMillis).append('|')
                .append(expense.id).append('|')
                .append(expense.amountPaise).append('|')
                .append(expense.category.name).append('|')
                .append(expense.timestampMillis).append('|')
                .append(escape(expense.monthKey)).append('|')
                .append(escape(expense.note))
        }
        data.archivedExpenses.forEach { archived ->
            val expense = archived.expense
            append('\n').append("archived|")
                .append(archived.archivedAtMillis).append('|')
                .append(expense.id).append('|')
                .append(expense.amountPaise).append('|')
                .append(expense.category.name).append('|')
                .append(expense.timestampMillis).append('|')
                .append(escape(expense.monthKey)).append('|')
                .append(escape(expense.note))
        }
    }

    private fun decode(value: String): SpendWiseData {
        if (value.isBlank()) return SpendWiseData()
        var budget = SpendWiseData().monthlyBudgetPaise
        val monthlyBudgets = mutableMapOf<String, Long>()
        val expenses = mutableListOf<Expense>()
        val deletedExpenses = mutableListOf<DeletedExpense>()
        val archivedExpenses = mutableListOf<ArchivedExpense>()
        value.lineSequence().forEach { line ->
            val fields = line.split('|')
            when (fields.firstOrNull()) {
                "budget" -> budget = fields.getOrNull(1)?.toLongOrNull()?.takeIf { it > 0 } ?: budget
                "budgetMonth" -> {
                    val month = fields.getOrNull(1)
                    val amount = fields.getOrNull(2)?.toLongOrNull()?.takeIf { it > 0 }
                    if (month != null && isMonthKey(month) && amount != null) monthlyBudgets[month] = amount
                }
                "expense" -> {
                    parseExpense(fields, 0)?.let(expenses::add)
                }
                "deleted" -> {
                    val deletedAt = fields.getOrNull(1)?.toLongOrNull()
                    val expense = parseExpense(fields, 1)
                    if (deletedAt != null && expense != null) deletedExpenses += DeletedExpense(expense, deletedAt)
                }
                "archived" -> {
                    val archivedAt = fields.getOrNull(1)?.toLongOrNull()
                    val expense = parseExpense(fields, 1)
                    if (archivedAt != null && expense != null) archivedExpenses += ArchivedExpense(expense, archivedAt)
                }
            }
        }
        return SpendWiseData(
            monthlyBudgetPaise = budget,
            monthlyBudgetsPaise = monthlyBudgets,
            expenses = expenses.sortedByDescending { it.timestampMillis },
            deletedExpenses = deletedExpenses,
            archivedExpenses = archivedExpenses,
        )
    }

    private fun parseExpense(fields: List<String>, offset: Int): Expense? {
        val category = fields.getOrNull(3 + offset)?.let { name ->
            ExpenseCategory.entries.firstOrNull { it.name == name }
        }
        val amount = fields.getOrNull(2 + offset)?.toLongOrNull()?.takeIf { it > 0 }
        val id = fields.getOrNull(1 + offset)?.toLongOrNull()
        val timestamp = fields.getOrNull(4 + offset)?.toLongOrNull()
        val month = fields.getOrNull(5 + offset)?.let(::unescape)
        val note = fields.getOrNull(6 + offset)?.let(::unescape)
        return if (category != null && amount != null && id != null && timestamp != null && month != null && note != null) {
            Expense(id, amount, category, note, timestamp, month)
        } else null
    }

    private fun isMonthKey(value: String): Boolean {
        val year = value.substringBefore('-').toIntOrNull() ?: return false
        val month = value.substringAfter('-', "").toIntOrNull() ?: return false
        return year > 0 && month in 1..12 && value.length == 7
    }

    private fun escape(value: String): String = value
        .replace("%", "%25")
        .replace("|", "%7C")
        .replace("\r", "%0D")
        .replace("\n", "%0A")

    private fun unescape(value: String): String = value
        .replace("%0A", "\n")
        .replace("%0D", "\r")
        .replace("%7C", "|")
        .replace("%25", "%")
}
