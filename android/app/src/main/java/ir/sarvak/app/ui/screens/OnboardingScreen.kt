package ir.sarvak.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class OnboardingStep { PHONE, PERMISSIONS }

/** صفحه‌ی اولین اجرا: شماره‌ی موبایل، کد، و سپس دسترسی‌ها. */
@Composable
fun OnboardingScreen(
    step: OnboardingStep,
    requestCode: suspend (phone: String) -> Result<Unit>,
    verifyCode: suspend (phone: String, code: String) -> Result<Unit>,
    onSkip: () -> Unit,
    onAllowAccess: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val scope = rememberCoroutineScope()
    var phone by rememberSaveable { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var codeSent by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resendIn by remember { mutableStateOf(0) }
    LaunchedEffect(resendIn) { if (resendIn > 0) { delay(1000); resendIn-- } }
    BackHandler { }

    fun send() {
        busy = true; error = null
        scope.launch {
            requestCode(phone).fold(
                { codeSent = true; code = ""; resendIn = 60 },
                { error = it.message ?: "ارسال کد ناموفق بود." }
            )
            busy = false
        }
    }

    Column(
        Modifier.fillMaxSize().background(extra.groupedBg)
            // لمس‌ها به صفحه‌ی زیر نرسند
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { }
            .statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val title = if (step == OnboardingStep.PERMISSIONS) "دسترسی‌ها" else "به سروک خوش آمدید"
        Text(title, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground)
        val primary = ButtonDefaults.buttonColors(containerColor = extra.note, contentColor = Color(0xFF1C1C1E))
        val wide = Modifier.fillMaxWidth().height(52.dp)

        if (step == OnboardingStep.PERMISSIONS) {
            Spacer(Modifier.height(8.dp))
            listOf(
                "مخاطبین" to "برای اضافه کردن مخاطبان گوشی",
                "اعلان‌ها" to "برای یادآوری پیگیری‌ها",
                "میکروفون" to "برای یادداشت صوتی",
                "دوربین" to "برای عکس گرفتن"
            ).forEach { (name, why) ->
                Column(Modifier.fillMaxWidth()) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(why, fontSize = 15.sp, color = extra.mutedText)
                }
            }
            Text("هر کدام را نخواهید، بعداً هنگام استفاده دوباره پرسیده می‌شود.", fontSize = 13.sp, color = extra.mutedText, textAlign = TextAlign.Center)
            Button(onClick = onAllowAccess, colors = primary, shape = RoundedCornerShape(16.dp), modifier = wide) { Text("ادامه", fontSize = 17.sp) }
        } else {
            Text(
                if (codeSent) "کدی که پیامک شد را وارد کنید." else "برای ورود، شماره‌ی موبایل خود را بنویسید.",
                fontSize = 15.sp, color = extra.mutedText, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it; codeSent = false }, label = { Text("شماره‌ی موبایل") },
                singleLine = true, shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()
            )
            if (codeSent) {
                OutlinedTextField(
                    value = code, onValueChange = { code = it }, label = { Text("کد پیامک‌شده") },
                    singleLine = true, shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
                )
            }
            error?.let { Text(it, color = extra.red, fontSize = 14.sp, textAlign = TextAlign.Center) }
            Button(
                onClick = {
                    if (!codeSent) send() else {
                        busy = true; error = null
                        scope.launch {
                            verifyCode(phone, code).onFailure { error = it.message ?: "ورود ناموفق بود." }
                            busy = false
                        }
                    }
                },
                enabled = !busy && phone.trim().length >= 10 && (!codeSent || code.trim().length >= 5),
                colors = primary, shape = RoundedCornerShape(16.dp), modifier = wide
            ) { Text(if (busy) "لطفاً صبر کنید…" else if (codeSent) "ورود" else "دریافت کد", fontSize = 17.sp) }
            if (codeSent) {
                TextButton(onClick = { send() }, enabled = !busy && resendIn == 0) {
                    Text(if (resendIn > 0) "ارسال دوباره تا ${PersianDate.toPersianDigits(resendIn.toString())} ثانیه" else "ارسال دوباره‌ی کد")
                }
            }
            // فقط وقتی ورود ممکن نشد (اینترنت یا پیامک)، تا کاربر پشت در نماند
            if (error != null) TextButton(onClick = onSkip) { Text("فعلاً بدون ورود ادامه می‌دهم", color = extra.mutedText) }
        }
    }
}
