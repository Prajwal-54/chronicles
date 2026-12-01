package com.personal.chronicles.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "todos")
data class Todo(
	@PrimaryKey
	val id: String = java.util.UUID.randomUUID().toString(),
	val title: String,
	val description: String,
	val isCompleted: Boolean = false,
	val timestamp: LocalDateTime = LocalDateTime.now(),
	val deadLine: LocalDateTime = LocalDateTime.now(),
	val isReminderSet: Boolean = false
)
