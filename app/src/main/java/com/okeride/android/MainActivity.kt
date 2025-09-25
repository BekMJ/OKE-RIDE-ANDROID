package com.okeride.android

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.okeride.android.scanner.ScannerFeature
import com.okeride.android.ui.navigation.AppNavGraph
import com.okeride.android.ui.theme.OKERideTheme

class MainActivity : AppCompatActivity() {
    private lateinit var scannerFeature: ScannerFeature

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        scannerFeature = ScannerFeature(this)
        scannerFeature.initialize { qrCode ->
            // Handle scanned QR code
            Toast.makeText(this, "Scanned QR Code: $qrCode", Toast.LENGTH_LONG).show()
            // TODO: Process the QR code (e.g., unlock scooter, navigate to scooter, etc.)
        }

        setContent {
            OKERideTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    AppNavGraph(navController, onScanClick = { scannerFeature.launchScanner() })
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scannerFeature.cleanup()
    }
}
