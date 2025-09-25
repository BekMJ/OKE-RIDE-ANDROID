package com.okeride.android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.okeride.android.services.mqtt.MQTTManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class Scooter(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val status: String
)

data class AppState(
    val scooters: List<Scooter> = emptyList(),
    val isConnected: Boolean = false,
    val errorMessage: String? = null
)

class ScooterViewModel(
    private val firestore: FirebaseFirestore,
    private val mqttManager: MQTTManager
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state

    fun initialize() {
        viewModelScope.launch { fetchInitialData() }
        mqttManager.onConnected = { _state.value = _state.value.copy(isConnected = true) }
        mqttManager.onDisconnected = { _state.value = _state.value.copy(isConnected = false) }
        mqttManager.onMessageReceived = { topic, payload ->
            // TODO: parse topic/payload and update scooters list accordingly
        }
        mqttManager.connect()
    }

    private fun fetchInitialData() {
        firestore.collection("scooters").get().addOnSuccessListener { snapshot ->
            val list = snapshot.documents.mapNotNull { doc ->
                val lat = doc.getDouble("lat")
                val lng = doc.getDouble("lng")
                val status = doc.getString("status") ?: "unknown"
                if (lat != null && lng != null) Scooter(doc.id, lat, lng, status) else null
            }
            _state.value = _state.value.copy(scooters = list)
        }.addOnFailureListener { e ->
            _state.value = _state.value.copy(errorMessage = e.message)
        }
    }
}
