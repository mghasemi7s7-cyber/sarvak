package ir.sarvak.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.CheckedSortMode
import ir.sarvak.app.data.model.CloudProvider
import ir.sarvak.app.data.model.MathResultsMode
import ir.sarvak.app.data.model.NoteStartStyle
import ir.sarvak.app.data.model.NoteTextSize
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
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
    var urlInput by remember(serverUrl) { mutableStateOf(serverUrl) }
    var supaUrlInput by remember(supabaseUrl) { mutableStateOf(supabaseUrl) }
    var supaKeyInput by remember(supabaseAnonKey) { mutableStateOf(supabaseAnonKey) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passInput by remember { mutableStateOf("") }

    val activeUrlLabel = if (cloudProvider == CloudProvider.SUPABASE) supabaseUrl else serverUrl

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.groupedBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("تنظیمات", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(horizontal = 4.dp))

        // بخش ۱: نمایش و رفتار یادداشت‌ها (دقیقاً مطابق تنظیمات Apple Notes)
        SectionCaption("ویرایشگر و یادداشت‌ها")
        AppleSettingsGroup {
            Text("مرتب‌سازی یادداشت‌ها بر اساس", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NotesSortOrder.entries) { order ->
                    FilterChip(
                        selected = sortOrder == order,
                        onClick = { onSortOrderChange(order) },
                        label = { Text(order.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            GroupDivider()
            Text("شروع یادداشت جدید با", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NoteStartStyle.entries) { st ->
                    FilterChip(
                        selected = noteStartStyle == st,
                        onClick = { onNoteStartStyleChange(st) },
                        label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            GroupDivider()
            Text("مرتب‌سازی موارد تیک‌خورده", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CheckedSortMode.entries.forEach { m ->
                    FilterChip(
                        selected = checkedSortMode == m,
                        onClick = { onCheckedSortModeChange(m) },
                        label = { Text(m.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            GroupDivider()
            Text("نتایج ریاضی (Math Results)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(MathResultsMode.entries) { m ->
                    FilterChip(
                        selected = mathResultsMode == m,
                        onClick = { onMathResultsModeChange(m) },
                        label = { Text(m.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            GroupDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ذخیره خودکار (Auto Save)", style = MaterialTheme.typography.titleSmall)
                    Text("ذخیره پیوسته هنگام تایپ در یادداشت", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                }
                Switch(checked = autoSaveNotes, onCheckedChange = onAutoSaveChange)
            }
        }

        // بخش ۲: ظاهر و اندازه متن
        SectionCaption("ظاهر و خوانایی")
        AppleSettingsGroup {
            Text("پوسته (Appearance)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeChange(mode) },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            GroupDivider()
            Text("اندازه متن یادداشت‌ها", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NoteTextSize.entries.forEach { sz ->
                    FilterChip(
                        selected = noteTextSize == sz,
                        onClick = { onNoteTextSizeChange(sz) },
                        label = { Text(sz.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // بخش ۳: ایمپورت از Apple Notes و Google Keep
        SectionCaption("انتقال یادداشت‌ها")
        AppleSettingsGroup {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = extra.note)
                Column {
                    Text("ایمپورت یادداشت‌ها (اپل / گوگل کیپ)", style = MaterialTheme.typography.titleSmall)
                    Text("انتقال از privacy.apple.com یا takeout.google.com", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                }
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onOpenAppleImport,
                colors = ButtonDefaults.buttonColors(containerColor = extra.note),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("باز کردن ابزار ایمپورت (اپل و گوگل)")
            }
        }

        // بخش ۴: همگام‌سازی ابری (Supabase رایگان / هاست PHP ایران)
        SectionCaption("فضای ابری و همگام‌سازی")
        AppleSettingsGroup {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (isLoggedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = if (isLoggedIn) extra.feedback else extra.mutedText
                )
                Column {
                    Text(
                        text = if (cloudProvider == CloudProvider.SUPABASE) "کلود رایگان (Supabase)" else "هاست اشتراکی ایران (PHP)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = if (isLoggedIn) "متصل به $activeUrlLabel" else "هنوز متصل نشده‌اید",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLoggedIn) extra.feedback else extra.mutedText
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CloudProvider.entries.forEach { provider ->
                    FilterChip(
                        selected = cloudProvider == provider,
                        onClick = { onCloudProviderChange(provider) },
                        label = { Text(provider.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            if (statusMessage != null) {
                Spacer(Modifier.height(8.dp))
                Surface(color = extra.noteSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(statusMessage, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            if (isLoggedIn) {
                Text("${user.name} (${user.email})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                if (lastSyncTime > 0) {
                    Text("آخرین همگام‌سازی: ${PersianDate.formatDateTime(lastSyncTime)}", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("همگام‌سازی خودکار (شامل ویس و عکس)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = autoSync, onCheckedChange = onAutoSyncChange)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onSyncNow, enabled = !isBusy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("همگام‌سازی الان")
                    }
                    OutlinedButton(onClick = onLogout, colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.red), shape = RoundedCornerShape(14.dp)) {
                        Text("خروج")
                    }
                }
            } else if (cloudProvider == CloudProvider.SUPABASE) {
                Surface(
                    color = extra.noteSoft.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("راه‌اندازی رایگان در ۲ دقیقه (بدون کارت بانکی):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("۱) در supabase.com یک پروژه رایگان بسازید.", style = MaterialTheme.typography.labelSmall)
                        Text("۲) کد SQL زیر را کپی کرده و در SQL Editor سوپابیس Run کنید.", style = MaterialTheme.typography.labelSmall)
                        Text("۳) Project URL و کلید anon/publishable را وارد کنید.", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onCopySupabaseSql, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("کپی کد SQL", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = onShareSupabaseSql, shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ارسال", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = supaUrlInput,
                    onValueChange = { supaUrlInput = it },
                    label = { Text("Supabase Project URL") },
                    placeholder = { Text("https://xxxxx.supabase.co") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = supaKeyInput,
                    onValueChange = { supaKeyInput = it },
                    label = { Text("Anon / Publishable Key") },
                    placeholder = { Text("eyJ... یا sb_publishable_...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = { onTestSupabase(supaUrlInput, supaKeyInput) },
                    enabled = !isBusy && supaUrlInput.isNotBlank() && supaKeyInput.isNotBlank()
                ) { Text("تست اتصال به Supabase", color = extra.note) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isRegisterMode, onClick = { isRegisterMode = false }, label = { Text("ورود") })
                    FilterChip(selected = isRegisterMode, onClick = { isRegisterMode = true }, label = { Text("ساخت حساب") })
                }
                Spacer(Modifier.height(6.dp))
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("نام نمایشی") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                }
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("ایمیل") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = passInput,
                    onValueChange = { passInput = it },
                    label = { Text("رمز عبور (حداقل ۶ کاراکتر)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (isRegisterMode) onRegisterSupabase(supaUrlInput, supaKeyInput, nameInput, emailInput, passInput)
                        else onLoginSupabase(supaUrlInput, supaKeyInput, emailInput, passInput)
                    },
                    enabled = !isBusy && supaUrlInput.isNotBlank() && supaKeyInput.isNotBlank() && emailInput.isNotBlank() && passInput.length >= 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (isRegisterMode) "ساخت حساب و اتصال به کلود" else "ورود و همگام‌سازی ابری")
                }
            } else {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("آدرس سایت / ساب‌دامین سروک") },
                    placeholder = { Text("https://notes.yourdomain.ir") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { onTestServer(urlInput) }, enabled = !isBusy && urlInput.isNotBlank()) {
                    Text("تست اتصال به سرور", color = extra.note)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isRegisterMode, onClick = { isRegisterMode = false }, label = { Text("ورود") })
                    FilterChip(selected = isRegisterMode, onClick = { isRegisterMode = true }, label = { Text("ساخت حساب") })
                }
                Spacer(Modifier.height(6.dp))
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("نام نمایشی") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                }
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("ایمیل") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = passInput,
                    onValueChange = { passInput = it },
                    label = { Text("رمز عبور") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (isRegisterMode) onRegister(urlInput, nameInput, emailInput, passInput)
                        else onLogin(urlInput, emailInput, passInput)
                    },
                    enabled = !isBusy && urlInput.isNotBlank() && emailInput.isNotBlank() && passInput.length >= 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRegisterMode) "ساخت حساب و اتصال" else "ورود و همگام‌سازی")
                }
            }
        }

        // بخش ۵: قفل یادداشت‌ها و امنیت
        SectionCaption("امنیت و حریم خصوصی")
        AppleSettingsGroup {
            Text("قفل یادداشت‌ها (PIN و بیومتریک)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (hasPin) "رمز ۴ رقمی فعال است." else "برای قفل کردن یادداشت‌های خصوصی، یک رمز ۴ رقمی تعیین کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSetupPin, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Text(if (hasPin) "تغییر رمز ۴ رقمی" else "تعیین رمز ۴ رقمی")
                }
                if (hasPin) {
                    OutlinedButton(onClick = onRemovePin, colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.red), shape = RoundedCornerShape(14.dp)) {
                        Text("حذف رمز")
                    }
                }
            }
            if (hasPin) {
                GroupDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("بازگشایی با اثر انگشت / چهره", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = biometricEnabled, onCheckedChange = onBiometricChange)
                }
            }
        }

        // بخش ۶: مخاطبین و پشتیبان‌گیری
        SectionCaption("پشتیبان‌گیری و حافظه")
        AppleSettingsGroup {
            OutlinedButton(onClick = onImportPhoneContacts, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Contacts, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("همگام‌سازی مخاطبین گوشی")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onExportBackup, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("خروجی بکاپ JSON")
            }
        }

        AppleSettingsGroup {
            Text("سروک نسخه ۵.۶.۰ (iOS 26 Liquid Glass)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "طراحی دقیق شیشه‌ای iOS 26، فیزیک فنری Cupertino با Swipe-Back تعاملی، منوی Haptic Touch (Peek & Pop)، ویرایشگر WYSIWYG دوزبانه (فارسی RTL + انگلیسی LTR) با Math Notes، اندیکاتور لغزنده Aa، کشیدن رو به پایین برای نمایش تاریخ، انتخاب چندتایی و همگام‌سازی ابری Supabase.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )
        }
        Spacer(Modifier.height(92.dp))
    }
}

@Composable
private fun SectionCaption(text: String) {
    val extra = LocalSarvakColors.current
    Text(
        text = text,
        fontFamily = Vazirmatn,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = extra.mutedText,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@Composable
private fun GroupDivider() {
    val extra = LocalSarvakColors.current
    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 10.dp))
}

@Composable
private fun AppleSettingsGroup(content: @Composable () -> Unit) {
    val extra = LocalSarvakColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extra.cardBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}
