package com.mahilashakti.unnati.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahilashakti.unnati.data.FirestoreRepository
import com.mahilashakti.unnati.data.GroupConfig
import com.mahilashakti.unnati.data.GroupStats
import com.mahilashakti.unnati.data.Loan
import com.mahilashakti.unnati.data.Member
import com.mahilashakti.unnati.data.Repayment
import com.mahilashakti.unnati.data.SavingsEntry
import com.mahilashakti.unnati.data.SavingsStatus
import com.mahilashakti.unnati.data.UnnatiDatabase
import com.mahilashakti.unnati.data.outstanding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

class UnnatiViewModel(application: Application) : AndroidViewModel(application) {
    private val db = UnnatiDatabase.getDatabase(application)
    private val dao = db.dao()
    private val firestoreRepository = FirestoreRepository()
    private val auth = FirebaseAuth.getInstance()

    val currentUser get() = auth.currentUser

    var groupConfig by mutableStateOf(GroupConfig())
        private set

    var hasCompletedSetup by mutableStateOf(false)
        private set

    var pin: String? by mutableStateOf(null)
        private set

    val members = mutableStateListOf<Member>()
    val savings = mutableStateListOf<SavingsEntry>()
    val loans = mutableStateListOf<Loan>()
    val repayments = mutableStateListOf<Repayment>()

    init {
        viewModelScope.launch {
            dao.getGroupConfig().collectLatest { config ->
                if (config != null) {
                    groupConfig = config
                    pin = config.pin
                    hasCompletedSetup = config.hasCompletedSetup
                }
            }
        }
        viewModelScope.launch {
            dao.getAllMembers().collectLatest { list ->
                members.clear()
                members.addAll(list)
                if (list.isEmpty()) {
                   seedData()
                }
            }
        }
        viewModelScope.launch {
            dao.getAllSavings().collectLatest { list ->
                savings.clear()
                savings.addAll(list)
            }
        }
        viewModelScope.launch {
            dao.getAllLoans().collectLatest { list ->
                loans.clear()
                loans.addAll(list)
            }
        }
        viewModelScope.launch {
            dao.getAllRepayments().collectLatest { list ->
                repayments.clear()
                repayments.addAll(list)
            }
        }
    }

    private suspend fun seedData() {
        val initialMembers = listOf(
            Member(name = "Anjali Sharma", phoneNumber = "9876543210", joinDate = LocalDate.now().minusMonths(8)),
            Member(name = "Sunita Devi", phoneNumber = "8765432109", joinDate = LocalDate.now().minusMonths(6)),
            Member(name = "Rekha Kumari", phoneNumber = "7654321098", joinDate = LocalDate.now().minusMonths(5)),
        )
        initialMembers.forEach { dao.insertMember(it) }
        
        // We can't easily seed savings/loans because of auto-gen IDs and foreign key logic (though not strictly enforced by Room FKs here)
        // But for a demo, seeding members is enough.
    }

    fun completeSetup(config: GroupConfig, selectedPin: String?) {
        viewModelScope.launch {
            dao.saveGroupConfig(config.copy(pin = selectedPin, hasCompletedSetup = true))
        }
    }

    fun updateGroupConfig(name: String, day: String, rate: Double) {
        viewModelScope.launch {
            val updatedConfig = groupConfig.copy(groupName = name, meetingDay = day, defaultInterestRate = rate)
            dao.saveGroupConfig(updatedConfig)
        }
    }

    fun verifyPin(value: String): Boolean = pin == null || pin == value

    fun stats(): GroupStats {
        val totalSavings = savings.filter { it.status == SavingsStatus.Paid }.sumOf { it.amount }
        val activeLoans = loans.sumOf { it.outstanding }
        val pendingThisWeek = savings
            .filter { it.weekEnding >= LocalDate.now().minusDays(7) && it.status == SavingsStatus.Pending }
            .sumOf { it.amount }
        return GroupStats(totalSavings, activeLoans, members.size, pendingThisWeek)
    }

    fun addMember(name: String, phone: String): Result<Unit> {
        if (members.any { it.phoneNumber == phone }) {
            return Result.failure(IllegalArgumentException("Member with this phone already exists"))
        }
        viewModelScope.launch {
            val member = Member(name = name.trim(), phoneNumber = phone.trim())
            dao.insertMember(member)
            if (currentUser != null) {
                try {
                    firestoreRepository.addMember(member)
                } catch (e: Exception) {
                    // Log error or handle offline
                }
            }
        }
        return Result.success(Unit)
    }

    suspend fun recordSavings(memberId: Long, amount: Double, status: SavingsStatus, weekEnding: LocalDate) {
        val entry = SavingsEntry(memberId = memberId, amount = amount, weekEnding = weekEnding, status = status)
        dao.insertSavings(entry)
        if (currentUser != null) {
            try {
                firestoreRepository.addSavings(entry)
            } catch (e: Exception) { }
        }
    }

    fun createLoan(memberId: Long, amount: Double, rate: Double, tenureMonths: Int): Result<Long> {
        if (loans.any { it.memberId == memberId && it.outstanding > 0.0 }) {
            return Result.failure(IllegalArgumentException("Cannot issue loan. Existing loan pending."))
        }
        viewModelScope.launch {
            val loan = Loan(memberId = memberId, amount = amount, interestRate = rate, tenureMonths = tenureMonths)
            dao.insertLoan(loan)
            if (currentUser != null) {
                try {
                    firestoreRepository.addLoan(loan)
                } catch (e: Exception) { }
            }
        }
        return Result.success(0) 
    }

    fun recordRepayment(loanId: Long, amount: Double, notes: String = ""): Result<Unit> {
        val loan = loans.find { it.id == loanId } ?: return Result.failure(IllegalArgumentException("Loan not found"))
        viewModelScope.launch {
            val repayment = Repayment(loanId = loanId, amount = amount, notes = notes)
            dao.insertRepayment(repayment)
            val updatedLoan = loan.copy(amountPaid = (loan.amountPaid + amount).coerceAtMost(loan.amount + loan.amount * (loan.interestRate / 100.0) * loan.tenureMonths))
            dao.updateLoan(updatedLoan)
            if (currentUser != null) {
                try {
                    firestoreRepository.addRepayment(repayment)
                } catch (e: Exception) { }
            }
        }
        return Result.success(Unit)
    }

    fun memberName(memberId: Long): String = members.firstOrNull { it.id == memberId }?.name ?: "Unknown member"
}
