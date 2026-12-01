package com.personal.chronicles.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEvent::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("eventId")]
)
data class Expense(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val eventId: String,
    val title: String,
    val amount: Double,
    val category: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
