package com.okeride.android.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun MapScreen(onScanClick: () -> Unit) {
    val cameraPositionState = rememberCameraPositionState()
    Surface(color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = cameraPositionState)
            FloatingActionButton(onClick = onScanClick, modifier = androidx.compose.ui.Modifier.align(Alignment.BottomEnd)) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
            }
        }
    }
}
