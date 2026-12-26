package ir.sarvak.app.ui.components

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.SarvakApp
import ir.sarvak.app.data.local.Preferences
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.SmsKind
import ir.sarvak.app.util.SmsText

private val TONES = listOf("رسمی", "صمیمی")

/** کارت‌های پیامک از هر جای برنامه باز می‌شوند. */
object SmsUi {
    data class Draft(val entry: EntryEntity, val contact: ContactEntity, val kind: SmsKind)

    var draft by mutableStateOf<Draft?>(null)
    var texts by mutableStateOf(false)
}

@Composable
fun SmsHost(onSend: (SmsUi.Draft, String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { (context.applicationContext as SarvakApp).repository.prefs }
    // با بستن برنامه، کارت باز نمی‌ماند تا بار بعد جلوی صفحه بیاید؛ چرخاندن گوشی آن را نمی‌بندد
    DisposableEffect(Unit) { onDispose { if ((context as? Activity)?.isFinishing == true) { SmsUi.draft = null; SmsUi.texts = false } } }
    SmsUi.draft?.let { d -> key(d) { SmsDraftCard(d, prefs, onDismiss = { SmsUi.draft = null }) { text -> SmsUi.draft = null; onSend(d, text) } } }
    if (SmsUi.texts) SmsTextsCard(prefs) { SmsUi.texts = false }
}

/** متن آماده، پیش از رفتن به پیامک: خواندن، اگر لازم بود تغییر، فرستادن. لحن هر فرد یادش می‌ماند. */
@Composable
private fun SmsDraftCard(draft: SmsUi.Draft, prefs: Preferences, onDismiss: () -> Unit, onSend: (String) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    var friendly by remember { mutableStateOf(prefs.isFriendly(draft.contact.uuid)) }
    // تغییر دستی هر لحن جدا نگه داشته می‌شود تا با عوض کردن لحن گم نشود
    val edited = remember { mutableStateMapOf<Boolean, String>() }
    var always by remember { mutableStateOf<String?>(null) }
    fun keep() { always?.let { SmsText.save(prefs, draft.kind, friendly, it) }; always = null }

    GlassCard(onLeave = { if (always != null) keep() else onDismiss() }) {
        val template = always
        if (template != null) TemplateEditor(draft.kind, friendly, template, { always = it }) { keep() }
        else {
            // همین‌جا ساخته می‌شود تا تغییر متن همیشگی همان لحظه دیده شود
            val text = edited[friendly] ?: SmsText.compose(SmsText.template(prefs, draft.kind, friendly), draft.entry, draft.contact)
            CardHeader(Icons.Outlined.Sms, "پیامک به ${draft.contact.name}")
            CardSegments(TONES, if (friendly) 1 else 0) { friendly = it == 1; prefs.setFriendly(draft.contact.uuid, friendly) }
            CardField(text, "متن پیامک", "متن پیامک", maxLines = 12) { edited[friendly] = it }
            CardTools(enabled = text.isNotBlank(), onDone = { keyboard?.hide(); onSend(text.trim()) }, label = "رفتن به پیامک") {
                CardTool(Icons.Outlined.EditNote, "متن همیشگی") { keyboard?.hide(); always = SmsText.template(prefs, draft.kind, friendly) }
                val parts = SmsText.parts(text.trim())
                if (parts > 1) Text("${PersianDate.toPersianDigits(parts.toString())} پیامک", fontSize = 13.sp, maxLines = 1, color = LocalSarvakColors.current.mutedText)
            }
        }
    }
}

/** تنظیمات: متن همیشگی هر نوع، برای هر دو لحن. */
@Composable
private fun SmsTextsCard(prefs: Preferences, onDismiss: () -> Unit) {
    var kind by remember { mutableStateOf<SmsKind?>(null) }
    var friendly by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    fun open(k: SmsKind, tone: Boolean) { kind = k; friendly = tone; text = SmsText.template(prefs, k, tone) }
    fun keep() { kind?.let { SmsText.save(prefs, it, friendly, text) } }

    GlassCard(onLeave = { if (kind != null) { keep(); kind = null } else onDismiss() }) {
        val k = kind
        if (k == null) Column {
            CardQuestion("متن پیامک‌ها")
            SmsKind.entries.forEach { CardLink(it.label, if (SmsText.isChanged(prefs, it)) "متن شما" else null) { open(it, false) } }
        } else TemplateEditor(k, friendly, text, { text = it }, onTone = { keep(); open(k, it) }) { keep(); kind = null }
    }
}

@Composable
private fun TemplateEditor(kind: SmsKind, friendly: Boolean, text: String, onChange: (String) -> Unit, onTone: ((Boolean) -> Unit)? = null, onDone: () -> Unit) {
    CardHeader(Icons.Outlined.EditNote, if (onTone == null) "متن همیشگی ${kind.label} · ${TONES[if (friendly) 1 else 0]}" else kind.label)
    if (onTone != null) CardSegments(TONES, if (friendly) 1 else 0) { onTone(it == 1) }
    CardField(text, "متن همیشگی", "متن همیشگی پیامک", maxLines = 12, onChange = onChange)
    Text(
        "این‌ها خودشان پر می‌شوند: ${kind.tokens.joinToString(" ") { "{$it}" }}\nاگر یکی خالی باشد، خطش فرستاده نمی‌شود.",
        fontSize = 13.sp, lineHeight = 21.sp, color = LocalSarvakColors.current.mutedText, modifier = Modifier.padding(horizontal = 4.dp)
    )
    CardTools(enabled = true, onDone = onDone) {
        if (text.trim() != kind.original(friendly)) CardTool(Icons.Rounded.RestartAlt, "برگشت به متن اول") { onChange(kind.original(friendly)) }
    }
}
