package com.okeride.android.services

object Config {
    object MQTT {
        const val host: String = "your-mqtt-broker.com"
        const val port: Int = 8883
        const val username: String = "your-username"
        const val password: String = "your-password"
        const val enableTLS: Boolean = true
        const val statusTopic: String = "okeride/+/snk"
        fun commandTopic(vehId: String) = "okeride/${vehId}/src"
    }

    object Payment {
        // Google Pay configuration placeholders
        const val gateway: String = "example"
        const val gatewayMerchantId: String = "exampleMerchantId"
        const val merchantName: String = "OKE Ride"
    }
}
