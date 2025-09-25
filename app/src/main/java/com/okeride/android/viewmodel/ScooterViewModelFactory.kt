package com.okeride.android.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.okeride.android.services.mqtt.MQTTManager

class ScooterViewModelFactory(private val appContext: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScooterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScooterViewModel(
                firestore = Firebase.firestore,
                mqttManager = MQTTManager(appContext)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
