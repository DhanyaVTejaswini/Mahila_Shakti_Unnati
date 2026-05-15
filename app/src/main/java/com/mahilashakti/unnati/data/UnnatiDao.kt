package com.mahilashakti.unnati.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UnnatiDao {
    @Query("SELECT * FROM GroupConfig WHERE id = 1")
    fun getGroupConfig(): Flow<GroupConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGroupConfig(config: GroupConfig)

    @Query("SELECT * FROM Member")
    fun getAllMembers(): Flow<List<Member>>

    @Insert
    suspend fun insertMember(member: Member)

    @Query("SELECT * FROM SavingsEntry")
    fun getAllSavings(): Flow<List<SavingsEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavings(entry: SavingsEntry)

    @Query("SELECT * FROM Loan")
    fun getAllLoans(): Flow<List<Loan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoan(loan: Loan)

    @Update
    suspend fun updateLoan(loan: Loan)

    @Query("SELECT * FROM Repayment")
    fun getAllRepayments(): Flow<List<Repayment>>

    @Insert
    suspend fun insertRepayment(repayment: Repayment)
}