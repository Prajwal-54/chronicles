package com.personal.chronicles.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.personal.chronicles.managers.ScheduleManager
import com.personal.chronicles.model.Alarm
import com.personal.chronicles.model.Expense
import com.personal.chronicles.model.ExpenseEvent
import com.personal.chronicles.model.Note
import com.personal.chronicles.model.Todo
import com.personal.chronicles.utils.log
import com.personal.chronicles.viewmodel.MainViewModel
import java.time.LocalDateTime

@Composable
fun MainNavigation(
	viewModel: MainViewModel = viewModel(),
	schedulerManager: ScheduleManager,
	checkForPermission: () -> Boolean
) {
	val navController = rememberNavController()
	
	val notes by viewModel.allNotes.collectAsState()
	val todos by viewModel.allTodos.collectAsState()
	val alarms by viewModel.allAlarms.collectAsState()
	val eventsWithTotals by viewModel.allExpenseEventsWithTotals.collectAsState()
	
	NavHost(navController = navController, startDestination = "home") {
		composable("home") {
			HomeScreen(
				onNotesClick = { navController.navigate("notes") },
				onTodoClick = { navController.navigate("todo") },
				onExpenseClick = { navController.navigate("expense") },
				onAlarmClick = { navController.navigate("alarm") }
			)
		}
		
		composable("notes") {
			NotesScreen(
				notes = notes,
				onBackClick = { navController.popBackStack() },
				onAddNoteClick = { navController.navigate("edit_note") },
				onNoteClick = { note -> navController.navigate("edit_note?noteId=${note.id}") },
				onDeleteNote = { note -> viewModel.deleteNote(note) }
			)
		}
		
		composable(
			route = "edit_note?noteId={noteId}",
			arguments = listOf(
				navArgument("noteId") {
					type = NavType.StringType
					nullable = true
					defaultValue = null
				},
			),
		) { backStackEntry ->
			val noteId = backStackEntry.arguments?.getString("noteId")
			val existingNote = notes.find { it.id == noteId }
			EditNoteScreen(
				note = existingNote,
				onBackClick = { navController.popBackStack() },
				onSaveClick = { title, content ->
					val note = existingNote?.copy(
						title = title,
						content = content,
						timestamp = LocalDateTime.now()
					) ?: Note(title = title, content = content)
					
					viewModel.saveNote(note)
					navController.popBackStack()
				},
			)
		}
		
		composable("todo") {
			TodoScreen(
				todos = todos,
				onBackClick = { navController.popBackStack() },
				onAddTodoClick = { navController.navigate("edit_todo") },
				onTodoClick = { todo -> navController.navigate("edit_todo?todoId=${todo.id}") },
				onToggleTodo = { todo ->
					if (!todo.isCompleted && todo.isReminderSet)
						schedulerManager.cancelReminder(todo.id.hashCode())
					viewModel.saveTodo(
						todo.copy(
							isReminderSet = if (!todo.isCompleted && todo.isReminderSet) false else todo.isReminderSet,
							isCompleted = !todo.isCompleted
						)
					)
				},
				onDeleteTodo = { todo ->
					schedulerManager.cancelReminder(todo.id.hashCode())
					viewModel.deleteTodo(todo)
				}
			
			)
		}
		
		composable(
			route = "edit_todo?todoId={todoId}",
			arguments = listOf(
				navArgument("todoId") {
					type = NavType.StringType
					nullable = true
					defaultValue = null
				},
			),
		) { backStackEntry ->
			val todoId = backStackEntry.arguments?.getString("todoId")
			val existingTodo = todos.find { it.id == todoId }
			EditTodoScreen(
				todo = existingTodo,
				onBackClick = { navController.popBackStack() },
				onSaveClick = { title, description, deadLine, isReminderSet ->
					val todo = existingTodo?.copy(
						title = title,
						description = description,
						deadLine = deadLine,
						isReminderSet = isReminderSet
					) ?: Todo(
						title = title,
						description = description,
						deadLine = deadLine,
						isReminderSet = isReminderSet
					)
					
					viewModel.saveTodo(todo)
					navController.popBackStack()
					val hasPermission = checkForPermission()
					if (!hasPermission)
						log("Permission not granted for notification !")
					else {
						if (isReminderSet) {
							schedulerManager.scheduleReminder(
								todo.id.hashCode(),
								deadLine.year,
								deadLine.monthValue - 1,
								deadLine.dayOfMonth,
								deadLine.hour,
								deadLine.minute,
								todo.title,
								todo.description,
								todo.id
							)
						} else
							schedulerManager.cancelReminder(todo.id.hashCode())
					}
				},
			)
		}
		
		composable("expense") {
			ExpenseScreen(
				eventsWithTotals = eventsWithTotals,
				onBackClick = { navController.popBackStack() },
				onAddEventClick = { navController.navigate("edit_expense_event") },
				onEventClick = { event -> navController.navigate("expense_detail/${event.id}") },
				onDeleteEvent = { event -> viewModel.deleteExpenseEvent(event) }
			)
		}
		
		composable(
			route = "edit_expense_event?eventId={eventId}",
			arguments = listOf(
				navArgument("eventId") {
					type = NavType.StringType
					nullable = true
					defaultValue = null
				}
			)
		) { backStackEntry ->
			val eventId = backStackEntry.arguments?.getString("eventId")
			val existingEvent = eventsWithTotals.find { it.first.id == eventId }?.first
			
			EditExpenseEventScreen(
				event = existingEvent,
				onBackClick = { navController.popBackStack() },
				onSaveClick = { name, description, currency ->
					val event = existingEvent?.copy(
						name = name,
						description = description,
						currencySymbol = currency
					) ?: ExpenseEvent(
						name = name,
						description = description,
						currencySymbol = currency
					)
					
					viewModel.saveExpenseEvent(event)
					navController.popBackStack()
				}
			)
		}
		
		composable(
			route = "expense_detail/{eventId}",
			arguments = listOf(navArgument("eventId") { type = NavType.StringType })
		) { backStackEntry ->
			val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
			val event = eventsWithTotals.find { it.first.id == eventId }?.first
			
			val expenses by viewModel.getExpensesByEvent(eventId)
				.collectAsState(initial = emptyList())
			val totalAmount by viewModel.getTotalExpenseByEvent(eventId)
				.collectAsState(initial = 0.0)
			
			ExpenseDetailScreen(
				event = event,
				expenses = expenses,
				totalAmount = totalAmount,
				onBackClick = { navController.popBackStack() },
				onAddExpenseClick = { navController.navigate("edit_expense?eventId=$eventId") },
				onExpenseClick = { expense ->
					navController.navigate("edit_expense?eventId=$eventId&expenseId=${expense.id}")
				},
				onDeleteExpense = { expense -> viewModel.deleteExpense(expense) }
			)
		}
		
		composable(
			route = "edit_expense?eventId={eventId}&expenseId={expenseId}",
			arguments = listOf(
				navArgument("eventId") { type = NavType.StringType },
				navArgument("expenseId") {
					type = NavType.StringType
					nullable = true
					defaultValue = null
				}
			)
		) { backStackEntry ->
			val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
			val expenseId = backStackEntry.arguments?.getString("expenseId")
			
			val expenses by viewModel.getExpensesByEvent(eventId)
				.collectAsState(initial = emptyList())
			val existingExpense = expenses.find { it.id == expenseId }
			
			EditExpenseScreen(
				eventId = eventId,
				expense = existingExpense,
				onBackClick = { navController.popBackStack() },
				onSaveClick = { evId, title, amount, category ->
					val expense = existingExpense?.copy(
						title = title,
						amount = amount,
						category = category,
						timestamp = LocalDateTime.now()
					) ?: Expense(
						eventId = evId,
						title = title,
						amount = amount,
						category = category
					)
					
					viewModel.saveExpense(expense)
					navController.popBackStack()
				}
			)
		}
		
		composable("alarm") {
			AlarmScreen(
				alarms = alarms,
				onBackClick = { navController.popBackStack() },
				onAddAlarmClick = { navController.navigate("edit_alarm") },
				onAlarmClick = { alarm -> navController.navigate("edit_alarm?alarmId=${alarm.id}") },
				onToggleAlarm = { alarm ->
					viewModel.saveAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
					
					val updatedAlarm = alarm.copy(isEnabled = !alarm.isEnabled)
					viewModel.saveAlarm(updatedAlarm)
					
					if (updatedAlarm.isEnabled) {
						schedulerManager.scheduleAlarm(
							requestCode = updatedAlarm.id.hashCode(),
							hour = updatedAlarm.hour,
							minute = updatedAlarm.minute,
							repeatDays = updatedAlarm.repeatDays,
							label = updatedAlarm.label,
							alarmId = updatedAlarm.id,
							isVibrate = updatedAlarm.isVibrate
						)
					} else {
						schedulerManager.cancelAlarm(updatedAlarm.id.hashCode())
					}
				},
				onDeleteAlarm = { alarm ->
					schedulerManager.cancelAlarm(alarm.id.hashCode())
					viewModel.deleteAlarm(alarm)
				}
			
			)
		}
		
		composable(
			route = "edit_alarm?alarmId={alarmId}",
			arguments = listOf(
				navArgument("alarmId") {
					type = NavType.StringType
					nullable = true
					defaultValue = null
				},
			),
		) { backStackEntry ->
			val alarmId = backStackEntry.arguments?.getString("alarmId")
			val existingAlarm = alarms.find { it.id == alarmId }
			EditAlarmScreen(
				alarm = existingAlarm,
				onBackClick = { navController.popBackStack() },
				onSaveClick = { label, hour, minute, repeatDays, isVibrate ->
					val alarm = existingAlarm?.copy(
						label = label,
						hour = hour,
						minute = minute,
						repeatDays = repeatDays,
						isVibrate = isVibrate
					) ?: Alarm(
						label = label,
						hour = hour,
						minute = minute,
						repeatDays = repeatDays,
						isVibrate = isVibrate
					)
					viewModel.saveAlarm(alarm)
					val hasPermission = checkForPermission()
					if (!hasPermission)
						log("Permission not granted for notification !")
					else {
						if (alarm.isEnabled) {
							schedulerManager.scheduleAlarm(
								requestCode = alarm.id.hashCode(),
								hour = alarm.hour,
								minute = alarm.minute,
								repeatDays = alarm.repeatDays,
								label = alarm.label,
								alarmId = alarm.id,
								isVibrate = alarm.isVibrate
							)
						} else {
							schedulerManager.cancelAlarm(alarm.id.hashCode())
						}
					}
					navController.popBackStack()
				}
			)
		}
	}
}

@Preview(showBackground = true)
@Composable
fun PreviewScreen() {
	HomeScreen(onNotesClick = {}, onTodoClick = {}, onExpenseClick = {}, onAlarmClick = {})
}
