package com.mahilashakti.unnati.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class GroupConfig(
    @PrimaryKey val id: Int = 1,
    val groupName: String = "",
    val meetingDay: String = "Monday",
    val defaultInterestRate: Double = 2.0,
    val pin: String? = null,
    val hasCompletedSetup: Boolean = false
)

@Entity
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val joinDate: LocalDate = LocalDate.now(),
)

enum class SavingsStatus { Paid, Pending }

@Entity(indices = [androidx.room.Index(value = ["memberId", "weekEnding"], unique = true)])
data class SavingsEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val amount: Double,
    val weekEnding: LocalDate,
    val status: SavingsStatus,
)

enum class LoanStatus { Active, Completed }

@Entity
data class Loan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val amount: Double,
    val interestRate: Double,
    val tenureMonths: Int,
    val amountPaid: Double = 0.0,
    val disbursementDate: LocalDate = LocalDate.now(),
)

@Entity
data class Repayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: Long,
    val amount: Double,
    val date: LocalDate = LocalDate.now(),
    val notes: String = "",
)

data class GroupStats(
    val totalSavings: Double,
    val activeLoans: Double,
    val totalMembers: Int,
    val pendingThisWeek: Double,
)

val Loan.simpleInterest: Double
    get() = amount * (interestRate / 100.0) * tenureMonths

val Loan.totalRepayable: Double
    get() = amount + simpleInterest

val Loan.outstanding: Double
    get() = (totalRepayable - amountPaid).coerceAtLeast(0.0)

val Loan.status: LoanStatus
    get() = if (outstanding <= 0.0) LoanStatus.Completed else LoanStatus.Active
