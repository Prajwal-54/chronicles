package com.personal.chronicles.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
	onNotesClick: () -> Unit,
	onTodoClick: () -> Unit,
	onExpenseClick: () -> Unit,
	onAlarmClick: () -> Unit
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(
				Brush.verticalGradient(
					colors = listOf(
						MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
						MaterialTheme.colorScheme.surface
					)
				)
			)
	) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.statusBarsPadding()
				.padding(horizontal = 24.dp)
				.verticalScroll(rememberScrollState())
		) {
			Spacer(modifier = Modifier.height(48.dp))
			
			// Greeting/App Name
			Text(
				text = "Chronicles",
				style = MaterialTheme.typography.displayLarge.copy(
					fontSize = 44.sp,
					letterSpacing = (-1).sp
				),
				fontWeight = FontWeight.Black,
				color = MaterialTheme.colorScheme.primary
			)
			
			Spacer(modifier = Modifier.height(8.dp))
			
			Text(
				text = "Daily companion for a structured life. Manage daily tasks, notes, and expenses.",
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.secondary,
				lineHeight = 24.sp
			)
			
			Spacer(modifier = Modifier.height(48.dp))
			
			Text(
				text = "Features",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
			)
			
			Spacer(modifier = Modifier.height(16.dp))
			
			// Feature Grid/List
			FeatureCard(
				title = "TODO",
				description = "Plan your day, set reminders and track progress.",
				icon = Icons.Default.ListAlt,
				color = MaterialTheme.colorScheme.primary,
				onClick = onTodoClick
			)
			
			Spacer(modifier = Modifier.height(12.dp))
			
			FeatureCard(
				title = "Notes",
				description = "Capture ideas and memories.",
				icon = Icons.Default.Description,
				color = MaterialTheme.colorScheme.secondary,
				onClick = onNotesClick
			)
			
			Spacer(modifier = Modifier.height(12.dp))
			
			FeatureCard(
				title = "Expense Tracker",
				description = "Manage spending and budgets.",
				icon = Icons.Default.AccountBalanceWallet,
				color = MaterialTheme.colorScheme.tertiary,
				onClick = onExpenseClick
			)
			
			Spacer(modifier = Modifier.height(12.dp))
			FeatureCard(
				title = "Alarms",
				description = "Set recurring alarms and wake-up schedules.",
				icon = Icons.Default.AccessTime, // or Icons.Default.Alarm
				color = MaterialTheme.colorScheme.tertiary,
				onClick = onAlarmClick
			)
			
			Spacer(modifier = Modifier.height(48.dp))
		}
	}
}

@Composable
fun FeatureCard(
	title: String,
	description: String,
	icon: ImageVector,
	color: Color,
	onClick: () -> Unit
) {
	Surface(
		onClick = onClick,
		shape = MaterialTheme.shapes.extraLarge,
		color = MaterialTheme.colorScheme.surface,
		tonalElevation = 1.dp,
		modifier = Modifier.fillMaxWidth(),
		border = androidx.compose.foundation.BorderStroke(
			1.dp,
			MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
		)
	) {
		Row(
			modifier = Modifier
				.padding(20.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Box(
				modifier = Modifier
					.size(48.dp)
					.clip(CircleShape)
					.background(color.copy(alpha = 0.1f)),
				contentAlignment = Alignment.Center
			) {
				Icon(
					imageVector = icon,
					contentDescription = null,
					modifier = Modifier.size(24.dp),
					tint = color
				)
			}
			
			Spacer(modifier = Modifier.width(16.dp))
			
			Column {
				Text(
					text = title,
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold
				)
				Text(
					text = description,
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}
