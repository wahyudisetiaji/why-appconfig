package co.id.why.appconfig.internal.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import co.id.why.appconfig.AppConfig
import co.id.why.appconfig.R
import co.id.why.appconfig.ui.HomeActivity

internal object ConfigNotification {
	private const val CHANNEL_ID = "appconfig_channel"
	private const val NOTIF_ID = 991122

	fun init(context: Context) {
		if (!AppConfig.isEnabled(context)) return
		val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			val ch = NotificationChannel(
				CHANNEL_ID,
				context.getString(R.string.config_title),
				NotificationManager.IMPORTANCE_LOW
			).apply {
				description = context.getString(R.string.config_desc)
				enableLights(false)
				enableVibration(false)
				lightColor = Color.BLUE
				setShowBadge(false)
			}
			nm.createNotificationChannel(ch)
		}
		val intent = Intent(context, HomeActivity::class.java)
		val pi = PendingIntent.getActivity(
			context,
			0,
			intent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)
		val notif: Notification = NotificationCompat.Builder(context, CHANNEL_ID)
			.setSmallIcon(android.R.drawable.ic_menu_manage)
			.setContentTitle(context.getString(R.string.config_title))
			.setContentText(context.getString(R.string.config_desc))
			.setContentIntent(pi)
			.setAutoCancel(false)
			.setOngoing(false)
			.build()
		nm.notify(NOTIF_ID, notif)
	}
}
