package ir.sarvak.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.Ink
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.hidden
import ir.sarvak.app.util.RichBlockType
import ir.sarvak.app.util.RichDocumentEngine
import java.io.File
import kotlin.math.roundToInt

/**
 * نگه‌داشتن انگشت روی یادداشت: ردیف از جای خودش بلند می‌شود، به پیش‌نمایش تبدیل می‌شود
 * و منو از زیر آن بیرون می‌آید. هنگام بستن همان مسیر را برمی‌گردد.
 */
@Composable
fun NotePeekContextOverlay(
    note: NoteWithMeta?,
    anchor: Rect?,
    row: @Composable (NoteWithMeta) -> Unit,
    onDismiss: () -> Unit,
    onOpen: (NoteWithMeta) -> Unit,
    onShare: (NoteWithMeta) -> Unit,
    onMove: (NoteWithMeta) -> Unit,
    onDelete: (NoteWithMeta) -> Unit,
    onTogglePin: (NoteWithMeta) -> Unit,
    onToggleLock: (NoteWithMeta) -> Unit,
    onDuplicate: (NoteWithMeta) -> Unit
) {
    var shown by remember { mutableStateOf<NoteWithMeta?>(null) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(note) {
        if (note != null) {
            shown = note
            progress.animateTo(1f, spring(dampingRatio = 0.80f, stiffness = 430f))
        } else if (shown != null) {
            progress.animateTo(0f, spring(dampingRatio = 1f, stiffness = 700f))
            shown = null
        }
    }
    val item = shown ?: return
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val ink = MaterialTheme.colorScheme.onSurface
    val cardColor = if (item.entry.bgColor == 0) (if (isDark) Color(0xFF2C2C2E) else extra.cardBg) else noteTintColor(item.entry.bgColor)
    val noTouch = remember { MutableInteractionSource() }
    var origin by remember { mutableStateOf(Offset.Zero) }

    Box(
        Modifier
            .fillMaxSize()
            .drawBehind { drawRect(Color.Black.copy(alpha = 0.22f * progress.value.coerceIn(0f, 1f))) }
            .clickable(noTouch, indication = null, onClick = onDismiss)
    ) {
        Layout(
            modifier = Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() },
            content = {
                Box(
                    Modifier
                        .graphicsLayer {
                            shape = RoundedCornerShape(28.dp)
                            clip = true
                            shadowElevation = 22.dp.toPx() * progress.value.coerceIn(0f, 1f)
                        }
                        .background(cardColor)
                        .clickable(remember { MutableInteractionSource() }, indication = null) { if (note != null) onOpen(item) }
                ) {
                    // هر دو لایه اندازه‌ی ثابت خود را دارند تا متن در هر فریم دوباره چیده نشود
                    Layout(content = {
                        Box(Modifier.graphicsLayer { alpha = ((progress.value - 0.15f) / 0.45f).coerceIn(0f, 1f) }) { NotePeekContent(item.entry) }
                        Box(Modifier.graphicsLayer { alpha = (1f - progress.value / 0.45f).coerceIn(0f, 1f) }) { row(item) }
                    }) { layers, c ->
                        val placed = layers.map { it.measure(Constraints(minWidth = c.maxWidth, maxWidth = c.maxWidth)) }
                        layout(c.maxWidth, placed[0].height.coerceIn(c.minHeight, c.maxHeight)) { placed.forEach { it.place(0, 0) } }
                    }
                }
                Box(
                    Modifier
                        .graphicsLayer {
                            val p = progress.value
                            alpha = ((p - 0.25f) / 0.5f).coerceIn(0f, 1f)
                            scaleX = 0.45f + 0.55f * p
                            scaleY = scaleX
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            shape = RoundedCornerShape(34.dp)
                            clip = true
                            shadowElevation = 16.dp.toPx() * p.coerceIn(0f, 1f)
                        }
                        .background(if (isDark) Color(0xFF2C2C2E) else Color(0xFFF3F3F5))
                        .clickable(remember { MutableInteractionSource() }, indication = null) { }
                ) {
                    Column(Modifier.width(250.dp).padding(top = 10.dp, bottom = 10.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                            PeekQuick("اشتراک", Icons.Rounded.IosShare, ink, Modifier.weight(1f)) { onShare(item) }
                            PeekQuick("انتقال", Icons.Rounded.Folder, ink, Modifier.weight(1f)) { onMove(item) }
                            PeekQuick("حذف", Icons.Rounded.Delete, extra.red, Modifier.weight(1f)) { onDelete(item) }
                        }
                        HorizontalDivider(thickness = 0.75.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                        PeekRow(if (item.entry.isPinned) "برداشتن سنجاق" else "سنجاق یادداشت", Icons.Outlined.PushPin) { onTogglePin(item) }
                        PeekRow(
                            if (item.entry.isLocked) "باز کردن قفل" else "قفل یادداشت",
                            if (item.entry.isLocked) Icons.Outlined.LockOpen else NotesGlyphs.Lock
                        ) { onToggleLock(item) }
                        PeekRow("تکثیر یادداشت", Icons.Outlined.ContentCopy) { onDuplicate(item) }
                    }
                }
            }
        ) { children, limits ->
            val w = limits.maxWidth
            val h = limits.maxHeight
            val edge = 16.dp.roundToPx()
            val gap = 14.dp.roundToPx()
            val menu = children[1].measure(Constraints(maxWidth = w - edge * 2, maxHeight = h))
            val cardW = w - edge * 2
            val natural = children[0].maxIntrinsicHeight(cardW)
            val roof = (h - menu.height - gap - edge * 3).coerceAtLeast(120.dp.roundToPx())
            val cardH = natural.coerceIn(minOf(180.dp.roundToPx(), roof), minOf(420.dp.roundToPx(), roof))
            val from = anchor?.translate(-origin.x, -origin.y)
                ?: Rect(Offset(edge.toFloat(), (h - cardH) / 2f), androidx.compose.ui.geometry.Size(cardW.toFloat(), cardH * 0.8f))
            val top = from.top.roundToInt().coerceIn(edge, (h - edge * 2 - menu.height - gap - cardH).coerceAtLeast(edge))
            val p = progress.value
            val x = lerp(from.left, edge.toFloat(), p)
            val y = lerp(from.top, top.toFloat(), p)
            val cw = lerp(from.width, cardW.toFloat(), p).roundToInt().coerceAtLeast(1)
            val ch = lerp(from.height, cardH.toFloat(), p).roundToInt().coerceAtLeast(1)
            val card = children[0].measure(Constraints.fixed(cw, ch))
            layout(w, h) {
                menu.place((w - menu.width) / 2, (y + ch + gap * p).roundToInt())
                card.place(x.roundToInt(), y.roundToInt())
            }
        }
    }
}

/** متن یادداشت همان‌طور که در صفحه‌ی خودش دیده می‌شود، راست‌به‌چپ. */
@Composable
private fun NotePeekContent(e: EntryEntity) {
    val extra = LocalSarvakColors.current
    if (e.hidden) {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(NotesGlyphs.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(34.dp))
            Text("یادداشت قفل‌شده", style = MaterialTheme.typography.titleMedium)
        }
        return
    }
    val blocks = remember(e.uuid, e.updatedAt) { RichDocumentEngine.loadDocument(e.title, e.content, e.richJson).blocks.take(16) }
    val thumb = remember(e.mediaLocalPath) {
        e.mediaLocalPath?.takeIf { e.mediaType == "image" && it.isNotBlank() && File(it).exists() }?.let { MediaUtils.loadBitmapThumbnail(it, 600) }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (thumb != null) {
                Image(thumb.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(14.dp)))
            }
            blocks.forEach { b ->
                val rtl = RichDocumentEngine.detectParagraphIsRtl(b.text, defaultRtl = true)
                val size = when (b.type) { RichBlockType.TITLE -> 24; RichBlockType.HEADING -> 20; RichBlockType.SUBHEADING -> 18; else -> 17 }
                when (b.type) {
                    RichBlockType.DRAWING -> InkView(remember(b.ink) { Ink.decode(b.ink) })
                    RichBlockType.TABLE -> Column(Modifier.fillMaxWidth().border(0.75.dp, extra.hairline)) {
                        b.rows.take(4).forEach { cells ->
                            Row(Modifier.fillMaxWidth()) {
                                cells.forEach { cell ->
                                    Text(cell, fontSize = 15.sp, maxLines = 1, color = extra.bodyText, modifier = Modifier.weight(1f).border(0.4.dp, extra.hairline).heightIn(min = 34.dp).padding(6.dp))
                                }
                            }
                        }
                    }
                    else -> Row(verticalAlignment = Alignment.CenterVertically) {
                        when (b.type) {
                            RichBlockType.CHECKLIST -> {
                                Box(
                                    Modifier.size(20.dp).clip(CircleShape)
                                        .then(if (b.checked) Modifier.background(extra.note) else Modifier.border(1.5.dp, Color(0xFFC2C2C6), CircleShape)),
                                    contentAlignment = Alignment.Center
                                ) { if (b.checked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                                Spacer(Modifier.width(14.dp))
                            }
                            RichBlockType.BULLET, RichBlockType.NUMBERED -> Text("•  ", color = extra.note)
                            else -> Unit
                        }
                        Text(
                            b.text,
                            style = TextStyle(
                                fontFamily = Vazirmatn, fontSize = size.sp, lineHeight = (size * 1.5f).sp,
                                fontWeight = if (size > 17) FontWeight.Bold else FontWeight.Normal, color = extra.bodyText,
                                textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr,
                                textAlign = if (rtl) TextAlign.Right else TextAlign.Left
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeekQuick(label: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).iosPressClickable(onClick = onClick).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
        Text(label, fontSize = 13.sp, color = tint, maxLines = 1)
    }
}

@Composable
private fun PeekRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(start = 30.dp, end = 20.dp).height(43.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}
