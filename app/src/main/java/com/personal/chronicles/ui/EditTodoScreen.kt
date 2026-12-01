package com.personal.chronicles.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.chronicles.model.Todo
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MMM, yyyy")
val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTodoScreen(
	todo: Todo? = null,
	onBackClick: () -> Unit,
	onSaveClick: (String, String, LocalDateTime, Boolean) -> Unit
) {
	var title by remember(todo?.id) { mutableStateOf(todo?.title ?: "") }
	var description by remember(todo?.id) { mutableStateOf(todo?.description ?: "") }
	var isReminderSet by remember(todo?.id) { mutableStateOf(todo?.isReminderSet ?: false) }
	var deadLine by remember(todo?.id) { mutableStateOf(todo?.deadLine ?: LocalDateTime.now()) }
	
	Scaffold(
		topBar = {
			CenterAlignedTopAppBar(
				title = {
					Text(
						if (todo == null) "Add Task" else "Edit Task",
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
						onClick = { onSaveClick(title, description, deadLine, isReminderSet) },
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
				Column {
					Text(
						text = "What needs to be done?",
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.primary,
						fontWeight = FontWeight.Bold
					)
					Spacer(Modifier.height(8.dp))
					OutlinedTextField(
						value = title,
						onValueChange = { title = it },
						placeholder = { Text("Task Title") },
						modifier = Modifier.fillMaxWidth(),
						singleLine = true,
						shape = MaterialTheme.shapes.large,
						colors = OutlinedTextFieldDefaults.colors(
							unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
							focusedBorderColor = MaterialTheme.colorScheme.primary
						)
					)
				}
				
				Column {
					Text(
						text = "Additional Details",
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.primary,
						fontWeight = FontWeight.Bold
					)
					Spacer(Modifier.height(8.dp))
					OutlinedTextField(
						value = description,
						onValueChange = { description = it },
						placeholder = { Text("Brief description of the task...") },
						modifier = Modifier.fillMaxWidth(),
						minLines = 5,
						shape = MaterialTheme.shapes.large,
						colors = OutlinedTextFieldDefaults.colors(
							unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
							focusedBorderColor = MaterialTheme.colorScheme.primary
						)
					)
				}
				
				Row(verticalAlignment = Alignment.CenterVertically) {
					Icon(
						if (isReminderSet) Icons.Default.AlarmOn else Icons.Default.AlarmOff,
						contentDescription = null,
						modifier = Modifier.size(28.dp)
					)
					
					Spacer(Modifier.width(10.dp))
					if (isReminderSet)
						Text(
							text = deadLine.format(timeFormatter) + " " + deadLine.format(
								dateFormatter
							),
							style = MaterialTheme.typography.titleMedium,
							color = MaterialTheme.colorScheme.primary,
							fontWeight = FontWeight.Bold,
						)
					else
						DateTimePickerButton { date, time ->
							if (date == null || time == null) return@DateTimePickerButton
							isReminderSet = true
							deadLine = selectedTimeToLocalTime(time, date)
						}
					
					Spacer(Modifier.weight(1f))
					Switch(checked = isReminderSet, onCheckedChange = {
						if (!it) isReminderSet = false
					})
				}
				
				Spacer(Modifier.height(16.dp))
				
				Surface(
					color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
					shape = MaterialTheme.shapes.large,
					modifier = Modifier.fillMaxWidth()
				) {
					Text(
						text = "Tasks help you stay focused and organized throughout the day.",
						modifier = Modifier.padding(16.dp),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onPrimaryContainer
					)
				}
			}
		}
	}
}
