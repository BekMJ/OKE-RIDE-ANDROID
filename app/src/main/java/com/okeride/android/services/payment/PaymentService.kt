package com.okeride.android.services.payment

import android.app.Activity
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.PaymentsClient
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.Wallet
import com.google.android.gms.wallet.WalletConstants
import org.json.JSONObject
import com.okeride.android.services.Config

class PaymentService(activity: Activity) {
    private val paymentsClient: PaymentsClient = Wallet.getPaymentsClient(
        activity,
        Wallet.WalletOptions.Builder().setEnvironment(WalletConstants.ENVIRONMENT_TEST).build()
    )

    fun isReadyToPay(): Task<Boolean> {
        val request = IsReadyToPayRequest.fromJson(baseCardPaymentMethod().toString())
        return paymentsClient.isReadyToPay(request)
    }

    fun loadPaymentData(totalPrice: String, currencyCode: String) = paymentsClient.loadPaymentData(
        PaymentDataRequest.fromJson(paymentDataRequest(totalPrice, currencyCode).toString())
    )

    private fun allowedCardNetworks() = listOf("VISA", "MASTERCARD")
    private fun allowedAuthMethods() = listOf("PAN_ONLY", "CRYPTOGRAM_3DS")

    private fun baseCardPaymentMethod(): JSONObject = JSONObject().apply {
        put("apiVersion", 2)
        put("apiVersionMinor", 0)
        put("allowedPaymentMethods", listOf(
            JSONObject().apply {
                put("type", "CARD")
                put("parameters", JSONObject().apply {
                    put("allowedAuthMethods", allowedAuthMethods())
                    put("allowedCardNetworks", allowedCardNetworks())
                    put("billingAddressRequired", true)
                    put("billingAddressParameters", JSONObject().apply { put("format", "FULL") })
                })
                put("tokenizationSpecification", JSONObject().apply {
                    put("type", "PAYMENT_GATEWAY")
                    put("parameters", JSONObject().apply {
                        put("gateway", Config.Payment.gateway)
                        put("gatewayMerchantId", Config.Payment.gatewayMerchantId)
                    })
                })
            }
        ))
    }

    private fun paymentDataRequest(totalPrice: String, currencyCode: String): JSONObject = JSONObject(baseCardPaymentMethod().toString()).apply {
        put("transactionInfo", JSONObject().apply {
            put("totalPriceStatus", "FINAL")
            put("totalPrice", totalPrice)
            put("currencyCode", currencyCode)
        })
        put("merchantInfo", JSONObject().apply { put("merchantName", Config.Payment.merchantName) })
    }
}
