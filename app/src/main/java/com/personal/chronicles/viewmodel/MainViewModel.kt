package com.personal.chronicles.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.chronicles.data.ChroniclesDatabase
import com.personal.chronicles.data.EventRepository
import com.personal.chronicles.data.MainRepository
import com.personal.chronicles.model.Alarm
import com.personal.chronicles.model.Expense
import com.personal.chronicles.model.ExpenseEvent
import com.personal.chronicles.model.Note
import com.personal.chronicles.model.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
	private val repository: MainRepository
	
	val allNotes: StateFlow<List<Note>>
	val allTodos: StateFlow<List<Todo>>
	val allAlarms: StateFlow<List<Alarm>>
	val allExpenseEvents: StateFlow<List<ExpenseEvent>>
	val allExpenseEventsWithTotals: StateFlow<List<Pair<ExpenseEvent, Double>>>
	
	init {
		val database = ChroniclesDatabase.getDatabase(application)
		repository = MainRepository(
			database.noteDao(),
			database.todoDao(),
			database.expenseDao(),
			database.expenseEventDao(),
			database.alarmDao(),
		)
		
		allNotes = repository.allNotes.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)
		
		allTodos = repository.allTodos.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)
		
		allAlarms = repository.allAlarms.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)
		
		allExpenseEvents = repository.allExpenseEvents.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5000),
			initialValue = emptyList()
		)
		
		allExpenseEventsWithTotals = repository.allExpenseEvents
			.combine(repository.allExpenses) { events, expenses ->
				events.map { event ->
					val total = expenses.filter { it.eventId == event.id }.sumOf { it.amount }
					event to total
				}
			}
			.stateIn(
				scope = viewModelScope,
				started = SharingStarted.WhileSubscribed(5000),
				initialValue = emptyList()
			)
		
		viewModelScope.launch {
			EventRepository.reminders.collect { reminderId ->
				allTodos.value.find { it.id == reminderId }?.let {
					saveTodo(it.copy(isReminderSet = false))
				}
			}
		}
	}
	
	// Notes
	fun saveNote(note: Note) = viewModelScope.launch {
		repository.insertNote(note)
	}
	
	fun deleteNote(note: Note) = viewModelScope.launch {
		repository.deleteNote(note)
	}
	
	// Todos
	fun saveTodo(todo: Todo) = viewModelScope.launch {
		repository.insertTodo(todo)
	}
	
	fun deleteTodo(todo: Todo) = viewModelScope.launch {
		repository.deleteTodo(todo)
	}
	
	// Expense Events
	fun saveExpenseEvent(event: ExpenseEvent) = viewModelScope.launch {
		repository.insertExpenseEvent(event)
	}
	
	fun deleteExpenseEvent(event: ExpenseEvent) = viewModelScope.launch {
		repository.deleteExpenseEvent(event)
	}
	
	// Expenses
	fun getExpensesByEvent(eventId: String): Flow<List<Expense>> =
		repository.getExpensesByEvent(eventId)
	
	fun getTotalExpenseByEvent(eventId: String): Flow<Double> =
		repository.getTotalExpenseByEvent(eventId)
			.map { it ?: 0.0 }
	
	fun saveExpense(expense: Expense) = viewModelScope.launch {
		repository.insertExpense(expense)
	}
	
	fun deleteExpense(expense: Expense) = viewModelScope.launch {
		repository.deleteExpense(expense)
	}
	
	//alarm
	fun saveAlarm(alarm: Alarm) = viewModelScope.launch {
		repository.insertAlarm(alarm)
	}
	
	fun deleteAlarm(alarm: Alarm) = viewModelScope.launch {
		repository.deleteAlarm(alarm)
	}
}
