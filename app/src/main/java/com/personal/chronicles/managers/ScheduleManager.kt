package com.personal.chronicles.managers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.personal.chronicles.receivers.ReminderReceiver
import java.util.Calendar

class ScheduleManager(private val context: Context) {
	private val calender = Calendar.getInstance()
	
	fun scheduleReminder(
		requestCode: Int,
		year: Int,
		month: Int, // 0-indexed in Calendar (January = 0)
		day: Int,
		hourOfDay: Int,
		minute: Int,
		title: String,
		message: String,
		todoId: String
	) {
		val calendar = calender.apply {
			set(Calendar.YEAR, year)
			set(Calendar.MONTH, month)
			set(Calendar.DAY_OF_MONTH, day)
			set(Calendar.HOUR_OF_DAY, hourOfDay)
			set(Calendar.MINUTE, minute)
			set(Calendar.SECOND, 0)
			set(Calendar.MILLISECOND, 0)
		}
		
		val intent = Intent(context, ReminderReceiver::class.java).apply {
			putExtra("title", title)
			putExtra("message", message)
			putExtra("todoId", todoId)
		}
		
		val pendingIntent = PendingIntent.getBroadcast(
			context,
			requestCode,
			intent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)
		
		val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
			// Direct user to Settings to grant exact alarm permission if needed
			context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
			return
		}
		
		
		alarmManager.setExactAndAllowWhileIdle(
			AlarmManager.RTC_WAKEUP,
			calendar.timeInMillis,
			pendingIntent
		)
	}
	
	fun cancelReminder(requestCode: Int) {
		val intent = Intent(context, ReminderReceiver::class.java)
		val pendingIntent = PendingIntent.getBroadcast(
			context,
			requestCode,
			intent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
		)
		
		if (pendingIntent != null) {
			val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
			alarmManager.cancel(pendingIntent)
			pendingIntent.cancel()
		}
	}
	
	fun cleanUp() {}
	
}