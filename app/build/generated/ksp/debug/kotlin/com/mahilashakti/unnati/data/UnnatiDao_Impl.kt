package com.mahilashakti.unnati.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import java.time.LocalDate
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.IllegalArgumentException
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class UnnatiDao_Impl(
  __db: RoomDatabase,
) : UnnatiDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfGroupConfig: EntityInsertAdapter<GroupConfig>

  private val __insertAdapterOfMember: EntityInsertAdapter<Member>

  private val __converters: Converters = Converters()

  private val __insertAdapterOfSavingsEntry: EntityInsertAdapter<SavingsEntry>

  private val __insertAdapterOfLoan: EntityInsertAdapter<Loan>

  private val __insertAdapterOfRepayment: EntityInsertAdapter<Repayment>

  private val __updateAdapterOfLoan: EntityDeleteOrUpdateAdapter<Loan>
  init {
    this.__db = __db
    this.__insertAdapterOfGroupConfig = object : EntityInsertAdapter<GroupConfig>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `GroupConfig` (`id`,`groupName`,`meetingDay`,`defaultInterestRate`,`pin`,`hasCompletedSetup`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GroupConfig) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.groupName)
        statement.bindText(3, entity.meetingDay)
        statement.bindDouble(4, entity.defaultInterestRate)
        val _tmpPin: String? = entity.pin
        if (_tmpPin == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpPin)
        }
        val _tmp: Int = if (entity.hasCompletedSetup) 1 else 0
        statement.bindLong(6, _tmp.toLong())
      }
    }
    this.__insertAdapterOfMember = object : EntityInsertAdapter<Member>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Member` (`id`,`name`,`phoneNumber`,`joinDate`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Member) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.phoneNumber)
        val _tmp: String? = __converters.dateToTimestamp(entity.joinDate)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
      }
    }
    this.__insertAdapterOfSavingsEntry = object : EntityInsertAdapter<SavingsEntry>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `SavingsEntry` (`id`,`memberId`,`amount`,`weekEnding`,`status`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SavingsEntry) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.memberId)
        statement.bindDouble(3, entity.amount)
        val _tmp: String? = __converters.dateToTimestamp(entity.weekEnding)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        statement.bindText(5, __SavingsStatus_enumToString(entity.status))
      }
    }
    this.__insertAdapterOfLoan = object : EntityInsertAdapter<Loan>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `Loan` (`id`,`memberId`,`amount`,`interestRate`,`tenureMonths`,`amountPaid`,`disbursementDate`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Loan) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.memberId)
        statement.bindDouble(3, entity.amount)
        statement.bindDouble(4, entity.interestRate)
        statement.bindLong(5, entity.tenureMonths.toLong())
        statement.bindDouble(6, entity.amountPaid)
        val _tmp: String? = __converters.dateToTimestamp(entity.disbursementDate)
        if (_tmp == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmp)
        }
      }
    }
    this.__insertAdapterOfRepayment = object : EntityInsertAdapter<Repayment>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `Repayment` (`id`,`loanId`,`amount`,`date`,`notes`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Repayment) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.loanId)
        statement.bindDouble(3, entity.amount)
        val _tmp: String? = __converters.dateToTimestamp(entity.date)
        if (_tmp == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmp)
        }
        statement.bindText(5, entity.notes)
      }
    }
    this.__updateAdapterOfLoan = object : EntityDeleteOrUpdateAdapter<Loan>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `Loan` SET `id` = ?,`memberId` = ?,`amount` = ?,`interestRate` = ?,`tenureMonths` = ?,`amountPaid` = ?,`disbursementDate` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: Loan) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.memberId)
        statement.bindDouble(3, entity.amount)
        statement.bindDouble(4, entity.interestRate)
        statement.bindLong(5, entity.tenureMonths.toLong())
        statement.bindDouble(6, entity.amountPaid)
        val _tmp: String? = __converters.dateToTimestamp(entity.disbursementDate)
        if (_tmp == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmp)
        }
        statement.bindLong(8, entity.id)
      }
    }
  }

  public override suspend fun saveGroupConfig(config: GroupConfig): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfGroupConfig.insert(_connection, config)
  }

  public override suspend fun insertMember(member: Member): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfMember.insert(_connection, member)
  }

  public override suspend fun insertSavings(entry: SavingsEntry): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfSavingsEntry.insert(_connection, entry)
  }

  public override suspend fun insertLoan(loan: Loan): Unit = performSuspending(__db, false, true) {
      _connection ->
    __insertAdapterOfLoan.insert(_connection, loan)
  }

  public override suspend fun insertRepayment(repayment: Repayment): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfRepayment.insert(_connection, repayment)
  }

  public override suspend fun updateLoan(loan: Loan): Unit = performSuspending(__db, false, true) {
      _connection ->
    __updateAdapterOfLoan.handle(_connection, loan)
  }

  public override fun getGroupConfig(): Flow<GroupConfig?> {
    val _sql: String = "SELECT * FROM GroupConfig WHERE id = 1"
    return createFlow(__db, false, arrayOf("GroupConfig")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfGroupName: Int = getColumnIndexOrThrow(_stmt, "groupName")
        val _cursorIndexOfMeetingDay: Int = getColumnIndexOrThrow(_stmt, "meetingDay")
        val _cursorIndexOfDefaultInterestRate: Int = getColumnIndexOrThrow(_stmt,
            "defaultInterestRate")
        val _cursorIndexOfPin: Int = getColumnIndexOrThrow(_stmt, "pin")
        val _cursorIndexOfHasCompletedSetup: Int = getColumnIndexOrThrow(_stmt, "hasCompletedSetup")
        val _result: GroupConfig?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_cursorIndexOfId).toInt()
          val _tmpGroupName: String
          _tmpGroupName = _stmt.getText(_cursorIndexOfGroupName)
          val _tmpMeetingDay: String
          _tmpMeetingDay = _stmt.getText(_cursorIndexOfMeetingDay)
          val _tmpDefaultInterestRate: Double
          _tmpDefaultInterestRate = _stmt.getDouble(_cursorIndexOfDefaultInterestRate)
          val _tmpPin: String?
          if (_stmt.isNull(_cursorIndexOfPin)) {
            _tmpPin = null
          } else {
            _tmpPin = _stmt.getText(_cursorIndexOfPin)
          }
          val _tmpHasCompletedSetup: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_cursorIndexOfHasCompletedSetup).toInt()
          _tmpHasCompletedSetup = _tmp != 0
          _result =
              GroupConfig(_tmpId,_tmpGroupName,_tmpMeetingDay,_tmpDefaultInterestRate,_tmpPin,_tmpHasCompletedSetup)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllMembers(): Flow<List<Member>> {
    val _sql: String = "SELECT * FROM Member"
    return createFlow(__db, false, arrayOf("Member")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _cursorIndexOfPhoneNumber: Int = getColumnIndexOrThrow(_stmt, "phoneNumber")
        val _cursorIndexOfJoinDate: Int = getColumnIndexOrThrow(_stmt, "joinDate")
        val _result: MutableList<Member> = mutableListOf()
        while (_stmt.step()) {
          val _item: Member
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_cursorIndexOfName)
          val _tmpPhoneNumber: String
          _tmpPhoneNumber = _stmt.getText(_cursorIndexOfPhoneNumber)
          val _tmpJoinDate: LocalDate
          val _tmp: String?
          if (_stmt.isNull(_cursorIndexOfJoinDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_cursorIndexOfJoinDate)
          }
          val _tmp_1: LocalDate? = __converters.fromTimestamp(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpJoinDate = _tmp_1
          }
          _item = Member(_tmpId,_tmpName,_tmpPhoneNumber,_tmpJoinDate)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllSavings(): Flow<List<SavingsEntry>> {
    val _sql: String = "SELECT * FROM SavingsEntry"
    return createFlow(__db, false, arrayOf("SavingsEntry")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfMemberId: Int = getColumnIndexOrThrow(_stmt, "memberId")
        val _cursorIndexOfAmount: Int = getColumnIndexOrThrow(_stmt, "amount")
        val _cursorIndexOfWeekEnding: Int = getColumnIndexOrThrow(_stmt, "weekEnding")
        val _cursorIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<SavingsEntry> = mutableListOf()
        while (_stmt.step()) {
          val _item: SavingsEntry
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpMemberId: Long
          _tmpMemberId = _stmt.getLong(_cursorIndexOfMemberId)
          val _tmpAmount: Double
          _tmpAmount = _stmt.getDouble(_cursorIndexOfAmount)
          val _tmpWeekEnding: LocalDate
          val _tmp: String?
          if (_stmt.isNull(_cursorIndexOfWeekEnding)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_cursorIndexOfWeekEnding)
          }
          val _tmp_1: LocalDate? = __converters.fromTimestamp(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpWeekEnding = _tmp_1
          }
          val _tmpStatus: SavingsStatus
          _tmpStatus = __SavingsStatus_stringToEnum(_stmt.getText(_cursorIndexOfStatus))
          _item = SavingsEntry(_tmpId,_tmpMemberId,_tmpAmount,_tmpWeekEnding,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllLoans(): Flow<List<Loan>> {
    val _sql: String = "SELECT * FROM Loan"
    return createFlow(__db, false, arrayOf("Loan")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfMemberId: Int = getColumnIndexOrThrow(_stmt, "memberId")
        val _cursorIndexOfAmount: Int = getColumnIndexOrThrow(_stmt, "amount")
        val _cursorIndexOfInterestRate: Int = getColumnIndexOrThrow(_stmt, "interestRate")
        val _cursorIndexOfTenureMonths: Int = getColumnIndexOrThrow(_stmt, "tenureMonths")
        val _cursorIndexOfAmountPaid: Int = getColumnIndexOrThrow(_stmt, "amountPaid")
        val _cursorIndexOfDisbursementDate: Int = getColumnIndexOrThrow(_stmt, "disbursementDate")
        val _result: MutableList<Loan> = mutableListOf()
        while (_stmt.step()) {
          val _item: Loan
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpMemberId: Long
          _tmpMemberId = _stmt.getLong(_cursorIndexOfMemberId)
          val _tmpAmount: Double
          _tmpAmount = _stmt.getDouble(_cursorIndexOfAmount)
          val _tmpInterestRate: Double
          _tmpInterestRate = _stmt.getDouble(_cursorIndexOfInterestRate)
          val _tmpTenureMonths: Int
          _tmpTenureMonths = _stmt.getLong(_cursorIndexOfTenureMonths).toInt()
          val _tmpAmountPaid: Double
          _tmpAmountPaid = _stmt.getDouble(_cursorIndexOfAmountPaid)
          val _tmpDisbursementDate: LocalDate
          val _tmp: String?
          if (_stmt.isNull(_cursorIndexOfDisbursementDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_cursorIndexOfDisbursementDate)
          }
          val _tmp_1: LocalDate? = __converters.fromTimestamp(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDisbursementDate = _tmp_1
          }
          _item =
              Loan(_tmpId,_tmpMemberId,_tmpAmount,_tmpInterestRate,_tmpTenureMonths,_tmpAmountPaid,_tmpDisbursementDate)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllRepayments(): Flow<List<Repayment>> {
    val _sql: String = "SELECT * FROM Repayment"
    return createFlow(__db, false, arrayOf("Repayment")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _cursorIndexOfLoanId: Int = getColumnIndexOrThrow(_stmt, "loanId")
        val _cursorIndexOfAmount: Int = getColumnIndexOrThrow(_stmt, "amount")
        val _cursorIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _cursorIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _result: MutableList<Repayment> = mutableListOf()
        while (_stmt.step()) {
          val _item: Repayment
          val _tmpId: Long
          _tmpId = _stmt.getLong(_cursorIndexOfId)
          val _tmpLoanId: Long
          _tmpLoanId = _stmt.getLong(_cursorIndexOfLoanId)
          val _tmpAmount: Double
          _tmpAmount = _stmt.getDouble(_cursorIndexOfAmount)
          val _tmpDate: LocalDate
          val _tmp: String?
          if (_stmt.isNull(_cursorIndexOfDate)) {
            _tmp = null
          } else {
            _tmp = _stmt.getText(_cursorIndexOfDate)
          }
          val _tmp_1: LocalDate? = __converters.fromTimestamp(_tmp)
          if (_tmp_1 == null) {
            error("Expected NON-NULL 'java.time.LocalDate', but it was NULL.")
          } else {
            _tmpDate = _tmp_1
          }
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_cursorIndexOfNotes)
          _item = Repayment(_tmpId,_tmpLoanId,_tmpAmount,_tmpDate,_tmpNotes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __SavingsStatus_enumToString(_value: SavingsStatus): String = when (_value) {
    SavingsStatus.Paid -> "Paid"
    SavingsStatus.Pending -> "Pending"
  }

  private fun __SavingsStatus_stringToEnum(_value: String): SavingsStatus = when (_value) {
    "Paid" -> SavingsStatus.Paid
    "Pending" -> SavingsStatus.Pending
    else -> throw IllegalArgumentException("Can't convert value to enum, unknown value: " + _value)
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
