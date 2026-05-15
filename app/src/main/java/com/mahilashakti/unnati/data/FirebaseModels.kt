package com.mahilashakti.unnati.data

import com.google.firebase.Timestamp
import java.time.LocalDate
import java.time.ZoneId

fun LocalDate.toTimestamp(): Timestamp {
    val date = java.util.Date.from(this.atStartOfDay(ZoneId.systemDefault()).toInstant())
    return Timestamp(date)
}

fun Timestamp.toLocalDate(): LocalDate {
    return this.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
}

data class FirebaseMember(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val joinDate: Timestamp = Timestamp.now()
)

data class FirebaseSavingsEntry(
    val id: String = "",
    val memberId: String = "",
    val amount: Double = 0.0,
    val weekEnding: Timestamp = Timestamp.now(),
    val status: String = "Paid"
)

data class FirebaseLoan(
    val id: String = "",
    val memberId: String = "",
    val amount: Double = 0.0,
    val interestRate: Double = 0.0,
    val tenureMonths: Int = 0,
    val amountPaid: Double = 0.0,
    val disbursementDate: Timestamp = Timestamp.now(),
    val status: String = "Active"
)

data class FirebaseRepayment(
    val id: String = "",
    val loanId: String = "",
    val amount: Double = 0.0,
    val date: Timestamp = Timestamp.now(),
    val notes: String = ""
)
