package co.id.why.appconfig.sample

import android.app.Application
import co.id.why.appconfig.AppConfig
import co.id.why.appconfig.model.ModelDropdown

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Daftarkan environment yang tersedia
        val envs = listOf(
            ModelDropdown("dev", "Development", "https://api-dev.why.co.id/"),
            ModelDropdown("uat", "Staging/UAT", "https://api-uat.why.co.id/"),
            ModelDropdown("prod", "Production", "https://api.why.co.id/")
        )
        
        AppConfig.init(this, envs)
        AppConfig.exceptionLog(this)
    }
}
