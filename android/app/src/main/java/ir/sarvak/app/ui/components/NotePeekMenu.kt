package ir.sarvak.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.RichNoteUtils
import kotlinx.coroutines.delay
import java.io.File

/**
 * منوی لمس طولانی Haptic Touch (Peek & Pop) دقیقاً مطابق iOS Apple Notes:
 * - پیش‌نمایش زنده یادداشت (rounded 24dp, scale 0.86 -> 1.0 spring bounce)
 * - منوی شیشه‌ای جداشده در پایین با نوار ۳ ستونه (Share / Move / Delete) + لیست عمودی (Pin / Lock / Duplicate)
 */
@Composable
fun NotePeekContextOverlay(
    note: NoteWithMeta?,
    onDismiss: () -> Unit,
    onOpen: (NoteWithMeta) -> Unit,
    onShare: (NoteWithMeta) -> Unit,
    onMove: (NoteWithMeta) -> Unit,
    onDelete: (NoteWithMeta) -> Unit,
    onTogglePin: (NoteWithMeta) -> Unit,
    onToggleLock: (NoteWithMeta) -> Unit,
    onDuplicate: (NoteWithMeta) -> Unit
) {
    if (note == null) return
    val extra = LocalSarvakColors.current
    val e = note.entry

    var shown by remember(e.uuid) { mutableStateOf(false) }
    LaunchedEffect(e.uuid) { shown = true }

    val scrimAlpha by animateFloatAsState(
        targetValue = if (shown) 0.24f else 0f,
        animationSpec = tween(220),
        label = "peekScrim"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.86f,
        animationSpec = IosMotion.ContextBounceSpring,
        label = "peekCardScale"
    )
    val menuScale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.82f,
        animationSpec = IosMotion.ContextBounceSpring,
        label = "peekMenuScale"
    )
    val menuAlpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(180),
        label = "peekMenuAlpha"
    )

    val (title, preview) = remember(e.uuid, e.title, e.content, e.isLocked) {
        if (e.isLocked) (e.title.ifBlank { "یادداشت قفل‌شده" }) to "برای مشاهده محتوا ابتدا قفل را باز کنید."
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    val thumb = remember(e.mediaLocalPath, e.isLocked) {
        if (!e.isLocked && e.mediaType == "image" && !e.mediaLocalPath.isNullOrBlank() && File(e.mediaLocalPath).exists()) {
            MediaUtils.loadBitmapThumbnail(e.mediaLocalPath, 600)
        } else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrimAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // کارت پیش‌نمایش زنده (rounded 24dp)
            Surface(
                color = if (e.bgColor == 0) extra.cardBg else noteTintColor(e.bgColor),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 300.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = menuAlpha
                    }
                    .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.22f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onOpen(note) }
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (e.isLocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(16.dp))
                        Text(
                            text = title,
                            fontFamily = Vazirmatn,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = PersianDate.formatDateTime(e.updatedAt),
                        fontFamily = Vazirmatn,
                        fontSize = 12.sp,
                        color = extra.mutedText
                    )
                    if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Text(
                        text = preview,
                        fontFamily = Vazirmatn,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = extra.bodyText,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // منوی شیشه‌ای جداشده در پایین (نوار ۳ ستونه + لیست عمودی تک‌رنگ مشابه مرجع iOS 26)
            LiquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                elevation = 20.dp,
                alphaLight = 0.94f,
                alphaDark = 0.90f,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .graphicsLayer {
                        scaleX = menuScale
                        scaleY = menuScale
                        alpha = menuAlpha
                    }
            ) {
                Column {
                    // نوار ۳ ستونه بالا: Share / Move / Delete
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PeekQuickIcon("اشتراک‌گذاری", Icons.Rounded.IosShare, MaterialTheme.colorScheme.onSurface) { onShare(note) }
                        PeekQuickIcon("انتقال", Icons.AutoMirrored.Rounded.DriveFileMove, MaterialTheme.colorScheme.onSurface) { onMove(note) }
                        PeekQuickIcon("حذف", Icons.Rounded.Delete, extra.red) { onDelete(note) }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                    // لیست عمودی تک‌رنگ آرام (دقیقاً مطابق روح مینیمال اپل)
                    PeekListRow(
                        label = if (e.isPinned) "برداشتن سنجاق" else "سنجاق یادداشت",
                        icon = Icons.Rounded.PushPin,
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = { onTogglePin(note) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                    PeekListRow(
                        label = if (e.isLocked) "باز کردن قفل" else "قفل یادداشت",
                        icon = if (e.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = { onToggleLock(note) }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                    PeekListRow(
                        label = "تکثیر یادداشت",
                        icon = Icons.Rounded.ContentCopy,
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = { onDuplicate(note) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PeekQuickIcon(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 11.5.sp, color = tint, maxLines = 1)
    }
}

@Composable
private fun PeekListRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}
