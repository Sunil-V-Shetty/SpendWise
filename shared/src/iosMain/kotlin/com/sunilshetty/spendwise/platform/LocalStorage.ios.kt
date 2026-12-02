package com.sunilshetty.spendwise.platform

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSUserDefaults

actual fun initializeLocalStorage(context: Any?) = Unit

actual fun readLocalState(): String? = NSUserDefaults.standardUserDefaults.stringForKey("spendwise.state")

actual fun writeLocalState(value: String) {
    NSUserDefaults.standardUserDefaults.setObject(value, forKey = "spendwise.state")
}

actual fun currentTimestampMillis(): Long =
    ((NSDate().timeIntervalSinceReferenceDate + UNIX_EPOCH_TO_COCOA_EPOCH_SECONDS) * 1_000).toLong()

actual fun timestampForMonthDay(monthKey: String, day: Int): Long {
    val date = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd"
    }.dateFromString("$monthKey-${day.toString().padStart(2, '0')}") ?: return 0L
    return ((date.timeIntervalSinceReferenceDate + UNIX_EPOCH_TO_COCOA_EPOCH_SECONDS) * 1_000).toLong()
}

actual fun currentMonthKey(): String = NSDateFormatter().apply { dateFormat = "yyyy-MM" }
    .stringFromDate(NSDate())

actual fun formatMonthLabel(monthKey: String): String {
    val formatter = NSDateFormatter().apply {
        dateFormat = "yyyy-MM-dd"
        setLenient(false)
    }
    val date = formatter.dateFromString("$monthKey-01") ?: return monthKey
    formatter.dateFormat = "MMMM yyyy"
    return formatter.stringFromDate(date)
}

actual fun formatExpenseDate(timestampMillis: Long): String = NSDateFormatter().apply {
    dateFormat = "d MMM"
}.stringFromDate(
    NSDate(timeIntervalSinceReferenceDate = timestampMillis / 1_000.0 - UNIX_EPOCH_TO_COCOA_EPOCH_SECONDS),
)

private const val UNIX_EPOCH_TO_COCOA_EPOCH_SECONDS = 978_307_200.0
