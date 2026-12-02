package com.sunilshetty.spendwise.core.time

fun shiftMonthKey(monthKey: String, months: Int): String {
    val year = monthKey.substringBefore('-').toIntOrNull() ?: return monthKey
    val month = monthKey.substringAfter('-', "").toIntOrNull() ?: return monthKey
    if (month !in 1..12) return monthKey

    val absoluteMonth = year * 12 + month - 1 + months
    if (absoluteMonth < 12) return monthKey
    val shiftedYear = absoluteMonth / 12
    val shiftedMonth = absoluteMonth % 12 + 1
    return "$shiftedYear-${shiftedMonth.toString().padStart(2, '0')}"
}

fun daysInMonth(monthKey: String): Int? {
    val year = monthKey.substringBefore('-').toIntOrNull() ?: return null
    val month = monthKey.substringAfter('-', "").toIntOrNull() ?: return null
    return when (month) {
        2 -> if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) 29 else 28
        4, 6, 9, 11 -> 30
        in 1..12 -> 31
        else -> null
    }
}
