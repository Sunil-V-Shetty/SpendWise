package com.sunilshetty.spendwise.platform

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private var preferences: SharedPreferences? = null

actual fun initializeLocalStorage(context: Any?) {
    preferences = (context as? Context)?.applicationContext
        ?.getSharedPreferences("spendwise", Context.MODE_PRIVATE)
}

actual fun readLocalState(): String? = preferences?.getString("state", null)

actual fun writeLocalState(value: String) {
    preferences?.edit()?.putString("state", value)?.apply()
}

actual fun currentTimestampMillis(): Long = System.currentTimeMillis()

actual fun timestampForMonthDay(monthKey: String, day: Int): Long {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    return requireNotNull(formatter.parse("$monthKey-${day.toString().padStart(2, '0')}"))
        .time
}

actual fun currentMonthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

actual fun formatMonthLabel(monthKey: String): String {
    val year = monthKey.substringBefore('-').toIntOrNull()
    val month = monthKey.substringAfter('-', "").toIntOrNull()
    if (year == null || month !in 1..12) return monthKey
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply { isLenient = false }
            .parse("$monthKey-01")
    }.getOrNull() ?: return monthKey
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
}

actual fun formatExpenseDate(timestampMillis: Long): String =
    SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestampMillis))
