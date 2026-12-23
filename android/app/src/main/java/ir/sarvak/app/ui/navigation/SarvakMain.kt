package ir.sarvak.app.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import ir.sarvak.app.data.repo.SarvakRepository
import ir.sarvak.app.ui.components.ContactEditorSheet
import ir.sarvak.app.ui.components.NotesImportSheet
import ir.sarvak.app.ui.screens.ContactsScreen
import ir.sarvak.app.ui.screens.OverviewScreen
import ir.sarvak.app.ui.screens.SettingsScreen
import ir.sarvak.app.ui.screens.TimelineScreen
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.VoiceRecorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs

private enum class MainTab { CONTACTS, OVERVIEW, SETTINGS }

@Composable
fun SarvakMain(
    repository: SarvakRepository,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboard = LocalSoftwareKeyboardController.current
    val extra = LocalSarvakColors.current

    var currentTab by remember { mutableStateOf(MainTab.CONTACTS) }
    var summaries by remember { mutableStateOf<List<ContactSummary>>(emptyList()) }
    var stats by remember { mutableStateOf(OverviewStats()) }
    var overviewTab by remember { mutableStateOf("actions") }
    var overviewItems by remember { mutableStateOf<List<OverviewEntryItem>>(emptyList()) }

    var activeContactUuid by remember { mutableStateOf<String?>(null) }
    var activeContact by remember { mutableStateOf<ContactEntity?>(null) }
    var lastDisplayedContact by remember { mutableStateOf<ContactEntity?>(null) }
    var timelineEntries by remember { mutableStateOf<List<EntryEntity>>(emptyList()) }

    var showContactSheet by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<ContactEntity?>(null) }
    var showAppleImportSheet by remember { mutableStateOf(false) }

    var isSyncing by remember { mutableStateOf(false) }
    var settingsStatus by remember { mutableStateOf<String?>(null) }
    var isLoggedIn by remember { mutableStateOf(repository.prefs.isLoggedIn) }
    var serverUrl by remember { mutableStateOf(repository.prefs.serverUrl) }
    var user by remember { mutableStateOf(repository.prefs.userProfile()) }
    var lastSyncTime by remember { mutableLongStateOf(repository.prefs.lastSyncTime) }
    var autoSync by remember { mutableStateOf(repository.prefs.autoSync) }

    // تأیید ثبت سابقه پیامک
    var pendingSmsEntryUuid by remember { mutableStateOf<String?>(null) }
    var awaitSmsReturn by remember { mutableStateOf(false) }
    var showSmsConfirmBanner by remember { mutableStateOf(false) }

    // ضبط ویس
    val voiceRecorder = remember { VoiceRecorder(context) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    // فایل موقت دوربین
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose { voiceRecorder.stopAndDiscard() }
    }

    LaunchedEffect(isRecordingVoice) {
        recordingSeconds = 0
        while (isRecordingVoice) {
            delay(1000)
            recordingSeconds++
        }
    }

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
                    "همگام‌سازی انجام شد (ارسال: ${PersianDate.toPersianDigits((res.pushedContacts + res.pushedEntries).toString())} · دریافت: ${PersianDate.toPersianDigits((res.pulledContacts + res.pulledEntries).toString())} · رسانه: ${PersianDate.toPersianDigits(res.uploadedMedia.toString())})"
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

    val contactsPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) doImportPhoneContacts()
        else Toast.makeText(context, "برای همگام‌سازی مخاطبین، مجوز دسترسی لازم است.", Toast.LENGTH_LONG).show()
    }

    fun requestImportPhoneContacts() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            doImportPhoneContacts()
        } else {
            contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    // انتخاب عکس از گالری (Android Photo Picker — بدون نیاز به مجوز حافظه)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val cid = activeContactUuid ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = MediaUtils.saveCompressedImage(context, uri)
            if (saved != null) {
                val (mUuid, file) = saved
                repository.addOrUpdateEntry(
                    contactUuid = cid,
                    type = EntryType.NOTE,
                    content = "تصویر پیوست‌شده",
                    mediaType = "image",
                    mediaUuid = mUuid,
                    mediaLocalPath = file.absolutePath,
                    mediaName = file.name
                )
                reloadAll()
                if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
            } else {
                Toast.makeText(context, "خطا در ذخیره تصویر.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // دوربین
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        val cid = activeContactUuid
        val uri = pendingCameraUri
        val tempFile = pendingCameraFile
        pendingCameraUri = null
        pendingCameraFile = null
        if (!ok || cid == null || uri == null) {
            tempFile?.delete()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val saved = MediaUtils.saveCompressedImage(context, uri)
            tempFile?.delete()
            if (saved != null) {
                val (mUuid, file) = saved
                repository.addOrUpdateEntry(
                    contactUuid = cid,
                    type = EntryType.NOTE,
                    content = "عکس گرفته‌شده با دوربین",
                    mediaType = "image",
                    mediaUuid = mUuid,
                    mediaLocalPath = file.absolutePath,
                    mediaName = file.name
                )
                reloadAll()
                if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
            }
        }
    }

    fun launchCameraNow() {
        val (uri, file) = MediaUtils.createCameraOutputUri(context)
        pendingCameraUri = uri
        pendingCameraFile = file
        cameraLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCameraNow()
        else Toast.makeText(context, "برای عکاسی، مجوز دوربین لازم است.", Toast.LENGTH_SHORT).show()
    }

    fun requestCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraNow()
        } else {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // مجوز میکروفون و شروع ضبط ویس
    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (voiceRecorder.start()) isRecordingVoice = true
            else Toast.makeText(context, "امکان شروع ضبط صدا وجود ندارد.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "برای ضبط ویس، مجوز میکروفون لازم است.", Toast.LENGTH_SHORT).show()
        }
    }

    fun startVoice() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            if (voiceRecorder.start()) isRecordingVoice = true
            else Toast.makeText(context, "امکان شروع ضبط صدا وجود ندارد.", Toast.LENGTH_SHORT).show()
        } else {
            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // انتخاب فایل ZIP / HTML / TXT یادداشت‌های اپل
    val appleFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val res = repository.importAppleNotesFromUri(uri)
            showAppleImportSheet = false
            reloadAll()
            activeContactUuid = res.contactUuid
            activeContact = repository.getContact(res.contactUuid)
            timelineEntries = repository.getEntriesForContact(res.contactUuid)
            Toast.makeText(
                context,
                "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت و ${PersianDate.toPersianDigits(res.importedMedia.toString())} رسانه ایمپورت شد.",
                Toast.LENGTH_LONG
            ).show()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
        }
    }

    // انتخاب فایل ZIP / JSON / HTML / TXT یادداشت‌های Google Keep (Takeout)
    val googleKeepFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val res = repository.importGoogleKeepFromUri(uri)
            showAppleImportSheet = false
            reloadAll()
            activeContactUuid = res.contactUuid
            activeContact = repository.getContact(res.contactUuid)
            timelineEntries = repository.getEntriesForContact(res.contactUuid)
            Toast.makeText(
                context,
                "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت و ${PersianDate.toPersianDigits(res.importedMedia.toString())} رسانه از گوگل کیپ ایمپورت شد.",
                Toast.LENGTH_LONG
            ).show()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
        }
    }

    LaunchedEffect(Unit) {
        repository.seedWelcomeSampleIfEmpty()
        reloadAll()
        if (repository.prefs.isLoggedIn && repository.prefs.autoSync) {
            triggerSync(silent = true)
        }
    }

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

    val isShowingTimeline = activeContactUuid != null && activeContact != null
    LaunchedEffect(activeContact) {
        if (activeContact != null) {
            lastDisplayedContact = activeContact
        }
    }

    fun closeTimeline() {
        keyboard?.hide()
        voiceRecorder.stopAndDiscard()
        isRecordingVoice = false
        activeContactUuid = null
        activeContact = null
        showSmsConfirmBanner = false
        pendingSmsEntryUuid = null
    }

    if (isShowingTimeline) {
        BackHandler { closeTimeline() }
    }

    // نگه داشتن صفحه اصلی در لایه زیرین و باز/بسته کردن تایم‌لاین با AnimatedVisibility بدون فریز و بدون Recompose دوگانه
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = extra.groupedBg,
            bottomBar = {
                androidx.compose.foundation.layout.Column {
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                    NavigationBar(containerColor = extra.cardBg) {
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
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                    label = "tabFade"
                ) { tab ->
                    when (tab) {
                        MainTab.CONTACTS -> ContactsScreen(
                            summaries = summaries,
                            stats = stats,
                            isSyncing = isSyncing,
                            isCloudConnected = isLoggedIn,
                            onOpenContact = { uuid ->
                                scope.launch {
                                    val loaded = repository.getContact(uuid)
                                    val loadedEntries = repository.getEntriesForContact(uuid)
                                    timelineEntries = loadedEntries
                                    activeContact = loaded
                                    activeContactUuid = uuid
                                }
                            },
                            onAddContact = {
                                editingContact = null
                                showContactSheet = true
                            },
                            onImportPhoneContacts = { requestImportPhoneContacts() },
                            onOpenAppleImport = { showAppleImportSheet = true },
                            onSyncNow = { triggerSync(silent = false) }
                        )

                        MainTab.OVERVIEW -> OverviewScreen(
                            stats = stats,
                            activeTab = overviewTab,
                            items = overviewItems,
                            onTabChange = { t ->
                                overviewTab = t
                                scope.launch { overviewItems = repository.getOverviewItems(t) }
                            },
                            onOpenContact = { uuid ->
                                scope.launch {
                                    val loaded = repository.getContact(uuid)
                                    val loadedEntries = repository.getEntriesForContact(uuid)
                                    timelineEntries = loadedEntries
                                    activeContact = loaded
                                    activeContactUuid = uuid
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
                                        onFailure = { settingsStatus = "خطا در ورود: ${it.message}" }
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
                                            settingsStatus = "حساب کاربری ساخته شد!"
                                            triggerSync(silent = false)
                                        },
                                        onFailure = { settingsStatus = "خطا در ساخت حساب: ${it.message}" }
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
                            onOpenAppleImport = { showAppleImportSheet = true },
                            onThemeChange = onThemeChange,
                            onExportBackup = {
                                scope.launch {
                                    PhoneUtils.shareText(context, repository.exportJsonBackup())
                                }
                            }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isShowingTimeline,
            enter = slideInHorizontally(tween(230, easing = FastOutSlowInEasing)) { -it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -it } + fadeOut(tween(160))
        ) {
            val currentContact = activeContact ?: lastDisplayedContact ?: return@AnimatedVisibility
            val pendingConfirmEntry = if (showSmsConfirmBanner && pendingSmsEntryUuid != null) {
                timelineEntries.firstOrNull { it.uuid == pendingSmsEntryUuid }
            } else null

            TimelineScreen(
                contact = currentContact,
                entries = timelineEntries,
                pendingSmsConfirmEntry = pendingConfirmEntry,
                isRecordingVoice = isRecordingVoice,
                recordingSeconds = recordingSeconds,
                onBack = { closeTimeline() },
                onTogglePin = {
                    scope.launch {
                        repository.saveContact(currentContact.copy(isPinned = !currentContact.isPinned))
                        reloadAll()
                        if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                    }
                },
                onEditContact = {
                    editingContact = currentContact
                    showContactSheet = true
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
                            mediaType = entry.mediaType,
                            mediaUuid = entry.mediaUuid,
                            mediaLocalPath = entry.mediaLocalPath,
                            mediaName = entry.mediaName,
                            mediaDurationMs = entry.mediaDurationMs,
                            mediaUploaded = entry.mediaUploaded,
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
                        if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                    }
                },
                onDeleteEntry = { entry ->
                    scope.launch {
                        repository.deleteEntry(entry.uuid)
                        reloadAll()
                        if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                    }
                },
                onPickGallery = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onCaptureCamera = { requestCamera() },
                onStartVoiceRecord = { startVoice() },
                onStopVoiceAndSave = {
                    isRecordingVoice = false
                    val rec = voiceRecorder.stopAndSave()
                    if (rec != null) {
                        val (mUuid, file, durationMs) = rec
                        scope.launch {
                            repository.addOrUpdateEntry(
                                contactUuid = currentContact.uuid,
                                type = EntryType.NOTE,
                                content = "یادداشت صوتی",
                                mediaType = "audio",
                                mediaUuid = mUuid,
                                mediaLocalPath = file.absolutePath,
                                mediaName = file.name,
                                mediaDurationMs = durationMs
                            )
                            reloadAll()
                            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                        }
                    }
                },
                onCancelVoiceRecord = {
                    isRecordingVoice = false
                    voiceRecorder.stopAndDiscard()
                }
            )
        }
    }

    if (showContactSheet) {
        ContactEditorSheet(
            existing = editingContact,
            onDismiss = { showContactSheet = false },
            onSave = { name, phone, company, tags, summary ->
                scope.launch {
                    val base = editingContact
                    val saved = if (base != null) {
                        repository.saveContact(base.copy(name = name, phone = phone, company = company, tags = tags, summaryNote = summary))
                    } else {
                        repository.saveContact(
                            ContactEntity(name = name, phone = phone, company = company, tags = tags, summaryNote = summary, avatarColor = abs(name.hashCode()) % 7)
                        )
                    }
                    showContactSheet = false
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
                        showContactSheet = false
                        activeContactUuid = null
                        activeContact = null
                        reloadAll()
                        if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                    }
                }
            }
        )
    }

    if (showAppleImportSheet) {
        NotesImportSheet(
            onDismiss = { showAppleImportSheet = false },
            onPickAppleFile = {
                appleFileLauncher.launch(arrayOf("application/zip", "text/html", "text/plain", "*/*"))
            },
            onImportAppleText = { text ->
                scope.launch {
                    val res = repository.importAppleNotesFromText(text)
                    showAppleImportSheet = false
                    reloadAll()
                    val loaded = repository.getContact(res.contactUuid)
                    timelineEntries = repository.getEntriesForContact(res.contactUuid)
                    activeContact = loaded
                    activeContactUuid = res.contactUuid
                    Toast.makeText(
                        context,
                        "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت از اپل ایمپورت شد.",
                        Toast.LENGTH_LONG
                    ).show()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            },
            onPickGoogleKeepFile = {
                googleKeepFileLauncher.launch(arrayOf("application/zip", "application/json", "text/html", "text/plain", "*/*"))
            },
            onImportGoogleKeepText = { text ->
                scope.launch {
                    val res = repository.importGoogleKeepFromText(text)
                    showAppleImportSheet = false
                    reloadAll()
                    val loaded = repository.getContact(res.contactUuid)
                    timelineEntries = repository.getEntriesForContact(res.contactUuid)
                    activeContact = loaded
                    activeContactUuid = res.contactUuid
                    Toast.makeText(
                        context,
                        "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت از گوگل کیپ ایمپورت شد.",
                        Toast.LENGTH_LONG
                    ).show()
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            }
        )
    }
}
