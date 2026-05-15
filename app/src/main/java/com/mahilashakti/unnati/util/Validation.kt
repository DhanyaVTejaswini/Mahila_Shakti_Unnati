package com.mahilashakti.unnati.util

fun validateGroupName(value: String): String? =
    when {
        value.trim().length < 3 -> "Group name must be at least 3 characters"
        value.trim().length > 50 -> "Group name must be 50 characters or less"
        else -> null
    }

fun validateInterestRate(value: Double): String? =
    if (value in 0.1..20.0) null else "Rate must be between 0.1% and 20%"

fun validateMemberName(value: String): String? =
    when {
        value.trim().length !in 2..50 -> "Name must be 2-50 characters"
        !value.trim().all { it.isLetter() || it.isWhitespace() } -> "Use letters and spaces only"
        else -> null
    }

fun validatePhone(value: String): String? =
    if (value.length == 10 && value.all(Char::isDigit)) null else "Enter a valid 10-digit number"

fun validateSavingsAmount(value: Double): String? =
    if (value in 1.0..50_000.0) null else "Amount must be between Rs 1 and Rs 50,000"

fun validateLoanAmount(value: Double, capital: Double): String? =
    when {
        value <= 0.0 -> "Loan amount is required"
        value > capital -> "Amount exceeds group funds"
        else -> null
    }

fun validateTenure(value: Int): String? =
    if (value in 1..36) null else "Tenure must be 1-36 months"
