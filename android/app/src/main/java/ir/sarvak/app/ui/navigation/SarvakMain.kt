package ir.sarvak.app.ui.navigation

import ir.sarvak.app.util.SmsText
import ir.sarvak.app.ui.components.SmsUi
import ir.sarvak.app.ui.components.SmsHost
import ir.sarvak.app.util.ActionLane
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.ui.components.GlassHost
import androidx.compose.runtime.key
import ir.sarvak.app.ui.components.SyncProgressOverlay
import ir.sarvak.app.ui.screens.OnboardingStep
import ir.sarvak.app.ui.screens.OnboardingScreen
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.window.Popup
import ir.sarvak.app.ui.components.UndoBar
import ir.sarvak.app.ui.components.ConfirmDeleteDialog
import ir.sarvak.app.ui.components.NotesGlyphs
import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.sarvak.app.data.model.CloudProvider
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.NotesViewMode
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import ir.sarvak.app.data.repo.SarvakRepository
import ir.sarvak.app.ui.components.CloudSignInSheet
import ir.sarvak.app.ui.components.ContactEditorSheet
import ir.sarvak.app.ui.components.CupertinoParallaxOverlay
import ir.sarvak.app.ui.components.LiquidGlassBackdrop
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.NotesImportSheet
import ir.sarvak.app.ui.components.PermissionSettingsDialog
import ir.sarvak.app.ui.components.PinLockSheet
import ir.sarvak.app.ui.components.PinSheetMode
import ir.sarvak.app.ui.components.canUseBiometric
import ir.sarvak.app.ui.components.galleryReadPermission
import ir.sarvak.app.ui.components.launchBiometricPrompt
import ir.sarvak.app.ui.components.openAppSettings
import ir.sarvak.app.ui.screens.ContactsScreen
import ir.sarvak.app.ui.screens.NoteEditorScreen
import ir.sarvak.app.ui.screens.NotesBrowserScreen
import ir.sarvak.app.ui.screens.OverviewScreen
import ir.sarvak.app.ui.screens.SettingsScreen
import ir.sarvak.app.ui.screens.TimelineScreen
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.BalanceCalculator
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.ui.components.onAccent
import ir.sarvak.app.util.ChatChannel
import ir.sarvak.app.util.ChatLauncher
import ir.sarvak.app.ui.components.MeetingDraft
import ir.sarvak.app.ui.components.MeetingCard
import ir.sarvak.app.ui.components.ActionForm
import ir.sarvak.app.ui.components.ActionPlan
import ir.sarvak.app.ui.components.ActionCard
import ir.sarvak.app.ui.components.MoneyHost
import ir.sarvak.app.util.ActionLanes
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.PersonLock
import ir.sarvak.app.util.SendSound
import ir.sarvak.app.util.Outcome
import ir.sarvak.app.util.OutcomeKind
import ir.sarvak.app.ui.components.GlassCards
import ir.sarvak.app.ui.components.Landing
import ir.sarvak.app.ui.components.OutcomeCard
import ir.sarvak.app.util.hidden
import ir.sarvak.app.util.isLocked
import ir.sarvak.app.ui.components.LockedCover
import ir.sarvak.app.util.NoteScope
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.ReminderScheduler
import ir.sarvak.app.util.VoiceRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.abs

private enum class MainTab(val label: String, val icon: ImageVector) {
    CONTACTS("آدم‌ها", NotesGlyphs.People),
    NOTES("یادداشت‌ها", NotesGlyphs.Note),
    OVERVIEW("پیگیری‌ها", NotesGlyphs.CheckList),
    SETTINGS("تنظیمات", Icons.Rounded.Settings)
}

/** جلسه‌ای که از صفحه‌ی «جلسه‌ها» ساخته یا باز می‌شود. */
private data class MeetingForm(val entry: EntryEntity?, val dayStart: Long?)

/** بعد از این مدت دور بودن از برنامه، گفتگوی قفل دوباره رمز می‌خواهد. */
internal var relockAfterMs = 60_000L

/** کارت ثبت اول سر جایش می‌نشیند، بعد کارت پیامک باز می‌شود. */
private const val SETTLE_MS = 650L

@Composable
fun SarvakMain(
    repository: SarvakRepository,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    openEntryUuid: String? = null,
    onEntryOpened: () -> Unit = {},
    openContactUuid: String? = null,
    onContactOpened: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboard = LocalSoftwareKeyboardController.current
    val extra = LocalSarvakColors.current

    var currentTab by remember { mutableStateOf(MainTab.CONTACTS) }
    var notesSelectionMode by remember { mutableStateOf(false) }
    var peopleSelecting by remember { mutableStateOf(false) }
    var meetingForm by remember { mutableStateOf<MeetingForm?>(null) }
    var actionForm by remember { mutableStateOf<ActionForm?>(null) }
    var outcomeFor by remember { mutableStateOf<EntryEntity?>(null) }
    var summaries by remember { mutableStateOf<List<ContactSummary>>(emptyList()) }
    var personTexts by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var allNotes by remember { mutableStateOf<List<NoteWithMeta>>(emptyList()) }
    var deletedNotes by remember { mutableStateOf<List<NoteWithMeta>>(emptyList()) }
    var folders by remember { mutableStateOf<List<FolderEntity>>(emptyList()) }
    var syncProgress by remember { mutableStateOf<Pair<Float, String>?>(null) }
    var onboarding by remember {
        mutableStateOf(if (!repository.prefs.onboardingDone && !repository.prefs.isLoggedIn) OnboardingStep.PHONE else null)
    }
    var overviewItems by remember { mutableStateOf<List<OverviewEntryItem>>(emptyList()) }

    var viewMode by remember { mutableStateOf(repository.prefs.notesViewMode) }
    var sortOrder by remember { mutableStateOf(repository.prefs.notesSortOrder) }
    var noteStartStyle by remember { mutableStateOf(repository.prefs.noteStartStyle) }
    var checkedSortMode by remember { mutableStateOf(repository.prefs.checkedSortMode) }
    var mathResultsMode by remember { mutableStateOf(repository.prefs.mathResultsMode) }
    var noteTextSize by remember { mutableStateOf(repository.prefs.noteTextSize) }
    var autoSaveNotes by remember { mutableStateOf(repository.prefs.autoSaveNotes) }
    var customCategories by remember { mutableStateOf(repository.prefs.customContactCategories) }
    var hasPin by remember { mutableStateOf(repository.prefs.hasPin) }
    var biometricEnabled by remember { mutableStateOf(repository.prefs.biometricEnabled) }
    var notesListOpen by remember { mutableStateOf(false) }
    var timelineProgress by remember { mutableFloatStateOf(0f) }
    var editorProgress by remember { mutableFloatStateOf(0f) }

    // صفحات بازشده (Timeline یا NoteEditor)
    var activeContactUuid by remember { mutableStateOf<String?>(null) }
    var activeContact by remember { mutableStateOf<ContactEntity?>(null) }
    var lastDisplayedContact by remember { mutableStateOf<ContactEntity?>(null) }
    var timelineEntries by remember { mutableStateOf<List<EntryEntity>>(emptyList()) }

    var activeNote by remember { mutableStateOf<EntryEntity?>(null) }
    var lastDisplayedNote by remember { mutableStateOf<EntryEntity?>(null) }
    var activeNotePhone by remember { mutableStateOf("") }

    // شیت‌ها و دیالوگ‌ها
    var showContactSheet by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<ContactEntity?>(null) }
    var showImportSheet by remember { mutableStateOf(false) }
    var showCloudSheet by remember { mutableStateOf(false) }
    var permDialogKind by remember { mutableStateOf<String?>(null) } // "mic" | "gallery" | "camera"

    // وضعیت قفل یادداشت‌ها
    var showPinSheet by remember { mutableStateOf(false) }
    var pinMode by remember { mutableStateOf(PinSheetMode.UNLOCK) }
    // فردِ قفل‌شده اگر باز بماند و برنامه مدتی کنار برود، دوباره پوشیده می‌شود
    var personCovered by remember { mutableStateOf(false) }
    var leftAt by remember { mutableLongStateOf(0L) }
    var pendingLockAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinSheetTitle by remember { mutableStateOf("یادداشت قفل‌شده") }

    // حذف‌ها: مخاطب با تأیید، و همه‌چیز با امکان واگرد
    var contactPendingDelete by remember { mutableStateOf<Pair<ContactEntity, Int>?>(null) }
    var undo by remember { mutableStateOf<Pair<String, suspend () -> Unit>?>(null) }

    // سرور / همگام‌سازی ابری
    var cloudProvider by remember { mutableStateOf(repository.prefs.cloudProvider) }
    var isSyncing by remember { mutableStateOf(false) }
    var settingsStatus by remember { mutableStateOf<String?>(null) }
    var isLoggedIn by remember { mutableStateOf(repository.prefs.isLoggedIn) }
    var serverUrl by remember { mutableStateOf(repository.prefs.serverUrl) }
    var supabaseUrl by remember { mutableStateOf(repository.prefs.supabaseUrl) }
    var supabaseAnonKey by remember { mutableStateOf(repository.prefs.supabaseAnonKey) }
    var user by remember { mutableStateOf(repository.prefs.userProfile()) }
    var lastSyncTime by remember { mutableLongStateOf(repository.prefs.lastSyncTime) }
    var autoSync by remember { mutableStateOf(repository.prefs.autoSync) }

    // پیامک
    var pendingSmsEntryUuid by remember { mutableStateOf<String?>(null) }
    var chatChoices by remember { mutableStateOf(repository.prefs.chatChoices) }
    var contactTouches by remember { mutableStateOf(repository.prefs.contactTouches) }
    var awaitSmsReturn by remember { mutableStateOf(false) }
    var showSmsConfirmBanner by remember { mutableStateOf(false) }

    // ضبط ویس
    val voiceRecorder = remember { VoiceRecorder(context) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var voiceTargetIsEditor by remember { mutableStateOf(false) }

    // دوربین
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var cameraTargetIsEditor by remember { mutableStateOf(false) }

    val contactsScrollStates = remember { mutableMapOf<String, androidx.compose.foundation.lazy.LazyListState>() }

    DisposableEffect(Unit) {
        onDispose {
            if (voiceRecorder.isRecording) {
                Thread { voiceRecorder.stopAndDiscard() }.start()
            }
        }
    }

    LaunchedEffect(isRecordingVoice) {
        recordingSeconds = 0
        while (isRecordingVoice) {
            delay(1000)
            recordingSeconds++
        }
    }

    suspend fun reloadAll() {
        val people = repository.getContactSummaries().filter { NoteScope.isPerson(it.contact.uuid) }
        val locked = people.filter { it.contact.isLocked }.map { it.contact.uuid }.toSet()
        fun EntryEntity.veil() = if (contactUuid in locked) copy(veiled = true) else this
        summaries = people.map { if (it.contact.isLocked) it.copy(lastEntry = it.lastEntry?.copy(veiled = true)) else it }
        val everything = repository.getAllNotesWithMeta(includeDeleted = false).map { it.copy(entry = it.entry.veil()) }
        allNotes = everything.filter { NoteScope.isOwn(it) && !Meeting.isMeeting(it.entry) && !ActionLanes.isSimple(it.entry) }
        personTexts = NoteScope.searchTexts(everything)
        deletedNotes = repository.getAllNotesWithMeta(includeDeleted = true).map { it.copy(entry = it.entry.veil()) }
        folders = repository.getFolders()
        overviewItems = repository.getOverviewItems("follow").map { it.copy(entry = it.entry.veil()) }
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
                settingsStatus = "برای همگام‌سازی ابری، ابتدا آدرس سرور یا فضای ابری را تنظیم کنید."
            }
            return
        }
        scope.launch {
            isSyncing = true
            // همگام‌سازی خودکارِ پس‌زمینه بی‌صدا می‌ماند
            val res = repository.syncWithServer { f, label -> if (!silent) syncProgress = f to label }
            if (!silent) { delay(350); syncProgress = null }
            // جلسه‌ای که روی دستگاه دیگر ثبت شده اینجا هم باید خبر بدهد
            ReminderScheduler.syncAll(context, repository)
            isSyncing = false
            lastSyncTime = repository.prefs.lastSyncTime
            reloadAll()
            if (!silent || !res.ok) {
                settingsStatus = if (res.ok) "همگام‌سازی انجام شد." else res.message
                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun syncReminder(e: EntryEntity) = ReminderScheduler.sync(context, e)

    fun touchContact(uuid: String) {
        contactTouches = contactTouches + (uuid to System.currentTimeMillis())
        repository.prefs.contactTouches = contactTouches
    }

    fun openSms(contact: ContactEntity, entryUuid: String, body: String) {
        if (PhoneUtils.openSmsComposer(context, contact.phone, body)) {
            touchContact(contact.uuid)
            pendingSmsEntryUuid = entryUuid
            awaitSmsReturn = true
            showSmsConfirmBanner = false
        }
    }

    /**
     * نکته همان‌طور که هست به پیامک می‌رود؛ بقیه اول با متن مناسب گیرنده نشان داده می‌شوند.
     * تا کاربر به پیامک نرفته، چیزی «پیامک‌شده» حساب نمی‌شود.
     */
    fun askSms(contact: ContactEntity, entry: EntryEntity) {
        val kind = SmsText.kindOf(entry)
        if (kind != null) { SmsUi.draft = SmsUi.Draft(entry, contact, kind); return }
        scope.launch {
            repository.updateSmsStatus(entry, SmsStatus.OPENED, contact.phone)
            reloadAll()
            openSms(contact, entry.uuid, entry.content)
        }
    }

    fun deleteEntriesWithUndo(uuids: Collection<String>, message: String = "حذف شد") {
        val ids = uuids.toList()
        scope.launch {
            ids.forEach { ReminderScheduler.cancel(context, it) }
            repository.deleteEntries(ids)
            reloadAll()
            undo = message to suspend {
                ids.forEach { repository.restoreEntry(it) }
                reloadAll()
                ids.forEach { id -> timelineEntries.firstOrNull { it.uuid == id }?.let { syncReminder(it) } }
            }
        }
    }

    fun askDeleteContact(uuid: String) {
        scope.launch {
            val c = repository.getContact(uuid) ?: return@launch
            contactPendingDelete = c to repository.getEntriesForContact(uuid).size
        }
    }

    fun requireUnlockOrRun(title: String = "یادداشت قفل‌شده", action: () -> Unit) {
        pinSheetTitle = title
        if (!repository.prefs.hasPin) {
            pinMode = PinSheetMode.SETUP
            pendingLockAction = action
            showPinSheet = true
        } else {
            pinMode = PinSheetMode.UNLOCK
            pendingLockAction = action
            showPinSheet = true
        }
    }

    fun openNoteEditor(entry: EntryEntity) {
        val doOpen = {
            scope.launch {
                val c = repository.getContact(entry.contactUuid)
                activeNotePhone = c?.phone ?: ""
                val open = entry.copy(veiled = false)
                lastDisplayedNote = open
                activeNote = open
            }
        }
        if (entry.hidden) {
            requireUnlockOrRun { doOpen() }
        } else {
            doOpen()
        }
    }

    fun createNewStandaloneNote(folderUuid: String? = null) {
        scope.launch {
            val now = System.currentTimeMillis()
            val newEntry = EntryEntity(
                uuid = UUID.randomUUID().toString(),
                contactUuid = "standalone-notes",
                type = EntryType.NOTE,
                title = "",
                content = "",
                folderUuid = folderUuid ?: "folder-personal",
                createdAt = now,
                updatedAt = now,
                needsSync = true
            )
            activeNotePhone = ""
            lastDisplayedNote = newEntry
            activeNote = newEntry
        }
    }

    fun doImportPhoneContacts() {
        scope.launch {
            val count = runCatching { repository.importPhoneContacts() }.getOrElse {
                Toast.makeText(context, "خواندن مخاطبین ناموفق بود.", Toast.LENGTH_LONG).show()
                return@launch
            }
            reloadAll()
            Toast.makeText(
                context,
                if (count > 0) "${PersianDate.toPersianDigits(count.toString())} نفر از گوشی اضافه شد."
                else "همه مخاطبین گوشی از قبل ثبت شده‌اند.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    fun ensureNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun isPermanentlyDenied(permission: String): Boolean {
        val act = context as? android.app.Activity ?: return false
        return repository.prefs.wasPermissionRequested(permission) &&
            !ActivityCompat.shouldShowRequestPermissionRationale(act, permission)
    }

    val contactsPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) doImportPhoneContacts()
        else if (isPermanentlyDenied(Manifest.permission.READ_CONTACTS)) permDialogKind = "contacts"
        else Toast.makeText(context, "مجوز دسترسی به مخاطبین لازم است.", Toast.LENGTH_LONG).show()
    }

    fun requestImportPhoneContacts() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            doImportPhoneContacts()
        } else if (isPermanentlyDenied(Manifest.permission.READ_CONTACTS)) {
            permDialogKind = "contacts"
        } else {
            repository.prefs.markPermissionRequested(Manifest.permission.READ_CONTACTS)
            contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    fun savePickedImage(uri: android.net.Uri?) {
        if (uri == null) return
        scope.launch {
            val saved = withContext(Dispatchers.IO) { MediaUtils.saveCompressedImage(context, uri) }
            if (saved == null) {
                Toast.makeText(context, "ذخیره تصویر ناموفق بود.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val (mUuid, file) = saved
            val edNote = activeNote
            if (cameraTargetIsEditor && edNote != null) {
                val updated = edNote.copy(
                    mediaType = "image",
                    mediaUuid = mUuid,
                    mediaLocalPath = file.absolutePath,
                    mediaName = file.name
                )
                activeNote = updated
                repository.saveFullEntry(updated)
            } else {
                val cid = activeContactUuid ?: return@launch
                val saved = repository.addOrUpdateEntry(
                    contactUuid = cid, type = EntryType.NOTE, content = "تصویر پیوست‌شده",
                    mediaType = "image", mediaUuid = mUuid, mediaLocalPath = file.absolutePath, mediaName = file.name
                )
                Landing.send(saved.uuid, card = false)
                SendSound.play(context)
            }
            cameraTargetIsEditor = false
            reloadAll()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        savePickedImage(uri)
    }

    val galleryFallbackLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        savePickedImage(uri)
    }

    fun launchGalleryPickerNow() {
        runCatching {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }.onFailure {
            runCatching {
                galleryFallbackLauncher.launch("image/*")
            }.onFailure {
                Toast.makeText(context, "باز کردن گالری در این دستگاه امکان‌پذیر نیست.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val galleryPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            launchGalleryPickerNow()
        } else {
            val perm = galleryReadPermission()
            if (isPermanentlyDenied(perm)) {
                permDialogKind = "gallery"
            } else {
                Toast.makeText(context, "برای انتخاب عکس، اجازه دسترسی به گالری را تایید کنید.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun requestGallery(forEditor: Boolean) {
        cameraTargetIsEditor = forEditor
        val perm = galleryReadPermission()
        when {
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED -> launchGalleryPickerNow()
            isPermanentlyDenied(perm) -> permDialogKind = "gallery"
            else -> {
                repository.prefs.markPermissionRequested(perm)
                runCatching { galleryPermLauncher.launch(perm) }
                    .onFailure { launchGalleryPickerNow() }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        val tempFile = pendingCameraFile
        pendingCameraUri = null
        pendingCameraFile = null
        if (!ok || uri == null) {
            tempFile?.delete()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val saved = withContext(Dispatchers.IO) { MediaUtils.saveCompressedImage(context, uri) }
            withContext(Dispatchers.IO) { tempFile?.delete() }
            if (saved != null) {
                val (mUuid, file) = saved
                val edNote = activeNote
                if (cameraTargetIsEditor && edNote != null) {
                    val updated = edNote.copy(mediaType = "image", mediaUuid = mUuid, mediaLocalPath = file.absolutePath, mediaName = file.name)
                    activeNote = updated
                    repository.saveFullEntry(updated)
                } else {
                    val cid = activeContactUuid ?: return@launch
                    repository.addOrUpdateEntry(
                        contactUuid = cid, type = EntryType.NOTE, content = "عکس گرفته‌شده با دوربین",
                        mediaType = "image", mediaUuid = mUuid, mediaLocalPath = file.absolutePath, mediaName = file.name
                    )
                }
                cameraTargetIsEditor = false
                reloadAll()
                if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
            }
        }
    }

    fun launchCameraNow() {
        runCatching {
            val (uri, file) = MediaUtils.createCameraOutputUri(context)
            pendingCameraUri = uri
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "باز کردن دوربین امکان‌پذیر نیست.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCameraNow()
        else if (isPermanentlyDenied(Manifest.permission.CAMERA)) permDialogKind = "camera"
        else Toast.makeText(context, "برای گرفتن عکس، مجوز دوربین را تایید کنید.", Toast.LENGTH_SHORT).show()
    }

    fun requestCamera(forEditor: Boolean) {
        cameraTargetIsEditor = forEditor
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> launchCameraNow()
            isPermanentlyDenied(Manifest.permission.CAMERA) -> permDialogKind = "camera"
            else -> {
                repository.prefs.markPermissionRequested(Manifest.permission.CAMERA)
                runCatching { cameraPermLauncher.launch(Manifest.permission.CAMERA) }
                    .onFailure { permDialogKind = "camera" }
            }
        }
    }

    fun launchVoiceStartAsync() {
        scope.launch {
            val started = withContext(Dispatchers.IO) { voiceRecorder.start() }
            if (started) {
                isRecordingVoice = true
            } else {
                isRecordingVoice = false
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    permDialogKind = "mic"
                } else {
                    Toast.makeText(context, "شروع ضبط صدا ناموفق بود. لطفاً مجوز میکروفون را بررسی کنید.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchVoiceStartAsync()
        else if (isPermanentlyDenied(Manifest.permission.RECORD_AUDIO)) permDialogKind = "mic"
        else Toast.makeText(context, "برای ضبط صدا، مجوز میکروفون را تایید کنید.", Toast.LENGTH_SHORT).show()
    }

    fun startVoice(forEditor: Boolean) {
        voiceTargetIsEditor = forEditor
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> launchVoiceStartAsync()
            isPermanentlyDenied(Manifest.permission.RECORD_AUDIO) -> permDialogKind = "mic"
            else -> {
                repository.prefs.markPermissionRequested(Manifest.permission.RECORD_AUDIO)
                runCatching { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    .onFailure { permDialogKind = "mic" }
            }
        }
    }

    fun stopVoiceSave() {
        isRecordingVoice = false
        scope.launch {
            val rec = withContext(Dispatchers.IO) { voiceRecorder.stopAndSave() } ?: run {
                Toast.makeText(context, "فایل صوتی کوتاه بود یا ذخیره نشد.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val (mUuid, file, durationMs) = rec
            val edNote = activeNote
            if (voiceTargetIsEditor && edNote != null) {
                val updated = edNote.copy(
                    mediaType = "audio", mediaUuid = mUuid, mediaLocalPath = file.absolutePath,
                    mediaName = file.name, mediaDurationMs = durationMs
                )
                activeNote = updated
                repository.saveFullEntry(updated)
            } else {
                val cid = activeContactUuid ?: return@launch
                val saved = repository.addOrUpdateEntry(
                    contactUuid = cid, type = EntryType.NOTE, content = "یادداشت صوتی",
                    mediaType = "audio", mediaUuid = mUuid, mediaLocalPath = file.absolutePath,
                    mediaName = file.name, mediaDurationMs = durationMs
                )
                Landing.send(saved.uuid, card = false)
                SendSound.play(context)
            }
            reloadAll()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
        }
    }

    val appleFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val res = repository.importAppleNotesFromUri(uri)
            showImportSheet = false
            reloadAll()
            currentTab = MainTab.NOTES
            Toast.makeText(
                context,
                "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت اپل در پوشه «یادداشت‌های اپل» اضافه شد.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val googleKeepFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val res = repository.importGoogleKeepFromUri(uri)
            showImportSheet = false
            reloadAll()
            currentTab = MainTab.NOTES
            Toast.makeText(
                context,
                "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت گوگل کیپ در پوشه «گوگل کیپ» اضافه شد.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    suspend fun showContact(contact: ContactEntity) {
        timelineEntries = repository.getEntriesForContact(contact.uuid)
        activeContact = contact
        activeContactUuid = contact.uuid
        personCovered = false
    }

    fun openPerson(contact: ContactEntity) {
        if (contact.isLocked && activeContactUuid != contact.uuid) requireUnlockOrRun("گفتگو با ${contact.name}") { scope.launch { showContact(contact) } }
        else scope.launch { showContact(contact) }
    }

    fun togglePersonLock(uuid: String) {
        scope.launch {
            val c = repository.getContact(uuid) ?: return@launch
            val lock = !c.isLocked
            val apply: () -> Unit = {
                hasPin = repository.prefs.hasPin
                scope.launch {
                    repository.saveContact(c.copy(tags = PersonLock.put(c.tags, lock)))
                    reloadAll()
                    withContext(Dispatchers.Main) { Toast.makeText(context, if (lock) "گفتگو با ${c.name} قفل شد." else "قفل ${c.name} برداشته شد.", Toast.LENGTH_SHORT).show() }
                    if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                }
            }
            if (lock && repository.prefs.hasPin) apply() else requireUnlockOrRun("گفتگو با ${c.name}", apply)
        }
    }

    fun saveMeeting(existing: EntryEntity?, draft: MeetingDraft) {
        if (draft.remind) ensureNotificationPermission()
        scope.launch {
            val now = System.currentTimeMillis()
            val who = draft.contact
            val base = existing ?: EntryEntity(contactUuid = NoteScope.STANDALONE, type = EntryType.ACTION, content = "", createdAt = now)
            val saved = repository.saveFullEntry(
                base.copy(
                    contactUuid = who?.uuid ?: NoteScope.STANDALONE,
                    title = Meeting.TITLE, content = Meeting.content(draft.topic), dueAt = draft.at,
                    reminderAt = if (draft.remind) Meeting.reminderFor(draft.at, now) else null
                )
            )
            syncReminder(saved)
            Landing.send(saved.uuid)
            if (existing == null) SendSound.play(context)
            reloadAll()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
            if (draft.sendSms && who != null) { delay(SETTLE_MS); askSms(who, saved) }
        }
    }

    fun recordOutcome(entry: EntryEntity, out: Outcome) {
        if (out.at != null) ensureNotificationPermission()
        scope.launch {
            val (updated, next) = repository.recordOutcome(entry, out)
            syncReminder(updated)
            next?.let { syncReminder(it) }
            if (out.kind == OutcomeKind.DONE) {
                // اول تیک دیده شود، بعد کار از فهرست برود
                delay(130)
                Landing.ticked = entry.uuid
                delay(600)
            } else if (out.kind != OutcomeKind.NO_RESULT) {
                Landing.send(next?.uuid ?: updated.uuid)
                SendSound.play(context)
            }
            reloadAll()
            Landing.ticked = null
            val said = when (out.kind) {
                OutcomeKind.DONE -> "انجام شد"
                OutcomeKind.AGAIN -> "دوباره یادآوری می‌شود"
                OutcomeKind.OTHER_WAY -> "کار تازه ثبت شد"
                OutcomeKind.NO_RESULT -> "بی‌نتیجه بسته شد"
            }
            undo = said to suspend {
                val back = updated.copy(isDone = entry.isDone, tagsCsv = entry.tagsCsv, dueAt = entry.dueAt, reminderAt = entry.reminderAt, updatedAt = System.currentTimeMillis(), needsSync = true)
                repository.saveFullEntry(back)
                syncReminder(back)
                next?.let { ReminderScheduler.cancel(context, it.uuid); repository.deleteEntries(listOf(it.uuid)) }
                reloadAll()
            }
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
        }
    }

    fun applyPlan(existing: EntryEntity?, plan: ActionPlan): EntryEntity {
        val base = existing ?: EntryEntity(contactUuid = NoteScope.STANDALONE, type = EntryType.ACTION, content = "")
        // تا موعد عوض نشده، زمان یادآوری قبلی همان می‌ماند
        val moved = existing == null || plan.due != FollowUps.dueOf(existing)
        // فردی که در فهرست نیست هم نباید از اقدامش جدا شود
        val keepWho = existing != null && summaries.none { it.contact.uuid == existing.contactUuid }
        return base.copy(
            contactUuid = plan.contact?.uuid ?: if (keepWho) base.contactUuid else NoteScope.STANDALONE,
            content = plan.text, tagsCsv = ActionLanes.put(base.tagsCsv, plan.lane),
            dueAt = if (moved) plan.due else base.dueAt, reminderAt = if (moved) plan.due else base.reminderAt,
            priority = plan.priority, repeatRule = plan.repeat, subtasksJson = ActionSubtaskCodec.encode(plan.steps)
        )
    }

    fun saveAction(existing: EntryEntity?, plan: ActionPlan) {
        if (plan.due != null) ensureNotificationPermission()
        scope.launch {
            val who = plan.contact?.takeIf { plan.sms }
            val saved = repository.saveFullEntry(applyPlan(existing, plan))
            syncReminder(saved)
            Landing.send(saved.uuid)
            if (existing == null) SendSound.play(context)
            reloadAll()
            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
            if (who != null) { delay(SETTLE_MS); askSms(who, saved) }
        }
    }

    fun openFollowItem(entry: EntryEntity) {
        scope.launch {
            val loaded = repository.getContact(entry.contactUuid)
            if (loaded != null) openPerson(loaded) else if (Meeting.isMeeting(entry)) meetingForm = MeetingForm(entry, null) else openNoteEditor(entry)
        }
    }

    // لمس اعلان، همان مورد را باز می‌کند
    LaunchedEffect(openEntryUuid) {
        val uuid = openEntryUuid ?: return@LaunchedEffect
        val entry = withContext(Dispatchers.IO) { repository.db.getEntryByUuid(uuid) }
        if (entry != null && !entry.isDeleted) openFollowItem(entry)
        onEntryOpened()
    }

    // لمس اعلانِ بعد از تماس
    LaunchedEffect(openContactUuid) {
        val contact = repository.getContact(openContactUuid ?: return@LaunchedEffect)
        if (contact != null && !contact.isDeleted) {
            openPerson(contact)
            // یادداشت نیمه‌کاره را نمی‌بندیم؛ صفحه‌ی فرد زیر آن آماده است
            if (activeNote != null) Toast.makeText(context, "یادداشت را ببندید؛ صفحه‌ی ${contact.name} باز است.", Toast.LENGTH_LONG).show()
        }
        onContactOpened()
    }

    LaunchedEffect(Unit) {
        repository.seedWelcomeSampleIfEmpty()
        reloadAll()
        ReminderScheduler.syncAll(context, repository)
        if (repository.prefs.isLoggedIn && repository.prefs.autoSync) triggerSync(silent = true)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) leftAt = System.currentTimeMillis()
            if (event == Lifecycle.Event.ON_START && leftAt > 0 && System.currentTimeMillis() - leftAt > relockAfterMs && activeContact?.isLocked == true) personCovered = true
            if (event == Lifecycle.Event.ON_RESUME && awaitSmsReturn && pendingSmsEntryUuid != null) {
                awaitSmsReturn = false
                showSmsConfirmBanner = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isShowingTimeline = activeContactUuid != null && activeContact != null
    val isShowingNoteEditor = activeNote != null
    LaunchedEffect(activeContact) { if (activeContact != null) lastDisplayedContact = activeContact }
    LaunchedEffect(activeNote) { if (activeNote != null) lastDisplayedNote = activeNote }

    fun closeTimeline() {
        keyboard?.hide()
        if (isRecordingVoice || voiceRecorder.isRecording) {
            scope.launch(Dispatchers.IO) { voiceRecorder.stopAndDiscard() }
        }
        isRecordingVoice = false
        activeContactUuid = null
        activeContact = null
        showSmsConfirmBanner = false
        pendingSmsEntryUuid = null
    }

    fun closeNoteEditor() {
        keyboard?.hide()
        if (isRecordingVoice || voiceRecorder.isRecording) {
            scope.launch(Dispatchers.IO) { voiceRecorder.stopAndDiscard() }
        }
        isRecordingVoice = false
        activeNote = null
        // بازخوانی فهرست بعد از پایان حرکت، تا انیمیشن برگشت گیر نکند
        scope.launch { delay(450); reloadAll() }
    }

    // بک در صفحه‌ی اول هر تب به مخاطبان برمی‌گردد و فقط از مخاطبان خارج می‌شود.
    // همیشه پیش از صفحه‌ها ثبت می‌شود تا بکِ داخل پوشه‌ها اولویت داشته باشد.
    BackHandler(enabled = currentTab != MainTab.CONTACTS && !isShowingNoteEditor && !isShowingTimeline) { currentTab = MainTab.CONTACTS }
    if (isShowingNoteEditor) BackHandler { closeNoteEditor() }
    else if (isShowingTimeline) BackHandler { closeTimeline() }

    // فقط هنگام رسم خوانده می‌شود تا انیمیشن روان بماند
    fun overlayProgress() = maxOf(timelineProgress, editorProgress).coerceIn(0f, 1f)
    val overlayShown by remember { derivedStateOf { overlayProgress() > 0.005f } }

    val rtlNavigation = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    LiquidGlassBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            // محتوای اصلی ۴ تب با پارالاکس واقعی iOS (-28% translationX + scrim 0.08)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = (if (rtlNavigation) 1f else -1f) * 0.30f * size.width * overlayProgress()
                    }
                    .statusBarsPadding()
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn(tween(130, delayMillis = 85)) togetherWith fadeOut(tween(95)) },
                    label = "mainTabs"
                ) { tab ->
                    when (tab) {
                        MainTab.NOTES -> NotesBrowserScreen(
                            notes = allNotes,
                            deletedNotes = deletedNotes,
                            folders = folders,
                            viewMode = viewMode,
                            sortOrder = sortOrder,
                            isCloudConnected = isLoggedIn,
                            onViewModeChange = {
                                viewMode = it
                                repository.prefs.notesViewMode = it
                            },
                            onSortOrderChange = {
                                sortOrder = it
                                repository.prefs.notesSortOrder = it
                            },
                            onOpenNote = { openNoteEditor(it) },
                            navigationEnabled = currentTab == MainTab.NOTES && !isShowingNoteEditor && !isShowingTimeline,
                            onSelectionModeChange = { notesSelectionMode = it },
                            onNewNote = { fUuid -> createNewStandaloneNote(fUuid) },
                            onListPageChange = { notesListOpen = it },
                            onCreateFolder = { name, color ->
                                scope.launch {
                                    repository.saveFolder(name, color)
                                    reloadAll()
                                }
                            },
                            onEditFolder = { uuid, newName, colorIndex ->
                                scope.launch {
                                    repository.renameFolder(uuid, newName, colorIndex)
                                    reloadAll()
                                }
                            },
                            onDeleteFolder = { uuid ->
                                scope.launch {
                                    repository.deleteFolder(uuid)
                                    reloadAll()
                                }
                            },
                            onOpenCloudSheet = { showCloudSheet = true },
                            onOpenContactsTab = { currentTab = MainTab.CONTACTS },
                            onOpenOverviewTab = {
                                currentTab = MainTab.OVERVIEW
                                scope.launch { reloadAll() }
                            },
                            onOpenSettingsTab = { currentTab = MainTab.SETTINGS },
                            onTogglePin = { entry ->
                                scope.launch {
                                    repository.toggleEntryPin(entry)
                                    reloadAll()
                                }
                            },
                            onRequestToggleLock = { targetEntry, targetLock ->
                                if (targetLock) {
                                    if (!repository.prefs.hasPin) {
                                        pinMode = PinSheetMode.SETUP
                                        pendingLockAction = {
                                            hasPin = true
                                            scope.launch {
                                                repository.toggleEntryLock(targetEntry, true).also { syncReminder(it) }
                                                reloadAll()
                                                Toast.makeText(context, "یادداشت قفل شد.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        showPinSheet = true
                                    } else {
                                        scope.launch {
                                            repository.toggleEntryLock(targetEntry, true).also { syncReminder(it) }
                                            reloadAll()
                                            Toast.makeText(context, "یادداشت قفل شد.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } else {
                                    requireUnlockOrRun {
                                        scope.launch {
                                            repository.toggleEntryLock(targetEntry, false).also { syncReminder(it) }
                                            reloadAll()
                                            Toast.makeText(context, "قفل یادداشت برداشته شد.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            onDuplicateNote = { entry ->
                                scope.launch {
                                    repository.duplicateEntry(entry)
                                    reloadAll()
                                    Toast.makeText(context, "نسخه کپی یادداشت ساخته شد.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDeleteNote = { entry -> deleteEntriesWithUndo(listOf(entry.uuid), "به حذف‌شده‌ها منتقل شد") },
                            onMoveNotesToFolder = { uuids, folderUuid ->
                                scope.launch {
                                    repository.moveEntriesToFolder(uuids, folderUuid)
                                    reloadAll()
                                    Toast.makeText(context, "یادداشت‌ها منتقل شدند.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onBatchPin = { uuids, pinned ->
                                scope.launch {
                                    repository.setEntriesPinned(uuids, pinned)
                                    reloadAll()
                                }
                            },
                            onBatchTag = { uuids, tag ->
                                scope.launch {
                                    repository.addTagToEntries(uuids, tag)
                                    reloadAll()
                                    Toast.makeText(context, "برچسب «#$tag» اضافه شد.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onBatchDelete = { uuids -> deleteEntriesWithUndo(uuids, "موارد انتخاب‌شده حذف شدند") },
                            onRestoreNote = { entry ->
                                scope.launch {
                                    repository.restoreEntry(entry.uuid)
                                    syncReminder(entry.copy(isDeleted = false))
                                    reloadAll()
                                    Toast.makeText(context, "یادداشت بازیابی شد.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDeleteForever = { entry ->
                                scope.launch {
                                    repository.permanentlyDeleteEntry(entry.uuid)
                                    reloadAll()
                                }
                            },
                            onEmptyTrash = {
                                scope.launch {
                                    repository.emptyTrash()
                                    reloadAll()
                                }
                            },
                            onUnlockThen = { action -> requireUnlockOrRun(action = action) }
                        )

                        MainTab.CONTACTS -> ContactsScreen(
                            navigationEnabled = currentTab == MainTab.CONTACTS && !isShowingTimeline && !isShowingNoteEditor,
                            summaries = summaries,
                            personTexts = personTexts,
                            contactTouches = contactTouches,
                            customCategories = customCategories,
                            onCreateCustomCategory = { label, colorIdx ->
                                val key = "custom_${System.currentTimeMillis()}"
                                val updated = customCategories + ir.sarvak.app.data.model.CustomContactCategory(key, label, colorIdx)
                                customCategories = updated
                                repository.prefs.customContactCategories = updated
                                key
                            },
                            onRenameCustomCategory = { key, newLabel, newColorIdx ->
                                val exists = customCategories.any { it.key == key }
                                val updated = if (exists) {
                                    customCategories.map {
                                        if (it.key == key) it.copy(label = newLabel, colorIndex = newColorIdx) else it
                                    }
                                } else {
                                    customCategories + ir.sarvak.app.data.model.CustomContactCategory(key, newLabel, newColorIdx)
                                }
                                customCategories = updated
                                repository.prefs.customContactCategories = updated
                            },
                            onDeleteCustomCategory = { delKey ->
                                val updated = customCategories.filterNot { it.key == delKey }
                                customCategories = updated
                                repository.prefs.customContactCategories = updated
                            },
                            onMoveContacts = { uuids, catKey, label ->
                                scope.launch {
                                    val before = uuids.mapNotNull { repository.getContact(it) }.filter { it.category != catKey }
                                    before.forEach { repository.saveContact(it.copy(category = catKey)) }
                                    reloadAll()
                                    val who = if (uuids.size == 1) "" else "${PersianDate.toPersianDigits(uuids.size.toString())} نفر "
                                    undo = (if (catKey.isEmpty()) "${who}بدون دسته شد" else "${who}به «$label» رفت") to suspend {
                                        before.forEach { old -> repository.getContact(old.uuid)?.let { repository.saveContact(it.copy(category = old.category)) } }
                                        reloadAll()
                                    }
                                }
                            },
                            onPinContacts = { uuids, pinned ->
                                scope.launch {
                                    uuids.mapNotNull { repository.getContact(it) }.filter { it.isPinned != pinned }.forEach { repository.saveContact(it.copy(isPinned = pinned)) }
                                    reloadAll()
                                }
                            },
                            onDeleteContacts = { uuids ->
                                scope.launch {
                                    val gone = uuids.map { uuid ->
                                        repository.getEntriesForContact(uuid).forEach { ReminderScheduler.cancel(context, it.uuid) }
                                        uuid to repository.deleteContact(uuid)
                                    }
                                    reloadAll()
                                    undo = "${PersianDate.toPersianDigits(gone.size.toString())} نفر حذف شد" to suspend {
                                        gone.forEach { (uuid, at) ->
                                            repository.restoreContact(uuid, at)
                                            repository.getEntriesForContact(uuid).forEach { syncReminder(it) }
                                        }
                                        reloadAll()
                                    }
                                }
                            },
                            onSelectionModeChange = { peopleSelecting = it },
                            savedScrollStates = contactsScrollStates,
                            isSyncing = isSyncing,
                            isCloudConnected = isLoggedIn,
                            onOpenContact = { uuid ->
                                scope.launch {
                                    repository.getContact(uuid)?.let { openPerson(it) }
                                }
                            },
                            onTogglePinContact = { uuid ->
                                scope.launch {
                                    val c = repository.getContact(uuid) ?: return@launch
                                    repository.saveContact(c.copy(isPinned = !c.isPinned))
                                    reloadAll()
                                }
                            },
                            onToggleLockContact = { togglePersonLock(it) },
                            onDeleteContact = { uuid -> askDeleteContact(uuid) },
                            onAddContact = {
                                editingContact = null
                                showContactSheet = true
                            },
                            onImportPhoneContacts = { requestImportPhoneContacts() },
                            onOpenCloudSheet = { showCloudSheet = true },
                            onSyncNow = { triggerSync(silent = false) }
                        )

                        MainTab.OVERVIEW -> OverviewScreen(
                            navigationEnabled = !isShowingTimeline && !isShowingNoteEditor,
                            items = overviewItems,
                            onOpen = { openFollowItem(it) },
                            onAddMeeting = { meetingForm = MeetingForm(null, it) },
                            onEditAction = { form ->
                                val item = form.item
                                if (item?.entry?.hidden != true) actionForm = form
                                else requireUnlockOrRun("گفتگو با ${item.contactName}") { actionForm = form.copy(item = item.copy(entry = item.entry.copy(veiled = false))) }
                            },
                            onOutcome = { entry, out -> recordOutcome(entry, out) },
                            onReopen = { entry ->
                                scope.launch {
                                    syncReminder(repository.toggleEntryDone(entry))
                                    reloadAll()
                                }
                            }
                        )

                        MainTab.SETTINGS -> SettingsScreen(
                            cloudProvider = cloudProvider,
                            serverUrl = serverUrl,
                            supabaseUrl = supabaseUrl,
                            supabaseAnonKey = supabaseAnonKey,
                            isLoggedIn = isLoggedIn,
                            user = user,
                            lastSyncTime = lastSyncTime,
                            autoSync = autoSync,
                            sortOrder = sortOrder,
                            noteStartStyle = noteStartStyle,
                            checkedSortMode = checkedSortMode,
                            mathResultsMode = mathResultsMode,
                            noteTextSize = noteTextSize,
                            autoSaveNotes = autoSaveNotes,
                            themeMode = themeMode,
                            hasPin = hasPin,
                            biometricEnabled = biometricEnabled,
                            isBusy = isSyncing,
                            statusMessage = settingsStatus,
                            onCloudProviderChange = { provider ->
                                repository.prefs.cloudProvider = provider
                                cloudProvider = provider
                                isLoggedIn = repository.prefs.isLoggedIn
                                user = repository.prefs.userProfile()
                                lastSyncTime = repository.prefs.lastSyncTime
                                settingsStatus = null
                            },
                            onTestServer = { url ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.testServer(url)
                                    isSyncing = false
                                    settingsStatus = res.fold(
                                        onSuccess = { "اتصال به سرور برقرار شد!" },
                                        onFailure = { "خطا در اتصال: ${it.message}" }
                                    )
                                }
                            },
                            onTestSupabase = { url, anonKey ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.testSupabase(url, anonKey)
                                    isSyncing = false
                                    settingsStatus = res.fold(
                                        onSuccess = {
                                            repository.prefs.supabaseUrl = url
                                            repository.prefs.supabaseAnonKey = anonKey
                                            supabaseUrl = repository.prefs.supabaseUrl
                                            supabaseAnonKey = repository.prefs.supabaseAnonKey
                                            "اتصال به پروژه Supabase برقرار شد! حالا می‌توانید ثبت‌نام یا ورود کنید."
                                        },
                                        onFailure = { "خطا در اتصال به Supabase: ${it.message}" }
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
                                            cloudProvider = CloudProvider.PHP_HOST
                                            serverUrl = repository.prefs.serverUrl
                                            user = auth.user
                                            isLoggedIn = true
                                            lastSyncTime = repository.prefs.lastSyncTime
                                            settingsStatus = "ورود موفق! همگام‌سازی شروع شد..."
                                            triggerSync(silent = false)
                                        },
                                        onFailure = { settingsStatus = "خطا در ورود: ${it.message}" }
                                    )
                                }
                            },
                            onRequestOtp = { phone, onSent ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.requestOtp(serverUrl, phone)
                                    isSyncing = false
                                    res.fold(
                                        onSuccess = { onSent(); settingsStatus = "کد پیامک شد." },
                                        onFailure = { settingsStatus = it.message ?: "ارسال کد ناموفق بود." }
                                    )
                                }
                            },
                            onVerifyOtp = { phone, code ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.verifyOtp(serverUrl, phone, code)
                                    isSyncing = false
                                    res.fold(
                                        onSuccess = { auth ->
                                            cloudProvider = CloudProvider.PHP_HOST
                                            serverUrl = repository.prefs.serverUrl
                                            user = auth.user
                                            isLoggedIn = true
                                            lastSyncTime = repository.prefs.lastSyncTime
                                            settingsStatus = "ورود موفق! همگام‌سازی شروع شد..."
                                            triggerSync(silent = false)
                                        },
                                        onFailure = { settingsStatus = it.message ?: "ورود ناموفق بود." }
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
                                            cloudProvider = CloudProvider.PHP_HOST
                                            serverUrl = repository.prefs.serverUrl
                                            user = auth.user
                                            isLoggedIn = true
                                            lastSyncTime = repository.prefs.lastSyncTime
                                            settingsStatus = "حساب کاربری ساخته شد!"
                                            triggerSync(silent = false)
                                        },
                                        onFailure = { settingsStatus = "خطا در ساخت حساب: ${it.message}" }
                                    )
                                }
                            },
                            onLoginSupabase = { url, anonKey, email, pass ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.loginSupabase(url, anonKey, email, pass)
                                    isSyncing = false
                                    res.fold(
                                        onSuccess = { auth ->
                                            cloudProvider = CloudProvider.SUPABASE
                                            supabaseUrl = repository.prefs.supabaseUrl
                                            supabaseAnonKey = repository.prefs.supabaseAnonKey
                                            user = auth.user
                                            isLoggedIn = true
                                            lastSyncTime = repository.prefs.lastSyncTime
                                            settingsStatus = "ورود به Supabase موفق بود! همگام‌سازی شروع شد..."
                                            triggerSync(silent = false)
                                        },
                                        onFailure = { settingsStatus = "خطا در ورود: ${it.message}" }
                                    )
                                }
                            },
                            onRegisterSupabase = { url, anonKey, name, email, pass ->
                                scope.launch {
                                    isSyncing = true
                                    val res = repository.registerSupabase(url, anonKey, name, email, pass)
                                    isSyncing = false
                                    res.fold(
                                        onSuccess = { signUp ->
                                            cloudProvider = CloudProvider.SUPABASE
                                            supabaseUrl = repository.prefs.supabaseUrl
                                            supabaseAnonKey = repository.prefs.supabaseAnonKey
                                            if (signUp.session != null) {
                                                user = UserProfile(0L, signUp.session.name, signUp.session.email)
                                                isLoggedIn = true
                                                lastSyncTime = repository.prefs.lastSyncTime
                                                settingsStatus = "حساب ابری Supabase ساخته شد! همگام‌سازی شروع شد..."
                                                triggerSync(silent = false)
                                            } else {
                                                settingsStatus = "ثبت‌نام انجام شد! ایمیل تأیید برای شما ارسال شد؛ پس از تأیید ایمیل وارد شوید (یا در تنظیمات Auth گزینه Confirm email را خاموش کنید)."
                                            }
                                        },
                                        onFailure = { settingsStatus = "خطا در ساخت حساب: ${it.message}" }
                                    )
                                }
                            },
                            onCopySupabaseSql = {
                                val sql = repository.loadBundledSupabaseSql()
                                if (sql.isNotBlank()) {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("sarvak_supabase_schema.sql", sql))
                                    Toast.makeText(context, "کد SQL کپی شد! در SQL Editor سوپابیس Paste و Run کنید.", Toast.LENGTH_LONG).show()
                                }
                            },
                            onShareSupabaseSql = {
                                val sql = repository.loadBundledSupabaseSql()
                                if (sql.isNotBlank()) PhoneUtils.shareText(context, sql)
                            },
                            onLogout = {
                                scope.launch {
                                    repository.logout()
                                    isLoggedIn = false
                                    user = UserProfile()
                                    settingsStatus = "از حساب خارج شدید."
                                }
                            },
                            onSyncNow = { triggerSync(silent = false) },
                            onAutoSyncChange = { repository.prefs.autoSync = it; autoSync = it },
                            onSortOrderChange = { repository.prefs.notesSortOrder = it; sortOrder = it },
                            onNoteStartStyleChange = { repository.prefs.noteStartStyle = it; noteStartStyle = it },
                            onCheckedSortModeChange = { repository.prefs.checkedSortMode = it; checkedSortMode = it },
                            onMathResultsModeChange = { repository.prefs.mathResultsMode = it; mathResultsMode = it },
                            onNoteTextSizeChange = { repository.prefs.noteTextSize = it; noteTextSize = it },
                            onAutoSaveChange = { repository.prefs.autoSaveNotes = it; autoSaveNotes = it },
                            onImportPhoneContacts = { requestImportPhoneContacts() },
                            onOpenAppleImport = { showImportSheet = true },
                            onThemeChange = onThemeChange,
                            onSetupPin = {
                                val startSetup = {
                                    pinMode = PinSheetMode.SETUP
                                    pendingLockAction = {
                                        hasPin = true
                                        Toast.makeText(context, "رمز ۴ رقمی فعال شد.", Toast.LENGTH_SHORT).show()
                                    }
                                    showPinSheet = true
                                }
                                if (repository.prefs.hasPin) {
                                    requireUnlockOrRun(action = startSetup)
                                    pinSheetTitle = "رمز فعلی را وارد کنید"
                                } else startSetup()
                            },
                            onRemovePin = {
                                requireUnlockOrRun {
                                    repository.prefs.clearPin()
                                    hasPin = false
                                    Toast.makeText(context, "رمز حذف شد.", Toast.LENGTH_SHORT).show()
                                }
                                pinSheetTitle = "رمز فعلی را وارد کنید"
                            },
                            onBiometricChange = {
                                biometricEnabled = it
                                repository.prefs.biometricEnabled = it
                            },
                            onExportBackup = {
                                scope.launch { PhoneUtils.shareText(context, repository.exportJsonBackup()) }
                            }
                        )
                    }
                }
            }

            // Keep scrolling text clear of the floating controls and gesture inset.
            // مثل Notes اپل: داخل فهرست یادداشت‌ها فقط جستجو و نوشتن پایین است
            if (!(currentTab == MainTab.NOTES && (notesSelectionMode || notesListOpen)) && !(currentTab == MainTab.CONTACTS && peopleSelecting)) {
            val dockBase = extra.groupedBg
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            0f to dockBase.copy(alpha = 0f),
                            0.32f to dockBase.copy(alpha = 0.96f),
                            1f to dockBase
                        )
                    )
                    .navigationBarsPadding()
                    .height(108.dp)
            )

            // کشوی شناور پایین (Liquid Glass) در همه تب‌ها برای دسترسی سریع بین مخاطبان و یادداشت‌ها
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(999.dp),
                    alphaLight = 0.99f, alphaDark = 0.98f,
                    elevation = 12.dp,
                    modifier = Modifier.weight(1f).height(60.dp)
                ) {
                    val tabs = MainTab.entries
                    val selectedIdx = tabs.indexOf(currentTab).coerceAtLeast(0)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 5.dp, vertical = 5.dp)
                    ) {
                        val tabWidth = maxWidth / tabs.size
                        val indicatorX = animateDpAsState(
                            targetValue = tabWidth * selectedIdx,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
                            label = "bottomTabPillSlide"
                        )
                        Box(
                            modifier = Modifier
                                .offset { androidx.compose.ui.unit.IntOffset(indicatorX.value.roundToPx(), 0) }
                                .width(tabWidth)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x24E4AF0A)) // rgba(228, 175, 10, 0.14)
                        )
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentTab == tab
                                val tabInk by animateColorAsState(
                                    targetValue = if (selected) extra.noteText else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                                    animationSpec = tween(170), label = "tabInk"
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(999.dp))
                                    .iosPressScale(pressedScale = 0.95f) {
                                            if (currentTab != tab) {
                                                keyboard?.hide()
                                                currentTab = tab
                                                if (tab == MainTab.OVERVIEW || tab == MainTab.NOTES) {
                                                    scope.launch { reloadAll() }
                                                }
                                            }
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = tabInk,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = tabInk,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // دکمه دایره‌ای شناور شیشه‌ای ایجاد سریع (52dp × 52dp)
                // زرد پر فقط برای «اضافه کردن» است؛ همان رنگ و معنا در صفحه‌ی هر فرد
                Surface(
                    color = LocalSarvakColors.current.note,
                    shape = CircleShape,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .iosPressScale(pressedScale = 0.92f) {
                            if (currentTab == MainTab.CONTACTS) {
                                editingContact = null
                                showContactSheet = true
                            } else {
                                createNewStandaloneNote()
                            }
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (currentTab == MainTab.CONTACTS) Icons.Rounded.PersonAdd else NotesGlyphs.Compose,
                            contentDescription = if (currentTab == MainTab.CONTACTS) "فرد جدید" else "یادداشت جدید",
                            tint = onAccent(),
                            modifier = Modifier.size(if (currentTab == MainTab.CONTACTS) 23.dp else 24.dp)
                        )
                    }
                }
            }

            }

            // لایه سایه ملایم پارالاکس روی صفحه زیرین (rgba(0,0,0,0.08))
            if (overlayShown) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind { drawRect(Color.Black.copy(alpha = 0.10f * overlayProgress())) }
                )
            }

            // لایه تایم‌لاین مخاطب با پارالاکس واقعی و Swipe-Back تعاملی 1:1
            CupertinoParallaxOverlay(
                visible = isShowingTimeline,
                onDismissed = { closeTimeline() },
                onProgressChange = { timelineProgress = it }
            ) { requestClose ->
                val currentContact = activeContact ?: lastDisplayedContact ?: return@CupertinoParallaxOverlay
                val pendingConfirmEntry = if (showSmsConfirmBanner && pendingSmsEntryUuid != null) {
                    timelineEntries.firstOrNull { it.uuid == pendingSmsEntryUuid }
                } else null

                TimelineScreen(
                    contact = currentContact,
                    entries = timelineEntries,
                    customCategories = customCategories,
                    pendingSmsConfirmEntry = pendingConfirmEntry,
                    isRecordingVoice = isRecordingVoice && !voiceTargetIsEditor,
                    recordingSeconds = recordingSeconds,
                    onBack = { requestClose() },
                    onTogglePin = {
                        scope.launch {
                            repository.saveContact(currentContact.copy(isPinned = !currentContact.isPinned))
                            reloadAll()
                            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                        }
                    },
                    onToggleLock = { togglePersonLock(currentContact.uuid) },
                    onEditContact = {
                        editingContact = currentContact
                        showContactSheet = true
                    },
                    onOpenNoteEditor = { noteEntry ->
                        keyboard?.hide()
                        openNoteEditor(noteEntry)
                    },
                    onSaveAction = { existing, plan -> saveAction(existing, plan) },
                    onAddEntry = { type, content, amount, dueAt, reminderAt, priority, repeatRule, subtasksJson, sendSms ->
                        if (reminderAt != null) ensureNotificationPermission()
                        scope.launch {
                            val now = System.currentTimeMillis()
                            // فقط پیام کوتاه بی‌واسطه می‌رود؛ بقیه بعد از دیدن متنشان
                            val direct = sendSms && type == EntryType.NOTE
                            val saved = repository.addOrUpdateEntry(
                                contactUuid = currentContact.uuid, type = type, content = content,
                                amount = amount, dueAt = dueAt, reminderAt = reminderAt,
                                priority = priority, repeatRule = repeatRule, subtasksJson = subtasksJson,
                                sentViaSms = direct,
                                smsStatus = if (direct) SmsStatus.OPENED else SmsStatus.NONE,
                                smsSentAt = if (direct) now else null,
                                smsPhone = if (direct) currentContact.phone.ifBlank { null } else null
                            )
                            if (reminderAt != null && reminderAt > now) {
                                syncReminder(saved)
                            }
                            // نوشته‌ی کوتاه از جعبه‌ی پایین می‌پرد؛ بقیه از کارت خودشان می‌آیند
                            Landing.send(saved.uuid, card = GlassCards.leftWithSend())
                            SendSound.play(context)
                            reloadAll()
                            if (direct) openSms(currentContact, saved.uuid, content)
                            if (repository.prefs.autoSync && repository.prefs.isLoggedIn) triggerSync(true)
                            if (sendSms && !direct) { delay(SETTLE_MS); askSms(currentContact, saved) }
                        }
                    },
                    onUpdateEntry = { entry, newContent, newAmount, newDueAt, newReminderAt, newPriority, newRepeatRule, newSubtasksJson ->
                        if (newReminderAt != null) ensureNotificationPermission()
                        scope.launch {
                            val updated = repository.addOrUpdateEntry(
                                contactUuid = entry.contactUuid, type = entry.type, content = newContent,
                                title = entry.title, folderUuid = entry.folderUuid,
                                isPinned = entry.isPinned, isLocked = entry.isLocked, bgColor = entry.bgColor,
                                amount = newAmount, dueAt = newDueAt, reminderAt = newReminderAt,
                                priority = newPriority, repeatRule = newRepeatRule, subtasksJson = newSubtasksJson,
                                isDone = entry.isDone,
                                sentViaSms = entry.sentViaSms, smsStatus = entry.smsStatus,
                                smsSentAt = entry.smsSentAt, smsPhone = entry.smsPhone,
                                mediaType = entry.mediaType, mediaUuid = entry.mediaUuid,
                                mediaLocalPath = entry.mediaLocalPath, mediaName = entry.mediaName,
                                mediaDurationMs = entry.mediaDurationMs, mediaUploaded = entry.mediaUploaded,
                                existingUuid = entry.uuid, existingCreatedAt = entry.createdAt
                            )
                            syncReminder(updated)
                            Landing.send(updated.uuid)
                            reloadAll()
                        }
                    },
                    onConvertEntryType = { entry, newType ->
                        scope.launch {
                            // در گفتگوی یک فرد، اقدام تازه به همان فرد سپرده است
                            repository.saveFullEntry(entry.copy(type = newType, tagsCsv = if (newType == EntryType.ACTION) ActionLanes.put(entry.tagsCsv, ActionLane.GIVEN) else entry.tagsCsv))
                            reloadAll()
                        }
                    },
                    onToggleDone = { entry ->
                        if (entry.type == EntryType.ACTION && !entry.isDone) outcomeFor = entry
                        else scope.launch {
                            val updated = repository.toggleEntryDone(entry)
                            syncReminder(updated)
                            reloadAll()
                        }
                    },
                    chatChoice = ChatChannel.entries.firstOrNull { it.name == chatChoices[currentContact.uuid] },
                    onReach = { channel ->
                        ChatLauncher.open(context, channel, currentContact.phone)
                        if (channel != ChatChannel.CALL) {
                            chatChoices = chatChoices + (currentContact.uuid to channel.name)
                            repository.prefs.chatChoices = chatChoices
                        }
                        touchContact(currentContact.uuid)
                    },
                    onSaveMeeting = { existing, draft -> saveMeeting(existing, draft.copy(contact = currentContact)) },
                    onSendEntrySms = { entry -> askSms(currentContact, entry) },
                    onConfirmSmsStatus = { entry, status ->
                        scope.launch {
                            repository.updateSmsStatus(entry, status, currentContact.phone)
                            showSmsConfirmBanner = false
                            pendingSmsEntryUuid = null
                            reloadAll()
                        }
                    },
                    onDeleteEntry = { entry -> deleteEntriesWithUndo(listOf(entry.uuid)) },
                    onPickGallery = { requestGallery(forEditor = false) },
                    onCaptureCamera = { requestCamera(forEditor = false) },
                    onStartVoiceRecord = { startVoice(forEditor = false) },
                    onStopVoiceAndSave = { stopVoiceSave() },
                    onCancelVoiceRecord = { isRecordingVoice = false; scope.launch(Dispatchers.IO) { voiceRecorder.stopAndDiscard() } }
                )
                if (personCovered && currentContact.isLocked) LockedCover(
                    currentContact.name, onUnlock = { requireUnlockOrRun("گفتگو با ${currentContact.name}") { personCovered = false } }, onBack = { requestClose() }
                )
            }

            // لایه ویرایشگر تمام‌صفحه Apple Notes با پارالاکس واقعی و Swipe-Back تعاملی 1:1
            CupertinoParallaxOverlay(
                visible = isShowingNoteEditor,
                onDismissed = { closeNoteEditor() },
                onProgressChange = { editorProgress = it }
            ) { requestClose ->
                val ed = activeNote ?: lastDisplayedNote ?: return@CupertinoParallaxOverlay
                NoteEditorScreen(
                    entry = ed,
                    folders = folders,
                    contactPhone = activeNotePhone,
                    noteStartStyle = noteStartStyle,
                    checkedSortMode = checkedSortMode,
                    mathResultsMode = mathResultsMode,
                    textSize = noteTextSize,
                    autoSaveEnabled = autoSaveNotes,
                    isRecordingVoice = isRecordingVoice && voiceTargetIsEditor,
                    recordingSeconds = recordingSeconds,
                    onBack = { requestClose() },
                    onNewNote = { createNewStandaloneNote(ed.folderUuid) },
                    onSave = { updated ->
                        val hasTable = updated.richJson?.contains("\"table\"") == true
                        if (updated.title.isNotBlank() || updated.content.isNotBlank() || updated.mediaUuid != null || hasTable || updated.richJson?.contains("\"drawing\"") == true) {
                            scope.launch {
                                val saved = repository.saveFullEntry(updated)
                                if (activeNote?.uuid == saved.uuid) activeNote = saved
                                if (activeNote == null) delay(450)
                                reloadAll()
                            }
                        }
                    },
                    onRequestToggleLock = { targetEntry, targetLock ->
                        if (targetLock) {
                            if (!repository.prefs.hasPin) {
                                pinMode = PinSheetMode.SETUP
                                pendingLockAction = {
                                    hasPin = true
                                    scope.launch {
                                        val saved = repository.toggleEntryLock(targetEntry, true).also { syncReminder(it) }
                                        activeNote = saved
                                        reloadAll()
                                        Toast.makeText(context, "یادداشت قفل شد.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                showPinSheet = true
                            } else {
                                scope.launch {
                                    val saved = repository.toggleEntryLock(targetEntry, true).also { syncReminder(it) }
                                    activeNote = saved
                                    reloadAll()
                                    Toast.makeText(context, "یادداشت قفل شد.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            requireUnlockOrRun {
                                scope.launch {
                                    val saved = repository.toggleEntryLock(targetEntry, false).also { syncReminder(it) }
                                    activeNote = saved
                                    reloadAll()
                                    Toast.makeText(context, "قفل یادداشت برداشته شد.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    onDelete = { target ->
                        activeNote = null
                        deleteEntriesWithUndo(listOf(target.uuid), "به حذف‌شده‌ها منتقل شد")
                    },
                    onSendSms = { target ->
                        val text = listOf(target.title, target.content).filter { it.isNotBlank() }.joinToString("\n")
                        PhoneUtils.openSmsComposer(context, activeNotePhone, text)
                    },
                    onPickGallery = { requestGallery(forEditor = true) },
                    onCaptureCamera = { requestCamera(forEditor = true) },
                    onStartVoiceRecord = { startVoice(forEditor = true) },
                    onStopVoiceAndSave = { stopVoiceSave() },
                    onCancelVoiceRecord = { isRecordingVoice = false; scope.launch(Dispatchers.IO) { voiceRecorder.stopAndDiscard() } }
                )
            }
        }
    }

    if (showContactSheet) {
        ContactEditorSheet(
            existing = editingContact,
            customCategories = customCategories,
            onCreateCustomCategory = { label, colorIdx ->
                val key = "custom_${System.currentTimeMillis()}"
                val updated = customCategories + ir.sarvak.app.data.model.CustomContactCategory(key, label, colorIdx)
                customCategories = updated
                repository.prefs.customContactCategories = updated
                key
            },
            onDismiss = { showContactSheet = false },
            onSave = { name, phone, company, category, tags, summary, avatarUri ->
                scope.launch {
                    val base = editingContact
                    val saved = if (base != null) {
                        repository.saveContact(base.copy(name = name, phone = phone, company = company, category = category, tags = PersonLock.put(tags, base.isLocked), summaryNote = summary, avatarUri = avatarUri))
                    } else {
                        repository.saveContact(ContactEntity(name = name, phone = phone, company = company, category = category, tags = tags, summaryNote = summary, avatarColor = abs(name.hashCode()) % 7, avatarUri = avatarUri))
                    }
                    showContactSheet = false
                    reloadAll()
                    if (base == null) {
                        timelineEntries = repository.getEntriesForContact(saved.uuid)
                        activeContact = saved
                        activeContactUuid = saved.uuid
                    }
                }
            },
            onDelete = editingContact?.let { target ->
                {
                    showContactSheet = false
                    askDeleteContact(target.uuid)
                }
            }
        )
    }

    fun finishOnboarding() {
        repository.prefs.onboardingDone = true
        onboarding = null
    }

    val accessLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        finishOnboarding()
        triggerSync(silent = false)
    }

    onboarding?.let { step ->
        OnboardingScreen(
            step = step,
            requestCode = { phone -> repository.requestOtp(serverUrl, phone) },
            verifyCode = { phone, code ->
                repository.verifyOtp(serverUrl, phone, code).map { auth ->
                    cloudProvider = CloudProvider.PHP_HOST
                    serverUrl = repository.prefs.serverUrl
                    user = auth.user
                    isLoggedIn = true
                    lastSyncTime = repository.prefs.lastSyncTime
                    onboarding = OnboardingStep.PERMISSIONS
                }
            },
            onSkip = { finishOnboarding() },
            onAllowAccess = {
                val wanted = buildList {
                    add(Manifest.permission.READ_CONTACTS)
                    add(Manifest.permission.RECORD_AUDIO)
                    add(Manifest.permission.CAMERA)
                    if (android.os.Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                }
                wanted.forEach { repository.prefs.markPermissionRequested(it) }
                accessLauncher.launch(wanted.toTypedArray())
            }
        )
    }

    syncProgress?.let { (fraction, label) -> SyncProgressOverlay(fraction, label) }

    contactPendingDelete?.let { (contact, count) ->
        ConfirmDeleteDialog(
            title = "حذف «${contact.name}»",
            message = if (count == 0) "این فرد حذف شود؟"
                else "این فرد و ${PersianDate.toPersianDigits(count.toString())} مورد ثبت‌شده برای او حذف می‌شوند.",
            onConfirm = {
                contactPendingDelete = null
                scope.launch {
                    repository.getEntriesForContact(contact.uuid).forEach { ReminderScheduler.cancel(context, it.uuid) }
                    if (activeContactUuid == contact.uuid) {
                        activeContactUuid = null
                        activeContact = null
                    }
                    val at = repository.deleteContact(contact.uuid)
                    reloadAll()
                    undo = "حذف شد" to suspend {
                        repository.restoreContact(contact.uuid, at)
                        repository.getEntriesForContact(contact.uuid).forEach { syncReminder(it) }
                        reloadAll()
                    }
                }
            },
            onDismiss = { contactPendingDelete = null }
        )
    }

    actionForm?.let { form ->
        val e = form.item?.entry
        key(form) {
            ActionCard(
                form = form,
                people = summaries.map { it.contact },
                onClose = { plan -> actionForm = null; if (plan != null) saveAction(e, plan) },
                onOpenPerson = e?.takeIf { form.item.contactName.isNotBlank() }?.let { old -> { plan -> actionForm = null; if (plan != null) saveAction(old, plan); openFollowItem(old) } },
                onDone = e?.takeIf { !it.isDone }?.let { old -> { plan -> actionForm = null; if (plan != null) saveAction(old, plan); outcomeFor = plan?.let { applyPlan(old, it) } ?: old } },
                onDelete = e?.let { { actionForm = null; deleteEntriesWithUndo(listOf(it.uuid)) } }
            )
        }
    }

    outcomeFor?.let { e ->
        OutcomeCard(
            entry = e, title = if (Meeting.isMeeting(e)) Meeting.topic(e).ifBlank { Meeting.TITLE } else e.content.lineSequence().firstOrNull { it.isNotBlank() } ?: e.type.label,
            onDismiss = { outcomeFor = null }, onOutcome = { out -> outcomeFor = null; recordOutcome(e, out) }
        )
    }

    MoneyHost { message, back -> undo = message to back }

    SmsHost { d, text ->
        scope.launch {
            val current = timelineEntries.firstOrNull { it.uuid == d.entry.uuid } ?: d.entry
            repository.updateSmsStatus(current, SmsStatus.OPENED, d.contact.phone)
            reloadAll()
            openSms(d.contact, d.entry.uuid, text)
        }
    }

    meetingForm?.let { form ->
        val now = remember(form) { System.currentTimeMillis() }
        MeetingCard(
            isNew = form.entry == null,
            initialAt = form.entry?.dueAt ?: form.dayStart?.let { Meeting.timeOn(it, now) },
            initialTopic = form.entry?.let { Meeting.topic(it) }.orEmpty(),
            initialRemind = form.entry == null || form.entry.reminderAt != null,
            canSms = false,
            people = summaries.map { it.contact },
            initialContact = form.entry?.let { e -> summaries.firstOrNull { it.contact.uuid == e.contactUuid }?.contact },
            onDelete = form.entry?.let { e -> { meetingForm = null; deleteEntriesWithUndo(listOf(e.uuid)) } },
            onDismiss = { meetingForm = null },
            onConfirm = { draft -> meetingForm = null; saveMeeting(form.entry, draft) }
        )
    }

    GlassHost()

    undo?.let { current ->
        LaunchedEffect(current) {
            delay(6000)
            if (undo === current) undo = null
        }
        Popup(alignment = Alignment.BottomCenter, offset = IntOffset(0, with(LocalDensity.current) { -96.dp.roundToPx() })) {
            UndoBar(current.first, onUndo = {
                undo = null
                scope.launch { current.second() }
            })
        }
    }

    if (showImportSheet) {
        NotesImportSheet(
            onDismiss = { showImportSheet = false },
            onPickAppleFile = { appleFileLauncher.launch(arrayOf("application/zip", "text/html", "text/plain", "*/*")) },
            onImportAppleText = { text ->
                scope.launch {
                    val res = repository.importAppleNotesFromText(text)
                    showImportSheet = false
                    reloadAll()
                    currentTab = MainTab.NOTES
                    Toast.makeText(context, "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت اپل اضافه شد.", Toast.LENGTH_LONG).show()
                }
            },
            onPickGoogleKeepFile = { googleKeepFileLauncher.launch(arrayOf("application/zip", "application/json", "text/html", "text/plain", "*/*")) },
            onImportGoogleKeepText = { text ->
                scope.launch {
                    val res = repository.importGoogleKeepFromText(text)
                    showImportSheet = false
                    reloadAll()
                    currentTab = MainTab.NOTES
                    Toast.makeText(context, "${PersianDate.toPersianDigits(res.importedNotes.toString())} یادداشت گوگل کیپ اضافه شد.", Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (showPinSheet) {
        val bioReady = biometricEnabled && canUseBiometric(activity)
        PinLockSheet(
            mode = pinMode,
            unlockTitle = pinSheetTitle,
            biometricAvailable = bioReady,
            onVerifyPin = { repository.prefs.verifyPin(it) },
            onPinSet = {
                repository.prefs.setPin(it)
                hasPin = true
            },
            onUnlocked = {
                showPinSheet = false
                val act = pendingLockAction
                pendingLockAction = null
                // یک فریم صبر تا پنجره‌ی قبلی بسته شود و مرحله‌ی بعد از صفر شروع شود
                scope.launch { withFrameNanos { }; act?.invoke() }
            },
            onRequestBiometric = {
                if (activity != null && bioReady) {
                    launchBiometricPrompt(
                        activity = activity,
                        onSuccess = {
                            showPinSheet = false
                            val act = pendingLockAction
                            pendingLockAction = null
                            act?.invoke()
                        }
                    )
                }
            },
            onDismiss = {
                showPinSheet = false
                pendingLockAction = null
            }
        )
    }

    if (showCloudSheet) {
        CloudSignInSheet(
            isLoggedIn = isLoggedIn,
            connectedLabel = repository.prefs.activeEndpointLabel(),
            onContinueSupabase = {
                showCloudSheet = false
                repository.prefs.cloudProvider = CloudProvider.SUPABASE
                cloudProvider = CloudProvider.SUPABASE
                isLoggedIn = repository.prefs.isLoggedIn
                user = repository.prefs.userProfile()
                lastSyncTime = repository.prefs.lastSyncTime
                currentTab = MainTab.SETTINGS
                if (isLoggedIn) triggerSync(silent = false)
            },
            onUsePhpHost = {
                showCloudSheet = false
                repository.prefs.cloudProvider = CloudProvider.PHP_HOST
                cloudProvider = CloudProvider.PHP_HOST
                isLoggedIn = repository.prefs.isLoggedIn
                user = repository.prefs.userProfile()
                lastSyncTime = repository.prefs.lastSyncTime
                currentTab = MainTab.SETTINGS
            },
            onDismiss = { showCloudSheet = false }
        )
    }

    permDialogKind?.let { kind ->
        val (title, msg) = when (kind) {
            "mic" -> "دسترسی به میکروفون" to "برای ضبط پیام صوتی، لطفاً اجازه دسترسی به میکروفون را از تنظیمات برنامه فعال کنید."
            "contacts" -> "دسترسی به مخاطبین" to "برای اضافه کردن مخاطبان گوشی، لطفاً اجازه دسترسی به مخاطبین را از تنظیمات برنامه فعال کنید."
            "camera" -> "دسترسی به دوربین" to "برای گرفتن عکس و پیوست به یادداشت، لطفاً اجازه دسترسی به دوربین را از تنظیمات برنامه فعال کنید."
            else -> "دسترسی به گالری" to "برای انتخاب عکس از گالری، لطفاً اجازه دسترسی به تصاویر را از تنظیمات برنامه فعال کنید یا از پنجره انتخاب سیستم استفاده کنید."
        }
        PermissionSettingsDialog(
            title = title,
            message = msg,
            fallbackLabel = if (kind == "gallery") "انتخاب با پنجره سیستم" else null,
            onFallback = if (kind == "gallery") ({
                permDialogKind = null
                launchGalleryPickerNow()
            }) else null,
            onOpenSettings = {
                permDialogKind = null
                openAppSettings(context)
            },
            onDismiss = { permDialogKind = null }
        )
    }
}
