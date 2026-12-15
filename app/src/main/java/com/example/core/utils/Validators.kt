package com.example.core.utils

import java.util.Calendar

object Validators {
    fun required(value: String?, field: String = "This field"): String? {
        return if (value.isNullOrBlank()) "$field is required" else null
    }

    fun name(value: String?): String? {
        if (value.isNullOrBlank()) return "Name is required"
        if (value.trim().length < 2) return "Enter your full name"
        return null
    }

    fun phone(value: String?): String? {
        if (value.isNullOrBlank()) return "Phone number is required"
        val digits = value.replace(Regex("[\\s-]"), "")
        val moroccoMobile = Regex("^(?:\\+?212|0)?[567]\\d{8}$")
        return if (!moroccoMobile.matches(digits)) "Enter a valid Moroccan mobile number" else null
    }

    fun email(value: String?): String? {
        if (value.isNullOrBlank()) return "Email is required"
        val re = Regex("^[\\w.\\-+]+@[\\w-]+\\.[\\w.-]+$")
        return if (!re.matches(value.trim())) "Enter a valid email" else null
    }

    fun password(value: String?): String? {
        if (value.isNullOrEmpty()) return "Password is required"
        if (value.length < 6) return "Password must be at least 6 characters"
        return null
    }

    fun year(value: String?): String? {
        if (value.isNullOrBlank()) return "Year is required"
        val y = value.trim().toIntOrNull()
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        return if (y == null || y < 1980 || y > currentYear + 1) "Enter a valid year" else null
    }

    fun toInternationalMoroccoPhone(phone: String): String {
        var digits = phone.replace(Regex("[^\\d+]"), "")
        if (digits.startsWith("+")) digits = digits.substring(1)
        if (digits.startsWith("0")) {
            digits = "212${digits.substring(1)}"
        } else if (!digits.startsWith("212") && digits.length == 9) {
            digits = "212$digits"
        }
        return digits
    }
}
