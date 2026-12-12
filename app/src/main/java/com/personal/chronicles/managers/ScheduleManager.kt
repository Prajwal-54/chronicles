package com.personal.chronicles.managers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.personal.chronicles.MainActivity
import com.personal.chronicles.receivers.AlarmReceiver
import com.personal.chronicles.receivers.ReminderReceiver
import java.util.Calendar

class ScheduleManager(private val context: Context) {
	private val alarmManager by lazy { context.getSystemService(Context.ALARM_SERVICE) as AlarmManager }
	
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
		val calendar = Calendar.getInstance().apply {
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
			alarmManager.cancel(pendingIntent)
			pendingIntent.cancel()
		}
	}
	
	// alarm
	fun scheduleAlarm(
		requestCode: Int,
		hour: Int,
		minute: Int,
		repeatDays: Set<Int>,
		label: String,
		alarmId: String,
		isVibrate: Boolean = true
	) {
		val now = Calendar.getInstance()
		val targetCalendar = Calendar.getInstance().apply {
			set(Calendar.HOUR_OF_DAY, hour)
			set(Calendar.MINUTE, minute)
			set(Calendar.SECOND, 0)
			set(Calendar.MILLISECOND, 0)
		}
		
		// Calculate next trigger time based on repeat days or one-time scheduling
		if (repeatDays.isEmpty()) {
			if (targetCalendar.before(now)) {
				targetCalendar.add(Calendar.DAY_OF_YEAR, 1)
			}
		} else {
			while (targetCalendar.before(now) || !repeatDays.contains(targetCalendar.get(Calendar.DAY_OF_WEEK))) {
				targetCalendar.add(Calendar.DAY_OF_YEAR, 1)
			}
		}
		
		val intent = Intent(context, AlarmReceiver::class.java).apply {
			putExtra("alarmId", alarmId)
			putExtra("label", label)
			putExtra("isVibrate", isVibrate)
		}
		
		val pendingIntent = PendingIntent.getBroadcast(
			context,
			requestCode,
			intent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
			context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
			return
		}
		
		val showIntent = Intent(context, MainActivity::class.java)
		val showPendingIntent = PendingIntent.getActivity(
			context,
			requestCode,
			showIntent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)
		
		// setAlarmClock ensures system alarm status icon & Doze mode wake up
		val alarmClockInfo =
			AlarmManager.AlarmClockInfo(targetCalendar.timeInMillis, showPendingIntent)
		alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
	}
	
	fun cancelAlarm(requestCode: Int) {
		val intent = Intent(context, AlarmReceiver::class.java)
		val pendingIntent = PendingIntent.getBroadcast(
			context,
			requestCode,
			intent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
		)
		
		if (pendingIntent != null) {
			alarmManager.cancel(pendingIntent)
			pendingIntent.cancel()
		}
	}
	
	
	fun cleanUp() {}
	
}