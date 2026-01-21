package co.id.why.appconfig.model

import android.content.Context

data class ModelDropdown(
	val id: String,
	val label: String,
	val value: String
)

data class SetupPref(
	val preferencesName: String,
	val packageException: String,
	val packageProvider: String,
	val baseUrlEnvironment: List<ModelDropdown>
) {
	companion object {
		fun default(
			context: Context,
			baseUrlEnvironment: List<ModelDropdown> = emptyList()
		): SetupPref = SetupPref(
			preferencesName = "${context.packageName}_appconfig",
			packageException = context.packageName,
			packageProvider = "${context.packageName}.provider",
			baseUrlEnvironment = baseUrlEnvironment.ifEmpty {
				listOf(
					ModelDropdown("dev", "DEV", "https://dev.why.co.id/"),
					ModelDropdown("uat", "UAT", "https://uat.why.co.id"),
					ModelDropdown("prod", "PROD", "https://prod.why.co.id")
				)
			}
		)
	}
}
