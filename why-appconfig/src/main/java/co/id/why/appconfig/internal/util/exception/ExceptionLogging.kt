package co.id.why.appconfig.internal.util.exception

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import co.id.why.appconfig.internal.Constants
import org.json.JSONObject

internal object ExceptionLogging {

	fun install(context: Context, packagePrefix: String) {
		val appCtx = context.applicationContext
		val current = Thread.getDefaultUncaughtExceptionHandler()
		Thread.setDefaultUncaughtExceptionHandler { t, e ->
			try {
				val entity = ExceptionParser.parse(e, packagePrefix)
				val json = entity.toJson().toString()
				runCatching { ExceptionStore.append(appCtx, json) }
				runCatching { scheduleBroadcast(appCtx, json) }
				Log.e("AppConfig", "Uncaught exception captured", e)
			} catch (err: Exception) {
				Log.e("AppConfig", "Error during exception logging", err)
			} finally {
				current?.uncaughtException(t, e)
			}
		}
	}

	private fun scheduleBroadcast(context: Context, json: String) {
		val nm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
		val intent = Intent(context, ExceptionReceiver::class.java)
		intent.putExtra(Constants.EXCEPTION.EXTRA_DATA, json)
		val pi = PendingIntent.getBroadcast(
			context,
			8811,
			intent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)
		val triggerAt = System.currentTimeMillis() + Constants.EXCEPTION.DELAY_MILLIS
		nm.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
	}
}

internal object ExceptionParser {
	fun parse(e: Throwable, packagePrefix: String): ExceptionEntity {
		val now = System.currentTimeMillis()
		val message = e.stackTraceToString()
		val lines = message.lines()
		val androidLinePredicate: (String) -> Boolean = { line ->
			(line.contains(".kt") || line.contains(".java"))
		}
		val mainLine = lines.firstOrNull { it.contains(packagePrefix) && androidLinePredicate(it) }
		val chosen = mainLine ?: lines.firstOrNull { androidLinePredicate(it) }
		val type = if (mainLine != null) ExceptionType.MainApp else ExceptionType.All
		val (fileName, lineNumber, className) = extractParts(chosen, packagePrefix)
		return ExceptionEntity(
			id = now,
			dateMillis = now,
			message = message,
			fileName = fileName,
			lineNumber = lineNumber,
			className = className,
			exceptionType = type.value
		)
	}

	private fun extractParts(line: String?, packagePrefix: String): Triple<String, String, String> {
		if (line == null) return Triple("", "", "")
		val fileName = runCatching {
			val start = line.indexOf('(')
			val end = line.indexOf(':', start + 1)
			if (start in 0..<end) line.substring(start + 1, end) else ""
		}.getOrDefault("")

		val lineNumber = runCatching {
			val needle = "$fileName:"
			val start = line.indexOf(needle)
			val end = line.indexOf(')', start + needle.length)
			if (start in 0..<end) line.substring(start + needle.length, end) else ""
		}.getOrDefault("")

		val className = runCatching {
			val start = line.indexOf(packagePrefix)
			val end = line.indexOf('(', start)
			if (start in 0..<end) line.substring(start, end) else ""
		}.getOrDefault("")
		return Triple(fileName, lineNumber, className)
	}
}

internal enum class ExceptionType(val value: String) { MainApp("MainApp"), All("All") }

internal data class ExceptionEntity(
	val id: Long,
	val dateMillis: Long,
	val message: String,
	val fileName: String,
	val lineNumber: String,
	val className: String,
	val exceptionType: String
) {
	fun toJson(): JSONObject = JSONObject().apply {
		put("id", id)
		put("dateMillis", dateMillis)
		put("message", message)
		put("fileName", fileName)
		put("lineNumber", lineNumber)
		put("className", className)
		put("exceptionType", exceptionType)
	}
}
