package ir.sarvak.app.ui.components

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PinSheetMode { SETUP, UNLOCK }

fun canUseBiometric(activity: FragmentActivity?): Boolean {
    if (activity == null) return false
    val bm = BiometricManager.from(activity)
    return bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

fun launchBiometricPrompt(
    activity: FragmentActivity,
    title: String = "باز کردن یادداشت قفل‌شده",
    subtitle: String = "اثر انگشت یا چهره خود را تأیید کنید",
    onSuccess: () -> Unit,
    onFallback: () -> Unit = {}
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onFallback()
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText("ورود با رمز ۴ رقمی")
        .build()
    prompt.authenticate(info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinLockSheet(
    mode: PinSheetMode,
    biometricAvailable: Boolean,
    onVerifyPin: (String) -> Boolean,
    onPinSet: (String) -> Unit,
    onUnlocked: () -> Unit,
    onRequestBiometric: () -> Unit,
    onDismiss: () -> Unit,
    unlockTitle: String = "یادداشت قفل‌شده"
) {
    val extra = LocalSarvakColors.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var pin by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    fun triggerError(msg: String) {
        errorMsg = msg
        pin = ""
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            shakeOffset.snapTo(0f)
            repeat(3) {
                shakeOffset.animateTo(18f, tween(45))
                shakeOffset.animateTo(-18f, tween(45))
            }
            shakeOffset.animateTo(0f, tween(45))
        }
    }

    LaunchedEffect(mode, biometricAvailable) {
        if (mode == PinSheetMode.UNLOCK && biometricAvailable) {
            onRequestBiometric()
        }
    }

    fun onDigit(d: String) {
        if (pin.length >= 4) return
        errorMsg = null
        pin += d
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (pin.length == 4) {
            when (mode) {
                PinSheetMode.UNLOCK -> {
                    if (onVerifyPin(pin)) onUnlocked()
                    else triggerError("رمز اشتباه است. دوباره تلاش کنید.")
                }
                PinSheetMode.SETUP -> {
                    if (firstSetupPin == null) {
                        firstSetupPin = pin
                        pin = ""
                    } else if (firstSetupPin == pin) {
                        onPinSet(pin)
                        onUnlocked()
                    } else {
                        firstSetupPin = null
                        triggerError("رمزها یکسان نبودند. دوباره از اول وارد کنید.")
                    }
                }
            }
        }
    }

    val titleText = when {
        mode == PinSheetMode.UNLOCK -> unlockTitle
        firstSetupPin == null -> "تعیین رمز ۴ رقمی قفل"
        else -> "تکرار رمز ۴ رقمی"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(extra.noteSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(titleText, style = MaterialTheme.typography.titleLarge)
            if (errorMsg != null) {
                Spacer(Modifier.height(6.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = extra.red)
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    if (mode == PinSheetMode.SETUP) "این رمز برای باز کردن یادداشت‌های قفل‌شده استفاده می‌شود."
                    else "برای مشاهده یا ویرایش، رمز را وارد کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText
                )
            }

            // صفحه‌کلید عددی مثل گوشی همیشه چپ‌به‌راست است (۱ ۲ ۳)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        repeat(4) { i ->
                            val filled = i < pin.length
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (filled) extra.note else Color.Transparent)
                                    .border(1.5.dp, if (filled) extra.note else extra.mutedText, CircleShape)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("bio", "0", "del")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                row.forEach { key ->
                                    when (key) {
                                        "bio" -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(66.dp)
                                                    .clip(CircleShape)
                                                    .clickable(enabled = mode == PinSheetMode.UNLOCK && biometricAvailable) {
                                                        onRequestBiometric()
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (mode == PinSheetMode.UNLOCK && biometricAvailable) {
                                                    Icon(Icons.Rounded.Fingerprint, contentDescription = "اثر انگشت", tint = extra.note, modifier = Modifier.size(30.dp))
                                                }
                                            }
                                        }
                                        "del" -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(66.dp)
                                                    .clip(CircleShape)
                                                    .clickable { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "پاک کردن", tint = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                        else -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(66.dp)
                                                    .clip(CircleShape)
                                                    .background(extra.groupedBg)
                                                    .clickable { onDigit(key) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = PersianDate.toPersianDigits(key),
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                }
            }

            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onDismiss) { Text("انصراف", color = extra.mutedText) }
        }
    }
}
