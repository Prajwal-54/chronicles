package com.personal.chronicles.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "expense_events")
data class ExpenseEvent(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val currencySymbol: String = "₹",
    val timestamp: LocalDateTime = LocalDateTime.now()
)
