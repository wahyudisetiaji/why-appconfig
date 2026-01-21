package co.id.why.appconfig

import android.content.Context
import android.content.Intent
import android.util.Log
import co.id.why.appconfig.internal.storage.BaseURL
import co.id.why.appconfig.model.ModelDropdown
import co.id.why.appconfig.model.SetupPref
import co.id.why.appconfig.internal.util.ConfigNotification
import co.id.why.appconfig.internal.util.exception.ExceptionLogging
import co.id.why.appconfig.ui.HomeActivity

object AppConfig {

	private const val TAG = "AppConfig"

	private object State {
		@Volatile
		var initialized: Boolean = false

		@Volatile
		var setupPref: SetupPref? = null
	}

	/**
	 * Inisialisasi SDK dengan konfigurasi kustom.
	 */
	fun init(context: Context, setupPref: SetupPref) {
		try {
			State.setupPref = setupPref
			State.initialized = true
			ConfigNotification.init(context.applicationContext)
		} catch (e: Exception) {
			Log.e(TAG, "Failed to initialize AppConfig", e)
		}
	}

	/**
	 * Inisialisasi cepat dengan daftar environment base URL.
	 */
	fun init(context: Context, baseUrlEnvironment: List<ModelDropdown> = emptyList()) {
		init(context, SetupPref.default(context, baseUrlEnvironment))
	}

	fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = State.initialized

	/**
	 * Membuka layar utama konfigurasi.
	 */
	fun launch(context: Context) {
		try {
			val intent = Intent(context, HomeActivity::class.java).apply {
				addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
			}
			context.startActivity(intent)
		} catch (e: Exception) {
			Log.e(TAG, "Failed to launch HomeActivity", e)
		}
	}

	fun baseURL(context: Context, default: String): String {
		return try {
			BaseURL.get(context.applicationContext, default)
		} catch (e: Exception) {
			Log.e(TAG, "Failed to get baseURL", e)
			default
		}
	}

	fun exceptionLog(context: Context) {
		try {
			val base = State.setupPref?.packageException?.ifBlank { null } ?: context.packageName
			val parts = base.split('.')
			val broadPrefix = if (parts.size >= 3) parts.take(3).joinToString(".") else base
			ExceptionLogging.install(context.applicationContext, broadPrefix)
		} catch (e: Exception) {
			Log.e(TAG, "Failed to install exception logging", e)
		}
	}

	internal fun setupPrefOrDefault(context: Context): SetupPref =
		State.setupPref ?: SetupPref.default(context)
}
