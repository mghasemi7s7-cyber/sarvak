package ir.sarvak.app.ui.screens

import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.SwitchDefaults
import ir.sarvak.app.BuildConfig
import ir.sarvak.app.ui.components.SarvakMenuSurface
import ir.sarvak.app.ui.components.RowChevron
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import ir.sarvak.app.util.UpdateStep
import ir.sarvak.app.util.Updater
import ir.sarvak.app.util.CallNotice
import androidx.compose.material.icons.rounded.Call
import ir.sarvak.app.util.ReminderScheduler
import ir.sarvak.app.SarvakApp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsActive
import kotlinx.coroutines.launch
import ir.sarvak.app.util.UpdateChecker
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import ir.sarvak.app.data.model.CheckedSortMode
import ir.sarvak.app.data.model.CloudProvider
import ir.sarvak.app.data.model.MathResultsMode
import ir.sarvak.app.data.model.NoteStartStyle
import ir.sarvak.app.data.model.NoteTextSize
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.PersianDate

@Composable
fun SettingsScreen(
    cloudProvider: CloudProvider,
    serverUrl: String,
    supabaseUrl: String,
    supabaseAnonKey: String,
    isLoggedIn: Boolean,
    user: UserProfile,
    lastSyncTime: Long,
    autoSync: Boolean,
    sortOrder: NotesSortOrder,
    noteStartStyle: NoteStartStyle,
    checkedSortMode: CheckedSortMode,
    mathResultsMode: MathResultsMode,
    noteTextSize: NoteTextSize,
    autoSaveNotes: Boolean,
    themeMode: ThemeMode,
    hasPin: Boolean,
    biometricEnabled: Boolean,
    isBusy: Boolean,
    statusMessage: String?,
    onCloudProviderChange: (CloudProvider) -> Unit,
    onTestServer: (String) -> Unit,
    onTestSupabase: (url: String, anonKey: String) -> Unit,
    onLogin: (url: String, email: String, password: String) -> Unit,
    onRegister: (url: String, name: String, email: String, password: String) -> Unit,
    onRequestOtp: (phone: String, onSent: () -> Unit) -> Unit,
    onVerifyOtp: (phone: String, code: String) -> Unit,
    onLoginSupabase: (url: String, anonKey: String, email: String, password: String) -> Unit,
    onRegisterSupabase: (url: String, anonKey: String, name: String, email: String, password: String) -> Unit,
    onCopySupabaseSql: () -> Unit,
    onShareSupabaseSql: () -> Unit,
    onLogout: () -> Unit,
    onSyncNow: () -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onSortOrderChange: (NotesSortOrder) -> Unit,
    onNoteStartStyleChange: (NoteStartStyle) -> Unit,
    onCheckedSortModeChange: (CheckedSortMode) -> Unit,
    onMathResultsModeChange: (MathResultsMode) -> Unit,
    onNoteTextSizeChange: (NoteTextSize) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit,
    onImportPhoneContacts: () -> Unit,
    onOpenAppleImport: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onSetupPin: () -> Unit,
    onRemovePin: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onExportBackup: () -> Unit
) {
    val extra = LocalSarvakColors.current
    var showCloudEditor by remember { mutableStateOf(false) }
    var pickerTitle by remember { mutableStateOf<String?>(null) }
    var pickerOptions by remember { mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) }
    var pickerAction by remember { mutableStateOf<(Int) -> Unit>({}) }

    var urlInput by remember(serverUrl) { mutableStateOf(serverUrl) }
    var supaUrlInput by remember(supabaseUrl) { mutableStateOf(supabaseUrl) }
    var supaKeyInput by remember(supabaseAnonKey) { mutableStateOf(supabaseAnonKey) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var resendIn by remember { mutableStateOf(0) }
    var showOtherLogin by remember { mutableStateOf(false) }
    LaunchedEffect(resendIn) { if (resendIn > 0) { delay(1000); resendIn-- } }

    fun openPicker(title: String, options: List<Pair<String, Boolean>>, onSelect: (Int) -> Unit) {
        pickerTitle = title
        pickerOptions = options
        pickerAction = onSelect
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Text(
            text = "تنظیمات",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(12.dp))

        // کارت ۱: پروفایل / حساب ابری (دقیقاً مطابق مرجع Settings iOS 26)
        Surface(
            color = extra.cardBg,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosPressClickable { showCloudEditor = !showCloudEditor }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isLoggedIn) Color(0xFF34C759).copy(alpha = 0.16f) else Color(0xFFE5E5EA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = if (isLoggedIn) Color(0xFF248A3D) else extra.mutedText,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isLoggedIn && user.name.isNotBlank()) user.name else "حساب ابری سروک",
                        fontFamily = Vazirmatn,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLoggedIn) user.email.ifBlank { "متصل به فضای ابری" } else "آفلاین روی گوشی · اتصال به کلود",
                        fontFamily = Vazirmatn,
                        fontSize = 13.sp,
                        color = extra.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RowChevron(modifier = Modifier, tint = Color(0xFFC7C7CC), size = 13.dp)
            }
        }

        Spacer(Modifier.height(18.dp))

        // کارت ۲: تنظیمات یادداشت‌ها با آیکون‌های مربع-گرد iOS دقیقاً مشابه تصویر مرجع pe4e8p
        IosSettingsCard {
            IosSettingsRow(
                icon = Icons.Rounded.Sort,
                badgeColor = Color(0xFF5856D6),
                label = "مرتب‌سازی یادداشت‌ها",
                value = sortOrder.label,
                onClick = {
                    openPicker("مرتب‌سازی یادداشت‌ها", NotesSortOrder.entries.map { it.label to (it == sortOrder) }) {
                        onSortOrderChange(NotesSortOrder.entries[it])
                    }
                }
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.Title,
                badgeColor = Color(0xFFAF52DE),
                label = "شروع یادداشت با",
                value = noteStartStyle.label,
                onClick = {
                    openPicker("شروع یادداشت جدید با", NoteStartStyle.entries.map { it.label to (it == noteStartStyle) }) {
                        onNoteStartStyleChange(NoteStartStyle.entries[it])
                    }
                }
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.Calculate,
                badgeColor = Color(0xFFFF9500),
                label = "نتایج ریاضی",
                value = mathResultsMode.label,
                onClick = {
                    openPicker("نتایج ریاضی (Math Notes)", MathResultsMode.entries.map { it.label to (it == mathResultsMode) }) {
                        onMathResultsModeChange(MathResultsMode.entries[it])
                    }
                }
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.FormatSize,
                badgeColor = Color(0xFF636366),
                label = "اندازه متن",
                value = noteTextSize.label,
                onClick = {
                    openPicker("اندازه متن یادداشت‌ها", NoteTextSize.entries.map { it.label to (it == noteTextSize) }) {
                        onNoteTextSizeChange(NoteTextSize.entries[it])
                    }
                }
            )
            IosSettingsDivider()
            IosSettingsSwitchRow(
                icon = Icons.Rounded.Save,
                badgeColor = Color(0xFF34C759),
                label = "ذخیره خودکار",
                checked = autoSaveNotes,
                onCheckedChange = onAutoSaveChange
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.Checklist,
                badgeColor = Color(0xFF007AFF),
                label = "مرتب‌سازی تیک‌خورده‌ها",
                value = checkedSortMode.label,
                onClick = {
                    openPicker("مرتب‌سازی موارد تیک‌خورده", CheckedSortMode.entries.map { it.label to (it == checkedSortMode) }) {
                        onCheckedSortModeChange(CheckedSortMode.entries[it])
                    }
                }
            )
        }
        IosSettingsFootnote("با انتخاب «خودکار» در مرتب‌سازی تیک‌خورده‌ها، موارد تیک‌خورده چک‌لیست به انتهای فهرست منتقل می‌شوند.")

        Spacer(Modifier.height(18.dp))

        // کارت ۳: همگام‌سازی ابری (با فرم بازشونده تمیز)
        IosSettingsCard {
            IosSettingsRow(
                icon = Icons.Rounded.Sync,
                badgeColor = Color(0xFF34C759),
                label = "همگام‌سازی",
                value = if (isLoggedIn) "متصل" else "تنظیم",
                onClick = { showCloudEditor = !showCloudEditor }
            )
            AnimatedVisibility(visible = showCloudEditor) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                    if (statusMessage != null) {
                        Text(statusMessage, fontFamily = Vazirmatn, fontSize = 12.5.sp, color = extra.mutedText)
                    }

                    if (isLoggedIn) {
                        if (lastSyncTime > 0) {
                            Text("آخرین همگام‌سازی: ${PersianDate.formatDateTime(lastSyncTime)}", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("همگام‌سازی خودکار", fontFamily = Vazirmatn, fontSize = 14.sp)
                            Switch(checked = autoSync, onCheckedChange = onAutoSyncChange, colors = SwitchDefaults.colors(checkedTrackColor = extra.note))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onSyncNow, enabled = !isBusy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                                if (isBusy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                else Text("همگام‌سازی الان")
                            }
                            OutlinedButton(onClick = onLogout, colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.red), shape = RoundedCornerShape(12.dp)) {
                                Text("خروج")
                            }
                        }
                    } else {
                        OutlinedTextField(value = phoneInput, onValueChange = { phoneInput = it; codeSent = false; codeInput = "" }, label = { Text("شماره‌ی موبایل") }, placeholder = { Text("۰۹۱۲۳۴۵۶۷۸۹") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                        if (codeSent) {
                            OutlinedTextField(value = codeInput, onValueChange = { codeInput = it }, label = { Text("کد پیامک‌شده") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Button(onClick = { onVerifyOtp(phoneInput, codeInput) }, enabled = !isBusy && codeInput.length >= 5, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = extra.note, contentColor = Color(0xFF1C1C1E)), modifier = Modifier.fillMaxWidth()) { Text("ورود") }
                        }
                        TextButton(
                            onClick = { onRequestOtp(phoneInput) { codeSent = true; codeInput = ""; resendIn = 60 } },
                            enabled = !isBusy && resendIn == 0 && phoneInput.trim().length >= 10,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                when {
                                    resendIn > 0 -> "ارسال دوباره تا ${PersianDate.toPersianDigits(resendIn.toString())} ثانیه"
                                    codeSent -> "ارسال دوباره‌ی کد"
                                    else -> "دریافت کد"
                                }
                            )
                        }
                    }
                    if (!isLoggedIn) {
                        TextButton(onClick = { showOtherLogin = !showOtherLogin }) {
                            Text(if (showOtherLogin) "بستن روش‌های دیگر" else "روش‌های دیگر (ایمیل، سرور دلخواه، Supabase)", color = extra.mutedText, fontSize = 12.5.sp)
                        }
                    }
                    if (!isLoggedIn && showOtherLogin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CloudProvider.entries.forEach { provider ->
                            val sel = cloudProvider == provider
                            Surface(
                                color = if (sel) MaterialTheme.colorScheme.onSurface else Color(0xFFF2F2F7),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.iosPressClickable { onCloudProviderChange(provider) }
                            ) {
                                Text(
                                    text = provider.label,
                                    fontFamily = Vazirmatn,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (sel) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (cloudProvider == CloudProvider.SUPABASE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onCopySupabaseSql, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("کپی SQL", fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = onShareSupabaseSql, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ارسال", fontSize = 12.sp)
                            }
                        }
                        OutlinedTextField(value = supaUrlInput, onValueChange = { supaUrlInput = it }, label = { Text("Supabase Project URL") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = supaKeyInput, onValueChange = { supaKeyInput = it }, label = { Text("Anon / Publishable Key") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        TextButton(onClick = { onTestSupabase(supaUrlInput, supaKeyInput) }, enabled = !isBusy && supaUrlInput.isNotBlank() && supaKeyInput.isNotBlank()) { Text("تست اتصال", color = extra.noteText) }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("ورود", fontWeight = if (!isRegisterMode) FontWeight.Bold else FontWeight.Normal, color = if (!isRegisterMode) extra.noteText else extra.mutedText, modifier = Modifier.clickable { isRegisterMode = false })
                            Text("ساخت حساب", fontWeight = if (isRegisterMode) FontWeight.Bold else FontWeight.Normal, color = if (isRegisterMode) extra.noteText else extra.mutedText, modifier = Modifier.clickable { isRegisterMode = true })
                        }
                        if (isRegisterMode) OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("نام نمایشی") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = emailInput, onValueChange = { emailInput = it }, label = { Text("ایمیل") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = passInput, onValueChange = { passInput = it }, label = { Text("رمز عبور") }, singleLine = true, shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (isRegisterMode) onRegisterSupabase(supaUrlInput, supaKeyInput, nameInput, emailInput, passInput)
                                else onLoginSupabase(supaUrlInput, supaKeyInput, emailInput, passInput)
                            },
                            enabled = !isBusy && supaUrlInput.isNotBlank() && supaKeyInput.isNotBlank() && emailInput.isNotBlank() && passInput.length >= 6,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (isRegisterMode) "ساخت حساب و اتصال" else "ورود و همگام‌سازی") }
                    } else {
                        OutlinedTextField(value = urlInput, onValueChange = { urlInput = it }, label = { Text("آدرس سرور سروک") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        TextButton(onClick = { onTestServer(urlInput) }, enabled = !isBusy && urlInput.isNotBlank()) { Text("تست اتصال", color = extra.noteText) }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("ورود", fontWeight = if (!isRegisterMode) FontWeight.Bold else FontWeight.Normal, color = if (!isRegisterMode) extra.noteText else extra.mutedText, modifier = Modifier.clickable { isRegisterMode = false })
                            Text("ساخت حساب", fontWeight = if (isRegisterMode) FontWeight.Bold else FontWeight.Normal, color = if (isRegisterMode) extra.noteText else extra.mutedText, modifier = Modifier.clickable { isRegisterMode = true })
                        }
                        if (isRegisterMode) OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("نام نمایشی") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = emailInput, onValueChange = { emailInput = it }, label = { Text("ایمیل") }, singleLine = true, shape = RoundedCornerShape(12.dp), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = passInput, onValueChange = { passInput = it }, label = { Text("رمز عبور") }, singleLine = true, shape = RoundedCornerShape(12.dp), visualTransformation = PasswordVisualTransformation(), textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                if (isRegisterMode) onRegister(urlInput, nameInput, emailInput, passInput)
                                else onLogin(urlInput, emailInput, passInput)
                            },
                            enabled = !isBusy && urlInput.isNotBlank() && emailInput.isNotBlank() && passInput.length >= 6,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (isRegisterMode) "ساخت حساب و اتصال" else "ورود و همگام‌سازی") }
                    }
                    }
                }
            }
        }
        IosSettingsFootnote("یادداشت‌ها و آدم‌های شما بین دستگاه‌های متصل همگام می‌شوند.")

        Spacer(Modifier.height(18.dp))

        // کارت ۴: پشتیبان‌گیری و انتقال
        IosSettingsCard {
            IosSettingsRow(
                icon = Icons.Rounded.Cloud,
                badgeColor = Color(0xFF007AFF),
                label = "پشتیبان‌گیری JSON",
                onClick = onExportBackup
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.Contacts,
                badgeColor = Color(0xFF32ADE6),
                label = "همگام‌سازی مخاطبین گوشی",
                onClick = onImportPhoneContacts
            )
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.CloudDownload,
                badgeColor = Color(0xFFE5AF0A),
                label = "ایمپورت اپل و گوگل کیپ",
                onClick = onOpenAppleImport
            )
        }
        IosSettingsFootnote("اطلاعات خود را مدیریت، جابه‌جا یا از یادداشت‌های اپل و گوگل وارد کنید.")

        Spacer(Modifier.height(18.dp))

        // کارت ۵: امنیت و ظاهر
        IosSettingsCard {
            IosSettingsRow(
                icon = Icons.Rounded.Lock,
                badgeColor = Color(0xFF007AFF),
                label = if (hasPin) "تغییر رمز قفل برنامه" else "قفل برنامه",
                value = if (hasPin) "فعال" else "خاموش",
                onClick = onSetupPin
            )
            if (hasPin) {
                IosSettingsDivider()
                IosSettingsSwitchRow(
                    icon = Icons.Rounded.Fingerprint,
                    badgeColor = Color(0xFF34C759),
                    label = "بازگشایی با اثر انگشت / چهره",
                    checked = biometricEnabled,
                    onCheckedChange = onBiometricChange
                )
                IosSettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosPressClickable(onClick = onRemovePin)
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(44.dp))
                    Text("حذف رمز قفل", fontFamily = Vazirmatn, fontSize = 15.5.sp, color = extra.red)
                }
            }
            IosSettingsDivider()
            IosSettingsRow(
                icon = Icons.Rounded.Palette,
                badgeColor = Color(0xFF5856D6),
                label = "پوسته برنامه",
                value = themeMode.label,
                onClick = {
                    openPicker("پوسته برنامه", ThemeMode.entries.map { it.label to (it == themeMode) }) {
                        onThemeChange(ThemeMode.entries[it])
                    }
                }
            )
        }

        Spacer(Modifier.height(18.dp))
        ReminderCard()

        Spacer(Modifier.height(18.dp))
        IosSettingsCard {
            IosSettingsRow(icon = Icons.Rounded.AccountBalanceWallet, badgeColor = Color(0xFF14A08A), label = "حسابداری") { ir.sarvak.app.ui.components.MoneyUi.accounting = true }
        }
        IosSettingsFootnote("پیامک بانک، حساب‌ها، انواع هزینه و انواع درآمد.")

        Spacer(Modifier.height(18.dp))
        CallCard()

        Spacer(Modifier.height(18.dp))
        UpdateCard()
        Spacer(Modifier.height(104.dp))
    }

    pickerTitle?.let { title ->
        Dialog(onDismissRequest = { pickerTitle = null }) {
            SarvakMenuSurface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Text(
                        text = title,
                        fontFamily = Vazirmatn,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                    pickerOptions.forEachIndexed { idx, (label, selected) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .iosPressClickable {
                                    pickerAction(idx)
                                    pickerTitle = null
                                }
                                .padding(horizontal = 18.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                fontFamily = Vazirmatn,
                                fontSize = 15.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = extra.note, modifier = Modifier.size(19.dp))
                            }
                        }
                        if (idx < pickerOptions.lastIndex) {
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 18.dp))
                        }
                    }
                }
            }
        }
    }
}

/** زنگ سر وقت و امتحان کردنش؛ اگر اعلان گوشی بسته باشد همین‌جا معلوم می‌شود. */
@Composable
private fun ReminderCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { (context.applicationContext as SarvakApp).repository.prefs }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    fun allowed() = androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    var ring by remember { mutableStateOf(prefs.ringOnTime) }
    var enabled by remember { mutableStateOf(allowed()) }
    androidx.compose.runtime.DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event -> if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) enabled = allowed() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    IosSettingsCard {
        IosSettingsSwitchRow(icon = Icons.Rounded.NotificationsActive, badgeColor = Color(0xFFFF3B30), label = "زنگ سر وقت", checked = ring, onCheckedChange = { ring = it; prefs.ringOnTime = it })
        IosSettingsDivider()
        if (enabled) IosSettingsRow(icon = Icons.Rounded.PlayArrow, badgeColor = Color(0xFF34C759), label = "امتحان یادآوری") {
            ReminderScheduler.scheduleTest(context)
            android.widget.Toast.makeText(context, "ده ثانیه‌ی دیگر خبر می‌دهد.", android.widget.Toast.LENGTH_LONG).show()
        } else IosSettingsRow(icon = Icons.Rounded.NotificationsOff, badgeColor = Color(0xFF8E8E93), label = "روشن کردن اعلان", value = "بسته است") {
            val direct = if (android.os.Build.VERSION.SDK_INT >= 26) android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            else android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}"))
            runCatching { context.startActivity(direct) }
        }
    }
    IosSettingsFootnote(
        if (!enabled) "اعلان سروک در گوشی بسته است و هیچ یادآوری‌ای نمی‌رسد. بزنید و روشنش کنید."
        else if (ring) "در زمان جلسه، اقدام یا هدف، گوشی تا ۴۵ ثانیه زنگ می‌زند. اگر گوشی بی‌صدا باشد زنگ نمی‌زند."
        else "در زمان جلسه، اقدام یا هدف فقط یک اعلان می‌آید."
    )
}

/** اعلان بعد از تماس؛ با روشن کردنش اجازه‌ها همان لحظه پرسیده می‌شوند. */
@Composable
private fun CallCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = remember { context.applicationContext as SarvakApp }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var on by remember { mutableStateOf(CallNotice.isOn(app)) }
    var refused by remember { mutableStateOf(false) }
    androidx.compose.runtime.DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) { on = CallNotice.isOn(app); if (on) refused = false }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()) {
        on = CallNotice.isOn(app)
        refused = !on
    }
    IosSettingsCard {
        IosSettingsSwitchRow(icon = Icons.Rounded.Call, badgeColor = Color(0xFF34C759), label = "اعلان بعد از تماس", checked = on, onCheckedChange = { want ->
            app.repository.prefs.callNotice = want
            on = CallNotice.isOn(app)
            refused = false
            if (want) {
                val ask = CallNotice.PERMISSIONS.toList() + if (android.os.Build.VERSION.SDK_INT >= 33) listOf(android.Manifest.permission.POST_NOTIFICATIONS) else emptyList()
                launcher.launch(ask.toTypedArray())
            }
        })
        if (refused) {
            IosSettingsDivider()
            IosSettingsRow(icon = Icons.Rounded.Lock, badgeColor = Color(0xFF8E8E93), label = "دادن اجازه در تنظیمات گوشی") {
                runCatching { context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}"))) }
            }
        }
    }
    IosSettingsFootnote(
        if (refused) "گوشی اجازه‌ی تلفن و فهرست تماس‌ها را نداد. ردیف بالا را بزنید و در بخش مجوزها هر دو را روشن کنید."
        else "بعد از تماس با کسی که در سروک دارید، اعلانی می‌آید که صفحه‌ی او را باز می‌کند. شماره‌ها از گوشی بیرون نمی‌روند."
    )
}

/** یک ردیف: بررسی، بعد دانلود، بعد نصب؛ همه از همین‌جا. */
@Composable
private fun UpdateCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event -> if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) Updater.onResume(context) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val step = Updater.step
    val name = Updater.version?.let { PersianDate.toPersianDigits(it) }.orEmpty()
    val percent = PersianDate.toPersianDigits((Updater.progress * 100).toInt().toString())
    val fresh = step >= UpdateStep.AVAILABLE
    IosSettingsCard {
        IosSettingsRow(
            icon = Icons.Rounded.SystemUpdate,
            badgeColor = if (fresh) Color(0xFF34C759) else Color(0xFF8E8E93),
            label = when (step) {
                UpdateStep.AVAILABLE, UpdateStep.DOWNLOAD_FAILED -> "دانلود و نصب نسخه $name"
                UpdateStep.DOWNLOADING -> "در حال دانلود نسخه $name"
                UpdateStep.NEEDS_PERMISSION, UpdateStep.READY -> "نصب نسخه $name"
                else -> "بررسی به‌روزرسانی"
            },
            value = when (step) {
                UpdateStep.CHECKING -> "در حال بررسی…"
                UpdateStep.LATEST -> "به‌روز است"
                UpdateStep.CHECK_FAILED, UpdateStep.DOWNLOAD_FAILED -> "دوباره بزنید"
                UpdateStep.DOWNLOADING -> "$percent٪"
                else -> null
            },
            onClick = { Updater.next(context) }
        )
        if (step == UpdateStep.DOWNLOADING) androidx.compose.material3.LinearProgressIndicator(
            progress = { Updater.progress }, color = LocalSarvakColors.current.note, trackColor = LocalSarvakColors.current.hairline,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp).height(5.dp).clip(RoundedCornerShape(99.dp))
        )
        if (step == UpdateStep.DOWNLOAD_FAILED) {
            IosSettingsDivider()
            IosSettingsRow(icon = Icons.Rounded.CloudDownload, badgeColor = Color(0xFF007AFF), label = "دانلود با مرورگر") {
                runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(UpdateChecker.downloadUrl(Updater.version.orEmpty())))) }
            }
        }
    }
    IosSettingsFootnote(
        when (step) {
            UpdateStep.AVAILABLE -> "یک بار بزنید؛ خودش دانلود می‌کند و صفحه‌ی نصب را می‌آورد. اطلاعات شما سر جایش می‌ماند."
            UpdateStep.DOWNLOADING -> "می‌توانید در برنامه بگردید؛ دانلود ادامه دارد."
            UpdateStep.NEEDS_PERMISSION -> "گوشی یک بار اجازه می‌خواهد. گزینه‌ی سروک را روشن کنید و برگردید."
            UpdateStep.READY -> "در صفحه‌ی باز شده «نصب» یا «به‌روزرسانی» را بزنید. اطلاعات شما سر جایش می‌ماند."
            UpdateStep.DOWNLOAD_FAILED -> "دانلود کامل نشد. اینترنت را بررسی کنید یا با مرورگر دانلود کنید."
            UpdateStep.CHECK_FAILED -> "به صفحه‌ی انتشار سروک وصل نشدیم. اینترنت را بررسی کنید."
            else -> "نسخه‌ی نصب‌شده: ${PersianDate.toPersianDigits(BuildConfig.VERSION_NAME)}"
        }
    )
}

@Composable
private fun IosSettingsCard(content: @Composable () -> Unit) {
    val extra = LocalSarvakColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = extra.cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun IosSettingsRow(
    icon: ImageVector,
    badgeColor: Color,
    label: String,
    value: String? = null,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (value != null) {
            Text(
                text = value,
                fontFamily = Vazirmatn,
                fontSize = 14.5.sp,
                color = extra.mutedText,
                maxLines = 1
            )
            Spacer(Modifier.width(6.dp))
        }
        RowChevron(modifier = Modifier, tint = Color(0xFFC7C7CC), size = 13.dp)
    }
}

@Composable
private fun IosSettingsSwitchRow(
    icon: ImageVector,
    badgeColor: Color,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 15.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = LocalSarvakColors.current.note))
    }
}

@Composable
private fun IosSettingsDivider() {
    val extra = LocalSarvakColors.current
    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 60.dp))
}

@Composable
private fun IosSettingsFootnote(text: String) {
    val extra = LocalSarvakColors.current
    Text(
        text = text,
        fontFamily = Vazirmatn,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = extra.mutedText,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
    )
}
