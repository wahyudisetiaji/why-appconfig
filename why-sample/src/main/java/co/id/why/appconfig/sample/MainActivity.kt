package co.id.why.appconfig.sample

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import co.id.why.appconfig.AppConfig

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotificationPermissionRequest()
                    SampleScreen()
                }
            }
        }
    }
}

@Composable
fun NotificationPermissionRequest() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val context = LocalContext.current
        var hasPermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            )
        }

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted ->
                hasPermission = isGranted
            }
        )

        LaunchedEffect(Unit) {
            if (!hasPermission) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun SampleScreen() {
    val context = LocalContext.current
    var currentBaseUrl by remember { 
        mutableStateOf(AppConfig.baseURL(context, "https://api.why.co.id/")) 
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
       Text(
	        text = "Why AppConfig Sample",
	        style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(24.dp))

	    Text(text = "Current Base URL:", style = MaterialTheme.typography.titleMedium)
	    Text(text = currentBaseUrl, style = MaterialTheme.typography.bodyLarge)
        
        Spacer(modifier = Modifier.height(32.dp))

	    Button(
		    onClick = { AppConfig.launch(context) },
		    modifier = Modifier.fillMaxWidth()
	    ) {
		    Text("Open AppConfig UI")
	    }
        
        Spacer(modifier = Modifier.height(16.dp))

	    Button(
		    onClick = {
			    throw RuntimeException("This is a simulated crash for Why AppConfig")
		    },
		    modifier = Modifier.fillMaxWidth(),
		    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
	    ) {
		    Text("Simulate Crash")
	    }
        
        Spacer(modifier = Modifier.height(32.dp))

	    Text(
		    text = "Note: After changing Base URL, the app will restart and show the new URL here.",
		    style = MaterialTheme.typography.bodySmall
	    )
    }
}
