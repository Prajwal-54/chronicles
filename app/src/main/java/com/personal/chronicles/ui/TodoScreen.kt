package com.personal.chronicles.ui

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.chronicles.model.Todo
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
	todos: List<Todo>,
	onBackClick: () -> Unit,
	onAddTodoClick: () -> Unit,
	onTodoClick: (Todo) -> Unit,
	onToggleTodo: (Todo) -> Unit,
	onDeleteTodo: (Todo) -> Unit
) {
	var todoToDelete by remember { mutableStateOf<Todo?>(null) }
	
	if (todoToDelete != null) {
		AlertDialog(
			onDismissRequest = { todoToDelete = null },
			title = { Text("Delete Task") },
			text = { Text("Are you sure you want to delete this task?") },
			confirmButton = {
				TextButton(onClick = {
					todoToDelete?.let { onDeleteTodo(it) }
					todoToDelete = null
				}) {
					Text("Delete", color = MaterialTheme.colorScheme.error)
				}
			},
			dismissButton = {
				TextButton(onClick = { todoToDelete = null }) {
					Text("Cancel")
				}
			}
		)
	}
	
	Scaffold(
		topBar = {
			CenterAlignedTopAppBar(
				title = { Text("Tasks", fontWeight = FontWeight.Bold) },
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
				onClick = onAddTodoClick,
				containerColor = MaterialTheme.colorScheme.primary,
				contentColor = MaterialTheme.colorScheme.onPrimary,
				shape = MaterialTheme.shapes.large
			) {
				Icon(Icons.Default.Add, contentDescription = "Add Task")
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
			if (todos.isEmpty()) {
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
						color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
					) {
						Box(contentAlignment = Alignment.Center) {
							Text("✅", fontSize = 48.sp)
						}
					}
					Spacer(modifier = Modifier.height(24.dp))
					Text(
						text = "Everything Clear",
						style = MaterialTheme.typography.headlineSmall,
						fontWeight = FontWeight.Bold
					)
					Spacer(modifier = Modifier.height(8.dp))
					Text(
						text = "Plan your day and stay productive. Tap the + button to add your first task.",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.secondary,
						textAlign = TextAlign.Center
					)
				}
			} else {
				LazyVerticalGrid(
					columns = GridCells.Fixed(2),
					contentPadding = PaddingValues(16.dp),
					horizontalArrangement = Arrangement.spacedBy(16.dp),
					verticalArrangement = Arrangement.spacedBy(16.dp),
					modifier = Modifier.fillMaxSize()
				) {
					items(todos) { todo ->
						TodoCard(
							todo = todo,
							onClick = { onTodoClick(todo) },
							onToggle = { onToggleTodo(todo) },
							onLongClick = { todoToDelete = todo }
						)
					}
				}
			}
		}
	}
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodoCard(
	todo: Todo,
	onClick: () -> Unit,
	onToggle: () -> Unit,
	onLongClick: () -> Unit
) {
	val formatter = DateTimeFormatter.ofPattern("MMM dd")
	
	Surface(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 160.dp)
			.clip(MaterialTheme.shapes.large)
			.combinedClickable(
				onClick = onClick,
				onLongClick = onLongClick
			),
		color = if (todo.isCompleted)
			MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
		else
			MaterialTheme.colorScheme.surface,
		tonalElevation = 1.dp,
		border = androidx.compose.foundation.BorderStroke(
			1.dp,
			if (todo.isCompleted) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
			else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
		)
	) {
		Column(
			modifier = Modifier
				.padding(14.dp)
				.fillMaxSize(),
			verticalArrangement = Arrangement.SpaceBetween
		) {
			Column {
				Row(
					verticalAlignment = Alignment.Top,
					modifier = Modifier.fillMaxWidth()
				) {
					IconButton(
						onClick = onToggle,
						modifier = Modifier
							.size(22.dp)
							.offset(y = (-2).dp)
					) {
						Icon(
							imageVector = if (todo.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
							contentDescription = "Toggle Complete",
							tint = if (todo.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
							modifier = Modifier.size(18.dp)
						)
					}
					Spacer(modifier = Modifier.width(6.dp))
					Text(
						text = todo.title,
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null,
						lineHeight = 18.sp
					)
				}
				
				if (todo.description.isNotEmpty()) {
					Spacer(modifier = Modifier.height(4.dp))
					Text(
						text = todo.description,
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null,
						fontSize = 12.sp,
						lineHeight = 15.sp
					)
				}
			}
			
			Column {
				Spacer(modifier = Modifier.height(8.dp))
				Row(verticalAlignment = Alignment.CenterVertically) {
					Icon(
						if (todo.isReminderSet) Icons.Default.AlarmOn else Icons.Default.AlarmOff,
						contentDescription = null,
						modifier = Modifier.size(16.dp),
						tint = MaterialTheme.colorScheme.outline
					)
					Spacer(modifier = Modifier.width(4.dp))
					if (todo.isReminderSet) {
						Text(
							text = todo.deadLine.format(timeFormatter) + " " + todo.deadLine.format(dateFormatter),
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.outline,
							fontWeight = FontWeight.Medium,
							fontSize = 10.sp,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
				}
				Spacer(modifier = Modifier.height(4.dp))
				Text(
					text = "last edit: ${todo.timestamp.format(formatter)}",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.outline,
					fontWeight = FontWeight.Medium,
					fontSize = 10.sp
				)
			}
		}
	}
}
