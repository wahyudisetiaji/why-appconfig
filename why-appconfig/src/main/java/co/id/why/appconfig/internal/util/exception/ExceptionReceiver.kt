package co.id.why.appconfig.internal.util.exception

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import co.id.why.appconfig.internal.Constants

internal class ExceptionReceiver : BroadcastReceiver() {
	override fun onReceive(context: Context, intent: Intent) {
		val json = intent.getStringExtra(Constants.EXCEPTION.EXTRA_DATA) ?: return
		runCatching { ExceptionStore.append(context, json) }
	}
}
