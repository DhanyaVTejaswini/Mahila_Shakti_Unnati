package com.mahilashakti.unnati.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val userId: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("User not logged in")

    private val membersCollection
        get() = firestore.collection("users").document(userId).collection("members")

    private val savingsCollection
        get() = firestore.collection("users").document(userId).collection("savings")

    private val loansCollection
        get() = firestore.collection("users").document(userId).collection("loans")

    private val repaymentsCollection
        get() = firestore.collection("users").document(userId).collection("repayments")

    // Members
    suspend fun addMember(member: Member) {
        val docRef = membersCollection.document()
        val firebaseMember = FirebaseMember(
            id = docRef.id,
            name = member.name,
            phoneNumber = member.phoneNumber,
            joinDate = member.joinDate.toTimestamp()
        )
        docRef.set(firebaseMember).await()
    }

    fun getMembers(): Flow<List<FirebaseMember>> = callbackFlow {
        val subscription = membersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val members = snapshot?.toObjects(FirebaseMember::class.java) ?: emptyList()
            trySend(members)
        }
        awaitClose { subscription.remove() }
    }

    // Savings
    suspend fun addSavings(entry: SavingsEntry) {
        val docRef = savingsCollection.document()
        val firebaseEntry = FirebaseSavingsEntry(
            id = docRef.id,
            memberId = entry.memberId.toString(), // Simplified for now, should ideally use Firestore IDs
            amount = entry.amount,
            weekEnding = entry.weekEnding.toTimestamp(),
            status = entry.status.name
        )
        docRef.set(firebaseEntry).await()
    }

    fun getSavings(): Flow<List<FirebaseSavingsEntry>> = callbackFlow {
        val subscription = savingsCollection.orderBy("weekEnding", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val entries = snapshot?.toObjects(FirebaseSavingsEntry::class.java) ?: emptyList()
                trySend(entries)
            }
        awaitClose { subscription.remove() }
    }

    // Loans
    suspend fun addLoan(loan: Loan) {
        val docRef = loansCollection.document()
        val firebaseLoan = FirebaseLoan(
            id = docRef.id,
            memberId = loan.memberId.toString(),
            amount = loan.amount,
            interestRate = loan.interestRate,
            tenureMonths = loan.tenureMonths,
            amountPaid = loan.amountPaid,
            disbursementDate = loan.disbursementDate.toTimestamp(),
            status = loan.status.name
        )
        docRef.set(firebaseLoan).await()
    }

    fun getLoans(): Flow<List<FirebaseLoan>> = callbackFlow {
        val subscription = loansCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val loans = snapshot?.toObjects(FirebaseLoan::class.java) ?: emptyList()
            trySend(loans)
        }
        awaitClose { subscription.remove() }
    }

    // Repayments
    suspend fun addRepayment(repayment: Repayment) {
        val docRef = repaymentsCollection.document()
        val firebaseRepayment = FirebaseRepayment(
            id = docRef.id,
            loanId = repayment.loanId.toString(),
            amount = repayment.amount,
            date = repayment.date.toTimestamp(),
            notes = repayment.notes
        )
        docRef.set(firebaseRepayment).await()
    }
}
