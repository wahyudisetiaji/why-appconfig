package co.id.why.appconfig.internal.storage

import android.content.Context
import androidx.core.content.edit
import co.id.why.appconfig.internal.Constants

object BaseURL {
	@Volatile
	private var cached: String? = null

	@Volatile
	private var defaultURL: String? = null

	private fun prefs(context: Context) =
		context.getSharedPreferences(Constants.PREF.FILE, Context.MODE_PRIVATE)

	fun get(context: Context, default: String): String {
		cached?.let { return normalize(it, default) }

		return try {
			val stored = prefs(context).getString(Constants.PREF.BASE_URL, null)
			val resolved = normalize(stored, default)
			cached = resolved
			defaultURL = default
			resolved
		} catch (e: Exception) {
			normalize(null, default)
		}
	}

	fun set(context: Context, value: String) {
		val url = value.takeIf { it.isNotEmpty() } ?: defaultURL
		cached = url
		prefs(context).edit(commit = true) {
			putString(Constants.PREF.BASE_URL, url)
		}
	}

	private fun normalize(value: String?, default: String): String {
		val v = (value ?: "").trim()
		val hasScheme = v.startsWith("http://", ignoreCase = true) || v.startsWith(
			"https://",
			ignoreCase = true
		)
		val chosen = if (v.isEmpty() || !hasScheme) default.trim() else v
		val base = if (chosen.endsWith("/")) chosen else "$chosen/"
		return base
	}
}
