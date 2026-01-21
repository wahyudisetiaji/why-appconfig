package co.id.why.appconfig.internal.util.exception

import android.content.Context
import androidx.core.content.edit
import co.id.why.appconfig.internal.Constants
import org.json.JSONArray
import org.json.JSONObject

internal object ExceptionStore {

	private const val MAX_ITEMS = 50

	private fun prefs(context: Context) =
		context.getSharedPreferences(Constants.PREF.FILE, Context.MODE_PRIVATE)

	fun append(context: Context, json: String) {
		runCatching {
			val appCtx = context.applicationContext
			val raw = prefs(appCtx).getString(Constants.PREF.EXCEPTION_LIST, null)
			val arr = if (!raw.isNullOrBlank()) JSONArray(raw) else JSONArray()

			val newObj = JSONObject(json)
			val id = newObj.optLong("id")
			val filtered = JSONArray()
			for (i in 0 until arr.length()) {
				val obj = arr.optJSONObject(i) ?: continue
				if (obj.optLong("id") != id) filtered.put(obj)
			}
			val result = JSONArray().apply {
				put(newObj)
				for (i in 0 until filtered.length()) {
					if (length() >= MAX_ITEMS) break
					put(filtered.getJSONObject(i))
				}
			}
			prefs(appCtx).edit(commit = true) {
				putString(Constants.PREF.EXCEPTION_LIST, result.toString())
			}
		}
	}

	fun list(context: Context): List<String> {
		val raw =
			prefs(context).getString(Constants.PREF.EXCEPTION_LIST, null) ?: return emptyList()
		return runCatching {
			val arr = JSONArray(raw)
			buildList(arr.length()) {
				for (i in 0 until arr.length()) {
					val obj = arr.optJSONObject(i) ?: continue
					add(obj.toString())
				}
			}
		}.getOrDefault(emptyList())
	}

	fun clearAll(context: Context) {
		prefs(context).edit(commit = true) {
			remove(Constants.PREF.EXCEPTION_LIST)
		}
	}
}
