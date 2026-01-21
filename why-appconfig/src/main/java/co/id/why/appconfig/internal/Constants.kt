package co.id.why.appconfig.internal

internal object Constants {
	object PREF {
		const val FILE = "app_config_prefs"
		const val BASE_URL = "pref.base_url"
		const val EXCEPTION_LIST = "pref.exception_list"
	}

	object EXCEPTION {
		const val EXTRA_DATA = "data_exception"
		const val DELAY_MILLIS = 10_000L
	}
}
