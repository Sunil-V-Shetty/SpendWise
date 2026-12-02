package com.sunilshetty.spendwise.platform

expect fun initializeLocalStorage(context: Any?)
expect fun readLocalState(): String?
expect fun writeLocalState(value: String)
expect fun currentTimestampMillis(): Long
expect fun timestampForMonthDay(monthKey: String, day: Int): Long
expect fun currentMonthKey(): String
expect fun formatMonthLabel(monthKey: String): String
expect fun formatExpenseDate(timestampMillis: Long): String
