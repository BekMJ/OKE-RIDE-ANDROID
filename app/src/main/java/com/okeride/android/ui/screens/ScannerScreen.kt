package com.okeride.android.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.android.play.core.splitinstall.SplitInstallManagerFactory
import com.google.android.play.core.splitinstall.SplitInstallRequest

@Composable
fun ScannerScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            loading -> CircularProgressIndicator()
            else -> {
                Button(onClick = {
                    loading = true
                    val manager = SplitInstallManagerFactory.create(context)
                    val request = SplitInstallRequest.newBuilder()
                        .addModule("scanner")
                        .build()
                    manager.startInstall(request)
                        .addOnSuccessListener {
                            loading = false
                            message = "Scanner module installed (dev placeholder)."
                        }
                        .addOnFailureListener {
                            loading = false
                            message = it.message
                        }
                }) { Text("Install & Open Scanner") }
                message?.let { Text(it) }
            }
        }
    }
}
