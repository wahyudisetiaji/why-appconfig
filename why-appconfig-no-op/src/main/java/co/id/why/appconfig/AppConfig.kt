package co.id.why.appconfig

import android.content.Context
import co.id.why.appconfig.model.ModelDropdown
import co.id.why.appconfig.model.SetupPref

object AppConfig {
    fun init(context: Context, setupPref: SetupPref) {}
    fun init(context: Context, baseUrlEnvironment: List<ModelDropdown> = emptyList()) {}
    fun isEnabled(context: Context): Boolean = false
    fun launch(context: Context) {}
    fun baseURL(context: Context, default: String): String = default
    fun exceptionLog(context: Context) {}
}
