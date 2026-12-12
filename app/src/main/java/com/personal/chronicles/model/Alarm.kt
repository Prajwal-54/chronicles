package com.personal.chronicles.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import java.util.UUID

@Entity(tableName = "alarms")
data class Alarm(
	@PrimaryKey
	val id: String = UUID.randomUUID().toString(),
	val label: String = "Alarm",
	val hour: Int,          // 0-23
	val minute: Int,        // 0-59
	val repeatDays: Set<Int> = emptySet(), // Calendar.MONDAY (2), TUESDAY (3), etc.
	val isEnabled: Boolean = true,
	val isVibrate: Boolean = true,
	val soundUri: String? = null,
	val createdAt: LocalDateTime = LocalDateTime.now()
)