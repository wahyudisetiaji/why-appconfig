package co.id.why.appconfig.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import co.id.why.appconfig.R

class HomeActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			MaterialTheme {
				HomeScreen(
					openBaseUrl = {
						startActivity(Intent(this, BaseURLActivity::class.java))
					},
					openExceptions = {
						startActivity(Intent(this, ExceptionsActivity::class.java))
					}
				)
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
	openBaseUrl: () -> Unit,
	openExceptions: () -> Unit
) {
	val ctx = LocalContext.current
	Scaffold(topBar = {
		TopAppBar(
			title = { Text(stringResource(R.string.config_title)) },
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
				.padding(12.dp),
			verticalArrangement = Arrangement.Top
		) {
			MenuItem(
				icon = Icons.Filled.Link,
				title = stringResource(R.string.api_base_url),
				subtitle = stringResource(R.string.api_base_url_desc),
				onClick = openBaseUrl
			)
			MenuItem(
				icon = Icons.Filled.BugReport,
				title = stringResource(R.string.exceptions_log),
				subtitle = stringResource(R.string.exceptions_log_desc),
				onClick = openExceptions
			)
		}
	}
}

@Composable
private fun MenuItem(
	icon: ImageVector,
	title: String,
	subtitle: String,
	onClick: () -> Unit
) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 6.dp)
			.clickable(onClick = onClick),
		colors = CardDefaults.cardColors(containerColor = Color.White)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Icon(
				imageVector = icon,
				contentDescription = null,
				modifier = Modifier.size(40.dp),
				tint = MaterialTheme.colorScheme.primary
			)
			Column(modifier = Modifier.padding(start = 12.dp)) {
				Text(text = title, style = MaterialTheme.typography.titleMedium)
				Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
			}
		}
	}
}
