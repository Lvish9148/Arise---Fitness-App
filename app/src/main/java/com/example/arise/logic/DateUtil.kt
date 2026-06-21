package com.example.arise.logic

import java.text.SimpleDateFormat
import java.util.*

object DateUtil {
    fun today(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
    fun yesterday(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return sdf.format(cal.time)
    }
    fun currentMonthPrefix(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)
    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1
    fun daysInCurrentMonth(): Int = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
}