package ir.payamban.v2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection

private val Navy = Color(0xFF142B46)
private val Teal = Color(0xFF20B7AD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Navy, secondary = Teal, background = Color(0xFFF5F7FA)
            )) { PayamBanScreen() }
        }
    }
}

@Composable
private fun PayamBanScreen() {
    var systemNumber by remember { mutableStateOf("") }
    var driverNationalCode by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("کد ورود:") }
    var preview by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                Surface(color = Navy) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("پیام‌بان", color = Color.White, fontSize = 23.sp)
                        Text("نسخه ۲ • انتقال پیامک سامانه", color = Color(0xFFB8D7E5), fontSize = 13.sp)
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(systemNumber, { systemNumber = it }, Modifier.fillMaxWidth(),
                    label = { Text("شماره سامانه") }, singleLine = true)
                OutlinedTextField(driverNationalCode, { driverNationalCode = it.filter(Char::isDigit).take(10) },
                    Modifier.fillMaxWidth(), label = { Text("کد ملی راننده") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(destination, { destination = it }, Modifier.fillMaxWidth(),
                    label = { Text("شماره مقصد") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(),
                    label = { Text("متن پیامک اصلی") }, minLines = 2)
                Button(
                    onClick = {
                        preview = if (driverNationalCode.length == 10 && message.isNotBlank())
                            "nc=$driverNationalCode\n$message" else "کد ملی باید ۱۰ رقم باشد و متن پیامک خالی نباشد."
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("نمایش قالب خروجی") }
                if (preview.isNotBlank()) {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("پیش‌نمایش پیام خروجی", color = Navy)
                            Text(preview)
                        }
                    }
                }
                Text("شماره مقصد و اطلاعات این صفحه هنوز به سرویس ارسال متصل نشده‌اند.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
