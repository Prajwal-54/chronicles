package com.personal.chronicles.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.personal.chronicles.model.Alarm
import com.personal.chronicles.model.Expense
import com.personal.chronicles.model.ExpenseEvent
import com.personal.chronicles.model.Note
import com.personal.chronicles.model.Todo

@Database(
    entities = [Note::class, Todo::class, Expense::class, ExpenseEvent::class, Alarm::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ChroniclesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun todoDao(): TodoDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun expenseEventDao(): ExpenseEventDao
    abstract fun alarmDao(): AlarmDao

    companion object {
        @Volatile
        private var INSTANCE: ChroniclesDatabase? = null

        fun getDatabase(context: Context): ChroniclesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChroniclesDatabase::class.java,
                    "chronicles_database"
                )
                .fallbackToDestructiveMigration(true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
