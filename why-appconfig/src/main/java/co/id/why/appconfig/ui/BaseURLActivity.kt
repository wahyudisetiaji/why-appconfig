package co.id.why.appconfig.ui

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.id.why.appconfig.AppConfig
import co.id.why.appconfig.R
import co.id.why.appconfig.internal.Constants
import co.id.why.appconfig.internal.storage.BaseURL
import co.id.why.appconfig.model.ModelDropdown
import kotlin.system.exitProcess

class BaseURLActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			MaterialTheme {
				BaseUrlScreen()
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BaseUrlScreen() {
	val ctx = LocalContext.current
	val setupPref = AppConfig.setupPrefOrDefault(ctx)
	val envs: List<ModelDropdown> = remember(setupPref) {
		listOf(ModelDropdown("default", "Default", "")) + setupPref.baseUrlEnvironment
	}
	var selected by remember { mutableStateOf(envs.first()) }

	LaunchedEffect(Unit) {
		val raw =
			ctx.getSharedPreferences(Constants.PREF.FILE, Context.MODE_PRIVATE)
				.getString(Constants.PREF.BASE_URL, "") ?: ""
		selected = if (raw.isBlank()) envs.first()
		else envs.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: envs.first()
	}

	Scaffold(topBar = {
		TopAppBar(
			title = { Text(stringResource(R.string.api_base_url)) },
			navigationIcon = {
				IconButton(onClick = {
					(ctx as? Activity)?.finish()
				}) {
					Icon(
						Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)
					)
				}
			},
			colors = TopAppBarDefaults.topAppBarColors(
				containerColor = MaterialTheme.colorScheme.primary,
				titleContentColor = Color.White,
				navigationIconContentColor = Color.White,
				actionIconContentColor = Color.White
			)
		)
	}) { padding ->
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding)
				.padding(16.dp),
			verticalArrangement = Arrangement.Top
		) {
			Text(stringResource(R.string.environment), style = MaterialTheme.typography.titleSmall)
			Spacer(Modifier.height(8.dp))
			envs.forEach { item ->
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.clickable { selected = item }
						.padding(vertical = 8.dp),
					verticalAlignment = Alignment.CenterVertically
				) {
					RadioButton(selected = selected.id == item.id, onClick = { selected = item })
					Column(
						Modifier.padding(start = 8.dp),
						verticalArrangement = Arrangement.Center
					) {
						Text(item.label)
						if (item.value.isNotEmpty()) {
							Text(item.value, style = MaterialTheme.typography.bodySmall)
						}
					}
				}
			}

			Spacer(Modifier.height(16.dp))
			Card(
				modifier = Modifier
					.fillMaxWidth(),
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
			) {
				Column(Modifier.padding(16.dp)) {
					Text("NOTE", fontWeight = FontWeight.Bold)
					val note = if (selected.id.contains(
							"default",
							true
						)
					) "DEFAULT (sesuai build)" else selected.label
					Text("Services URL digunakan: $note", fontSize = 12.sp)
				}
			}

			Spacer(Modifier.height(24.dp))
			Button(onClick = {
				BaseURL.set(ctx, selected.value)
				if (AppConfig.isEnabled(ctx)) {
					Toast.makeText(
						ctx,
						"Base URL disimpan. Aplikasi akan ditutup untuk menerapkan perubahan.",
						Toast.LENGTH_SHORT
					).show()
					(ctx as? Activity)?.let { act ->
						runCatching { act.finishAffinity() }
						runCatching { act.finishAndRemoveTask() }
					}
					Handler(Looper.getMainLooper()).postDelayed({
						Process.killProcess(Process.myPid())
						exitProcess(0)
					}, 350)
				} else {
					(ctx as? Activity)?.finish()
				}
			}, modifier = Modifier.fillMaxWidth()) {
				Text(stringResource(R.string.save_config))
			}
		}
	}
}
