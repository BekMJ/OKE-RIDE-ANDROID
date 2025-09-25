package com.okeride.android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.okeride.android.services.mqtt.MQTTManager
import com.okeride.android.services.Config
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


data class Scooter(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val status: String
)

enum class ConnectionState { CONNECTED, CONNECTING, RECONNECTING, DISCONNECTED }

data class AppState(
    val scooters: List<Scooter> = emptyList(),
    val isConnected: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val errorMessage: String? = null
)

class ScooterViewModel(
    private val firestore: FirebaseFirestore,
    private val mqttManager: MQTTManager
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state

    private var unsubscribe: (() -> Unit)? = null

    fun initialize() {
        // Firestore realtime stream
        subscribeScooters()
        // MQTT hooks
        _state.value = _state.value.copy(connectionState = ConnectionState.CONNECTING)
        mqttManager.onConnected = {
            _state.value = _state.value.copy(isConnected = true, connectionState = ConnectionState.CONNECTED)
        }
        mqttManager.onDisconnected = {
            _state.value = _state.value.copy(isConnected = false, connectionState = ConnectionState.DISCONNECTED)
        }
        mqttManager.onError = {
            _state.value = _state.value.copy(errorMessage = it.message, connectionState = ConnectionState.RECONNECTING)
        }
        mqttManager.onMessageReceived = { _, _ ->
            // TODO parse payload and update scooters; placeholder no-op
        }
        mqttManager.connect()
    }

    private fun subscribeScooters() {
        unsubscribe?.invoke()
        val reg = firestore.collection("scooters").addSnapshotListener { snapshot, e ->
            if (e != null) {
                _state.value = _state.value.copy(errorMessage = e.message)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val lat = doc.getDouble("lat")
                val lng = doc.getDouble("lng")
                val status = doc.getString("status") ?: "unknown"
                if (lat != null && lng != null) Scooter(doc.id, lat, lng, status) else null
            } ?: emptyList()
            _state.value = _state.value.copy(scooters = list)
        }
        unsubscribe = { reg.remove() }
    }

    fun unlockScooter(scooter: Scooter) {
        val topic = Config.MQTT.commandTopic(scooter.id)
        val payload = "UNLOCK".toByteArray()
        mqttManager.publish(topic, payload)
    }

    override fun onCleared() {
        super.onCleared()
        unsubscribe?.invoke()
        mqttManager.disconnect()
    }
}
