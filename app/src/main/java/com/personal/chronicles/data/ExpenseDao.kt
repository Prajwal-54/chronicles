package com.personal.chronicles.data

import androidx.room.*
import com.personal.chronicles.model.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE eventId = :eventId ORDER BY timestamp DESC")
    fun getExpensesByEvent(eventId: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: String): Expense?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT SUM(amount) FROM expenses WHERE eventId = :eventId")
    fun getTotalExpenseByEvent(eventId: String): Flow<Double?>
    
    @Query("SELECT SUM(amount) FROM expenses")
    fun getTotalExpenseAll(): Flow<Double?>

    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<Expense>>
}
