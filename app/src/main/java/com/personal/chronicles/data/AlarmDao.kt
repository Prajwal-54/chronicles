package com.personal.chronicles.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.chronicles.model.Alarm
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
	@Query("SELECT * FROM alarms ORDER BY createdAt DESC")
	fun getAllAlarms(): Flow<List<Alarm>>
	
	@Query("SELECT * FROM alarms WHERE id = :id")
	suspend fun getAlarmById(id: String): Alarm?
	
	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertAlarm(alarm: Alarm)
	
	@Delete
	suspend fun deleteAlarm(alarm: Alarm)
}