package com.personal.chronicles

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.personal.chronicles.managers.ScheduleManager
import com.personal.chronicles.ui.MainNavigation
import com.personal.chronicles.ui.theme.ChroniclesTheme

class MainActivity : ComponentActivity() {
	val schedulerManager = ScheduleManager(this)
	var userPermissionAction: Boolean = false
	
	private val requestPermissionLauncher =
		registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
			userPermissionAction = isGranted
		}
	
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			ChroniclesTheme {
				MainNavigation(
					schedulerManager = schedulerManager,
					checkForPermission = checkAndRequestNotificationPermission
				)
			}
		}
	}
	
	val checkAndRequestNotificationPermission = {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
			when {
				ContextCompat.checkSelfPermission(
					this,
					Manifest.permission.POST_NOTIFICATIONS
				) == PackageManager.PERMISSION_GRANTED -> userPermissionAction = true
				
				else -> {
					requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
				}
			}
		} else userPermissionAction = true
		userPermissionAction
	}
}