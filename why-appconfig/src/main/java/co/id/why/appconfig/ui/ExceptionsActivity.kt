package co.id.why.appconfig.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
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
import co.id.why.appconfig.R
import co.id.why.appconfig.internal.util.exception.ExceptionStore
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExceptionsActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			MaterialTheme {
				ExceptionsListScreen(
					loadList = { loadList() },
					clearAll = { clearAll() }
				)
			}
		}
	}

	private fun loadList(): List<ExceptionListItem> =
		ExceptionStore.list(this)
			.mapNotNull { runCatching { ExceptionListItem.fromJson(it, it) }.getOrNull() }

	private fun clearAll() {
		ExceptionStore.clearAll(this)
	}
}

private data class ExceptionListItem(
	val id: Long,
	val dateMillis: Long,
	val fileName: String,
	val lineNumber: String,
	val className: String,
	val exceptionType: String,
	val rawJson: String
) {
	val dateString: String
		get() = SimpleDateFormat(
			"yyyy-MM-dd HH:mm:ss",
			Locale.getDefault()
		).format(Date(dateMillis))

	companion object {
		fun fromJson(raw: String, storeRaw: String): ExceptionListItem {
			val o = JSONObject(raw)
			return ExceptionListItem(
				id = o.optLong("id"),
				dateMillis = o.optLong("dateMillis"),
				fileName = o.optString("fileName"),
				lineNumber = o.optString("lineNumber"),
				className = o.optString("className"),
				exceptionType = o.optString("exceptionType"),
				rawJson = storeRaw
			)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExceptionsListScreen(
	loadList: () -> List<ExceptionListItem>,
	clearAll: () -> Unit
) {
	val ctx = LocalContext.current
	var items by remember { mutableStateOf(emptyList<ExceptionListItem>()) }

	fun refresh() {
		items = loadList()
	}

	LaunchedEffect(Unit) { refresh() }

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.exceptions_log)) },
				colors = TopAppBarDefaults.topAppBarColors(
					containerColor = MaterialTheme.colorScheme.primary,
					titleContentColor = Color.White,
					navigationIconContentColor = Color.White,
					actionIconContentColor = Color.White
				),
				navigationIcon = {
					IconButton(onClick = { (ctx as? Activity)?.finish() }) {
						Icon(
							Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)
						)
					}
				},
				actions = {
					IconButton(onClick = { refresh() }) {
						Icon(imageVector = Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
					}
					IconButton(onClick = {
						clearAll(); refresh()
					}) {
						Icon(imageVector = Icons.Default.Delete, contentDescription = stringResource(R.string.delete_all))
					}
				}
			)
		}
	) { padding ->
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding)
		) {
			if (items.isEmpty()) {
				Column(
					modifier = Modifier.align(Alignment.Center),
					horizontalAlignment = Alignment.CenterHorizontally,
					verticalArrangement = Arrangement.Center
				) {
					Text(
						stringResource(R.string.empty),
						style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
					)
					Spacer(Modifier.padding(6.dp))
					Text(stringResource(R.string.no_data_stored))
				}
			} else {
				LazyColumn(
					modifier = Modifier
						.fillMaxSize()
						.padding(12.dp)
				) {
					items(items) { item ->
						ExceptionListRow(item) {
							val intent = ExceptionsDetailActivity.Companion.newIntent(ctx, item.rawJson)
							if (ctx is Activity) ctx.startActivity(intent) else {
								intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
								ctx.startActivity(intent)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun ExceptionListRow(item: ExceptionListItem, onClick: () -> Unit) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 6.dp)
			.clickable { onClick() },
		colors = CardDefaults.cardColors(containerColor = Color.White)
	) {
		Column(modifier = Modifier.padding(12.dp)) {
			Text(
				text = item.className.ifBlank { "(Unknown Class)" },
				style = MaterialTheme.typography.titleMedium
			)
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = "${item.fileName}:${item.lineNumber}",
					style = MaterialTheme.typography.bodySmall,
					modifier = Modifier.weight(1f)
				)
				Text(text = item.exceptionType, style = MaterialTheme.typography.labelSmall)
			}
			Text(text = item.dateString, style = MaterialTheme.typography.bodySmall)
		}
	}
}
