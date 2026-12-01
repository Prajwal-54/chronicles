package com.personal.chronicles.data

import androidx.room.*
import com.personal.chronicles.model.ExpenseEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseEventDao {
    @Query("SELECT * FROM expense_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<ExpenseEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: ExpenseEvent)

    @Delete
    suspend fun deleteEvent(event: ExpenseEvent)

    @Query("SELECT * FROM expense_events WHERE id = :id")
    suspend fun getEventById(id: String): ExpenseEvent?
}
