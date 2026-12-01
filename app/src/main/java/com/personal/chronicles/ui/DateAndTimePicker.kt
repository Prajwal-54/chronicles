package com.personal.chronicles.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalDateTime
import java.util.Calendar

@Composable
fun DateTimePickerButton(
	onDateTimeSelected: (date: Long?, time: Pair<Int, Int>?) -> Unit
) {
	var showDatePicker by remember { mutableStateOf(false) }
	var showTimePicker by remember { mutableStateOf(false) }
	
	var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
	var selectedTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
	
	Button(onClick = { showDatePicker = true }) {
		Text("set reminder !")
	}
	
	if (showDatePicker) {
		DatePickerModal(
			onDateSelected = { millis ->
				selectedDateMillis = millis
				showDatePicker = false
				if (millis != null) {
					showTimePicker = true // Open time picker next
				}
			},
			onDismiss = { showDatePicker = false }
		)
	}
	
	if (showTimePicker) {
		TimePickerModal(
			onTimeSelected = { hour, minute ->
				selectedTime = hour to minute
				showTimePicker = false
				onDateTimeSelected(selectedDateMillis, selectedTime)
			},
			onDismiss = { showTimePicker = false }
		)
	}
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
	onDateSelected: (Long?) -> Unit,
	onDismiss: () -> Unit
) {
	val datePickerState = rememberDatePickerState()
	
	DatePickerDialog(
		onDismissRequest = onDismiss,
		confirmButton = {
			TextButton(onClick = {
				onDateSelected(datePickerState.selectedDateMillis)
				onDismiss()
			}) {
				Text("OK")
			}
		},
		dismissButton = {
			TextButton(onClick = onDismiss) {
				Text("Cancel")
			}
		}
	) {
		DatePicker(state = datePickerState)
	}
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerModal(
	onTimeSelected: (hour: Int, minute: Int) -> Unit,
	onDismiss: () -> Unit
) {
	val currentTime = Calendar.getInstance()
	val timePickerState = rememberTimePickerState(
		initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
		initialMinute = currentTime.get(Calendar.MINUTE),
		is24Hour = false // Set to true for 24-hour format
	)
	
	AlertDialog(
		onDismissRequest = onDismiss,
		confirmButton = {
			TextButton(onClick = {
				onTimeSelected(timePickerState.hour, timePickerState.minute)
				onDismiss()
			}) {
				Text("OK")
			}
		},
		dismissButton = {
			TextButton(onClick = onDismiss) {
				Text("Cancel")
			}
		},
		text = {
			TimePicker(state = timePickerState)
		}
	)
}

fun selectedTimeToLocalTime(selectedTime: Pair<Int, Int>, selectedDate: Long): LocalDateTime {
	val calendar = Calendar.getInstance()
	calendar.timeInMillis = selectedDate
	calendar.set(Calendar.HOUR_OF_DAY, selectedTime.first)
	calendar.set(Calendar.MINUTE, selectedTime.second)
	calendar.set(Calendar.SECOND, 0)
	calendar.set(Calendar.MILLISECOND, 0)
	return LocalDateTime.ofInstant(calendar.toInstant(), calendar.timeZone.toZoneId())
}

