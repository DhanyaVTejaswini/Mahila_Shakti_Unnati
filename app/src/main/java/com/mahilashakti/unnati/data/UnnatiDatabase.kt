package com.mahilashakti.unnati.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [GroupConfig::class, Member::class, SavingsEntry::class, Loan::class, Repayment::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class UnnatiDatabase : RoomDatabase() {
    abstract fun dao(): UnnatiDao

    companion object {
        @Volatile
        private var INSTANCE: UnnatiDatabase? = null

        fun getDatabase(context: Context): UnnatiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnnatiDatabase::class.java,
                    "unnati_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}