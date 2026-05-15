package com.mahilashakti.unnati.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class UnnatiDatabase_Impl : UnnatiDatabase() {
  private val _unnatiDao: Lazy<UnnatiDao> = lazy {
    UnnatiDao_Impl(this)
  }


  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "3b6eb950a7cdecd5084aee6de38467eb", "08fe0ffb678a00652eea07c5c1d2e6e7") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `GroupConfig` (`id` INTEGER NOT NULL, `groupName` TEXT NOT NULL, `meetingDay` TEXT NOT NULL, `defaultInterestRate` REAL NOT NULL, `pin` TEXT, `hasCompletedSetup` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Member` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `phoneNumber` TEXT NOT NULL, `joinDate` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `SavingsEntry` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `memberId` INTEGER NOT NULL, `amount` REAL NOT NULL, `weekEnding` TEXT NOT NULL, `status` TEXT NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_SavingsEntry_memberId_weekEnding` ON `SavingsEntry` (`memberId`, `weekEnding`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Loan` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `memberId` INTEGER NOT NULL, `amount` REAL NOT NULL, `interestRate` REAL NOT NULL, `tenureMonths` INTEGER NOT NULL, `amountPaid` REAL NOT NULL, `disbursementDate` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `Repayment` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `loanId` INTEGER NOT NULL, `amount` REAL NOT NULL, `date` TEXT NOT NULL, `notes` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3b6eb950a7cdecd5084aee6de38467eb')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `GroupConfig`")
        connection.execSQL("DROP TABLE IF EXISTS `Member`")
        connection.execSQL("DROP TABLE IF EXISTS `SavingsEntry`")
        connection.execSQL("DROP TABLE IF EXISTS `Loan`")
        connection.execSQL("DROP TABLE IF EXISTS `Repayment`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsGroupConfig: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGroupConfig.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGroupConfig.put("groupName", TableInfo.Column("groupName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGroupConfig.put("meetingDay", TableInfo.Column("meetingDay", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGroupConfig.put("defaultInterestRate", TableInfo.Column("defaultInterestRate",
            "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGroupConfig.put("pin", TableInfo.Column("pin", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsGroupConfig.put("hasCompletedSetup", TableInfo.Column("hasCompletedSetup",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGroupConfig: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGroupConfig: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGroupConfig: TableInfo = TableInfo("GroupConfig", _columnsGroupConfig,
            _foreignKeysGroupConfig, _indicesGroupConfig)
        val _existingGroupConfig: TableInfo = read(connection, "GroupConfig")
        if (!_infoGroupConfig.equals(_existingGroupConfig)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |GroupConfig(com.mahilashakti.unnati.data.GroupConfig).
              | Expected:
              |""".trimMargin() + _infoGroupConfig + """
              |
              | Found:
              |""".trimMargin() + _existingGroupConfig)
        }
        val _columnsMember: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMember.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMember.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMember.put("phoneNumber", TableInfo.Column("phoneNumber", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMember.put("joinDate", TableInfo.Column("joinDate", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMember: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMember: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMember: TableInfo = TableInfo("Member", _columnsMember, _foreignKeysMember,
            _indicesMember)
        val _existingMember: TableInfo = read(connection, "Member")
        if (!_infoMember.equals(_existingMember)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Member(com.mahilashakti.unnati.data.Member).
              | Expected:
              |""".trimMargin() + _infoMember + """
              |
              | Found:
              |""".trimMargin() + _existingMember)
        }
        val _columnsSavingsEntry: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavingsEntry.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsEntry.put("memberId", TableInfo.Column("memberId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsEntry.put("amount", TableInfo.Column("amount", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsEntry.put("weekEnding", TableInfo.Column("weekEnding", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSavingsEntry.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavingsEntry: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavingsEntry: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSavingsEntry.add(TableInfo.Index("index_SavingsEntry_memberId_weekEnding", true,
            listOf("memberId", "weekEnding"), listOf("ASC", "ASC")))
        val _infoSavingsEntry: TableInfo = TableInfo("SavingsEntry", _columnsSavingsEntry,
            _foreignKeysSavingsEntry, _indicesSavingsEntry)
        val _existingSavingsEntry: TableInfo = read(connection, "SavingsEntry")
        if (!_infoSavingsEntry.equals(_existingSavingsEntry)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |SavingsEntry(com.mahilashakti.unnati.data.SavingsEntry).
              | Expected:
              |""".trimMargin() + _infoSavingsEntry + """
              |
              | Found:
              |""".trimMargin() + _existingSavingsEntry)
        }
        val _columnsLoan: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLoan.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("memberId", TableInfo.Column("memberId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("amount", TableInfo.Column("amount", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("interestRate", TableInfo.Column("interestRate", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("tenureMonths", TableInfo.Column("tenureMonths", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("amountPaid", TableInfo.Column("amountPaid", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLoan.put("disbursementDate", TableInfo.Column("disbursementDate", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLoan: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLoan: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLoan: TableInfo = TableInfo("Loan", _columnsLoan, _foreignKeysLoan, _indicesLoan)
        val _existingLoan: TableInfo = read(connection, "Loan")
        if (!_infoLoan.equals(_existingLoan)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Loan(com.mahilashakti.unnati.data.Loan).
              | Expected:
              |""".trimMargin() + _infoLoan + """
              |
              | Found:
              |""".trimMargin() + _existingLoan)
        }
        val _columnsRepayment: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRepayment.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRepayment.put("loanId", TableInfo.Column("loanId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRepayment.put("amount", TableInfo.Column("amount", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRepayment.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRepayment.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRepayment: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRepayment: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoRepayment: TableInfo = TableInfo("Repayment", _columnsRepayment,
            _foreignKeysRepayment, _indicesRepayment)
        val _existingRepayment: TableInfo = read(connection, "Repayment")
        if (!_infoRepayment.equals(_existingRepayment)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |Repayment(com.mahilashakti.unnati.data.Repayment).
              | Expected:
              |""".trimMargin() + _infoRepayment + """
              |
              | Found:
              |""".trimMargin() + _existingRepayment)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "GroupConfig", "Member",
        "SavingsEntry", "Loan", "Repayment")
  }

  public override fun clearAllTables() {
    super.performClear(false, "GroupConfig", "Member", "SavingsEntry", "Loan", "Repayment")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(UnnatiDao::class, UnnatiDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): UnnatiDao = _unnatiDao.value
}
