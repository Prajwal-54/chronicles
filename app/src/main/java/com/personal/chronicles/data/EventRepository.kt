package com.personal.chronicles.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object EventRepository {
	const val REMINDER_RECEIVED = 1
	private val _reminders = MutableSharedFlow<String>(extraBufferCapacity = 1)
	val reminders = _reminders.asSharedFlow()
	
	fun emitEvent(event: Int, data: List<Any>) {
		if (event == REMINDER_RECEIVED) { // index 0 is always id in string
			_reminders.tryEmit(data[0] as String)
		}
	}
}