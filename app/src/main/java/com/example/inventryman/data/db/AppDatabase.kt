package com.example.inventryman.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.inventryman.data.model.Bill
import com.example.inventryman.data.model.BillItem

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        listOf("consultationCharge", "bloodTestCharge", "bedCharge", "nursingCharge", "surgeryCharge")
            .forEach { col ->
                database.execSQL("ALTER TABLE bills ADD COLUMN $col REAL NOT NULL DEFAULT 0")
            }
    }
}

@Database(entities = [Bill::class, BillItem::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun billDao(): BillDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventryman.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
