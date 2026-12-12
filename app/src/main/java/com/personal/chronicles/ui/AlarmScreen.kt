package com.personal.chronicles.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.chronicles.model.Alarm
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(
	alarms: List<Alarm>,
	onBackClick: () -> Unit,
	onAddAlarmClick: () -> Unit,
	onAlarmClick: (Alarm) -> Unit,
	onToggleAlarm: (Alarm) -> Unit,
	onDeleteAlarm: (Alarm) -> Unit
) {
	var alarmToDelete by remember { mutableStateOf<Alarm?>(null) }
	
	if (alarmToDelete != null) {
		AlertDialog(
			onDismissRequest = { alarmToDelete = null },
			title = { Text("Delete Alarm") },
			text = { Text("Are you sure you want to delete this alarm?") },
			confirmButton = {
				TextButton(onClick = {
					alarmToDelete?.let { onDeleteAlarm(it) }
					alarmToDelete = null
				}) {
					Text("Delete", color = MaterialTheme.colorScheme.error)
				}
			},
			dismissButton = {
				TextButton(onClick = { alarmToDelete = null }) {
					Text("Cancel")
				}
			}
		)
	}
	
	Scaffold(
		topBar = {
			CenterAlignedTopAppBar(
				title = { Text("Alarms", fontWeight = FontWeight.Bold) },
				navigationIcon = {
					IconButton(onClick = onBackClick) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
					}
				},
				colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
					containerColor = Color.Transparent
				)
			)
		},
		floatingActionButton = {
			FloatingActionButton(
				onClick = onAddAlarmClick,
				containerColor = MaterialTheme.colorScheme.primary,
				contentColor = MaterialTheme.colorScheme.onPrimary,
				shape = MaterialTheme.shapes.large
			) {
				Icon(Icons.Default.Add, contentDescription = "Add Alarm")
			}
		}
	) { innerPadding ->
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding)
				.background(
					Brush.verticalGradient(
						colors = listOf(
							MaterialTheme.colorScheme.surface,
							MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.05f)
						)
					)
				)
		) {
			if (alarms.isEmpty()) {
				Column(
					modifier = Modifier
						.fillMaxSize()
						.padding(32.dp),
					verticalArrangement = Arrangement.Center,
					horizontalAlignment = Alignment.CenterHorizontally
				) {
					Surface(
						modifier = Modifier.size(120.dp),
						shape = MaterialTheme.shapes.extraLarge,
						color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
					) {
						Box(contentAlignment = Alignment.Center) {
							Text("⏰", fontSize = 48.sp)
						}
					}
					Spacer(modifier = Modifier.height(24.dp))
					Text(
						text = "No Alarms Set",
						style = MaterialTheme.typography.headlineSmall,
						fontWeight = FontWeight.Bold
					)
					Spacer(modifier = Modifier.height(8.dp))
					Text(
						text = "Set alarms for wake up, workouts, or reminders. Tap the + button to create one.",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.secondary,
						textAlign = TextAlign.Center
					)
				}
			} else {
				LazyColumn(
					contentPadding = PaddingValues(16.dp),
					verticalArrangement = Arrangement.spacedBy(16.dp),
					modifier = Modifier.fillMaxSize()
				) {
					items(alarms) { alarm ->
						AlarmCard(
							alarm = alarm,
							onClick = { onAlarmClick(alarm) },
							onToggle = { onToggleAlarm(alarm) },
							onLongClick = { alarmToDelete = alarm }
						)
					}
				}
			}
		}
	}
}

@Composable
fun AlarmCard(
	alarm: Alarm,
	onClick: () -> Unit,
	onToggle: () -> Unit,
	onLongClick: () -> Unit
) {
	val time = LocalTime.of(alarm.hour, alarm.minute)
	val formattedTime = time.format(DateTimeFormatter.ofPattern("hh:mm"))
	val amPm = time.format(DateTimeFormatter.ofPattern("a"))
	
	val daysOfWeek = listOf(
		Calendar.SUNDAY to "S",
		Calendar.MONDAY to "M",
		Calendar.TUESDAY to "T",
		Calendar.WEDNESDAY to "W",
		Calendar.THURSDAY to "T",
		Calendar.FRIDAY to "F",
		Calendar.SATURDAY to "S"
	)
	
	Surface(
		modifier = Modifier
			.fillMaxWidth()
			.clip(MaterialTheme.shapes.large)
			.combinedClickable(
				onClick = onClick,
				onLongClick = onLongClick
			),
		color = if (alarm.isEnabled)
			MaterialTheme.colorScheme.surface
		else
			MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
		tonalElevation = 1.dp,
		border = androidx.compose.foundation.BorderStroke(
			1.dp,
			MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
		)
	) {
		Column(
			modifier = Modifier
				.padding(20.dp)
				.fillMaxWidth()
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth()
			) {
				Column(modifier = Modifier.weight(1f)) {
					Row(verticalAlignment = Alignment.Bottom) {
						Text(
							text = formattedTime,
							style = MaterialTheme.typography.displayMedium,
							fontWeight = FontWeight.Bold,
							color = if (alarm.isEnabled)
								MaterialTheme.colorScheme.onSurface
							else
								MaterialTheme.colorScheme.outline
						)
						Spacer(modifier = Modifier.width(6.dp))
						Text(
							text = amPm,
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.SemiBold,
							color = if (alarm.isEnabled)
								MaterialTheme.colorScheme.primary
							else
								MaterialTheme.colorScheme.outline,
							modifier = Modifier.padding(bottom = 6.dp)
						)
					}
					
					if (alarm.label.isNotEmpty()) {
						Text(
							text = alarm.label,
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
				}
				
				Switch(
					checked = alarm.isEnabled,
					onCheckedChange = { onToggle() }
				)
			}
			
			Spacer(modifier = Modifier.height(12.dp))
			
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween,
				modifier = Modifier.fillMaxWidth()
			) {
				// Day pills
				Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
					daysOfWeek.forEach { (dayInt, dayLabel) ->
						val isSelected = alarm.repeatDays.contains(dayInt)
						Surface(
							shape = MaterialTheme.shapes.extraSmall,
							color = if (isSelected && alarm.isEnabled)
								MaterialTheme.colorScheme.primaryContainer
							else
								MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
							modifier = Modifier.size(22.dp)
						) {
							Box(contentAlignment = Alignment.Center) {
								Text(
									text = dayLabel,
									style = MaterialTheme.typography.labelSmall,
									fontSize = 10.sp,
									fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
									color = if (isSelected && alarm.isEnabled)
										MaterialTheme.colorScheme.onPrimaryContainer
									else
										MaterialTheme.colorScheme.outline
								)
							}
						}
					}
				}
				
				if (alarm.isVibrate) {
					Icon(
						imageVector = Icons.Default.Vibration,
						contentDescription = "Vibrate enabled",
						modifier = Modifier.size(16.dp),
						tint = MaterialTheme.colorScheme.outline
					)
				}
			}
		}
	}
}