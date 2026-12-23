package ir.sarvak.app.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import ir.sarvak.app.data.repo.SarvakRepository
import ir.sarvak.app.ui.components.ContactEditorDialog
import ir.sarvak.app.ui.screens.ContactsScreen
import ir.sarvak.app.ui.screens.OverviewScreen
import ir.sarvak.app.ui.screens.SettingsScreen
import ir.sarvak.app.ui.screens.TimelineScreen
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import kotlinx.coroutines.launch

private enum class MainTab(val label: String) {
    CONTACTS("مخاطبان"),
    OVERVIEW("پیگیری‌ها"),
    SETTINGS("تنظیمات")
}

@Composable
fun SarvakMain(
    repository: SarvakRepository,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var currentTab by remember { mutableStateOf(MainTab.CONTACTS) }
    var summaries by remember { mutableStateOf<List<ContactSummary>>(emptyList()) }
    var stats by remember { mutableStateOf(OverviewStats()) }
    var overviewTab by remember { mutableStateOf("actions") }
    var overviewItems by remember { mutableStateOf<List<OverviewEntryItem>>(emptyList()) }

    var activeContactUuid by remember { mutableStateOf<String?>(null) }
    var activeContact by remember { mutableStateOf<ContactEntity?>(null) }
    var timelineEntries by remember { mutableStateOf<List<EntryEntity>>(emptyList()) }

    var showContactDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<ContactEntity?>(null) }

    var isSyncing by remember { mutableStateOf(false) }
    var settingsStatus by remember { mutableStateOf<String?>(null) }
    var isLoggedIn by remember { mutableStateOf(repository.prefs.isLoggedIn) }
    var serverUrl by remember { mutableStateOf(repository.prefs.serverUrl) }
    var user by remember { mutableStateOf(repository.prefs.userProfile()) }
    var lastSyncTime by remember { mutableLongStateOf(repository.prefs.lastSyncTime) }
    var autoSync by remember { mutableStateOf(repository.prefs.autoSync) }

    // پس از باز کردن اپ پیامک گوشی، هنگام بازگشت به سروک از کاربر تأیید ثبت سابقه گرفته می‌شود
    var pendingSmsEntryUuid by remember { mutableStateOf<String?>(null) }
    var awaitSmsReturn by remember { mutableStateOf(false) }
    var showSmsConfirmBanner by remember { mutableStateOf(false) }

    suspend fun reloadAll() {
        summaries = repository.getContactSummaries()
        stats = repository.getStats()
        overviewItems = repository.getOverviewItems(overviewTab)
        val cid = activeContactUuid
        if (cid != null) {
            activeContact = repository.getContact(cid)
            timelineEntries = repository.getEntriesForContact(cid)
        }
    }

    fun triggerSync(silent: Boolean = false) {
        if (!repository.prefs.isLoggedIn) {
            if (!silent) {
                currentTab = MainTab.SETTINGS
                settingsStatus = "برای همگام‌سازی ابری، ابتدا آدرس هاست ایران و حساب کاربری خود را وارد کنید."
            }
            return
        }
        scope.launch {
            isSyncing = true
            val res = repository.syncWithServer()
            isSyncing = false
            lastSyncTime = repository.prefs.lastSyncTime
            reloadAll()
            if (!silent || !res.ok) {
                settingsStatus = if (res.ok) {
                    "همگام‌سازی انجام شد (ارسال: ${PersianDate.toPersianDigits((res.pushedContacts + res.pushedEntries).toString())} · دریافت: ${PersianDate.toPersianDigits((res.pulledContacts + res.pulledEntries).toString())})"
                } else {
                    res.message
                }
                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun doImportPhoneContacts() {
        scope.launch {
            val count = repository.importPhoneContacts()
            reloadAll()
            val msg = if (count > 0) {
                "${PersianDate.toPersianDigits(count.toString())} مخاطب جدید از گوشی اضافه شد."
            } else {
                "همه مخاطبین گوشی از قبل در سروک ثبت شده‌اند."
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            if (count > 0 && repository.prefs.isLoggedIn && repository.prefs.autoSync) {
                triggerSync(silent = true)
            }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            doImportPhoneContacts()
        } else {
            Toast.makeText(context, "برای همگام‌سازی مخاطبین، مجوز دسترسی به مخاطبین لازم است.", Toast.LENGTH_LONG).show()
        }
    }

    fun requestImportPhoneContacts() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            doImportPhoneContacts()
        } else {
            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    // بارگذاری اولیه
    LaunchedEffect(Unit) {
        repository.seedWelcomeSampleIfEmpty()
        reloadAll()
        if (repository.prefs.isLoggedIn && repository.prefs.autoSync) {
            triggerSync(silent = true)
        }
    }

    // نمایش نوار تأیید «پیامک ارسال شد؟» پس از بازگشت از برنامه پیامک گوشی
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && awaitSmsReturn && pendingSmsEntryUuid != null) {
                awaitSmsReturn = false
                showSmsConfirmBanner = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val currentContact = activeContact
    if (activeContactUuid != null && currentContact != null) {
        BackHandler {
            activeContactUuid = null
            activeContact = null
            showSmsConfirmBanner = false
            pendingSmsEntryUuid = null
        }

        val pendingConfirmEntry = if (showSmsConfirmBanner && pendingSmsEntryUuid != null) {
            timelineEntries.firstOrNull { it.uuid == pendingSmsEntryUuid }
        } else null

        TimelineScreen(
            contact = currentContact,
            entries = timelineEntries,
            pendingSmsConfirmEntry = pendingConfirmEntry,
            onBack = {
                activeContactUuid = null
                activeContact = null
                showSmsConfirmBanner = false
                pendingSmsEntryUuid = null
            },
            onTogglePin = {
                scope.launch {
                    repository.saveContact(currentContact.copy(isPinned = !currentContact.isPinned))
                    reloadAll()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onEditContact = {
                editingContact = currentContact
                showContactDialog = true
            },
            onAddEntry = { type, content, amount, dueAt, sendSms ->
                scope.launch {
                    val now = System.currentTimeMillis()
                    val saved = repository.addOrUpdateEntry(
                        contactUuid = currentContact.uuid,
                        type = type,
                        content = content,
                        amount = amount,
                        dueAt = dueAt,
                        sentViaSms = sendSms,
                        smsStatus = if (sendSms) SmsStatus.OPENED else SmsStatus.NONE,
                        smsSentAt = if (sendSms) now else null,
                        smsPhone = if (sendSms) currentContact.phone.ifBlank { null } else null
                    )
                    reloadAll()
                    if (sendSms) {
                        val opened = PhoneUtils.openSmsComposer(context, currentContact.phone, content)
                        if (opened) {
                            pendingSmsEntryUuid = saved.uuid
                            awaitSmsReturn = true
                            showSmsConfirmBanner = false
                        }
                    }
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onUpdateEntry = { entry, newContent, newAmount ->
                scope.launch {
                    repository.addOrUpdateEntry(
                        contactUuid = entry.contactUuid,
                        type = entry.type,
                        content = newContent,
                        amount = newAmount,
                        dueAt = entry.dueAt,
                        isDone = entry.isDone,
                        sentViaSms = entry.sentViaSms,
                        smsStatus = entry.smsStatus,
                        smsSentAt = entry.smsSentAt,
                        smsPhone = entry.smsPhone,
                        existingUuid = entry.uuid,
                        existingCreatedAt = entry.createdAt
                    )
                    reloadAll()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onToggleDone = { entry ->
                scope.launch {
                    repository.toggleEntryDone(entry)
                    reloadAll()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onSendEntrySms = { entry ->
                scope.launch {
                    repository.updateSmsStatus(entry, SmsStatus.OPENED, currentContact.phone)
                    reloadAll()
                    val opened = PhoneUtils.openSmsComposer(context, currentContact.phone, entry.content)
                    if (opened) {
                        pendingSmsEntryUuid = entry.uuid
                        awaitSmsReturn = true
                        showSmsConfirmBanner = false
                    }
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onConfirmSmsStatus = { entry, status ->
                scope.launch {
                    repository.updateSmsStatus(entry, status, currentContact.phone)
                    showSmsConfirmBanner = false
                    pendingSmsEntryUuid = null
                    reloadAll()
                    Toast.makeText(
                        context,
                        if (status == SmsStatus.SENT) "سابقه ارسال پیامک ثبت شد." else "وضعیت پیامک لغو شد.",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onDeleteEntry = { entry ->
                scope.launch {
                    repository.deleteEntry(entry.uuid)
                    reloadAll()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentTab == MainTab.CONTACTS,
                        onClick = { currentTab = MainTab.CONTACTS },
                        icon = { Icon(Icons.Rounded.People, contentDescription = null) },
                        label = { Text("مخاطبان") }
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.OVERVIEW,
                        onClick = {
                            currentTab = MainTab.OVERVIEW
                            scope.launch { reloadAll() }
                        },
                        icon = { Icon(Icons.Rounded.Checklist, contentDescription = null) },
                        label = { Text("پیگیری‌ها") }
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.SETTINGS,
                        onClick = { currentTab = MainTab.SETTINGS },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text("تنظیمات") }
                    )
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentTab) {
                    MainTab.CONTACTS -> ContactsScreen(
                        summaries = summaries,
                        isSyncing = isSyncing,
                        isCloudConnected = isLoggedIn,
                        onOpenContact = { uuid ->
                            scope.launch {
                                activeContactUuid = uuid
                                activeContact = repository.getContact(uuid)
                                timelineEntries = repository.getEntriesForContact(uuid)
                            }
                        },
                        onAddContact = {
                            editingContact = null
                            showContactDialog = true
                        },
                        onImportPhoneContacts = { requestImportPhoneContacts() },
                        onSyncNow = { triggerSync(silent = false) }
                    )

                    MainTab.OVERVIEW -> OverviewScreen(
                        stats = stats,
                        activeTab = overviewTab,
                        items = overviewItems,
                        onTabChange = { tab ->
                            overviewTab = tab
                            scope.launch { overviewItems = repository.getOverviewItems(tab) }
                        },
                        onOpenContact = { uuid ->
                            scope.launch {
                                activeContactUuid = uuid
                                activeContact = repository.getContact(uuid)
                                timelineEntries = repository.getEntriesForContact(uuid)
                            }
                        },
                        onToggleDone = { entry ->
                            scope.launch {
                                repository.toggleEntryDone(entry)
                                reloadAll()
                                if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                            }
                        }
                    )

                    MainTab.SETTINGS -> SettingsScreen(
                        serverUrl = serverUrl,
                        isLoggedIn = isLoggedIn,
                        user = user,
                        lastSyncTime = lastSyncTime,
                        autoSync = autoSync,
                        themeMode = themeMode,
                        isBusy = isSyncing,
                        statusMessage = settingsStatus,
                        onTestServer = { url ->
                            scope.launch {
                                isSyncing = true
                                val res = repository.testServer(url)
                                isSyncing = false
                                settingsStatus = res.fold(
                                    onSuccess = { "اتصال به سرور با موفقیت برقرار شد!" },
                                    onFailure = { "خطا در اتصال: ${it.message}" }
                                )
                            }
                        },
                        onLogin = { url, email, pass ->
                            scope.launch {
                                isSyncing = true
                                val res = repository.login(url, email, pass)
                                isSyncing = false
                                res.fold(
                                    onSuccess = { auth ->
                                        serverUrl = repository.prefs.serverUrl
                                        user = auth.user
                                        isLoggedIn = true
                                        settingsStatus = "ورود موفق! همگام‌سازی شروع شد..."
                                        triggerSync(silent = false)
                                    },
                                    onFailure = {
                                        settingsStatus = "خطا در ورود: ${it.message}"
                                    }
                                )
                            }
                        },
                        onRegister = { url, name, email, pass ->
                            scope.launch {
                                isSyncing = true
                                val res = repository.register(url, name, email, pass)
                                isSyncing = false
                                res.fold(
                                    onSuccess = { auth ->
                                        serverUrl = repository.prefs.serverUrl
                                        user = auth.user
                                        isLoggedIn = true
                                        settingsStatus = "حساب کاربری ساخته شد! همگام‌سازی شروع شد..."
                                        triggerSync(silent = false)
                                    },
                                    onFailure = {
                                        settingsStatus = "خطا در ساخت حساب: ${it.message}"
                                    }
                                )
                            }
                        },
                        onLogout = {
                            scope.launch {
                                repository.logout()
                                isLoggedIn = false
                                user = UserProfile()
                                settingsStatus = "از حساب خارج شدید. اطلاعات گوشی شما همچنان محفوظ است."
                            }
                        },
                        onSyncNow = { triggerSync(silent = false) },
                        onAutoSyncChange = { enabled ->
                            repository.prefs.autoSync = enabled
                            autoSync = enabled
                        },
                        onImportPhoneContacts = { requestImportPhoneContacts() },
                        onThemeChange = onThemeChange,
                        onExportBackup = {
                            scope.launch {
                                val json = repository.exportJsonBackup()
                                PhoneUtils.shareText(context, json)
                            }
                        }
                    )
                }
            }
        }
    }

    if (showContactDialog) {
        ContactEditorDialog(
            existing = editingContact,
            onDismiss = { showContactDialog = false },
            onSave = { name, phone, company, tags, summary ->
                scope.launch {
                    val base = editingContact
                    val saved = if (base != null) {
                        repository.saveContact(
                            base.copy(
                                name = name,
                                phone = phone,
                                company = company,
                                tags = tags,
                                summaryNote = summary
                            )
                        )
                    } else {
                        repository.saveContact(
                            ContactEntity(
                                name = name,
                                phone = phone,
                                company = company,
                                tags = tags,
                                summaryNote = summary,
                                avatarColor = kotlin.math.abs(name.hashCode()) % 7
                            )
                        )
                    }
                    showContactDialog = false
                    reloadAll()
                    if (base == null) {
                        activeContactUuid = saved.uuid
                        activeContact = saved
                        timelineEntries = repository.getEntriesForContact(saved.uuid)
                    }
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onDelete = editingContact?.let { target ->
                {
                    scope.launch {
                        repository.deleteContact(target.uuid)
                        showContactDialog = false
                        activeContactUuid = null
                        activeContact = null
                        reloadAll()
                        if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                    }
                }
            }
        )
    }
}
