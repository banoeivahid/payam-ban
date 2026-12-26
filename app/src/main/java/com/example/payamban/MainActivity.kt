package com.example.payamban

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy {
        getSharedPreferences("forward_settings", MODE_PRIVATE)
    }

    private lateinit var senderInput: EditText
    private lateinit var idInput: EditText
    private lateinit var destinationInput: EditText
    private lateinit var statusText: TextView
    private lateinit var toggleButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        loadSettings()
        requestSmsPermissionsIfNeeded()
    }

    private fun buildScreen() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
            setPadding(32, 32, 32, 32)
        }

        content.addView(TextView(this).apply {
            text = "پیام‌بان"
            textSize = 26f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        })

        content.addView(label("سرشماره فرستنده"))
        senderInput = field("009820007777")
        content.addView(senderInput)

        content.addView(label("شناسه (بعد از nc= قرار می‌گیرد)"))
        idInput = field("شناسه خود را وارد کنید")
        content.addView(idInput)

        content.addView(label("شماره موبایل مقصد"))
        destinationInput = field("شماره مقصد را وارد کنید")
        content.addView(destinationInput)

        content.addView(Button(this).apply {
            text = "ذخیره تنظیمات"
            setOnClickListener { saveSettings() }
        })

        toggleButton = Button(this).apply {
            setOnClickListener { toggleForwarding() }
        }
        content.addView(toggleButton)

        statusText = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        content.addView(statusText)

        content.addView(TextView(this).apply {
            text = "فقط پیامک‌های دریافتی از سرشماره تعیین‌شده منتقل می‌شوند. ابتدای پیام ارسالی، شناسه با قالب nc= اضافه می‌شود. متن اصلی پیام تغییر نمی‌کند و ارسال از سیم‌کارت همین گوشی انجام می‌شود."
            textSize = 13f
            setPadding(0, 24, 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(content) })
        refreshStatus()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setPadding(0, 18, 0, 6)
    }

    private fun field(hintText: String) = EditText(this).apply {
        hint = hintText
        textSize = 16f
        setSingleLine(true)
        setPadding(16, 8, 16, 8)
    }

    private fun loadSettings() {
        senderInput.setText(prefs.getString("sender", "009820007777"))
        idInput.setText(prefs.getString("nc", ""))
        destinationInput.setText(prefs.getString("destination", ""))
    }

    private fun saveSettings(showToast: Boolean = true): Boolean {
        val sender = senderInput.text.toString().trim()
        val idValue = idInput.text.toString().trim()
        val destination = destinationInput.text.toString().trim()

        if (sender.isBlank() || idValue.isBlank() || destination.isBlank()) {
            Toast.makeText(this, "لطفاً هر سه فیلد را کامل کنید.", Toast.LENGTH_SHORT).show()
            return false
        }

        prefs.edit()
            .putString("sender", sender)
            .putString("nc", idValue)
            .putString("destination", destination)
            .apply()

        if (showToast) {
            Toast.makeText(this, "تنظیمات ذخیره شد.", Toast.LENGTH_SHORT).show()
        }
        return true
    }

    private fun toggleForwarding() {
        if (!saveSettings(showToast = false)) return

        val hasPermissions =
            checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

        if (!hasPermissions) {
            requestSmsPermissionsIfNeeded()
            Toast.makeText(this, "ابتدا مجوزهای پیامک را تأیید کنید.", Toast.LENGTH_LONG).show()
            return
        }

        val newState = !prefs.getBoolean("enabled", false)
        prefs.edit().putBoolean("enabled", newState).apply()
        refreshStatus()
        Toast.makeText(
            this,
            if (newState) "انتقال پیام فعال شد." else "انتقال پیام غیرفعال شد.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun refreshStatus() {
        if (!::statusText.isInitialized || !::toggleButton.isInitialized) return
        val enabled = prefs.getBoolean("enabled", false)
        statusText.text = if (enabled) "وضعیت: فعال" else "وضعیت: غیرفعال"
        toggleButton.text = if (enabled) "خاموش کردن انتقال" else "روشن کردن انتقال"
    }

    private fun requestSmsPermissionsIfNeeded() {
        val required = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS
        )
        val missing = required.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), REQUEST_SMS_PERMISSIONS)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_SMS_PERMISSIONS) {
            val granted = grantResults.isNotEmpty() &&
                grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (!granted) {
                prefs.edit().putBoolean("enabled", false).apply()
                Toast.makeText(
                    this,
                    "برای دریافت و ارسال پیامک باید هر دو مجوز را تأیید کنید.",
                    Toast.LENGTH_LONG
                ).show()
            }
            refreshStatus()
        }
    }

    companion object {
        private const val REQUEST_SMS_PERMISSIONS = 100
    }
}
