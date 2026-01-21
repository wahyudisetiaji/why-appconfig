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
            preferencesName = "",
            packageException = "",
            packageProvider = "",
            baseUrlEnvironment = emptyList()
        )
    }
}
