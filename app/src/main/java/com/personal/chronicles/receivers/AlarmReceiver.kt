package com.personal.chronicles.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.personal.chronicles.MainActivity

class AlarmReceiver : BroadcastReceiver() {
	override fun onReceive(context: Context, intent: Intent) {
		val label = intent.getStringExtra("label") ?: "Alarm"
		val alarmId = intent.getStringExtra("alarmId") ?: "0"
		val isVibrate = intent.getBooleanExtra("isVibrate", true)
		
		val channelId = "alarms_channel"
		val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
		
		val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
			?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			val channel = NotificationChannel(
				channelId,
				"Alarms",
				NotificationManager.IMPORTANCE_HIGH
			).apply {
				description = "Channel for alarm alerts"
				setSound(
					alarmUri,
					AudioAttributes.Builder()
						.setUsage(AudioAttributes.USAGE_ALARM)
						.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
						.build()
				)
				enableVibration(isVibrate)
			}
			manager.createNotificationChannel(channel)
		}
		
		val contentIntent = Intent(context, MainActivity::class.java).apply {
			flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
		}
		val contentPendingIntent = PendingIntent.getActivity(
			context,
			alarmId.hashCode(),
			contentIntent,
			PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
		)
		
		val notification = NotificationCompat.Builder(context, channelId)
			.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
			.setContentTitle("Alarm: $label")
			.setContentText("Tap to open Chronicles")
			.setContentIntent(contentPendingIntent)
			.setSound(alarmUri)
			.setPriority(NotificationCompat.PRIORITY_MAX)
			.setCategory(NotificationCompat.CATEGORY_ALARM)
			.setAutoCancel(true)
			.build()
		
		manager.notify(alarmId.hashCode(), notification)
	}
}