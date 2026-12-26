package com.example.payamban

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.util.Log

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") return

        val prefs = context.getSharedPreferences("forward_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return

        val expectedSender = normalize(prefs.getString("sender", "009820007777").orEmpty())
        val destination = prefs.getString("destination", "").orEmpty().trim()
        val idValue = prefs.getString("nc", "").orEmpty().trim()
        if (expectedSender.isBlank() || destination.isBlank() || idValue.isBlank()) return

        val extras = intent.extras ?: return
        val pdus = extras.get("pdus") as? Array<*> ?: return
        val format = extras.getString("format")

        val messages = pdus.mapNotNull { item ->
            val pdu = item as? ByteArray ?: return@mapNotNull null
            try {
                if (format != null) SmsMessage.createFromPdu(pdu, format)
                else SmsMessage.createFromPdu(pdu)
            } catch (_: Exception) {
                null
            }
        }
        if (messages.isEmpty()) return

        val actualSender = normalize(messages.first().originatingAddress.orEmpty())
        if (actualSender != expectedSender) return

        val originalText = messages.joinToString(separator = "") {
            it.messageBody.orEmpty()
        }
        val outgoingText = "nc=$idValue\n$originalText"

        try {
            val smsManager = context.getSystemService(SmsManager::class.java)
                ?: SmsManager.getDefault()
            val parts = smsManager.divideMessage(outgoingText)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(destination, null, outgoingText, null, null)
            }
        } catch (error: Exception) {
            // Never write the message body or one-time codes to logs.
            Log.e("PayamBan", "Forwarding failed: ${error.javaClass.simpleName}")
        }
    }

    private fun normalize(value: String): String {
        var digits = value.filter { it.isDigit() }
        if (digits.startsWith("00")) digits = digits.drop(2)
        return digits
    }
}
