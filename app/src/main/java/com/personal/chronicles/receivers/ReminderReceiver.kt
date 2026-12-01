package com.personal.chronicles.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.personal.chronicles.data.EventRepository

class ReminderReceiver : BroadcastReceiver() {
	override fun onReceive(context: Context, intent: Intent) {
		val title = intent.getStringExtra("title") ?: "Reminder"
		val message = intent.getStringExtra("message") ?: "You have a scheduled reminder."
		val todoId = intent.getStringExtra("todoId") ?: "0"
		val channelId = "reminders_channel"
		val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			val channel = NotificationChannel(
				channelId,
				"Reminders",
				NotificationManager.IMPORTANCE_HIGH
			)
			manager.createNotificationChannel(channel)
		}
		
		val notification = NotificationCompat.Builder(context, channelId)
			.setSmallIcon(android.R.drawable.ic_popup_reminder)
			.setContentTitle(title)
			.setContentText(message)
			.setPriority(NotificationCompat.PRIORITY_HIGH)
			.setAutoCancel(true)
			.build()
		manager.notify(System.currentTimeMillis().toInt(), notification)
		EventRepository.emitEvent(EventRepository.REMINDER_RECEIVED, listOf(todoId))
	}
}


