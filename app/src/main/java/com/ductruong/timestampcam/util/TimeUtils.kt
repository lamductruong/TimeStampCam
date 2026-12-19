package com.ductruong.timestampcam.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtils {

    fun getTimeString(date: Date, showSeconds: Boolean): String {
        val pattern = if (showSeconds) "HH:mm:ss" else "HH:mm"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
    
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}

    fun getDateString(date: Date): String {
        val cal = Calendar.getInstance().apply { time = date 
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        return String.format(Locale.getDefault(), "%02d Tháng %02d,%d", day, month, year)
    
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}

    fun getVietnameseDayOfWeek(date: Date): String {
        val cal = Calendar.getInstance().apply { time = date 
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Thứ Hai"
            Calendar.TUESDAY -> "Thứ Ba"
            Calendar.WEDNESDAY -> "Thứ Tư"
            Calendar.THURSDAY -> "Thứ Năm"
            Calendar.FRIDAY -> "Thứ Sáu"
            Calendar.SATURDAY -> "Thứ Bảy"
            Calendar.SUNDAY -> "Chủ Nhật"
            else -> ""
        
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}
    
    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}

    fun generateLocalPhotoCode(date: Date): String {
        val stamp = SimpleDateFormat("ddMMyyHHmmss", Locale.getDefault()).format(date)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = kotlin.math.abs(stamp.hashCode())
        val suffix = (0 until 4).map { i -> chars[(hash shr (i * 5)) and 31] }.joinToString("")
        return "TS${stamp.take(6)}$suffix"
    }
}
