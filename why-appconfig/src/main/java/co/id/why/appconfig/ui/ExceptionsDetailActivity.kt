package co.id.why.appconfig.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import co.id.why.appconfig.R
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExceptionsDetailActivity : ComponentActivity() {
	companion object {
		private const val EXTRA_JSON = "extra_json"

		fun newIntent(context: Context, json: String): Intent =
			Intent(context, ExceptionsDetailActivity::class.java).putExtra(EXTRA_JSON, json)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val json = intent.getStringExtra(EXTRA_JSON)
		setContent {
			MaterialTheme {
				ExceptionsDetailScreen(initialJson = json)
			}
		}
	}
}

private data class ExceptionDetailUi(
	val id: Long,
	val dateMillis: Long,
	val message: String,
	val fileName: String,
	val lineNumber: String,
	val className: String,
	val exceptionType: String
) {
	val dateString: String
		get() = SimpleDateFormat(
			"yyyy-MM-dd HH:mm:ss",
			Locale.getDefault()
		).format(Date(dateMillis))

	companion object {
		fun fromJson(raw: String): ExceptionDetailUi {
			val o = JSONObject(raw)
			return ExceptionDetailUi(
				id = o.optLong("id"),
				dateMillis = o.optLong("dateMillis"),
				message = o.optString("message"),
				fileName = o.optString("fileName"),
				lineNumber = o.optString("lineNumber"),
				className = o.optString("className"),
				exceptionType = o.optString("exceptionType")
			)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExceptionsDetailScreen(initialJson: String?) {
	val ctx = LocalContext.current
	var data by remember { mutableStateOf<ExceptionDetailUi?>(null) }

	LaunchedEffect(initialJson) {
		data = initialJson?.let { runCatching { ExceptionDetailUi.fromJson(it) }.getOrNull() }
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(stringResource(R.string.exception_detail)) },
				colors = TopAppBarDefaults.topAppBarColors(
					containerColor = MaterialTheme.colorScheme.primary,
					titleContentColor = Color.White,
					navigationIconContentColor = Color.White,
					actionIconContentColor = Color.White
				),
				navigationIcon = {
					IconButton(onClick = { (ctx as? Activity)?.finish() }) {
						Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
					}
				},
				actions = {
					IconButton(onClick = {
						data?.let { shareText(ctx, it.toShareText()) }
					}, enabled = data != null) {
						Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share))
					}
					IconButton(onClick = {
						data?.let {
							copyToClipboard(ctx, it.toShareText())
							Toast.makeText(ctx, ctx.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
						}
					}, enabled = data != null) {
						Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.copy))
					}
				}
			)
		}
	) { padding ->
		val scroll = rememberScrollState()
		Column(
			modifier = Modifier
				.fillMaxSize()
				.padding(padding)
				.padding(16.dp)
				.verticalScroll(scroll),
			verticalArrangement = Arrangement.Top
		) {
			if (data == null) {
				Text(stringResource(R.string.data_not_available))
			} else {
				Text(text = data!!.exceptionType, style = MaterialTheme.typography.labelSmall)
				Text(
					text = data!!.className.ifBlank { "(Unknown Class)" },
					style = MaterialTheme.typography.titleMedium
				)
				Text(
					text = "${data!!.fileName}:${data!!.lineNumber}",
					style = MaterialTheme.typography.bodySmall
				)
				Text(text = data!!.dateString, style = MaterialTheme.typography.bodySmall)
				Spacer(Modifier.padding(8.dp))
				HorizontalDivider()
				Spacer(Modifier.padding(8.dp))
				Text(text = stringResource(R.string.stacktrace), style = MaterialTheme.typography.titleSmall)
				Spacer(Modifier.padding(4.dp))
				Text(text = data!!.message, style = MaterialTheme.typography.bodySmall)
			}
		}
	}
}

private fun ExceptionDetailUi.toShareText(): String = buildString {
	appendLine("==== Exception Report ====")
	appendLine("Type      : $exceptionType")
	appendLine("Class     : ${className.ifBlank { "(Unknown Class)" }}")
	appendLine("File:Line : ${fileName}:${lineNumber}")
	appendLine("Time      : $dateString")
	appendLine()
	appendLine("-- Stacktrace --")
	appendLine(message)
	appendLine("==========================")
}

private fun shareText(context: Context, text: String) {
	runCatching {
		val sendIntent = Intent().apply {
			action = Intent.ACTION_SEND
			putExtra(Intent.EXTRA_TEXT, text)
			type = "text/plain"
		}
		val chooser = Intent.createChooser(sendIntent, "Bagikan Exception Log")
		if (context is Activity) context.startActivity(chooser) else {
			chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
			context.startActivity(chooser)
		}
	}
}

private fun copyToClipboard(context: Context, text: String) {
	runCatching {
		val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
		cm.setPrimaryClip(ClipData.newPlainText("Exception Log", text))
	}
}
