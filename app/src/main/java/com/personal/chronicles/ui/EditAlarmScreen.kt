package com.personal.chronicles.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.chronicles.model.Alarm
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAlarmScreen(
	alarm: Alarm? = null,
	onBackClick: () -> Unit,
	onSaveClick: (label: String, hour: Int, minute: Int, repeatDays: Set<Int>, isVibrate: Boolean) -> Unit
) {
	var label by remember(alarm?.id) { mutableStateOf(alarm?.label ?: "Alarm") }
	var hour by remember(alarm?.id) { mutableIntStateOf(alarm?.hour ?: LocalTime.now().hour) }
	var minute by remember(alarm?.id) { mutableIntStateOf(alarm?.minute ?: LocalTime.now().minute) }
	var repeatDays by remember(alarm?.id) { mutableStateOf(alarm?.repeatDays ?: emptySet()) }
	var isVibrate by remember(alarm?.id) { mutableStateOf(alarm?.isVibrate ?: true) }
	
	var showTimePicker by remember { mutableStateOf(false) }
	
	val daysOfWeek = listOf(
		Calendar.SUNDAY to "Sun",
		Calendar.MONDAY to "Mon",
		Calendar.TUESDAY to "Tue",
		Calendar.WEDNESDAY to "Wed",
		Calendar.THURSDAY to "Thu",
		Calendar.FRIDAY to "Fri",
		Calendar.SATURDAY to "Sat"
	)
	
	if (showTimePicker) {
		TimePickerModal(
			onTimeSelected = { h, m ->
				hour = h
				minute = m
				showTimePicker = false
			},
			onDismiss = { showTimePicker = false }
		)
	}
	
	Scaffold(
		topBar = {
			CenterAlignedTopAppBar(
				title = {
					Text(
						if (alarm == null) "Add Alarm" else "Edit Alarm",
						fontWeight = FontWeight.Bold
					)
				},
				navigationIcon = {
					IconButton(onClick = onBackClick) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
					}
				},
				actions = {
					Button(
						onClick = { onSaveClick(label, hour, minute, repeatDays, isVibrate) },
						modifier = Modifier.padding(end = 8.dp),
						shape = MaterialTheme.shapes.medium
					) {
						Icon(
							Icons.Default.Save,
							contentDescription = null,
							modifier = Modifier.size(18.dp)
						)
						Spacer(Modifier.width(8.dp))
						Text("Save")
					}
				},
				colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
					containerColor = Color.Transparent
				)
			)
		}
	) { innerPadding ->
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding)
				.background(
					Brush.verticalGradient(
						listOf(
							MaterialTheme.colorScheme.surface,
							MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.05f)
						)
					)
				)
		) {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.verticalScroll(rememberScrollState())
					.padding(24.dp),
				verticalArrangement = Arrangement.spacedBy(24.dp)
			) {
				// Time Display & Picker Button
				Surface(
					onClick = { showTimePicker = true },
					shape = MaterialTheme.shapes.extraLarge,
					color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
					modifier = Modifier.fillMaxWidth()
				) {
					Row(
						modifier = Modifier.padding(24.dp),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Column {
							Text(
								text = "Time",
								style = MaterialTheme.typography.labelLarge,
								color = MaterialTheme.colorScheme.primary,
								fontWeight = FontWeight.Bold
							)
							val time = LocalTime.of(hour, minute)
							Text(
								text = time.format(DateTimeFormatter.ofPattern("hh:mm a")),
								style = MaterialTheme.typography.displayMedium,
								fontWeight = FontWeight.Bold,
								color = MaterialTheme.colorScheme.onSurface
							)
						}
						
						FilledTonalIconButton(onClick = { showTimePicker = true }) {
							Icon(Icons.Default.AccessTime, contentDescription = "Pick Time")
						}
					}
				}
				
				// Label Input
				Column {
					Text(
						text = "Alarm Label",
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.primary,
						fontWeight = FontWeight.Bold
					)
					Spacer(Modifier.height(8.dp))
					OutlinedTextField(
						value = label,
						onValueChange = { label = it },
						placeholder = { Text("e.g. Wake Up, Work, Workout") },
						modifier = Modifier.fillMaxWidth(),
						singleLine = true,
						shape = MaterialTheme.shapes.large,
						colors = OutlinedTextFieldDefaults.colors(
							unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
							focusedBorderColor = MaterialTheme.colorScheme.primary
						)
					)
				}
				
				// Repeat Days Selection
				Column {
					Text(
						text = "Repeat Days",
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.primary,
						fontWeight = FontWeight.Bold
					)
					Spacer(Modifier.height(12.dp))
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.horizontalScroll(rememberScrollState()),
						horizontalArrangement = Arrangement.spacedBy(6.dp)
					) {
						daysOfWeek.forEach { (dayInt, dayLabel) ->
							val isSelected = repeatDays.contains(dayInt)
							FilterChip(
								selected = isSelected,
								onClick = {
									repeatDays = if (isSelected) {
										repeatDays - dayInt
									} else {
										repeatDays + dayInt
									}
								},
								label = {
									Text(
										text = dayLabel,
										style = MaterialTheme.typography.labelSmall,
										fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
									)
								}
							)
						}
					}
				}
				
				// Vibration Toggle
				Row(
					modifier = Modifier.fillMaxWidth(),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.SpaceBetween
				) {
					Row(verticalAlignment = Alignment.CenterVertically) {
						Icon(
							Icons.Default.Vibration,
							contentDescription = null,
							modifier = Modifier.size(24.dp),
							tint = MaterialTheme.colorScheme.primary
						)
						Spacer(Modifier.width(12.dp))
						Text(
							text = "Vibrate",
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.SemiBold
						)
					}
					
					Switch(
						checked = isVibrate,
						onCheckedChange = { isVibrate = it }
					)
				}
			}
		}
	}
}