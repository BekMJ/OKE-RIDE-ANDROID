package com.okeride.android.services.mqtt

import android.content.Context
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import com.okeride.android.services.Config

class MQTTManager(private val context: Context) {
    private val serverUri = buildServerUri()
    private val clientId: String = MqttClient.generateClientId()
    private val client: MqttAndroidClient = MqttAndroidClient(context, serverUri, clientId)

    var onMessageReceived: ((topic: String, payload: ByteArray) -> Unit)? = null
    var onConnected: (() -> Unit)? = null
    var onDisconnected: (() -> Unit)? = null
    var onError: ((Throwable) -> Unit)? = null

    init {
        client.setCallback(object : MqttCallbackExtended {
            override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                onConnected?.invoke()
            }
            override fun connectionLost(cause: Throwable?) {
                cause?.let { onError?.invoke(it) }
                onDisconnected?.invoke()
            }
            override fun messageArrived(topic: String?, message: MqttMessage?) {
                if (topic != null && message != null) {
                    onMessageReceived?.invoke(topic, message.payload)
                }
            }
            override fun deliveryComplete(token: IMqttDeliveryToken?) { }
        })
    }

    fun connect() {
        val options = MqttConnectOptions().apply {
            isAutomaticReconnect = true
            isCleanSession = true
            userName = Config.MQTT.username
            password = Config.MQTT.password.toCharArray()
            if (Config.MQTT.enableTLS) {
                socketFactory = TlsSocketFactoryProvider.createTrustAllSocketFactory()
            }
        }
        client.connect(options, /* userContext = */ null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                onConnected?.invoke()
            }
            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                onError?.invoke(exception ?: RuntimeException("MQTT connect failed"))
            }
        })
    }

    fun subscribe(topic: String, qos: Int = 1) {
        if (!client.isConnected) return
        client.subscribe(topic, qos, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {}
            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                onError?.invoke(exception ?: RuntimeException("Subscribe failed"))
            }
        })
    }

    fun publish(topic: String, payload: ByteArray, qos: Int = 1, retained: Boolean = false) {
        if (!client.isConnected) return
        val msg = MqttMessage(payload).apply { this.qos = qos; isRetained = retained }
        client.publish(topic, msg)
    }

    fun disconnect() {
        if (!client.isConnected) return
        client.disconnect()
    }

    private fun buildServerUri(): String {
        val scheme = if (Config.MQTT.enableTLS) "ssl" else "tcp"
        return "$scheme://${Config.MQTT.host}:${Config.MQTT.port}"
    }
}
