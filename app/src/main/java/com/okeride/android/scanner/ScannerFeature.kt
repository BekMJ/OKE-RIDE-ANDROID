package com.okeride.android.scanner

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.play.core.splitinstall.SplitInstallManager
import com.google.android.play.core.splitinstall.SplitInstallManagerFactory
import com.google.android.play.core.splitinstall.SplitInstallRequest
import com.google.android.play.core.splitinstall.SplitInstallStateUpdatedListener
import com.google.android.play.core.splitinstall.model.SplitInstallSessionStatus

class ScannerFeature(private val activity: AppCompatActivity) {
    private val splitInstallManager: SplitInstallManager = SplitInstallManagerFactory.create(activity)
    private var launcher: ActivityResultLauncher<Intent>? = null

    fun initialize(onQRCodeScanned: (String) -> Unit) {
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val qrCode = result.data?.getStringExtra("qr_code")
                qrCode?.let { onQRCodeScanned(it) }
            }
        }
    }

    fun launchScanner() {
        if (isScannerInstalled()) {
            launchScannerActivity()
        } else {
            installScannerModule()
        }
    }

    private fun isScannerInstalled(): Boolean {
        return splitInstallManager.installedModules.contains("scanner")
    }

    private fun installScannerModule() {
        val request = SplitInstallRequest.newBuilder()
            .addModule("scanner")
            .build()

        val listener = SplitInstallStateUpdatedListener { state ->
            when (state.status()) {
                SplitInstallSessionStatus.INSTALLED -> {
                    launchScannerActivity()
                }
                SplitInstallSessionStatus.FAILED -> {
                    // Handle installation failure
                }
                else -> {
                    // Handle other states
                }
            }
        }

        splitInstallManager.registerListener(listener)
        splitInstallManager.startInstall(request)
    }

    private fun launchScannerActivity() {
        try {
            val intent = Intent().apply {
                setClassName(activity, "com.okeride.android.scanner.QRScannerActivity")
            }
            launcher?.launch(intent)
        } catch (e: Exception) {
            // Handle launch failure
        }
    }

    fun cleanup() {
        // Note: In the new API, listeners are automatically cleaned up
        // when the SplitInstallManager is garbage collected
    }
}
