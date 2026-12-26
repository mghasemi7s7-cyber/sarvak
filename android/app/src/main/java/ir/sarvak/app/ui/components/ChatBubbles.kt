package ir.sarvak.app.ui.components

import android.util.Patterns
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ActionPriority
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.util.OkrCodec
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.ActionLanes
import ir.sarvak.app.util.Ink
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.Outcomes
import ir.sarvak.app.util.PersianDate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow

/** جای زائده‌ی کوچک کنار حباب؛ همه‌ی حباب‌ها این جا را دارند تا لبه‌هایشان در یک خط بماند. */
private val TAIL = 6.dp
private val CORNER = 19.dp

/** حباب پیام: گوشه‌های گرد، و برای آخرین پیام هر دسته یک دنباله‌ی کوچک رو به گوینده. */
class BubbleShape(private val mine: Boolean, private val tail: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val t = TAIL.toPx()
        val r = CORNER.toPx().coerceAtMost(size.height / 2f)
        val w = size.width
        val h = size.height
        val body = Path().apply { addRoundRect(RoundRect(Rect(if (mine) 0f else t, 0f, if (mine) w - t else w, h), CornerRadius(r))) }
        if (!tail) return Outline.Generic(body)
        fun x(v: Float) = if (mine) w - v else v
        val drop = Path().apply {
            moveTo(x(t), h - r)
            cubicTo(x(t), h - 6.dp.toPx(), x(t * 0.72f), h - 2.dp.toPx(), x(0f), h - 0.4.dp.toPx())
            cubicTo(x(t * 0.9f), h + 0.4.dp.toPx(), x(t * 1.9f), h - 1.2.dp.toPx(), x(t * 2.7f), h - 4.6.dp.toPx())
            lineTo(x(t * 2.7f), h - r)
            close()
        }
        Outline.Generic(Path().apply { op(body, drop, PathOperation.Union) })
    }
}

/** رنگ‌های درون یک حباب. */
class BubbleInk(val text: Color, val soft: Color, val link: Color, val accent: Color, val bad: Color)

@Composable
private fun isNight() = LocalSarvakColors.current.groupedBg == Color(0xFF000000)

@Composable
fun chatPaper(): Color = if (isNight()) Color.Black else Color.White

@Composable
fun chatGrey(): Color = if (isNight()) Color(0xFF26252A) else Color(0xFFE9E9EB)

@Composable
private fun inkOf(sent: Boolean): BubbleInk {
    val extra = LocalSarvakColors.current
    return if (sent) BubbleInk(Color.White, Color.White.copy(alpha = 0.82f), Color.White, Color.White, Color.White)
    else BubbleInk(MaterialTheme.colorScheme.onSurface, if (isNight()) Color(0xFF9B9BA1) else Color(0xFF6A6A70), if (isNight()) Color(0xFF4DA3FF) else Color(0xFF0068DA), extra.note, extra.red)
}

/**
 * زمینه‌ی حباب. آنچه به دست خود فرد رسیده آبی است و مثل آی‌مسیج رنگش به جای حباب در صفحه بستگی دارد:
 * بالا روشن‌تر، پایین پررنگ‌تر.
 */
private fun Modifier.bubbleFill(shape: Shape, sent: Boolean, grey: Color): Modifier = composed {
    val screen = LocalConfiguration.current.screenHeightDp
    var y by remember { mutableFloatStateOf(0f) }
    this.then(if (sent) Modifier.onGloballyPositioned { y = it.positionInRoot().y } else Modifier).clip(shape).drawBehind {
        if (sent) drawRect(Brush.verticalGradient(listOf(Color(0xFF3BA6FF), Color(0xFF0A78F5)), startY = -y, endY = screen.dp.toPx() - y))
        else drawRect(grey)
    }
}

/** نشانی‌های اینترنتی داخل متن، قابل لمس. */
private fun linked(text: String, link: Color): AnnotatedString {
    val found = Patterns.WEB_URL.toRegex().findAll(text).filter { m -> m.value.contains("://") || m.value.startsWith("www.") }.toList()
    if (found.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        found.forEach { m ->
            val url = if (m.value.contains("://")) m.value else "https://${m.value}"
            addLink(LinkAnnotation.Url(url, TextLinkStyles(SpanStyle(color = link, textDecoration = TextDecoration.Underline))), m.range.first, m.range.last + 1)
        }
    }
}

/** متنی که حرف فارسی دارد از راست چیده می‌شود، متن انگلیسی از چپ. */
private fun sideOf(text: String): TextAlign = if (text.any { it in '\u0600'..'\u06FF' }) TextAlign.Right else TextAlign.Left

private val JUNK = listOf("☐", "□", "|")

private fun kindOf(e: EntryEntity): Pair<ImageVector, String>? = when {
    e.isLocked || e.mediaType == "image" || e.mediaType == "audio" -> null
    Meeting.isMeeting(e) -> Icons.Rounded.CalendarMonth to Meeting.TITLE
    e.type == EntryType.ACTION -> Icons.Rounded.Checklist to e.type.label
    e.type == EntryType.DEAL -> Icons.Rounded.Paid to e.type.label
    e.type == EntryType.OKR -> Icons.Rounded.TrackChanges to e.type.label
    e.type == EntryType.FEEDBACK -> Icons.Rounded.RateReview to e.type.label
    else -> null
}

@Composable
private fun kindColor(e: EntryEntity): Color {
    val extra = LocalSarvakColors.current
    return when {
        Meeting.isMeeting(e) -> extra.red
        e.type == EntryType.ACTION -> extra.action
        e.type == EntryType.DEAL -> extra.deal
        e.type == EntryType.OKR -> Color(0xFF5856D6)
        else -> extra.feedback
    }
}

/** پیامی که با پیامک فرستاده شده و لغو نشده؛ سمت راست و آبی. */
fun reached(e: EntryEntity): Boolean = !e.isLocked && e.sentViaSms && e.smsStatus != SmsStatus.CANCELLED

/** کارت مستقل، با عکس فرد در گوشه‌ی خودش. */
fun isChatCard(e: EntryEntity): Boolean = !e.isLocked && e.mediaType != "image" && e.mediaType != "audio" && (e.type == EntryType.OKR || e.type == EntryType.DEAL || Meeting.isMeeting(e))

/**
 * یک ردیف گفتگو. [last] یعنی آخرین حباب از یک دسته‌ی پشت سر هم؛ دنباله و عکس فقط کنار آن می‌آید.
 * [receipt] نوشته‌ی ریز زیر آخرین پیامک است.
 */
@Composable
fun ChatRow(
    entry: EntryEntity, contact: ContactEntity, last: Boolean, receipt: String?,
    isPlayingVoice: Boolean, voiceProgress: Float,
    onToggleVoicePlay: () -> Unit, onOpenImage: (String) -> Unit, onToggleDone: () -> Unit, onToggleSubtask: (String) -> Unit,
    onOpen: () -> Unit, onOpenMenu: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val sent = reached(entry)
    val card = isChatCard(entry)
    val kind = kindOf(entry)
    // تا خودش نرسیده، نام و عکس و ساعتش هم دیده نمی‌شود
    val onTheWay by remember(entry.uuid) { derivedStateOf { Landing.uuid == entry.uuid && (Landing.ghost || Landing.flight in 0f..0.7f) } }
    val around by animateFloatAsState(if (onTheWay) 0f else 1f, if (onTheWay) snap() else tween(180), label = "around")
    val fade = Modifier.graphicsLayer { alpha = around }
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalAlignment = if (sent) Alignment.End else Alignment.Start) {
        val edge = Modifier.padding(start = if (sent || card) 6.dp else 48.dp, end = 12.dp)
        if (kind != null) Row(edge.then(fade).padding(top = 8.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(kind.first, contentDescription = null, tint = kindColor(entry), modifier = Modifier.size(17.dp))
            Text(kind.second, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
            val more = detailsOf(entry, contact.name)
            if (more.isNotEmpty()) Text(more, fontSize = 13.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = extra.mutedText)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (sent) Arrangement.End else Arrangement.Start, verticalAlignment = Alignment.Bottom) {
            if (sent) TimeBeside(entry.createdAt, fade)
            else if (!card) Box(Modifier.width(34.dp).then(fade), contentAlignment = Alignment.BottomStart) {
                if (last) ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 30.dp, photoUri = contact.avatarUri)
            }
            Box(Modifier.weight(1f, fill = false)) {
                val touch = Modifier.iosPressClickable(onLongClick = onOpenMenu, onClick = onOpen)
                if (card) KindCard(entry, contact, sent, touch)
                else Bubble(entry, sent, last, touch, isPlayingVoice, voiceProgress, onToggleVoicePlay, onOpenImage, onToggleDone, onToggleSubtask, onOpenMenu)
            }
            if (!sent) TimeBeside(entry.createdAt, fade)
        }
        if (receipt != null) Text(receipt, fontSize = 12.sp, lineHeight = 18.sp, color = extra.mutedText, modifier = Modifier.padding(end = 10.dp, top = 2.dp))
    }
}

@Composable
private fun TimeBeside(at: Long, modifier: Modifier) {
    Text(
        PersianDate.formatTime(at), fontSize = 11.5.sp, lineHeight = 16.sp, maxLines = 1, softWrap = false, color = LocalSarvakColors.current.mutedText,
        modifier = modifier.padding(horizontal = 6.dp).padding(bottom = 6.dp)
    )
}

private fun detailsOf(e: EntryEntity, who: String): String = buildList {
    if (e.type == EntryType.ACTION && !Meeting.isMeeting(e)) {
        add(ActionLanes.title(ActionLanes.of(e), who))
        if (e.priority > 0) add(ActionPriority.fromLevel(e.priority).label)
        if (e.repeatRule.isNotEmpty()) add(ActionRepeat.fromKey(e.repeatRule).label)
    }
    Outcomes.label(e).takeIf { it.isNotEmpty() }?.let { add(it) }
    if (e.type == EntryType.OKR) OkrCodec.decode(e.subtasksJson).period.takeIf { it.isNotBlank() }?.let { add(it) }
    if (e.type == EntryType.DEAL && e.isDone) add("تسویه شد")
}.joinToString(" · ")

@Composable
private fun Bubble(
    entry: EntryEntity, sent: Boolean, last: Boolean, touch: Modifier, isPlayingVoice: Boolean, voiceProgress: Float,
    onToggleVoicePlay: () -> Unit, onOpenImage: (String) -> Unit, onToggleDone: () -> Unit, onToggleSubtask: (String) -> Unit, onOpenMenu: () -> Unit
) {
    val ink = inkOf(sent)
    val shape = remember(sent, last) { BubbleShape(sent, last) }
    val grey = chatGrey()
    val fill = Modifier.landing(entry.uuid).bubbleFill(shape, sent, grey)
    val inner = Modifier.padding(start = if (sent) 0.dp else TAIL, end = if (sent) TAIL else 0.dp)
    if (entry.isLocked) {
        Row(fill.then(touch).then(inner).padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = ink.accent, modifier = Modifier.size(17.dp))
            Text("نکته‌ی قفل‌شده", fontSize = 16.sp, lineHeight = 25.sp, color = ink.text)
        }
        return
    }
    val caption = entry.content.trim().takeIf { it.isNotEmpty() && it != "تصویر پیوست‌شده" && it != "یادداشت صوتی" }
    if (entry.mediaType == "image") {
        Column(horizontalAlignment = if (sent) Alignment.End else Alignment.Start, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(inner.landing(entry.uuid)) { PhotoBubble(entry.mediaLocalPath, onClick = onOpenImage, onLongClick = onOpenMenu) }
            if (caption != null) Box(Modifier.bubbleFill(shape, sent, grey).then(touch).then(inner)) { BubbleText(caption, ink) }
        }
        return
    }
    if (entry.mediaType == "audio") {
        Column(fill.iosPressClickable(onLongClick = onOpenMenu, onClick = onToggleVoicePlay).then(inner).width(236.dp)) {
            VoiceNoteBubble(isPlaying = isPlayingVoice, progress = voiceProgress, durationMs = entry.mediaDurationMs, onTogglePlay = onToggleVoicePlay, color = Color.Transparent, ink = ink.text)
            if (caption != null) Box(touch) { BubbleText(caption, ink) }
        }
        return
    }
    val isAction = entry.type == EntryType.ACTION
    val faded = isAction && entry.isDone
    Column(fill.then(touch).then(inner).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            if (isAction) TickCircle(
                entry.isDone, 24.dp, closed = Outcomes.isUnfinished(entry),
                modifier = Modifier.padding(top = 2.dp, end = 10.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleDone)
                    .semantics { contentDescription = if (entry.isDone) "برگرداندن" else "ثبت نتیجه" }
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(Modifier.weight(1f, fill = false)) {
                    val lines = remember(entry.content) { entry.content.lines().map { it.trim() }.filter { it.isNotEmpty() && it !in JUNK } }
                    val title = if (entry.type == EntryType.NOTE) entry.title.trim() else ""
                    if (title.isNotEmpty()) Text(title, fontSize = 17.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, textAlign = sideOf(title), color = ink.text)
                    val body = lines.joinToString("\n")
                    if (body.isNotEmpty()) Text(
                        remember(body, ink.link) { linked(body, ink.link) }, textAlign = sideOf(body), fontSize = 17.sp, lineHeight = 27.sp, maxLines = 14, overflow = TextOverflow.Ellipsis,
                        textDecoration = if (faded) TextDecoration.LineThrough else null, color = if (faded) ink.soft else ink.text
                    )
                }
            }
        }
        val drawing = remember(entry.richJson) { Ink.firstOf(entry.richJson) }
        if (drawing.isNotEmpty()) InkThumb(drawing, Modifier.padding(vertical = 6.dp).width(230.dp).height(130.dp))
        if (isAction) Subtasks(entry, ink, onToggleSubtask)
        if (entry.type == EntryType.FEEDBACK) Text(
            if (entry.isDone) "انجام شد" else "در حال انجام", fontSize = 13.sp, lineHeight = 21.sp, color = ink.link,
            modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleDone)
        )
        DueLine(entry, ink)
    }
}

@Composable
private fun BubbleText(text: String, ink: BubbleInk) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(remember(text, ink.link) { linked(text, ink.link) }, textAlign = sideOf(text), fontSize = 17.sp, lineHeight = 27.sp, maxLines = 14, overflow = TextOverflow.Ellipsis, color = ink.text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
    }
}

@Composable
private fun DueLine(entry: EntryEntity, ink: BubbleInk) {
    val at = entry.reminderAt ?: entry.dueAt ?: return
    val late = entry.type == EntryType.ACTION && !entry.isDone && entry.dueAt != null && entry.dueAt < System.currentTimeMillis()
    val color = if (late) ink.bad else ink.soft
    Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(if (entry.reminderAt != null && !entry.isDone) Icons.Rounded.NotificationsActive else Icons.Rounded.Schedule, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text("${if (late) "گذشته از موعد · " else ""}${PersianDate.formatShortDate(at)} · ${PersianDate.formatTime(at)}", fontSize = 13.sp, lineHeight = 21.sp, color = color)
    }
}

@Composable
private fun Subtasks(entry: EntryEntity, ink: BubbleInk, onToggle: (String) -> Unit) {
    val steps = remember(entry.subtasksJson) { ActionSubtaskCodec.decode(entry.subtasksJson) }
    if (steps.isEmpty()) return
    Column(Modifier.padding(vertical = 4.dp)) {
        steps.forEach { st ->
            Row(
                Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onToggle(st.id) }.padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(if (st.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null, tint = if (st.done) ink.accent else ink.soft, modifier = Modifier.size(19.dp))
                Text(st.text, fontSize = 15.sp, lineHeight = 23.sp, textDecoration = if (st.done) TextDecoration.LineThrough else null, color = if (st.done) ink.soft else ink.text)
            }
        }
    }
}

/** جلسه، معامله و OKR: کارتی با یک نشان بزرگ در وسط، نام پررنگ زیر آن و عکس فرد در گوشه. */
@Composable
private fun KindCard(entry: EntryEntity, contact: ContactEntity, sent: Boolean, touch: Modifier) {
    val ink = inkOf(sent)
    val shape = RoundedCornerShape(18.dp)
    val lines = remember(entry.content) { entry.content.lines().map { it.trim() }.filter { it.isNotEmpty() && it !in JUNK } }
    Box(Modifier.padding(start = if (sent) 0.dp else 6.dp, end = if (sent) TAIL else 0.dp).landing(entry.uuid)) {
        Column(Modifier.widthIn(max = 262.dp).fillMaxWidth().bubbleFill(shape, sent, chatGrey()).then(touch).padding(horizontal = 16.dp, vertical = 14.dp)) {
            when {
                entry.type == EntryType.OKR -> Goal(entry, ink)
                entry.type == EntryType.DEAL -> {
                    val money = entry.amount?.let { PersianDate.formatMoney(it) }
                    if (money != null) Text(
                        money, fontSize = 22.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = ink.text, textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp)
                    )
                    val first = lines.firstOrNull().orEmpty().let { l -> if (money != null) l.removeSuffix("— $money").trim() else l }
                    CardWords(first, lines.drop(1).joinToString("\n"), ink)
                    val way = when {
                        first.startsWith("پرداخت") || first.startsWith("فروش") -> "طلب شما"
                        first.startsWith("دریافت") || first.startsWith("خرید") -> "بدهی شما"
                        else -> null
                    }
                    if (way != null && !first.contains("طلب") && !first.contains("بدهی")) Text(way, fontSize = 13.sp, lineHeight = 21.sp, color = ink.soft, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                }
                else -> {
                    val at = entry.dueAt ?: entry.createdAt
                    CalendarTile(at, Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp, bottom = 12.dp))
                    CardWords(Meeting.topic(entry).ifBlank { "جلسه با ${contact.name}" }, if (entry.dueAt != null) Meeting.whenLabel(at) else "", ink)
                    if (entry.isDone) Text(if (Outcomes.isUnfinished(entry)) "برگزار نشد" else "برگزار شد", fontSize = 13.sp, lineHeight = 21.sp, color = ink.soft, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Box(Modifier.align(Alignment.TopEnd).padding(8.dp).border(2.dp, chatPaper(), CircleShape).padding(2.dp)) {
            ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 28.dp, photoUri = contact.avatarUri)
        }
    }
}

@Composable
private fun CardWords(title: String, more: String, ink: BubbleInk) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(Modifier.fillMaxWidth()) {
            if (title.isNotEmpty()) Text(title, modifier = Modifier.fillMaxWidth(), textAlign = sideOf(title), fontSize = 17.sp, lineHeight = 27.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis, color = ink.text)
            if (more.isNotEmpty()) Text(more, modifier = Modifier.fillMaxWidth(), textAlign = sideOf(more), fontSize = 14.sp, lineHeight = 23.sp, maxLines = 4, overflow = TextOverflow.Ellipsis, color = ink.soft)
        }
    }
}

/** برگه‌ی تقویم با نوار قرمز، مثل نشان تقویم گوشی. */
@Composable
private fun CalendarTile(at: Long, modifier: Modifier) {
    val parts = remember(at) { PersianDate.formatDate(at).split(' ') }
    Column(modifier.size(66.dp).clip(RoundedCornerShape(15.dp)).background(Color.White), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(22.dp).background(Color(0xFFFF3B30)), contentAlignment = Alignment.Center) {
            Text(parts.getOrNull(1).orEmpty(), fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = Color.White)
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(parts.firstOrNull().orEmpty(), fontSize = 25.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1C1E)) }
    }
}

@Composable
private fun Goal(entry: EntryEntity, ink: BubbleInk) {
    val data = remember(entry.subtasksJson) { OkrCodec.decode(entry.subtasksJson) }
    val progress by animateFloatAsState(data.overallProgress / 100f, spring(dampingRatio = 0.8f, stiffness = 360f), label = "goalRing")
    val color = if (ink.text == Color.White && ink.link == Color.White) Color.White else if (isNight()) Color(0xFF7D7AFF) else Color(0xFF5856D6)
    Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(70.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(progress = { 1f }, color = color.copy(alpha = 0.20f), strokeWidth = 7.dp, trackColor = Color.Transparent, modifier = Modifier.fillMaxSize())
            CircularProgressIndicator(progress = { progress }, color = color, strokeWidth = 7.dp, trackColor = Color.Transparent, strokeCap = StrokeCap.Round, modifier = Modifier.fillMaxSize())
            Text("${PersianDate.toPersianDigits(data.overallProgress.toString())}٪", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ink.text)
        }
    }
    CardWords(entry.content.trim(), "", ink)
    data.keyResults.forEach { kr ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(kr.title, textAlign = sideOf(kr.title), fontSize = 14.sp, lineHeight = 23.sp, color = ink.soft, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ink.text)
            }
        }
    }
    DueLine(entry, ink)
}

/** پیامی که همین حالا فرستاده شد و هنوز در راه جای خودش است. */
class SendFlight(val text: String, val sms: Boolean, val from: Rect) { val stamp = Landing.stamp }

/**
 * حرکت فرستادن آی‌مسیج: متن از همان جایی که نوشته شده بلند می‌شود، حباب کمی کش می‌آید، از جایش اندکی رد می‌شود و می‌نشیند.
 */
@Composable
fun FlyingBubble(flight: SendFlight, onLanded: () -> Unit) {
    val rise = remember(flight) { Animatable(0f) }
    val slide = remember(flight) { Animatable(0f) }
    val shape = remember(flight) { BubbleShape(flight.sms, true) }
    val grey = chatGrey()
    var own by remember(flight) { mutableStateOf(Size.Zero) }
    LaunchedEffect(flight) {
        Landing.ghost = true
        try {
            withTimeoutOrNull(900) { snapshotFlow { Landing.rect.takeIf { Landing.stamp != flight.stamp } }.first { it != null && it.height > 0f } }
                ?.let {
                    launch { slide.animateTo(1f, spring(dampingRatio = 0.9f, stiffness = 210f)) }
                    rise.animateTo(1f, spring(dampingRatio = 0.64f, stiffness = 230f))
                }
        } finally { Landing.flown = Landing.stamp; Landing.ghost = false; onLanded() }
    }
    val side = LocalConfiguration.current.screenWidthDp.dp
    Box(Modifier.fillMaxSize().clearAndSetSemantics { }) {
        Box(
            Modifier.onGloballyPositioned { own = Size(it.size.width.toFloat(), it.size.height.toFloat()) }.graphicsLayer {
                val inset = 14.dp.toPx() + if (flight.sms) 0f else TAIL.toPx()
                val start = Offset(flight.from.left - inset, flight.from.bottom + 8.dp.toPx() - own.height)
                val to = Landing.rect?.takeIf { Landing.stamp != flight.stamp && it.height > 0f }
                val p = rise.value
                translationX = start.x + ((to?.left ?: start.x) - start.x) * slide.value
                translationY = start.y + ((to?.top ?: start.y) - start.y) * p
                // کش آمدن به اندازه‌ی سرعت
                val pull = (kotlin.math.abs(rise.velocity) * 0.022f).coerceAtMost(0.16f)
                transformOrigin = TransformOrigin(if (flight.sms) 1f else 0f, 1f)
                scaleY = 1f + pull
                scaleX = 1f - pull * 0.35f
            }.widthIn(max = bubbleMax(side)).bubbleFill(shape, flight.sms, grey)
                .padding(start = if (flight.sms) 0.dp else TAIL, end = if (flight.sms) TAIL else 0.dp)
        ) { BubbleText(flight.text, inkOf(flight.sms)) }
    }
}

/** پهن‌ترین حباب، پس از عکس و ساعت کنارش. */
private fun bubbleMax(screen: Dp): Dp = screen - 20.dp - 34.dp - 44.dp
