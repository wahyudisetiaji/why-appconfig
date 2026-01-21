package co.id.why.appconfig.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle

class ExceptionsDetailActivity : Activity() {
    companion object {
        fun newIntent(context: Context, json: String): Intent =
            Intent(context, ExceptionsDetailActivity::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        finish()
    }
}
