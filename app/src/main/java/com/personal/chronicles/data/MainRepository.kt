package com.personal.chronicles.data

import com.personal.chronicles.model.Alarm
import com.personal.chronicles.model.Expense
import com.personal.chronicles.model.ExpenseEvent
import com.personal.chronicles.model.Note
import com.personal.chronicles.model.Todo
import kotlinx.coroutines.flow.Flow

class MainRepository(
	private val noteDao: NoteDao,
	private val todoDao: TodoDao,
	private val expenseDao: ExpenseDao,
	private val expenseEventDao: ExpenseEventDao,
	private val alarmDao: AlarmDao
) {
	val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
	val allTodos: Flow<List<Todo>> = todoDao.getAllTodos()
	
	val allAlarms: Flow<List<Alarm>> = alarmDao.getAllAlarms()
	
	// Events
	val allExpenseEvents: Flow<List<ExpenseEvent>> = expenseEventDao.getAllEvents()
	suspend fun insertExpenseEvent(event: ExpenseEvent) = expenseEventDao.insertEvent(event)
	suspend fun deleteExpenseEvent(event: ExpenseEvent) = expenseEventDao.deleteEvent(event)
	suspend fun getEventById(id: String) = expenseEventDao.getEventById(id)
	
	// Expenses filtered by event
	fun getExpensesByEvent(eventId: String): Flow<List<Expense>> =
		expenseDao.getExpensesByEvent(eventId)
	
	fun getTotalExpenseByEvent(eventId: String): Flow<Double?> =
		expenseDao.getTotalExpenseByEvent(eventId)
	
	val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
	
	suspend fun insertNote(note: Note) = noteDao.insertNote(note)
	suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
	suspend fun getNoteById(id: String) = noteDao.getNoteById(id)
	
	suspend fun insertTodo(todo: Todo) = todoDao.insertTodo(todo)
	suspend fun deleteTodo(todo: Todo) = todoDao.deleteTodo(todo)
	suspend fun getTodoById(id: String) = todoDao.getTodoById(id)
	
	suspend fun insertExpense(expense: Expense) = expenseDao.insertExpense(expense)
	suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)
	suspend fun getExpenseById(id: String) = expenseDao.getExpenseById(id)
	
	//alarm dao
	suspend fun getAlarmById(id: String) = alarmDao.getAlarmById(id)
	
	suspend fun insertAlarm(alarm: Alarm) = alarmDao.insertAlarm(alarm)
 
	suspend fun deleteAlarm(alarm: Alarm) = alarmDao.deleteAlarm(alarm)
}
