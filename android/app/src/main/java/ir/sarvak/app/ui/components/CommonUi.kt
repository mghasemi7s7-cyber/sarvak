package ir.sarvak.app.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.ui.theme.AvatarPalette
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.ui.theme.softFor
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val contactPhotoCache = android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(120)

@Composable
fun ContactAvatar(
    name: String,
    colorIndex: Int,
    size: Dp = 40.dp,
    photoUri: String? = null
) {
    val context = LocalContext.current
    val bg = AvatarPalette[abs(colorIndex) % AvatarPalette.size]
    val initial = name.trim().firstOrNull()?.toString() ?: "م"

    val photoBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = photoUri?.let { contactPhotoCache.get(it) },
        key1 = photoUri
    ) {
        if (photoUri.isNullOrBlank()) {
            value = null
            return@produceState
        }
        contactPhotoCache.get(photoUri)?.let { cached ->
            value = cached
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            try {
                val uri = when {
                    photoUri.startsWith("content://") || photoUri.startsWith("file://") -> Uri.parse(photoUri)
                    else -> Uri.fromFile(java.io.File(photoUri))
                }
                val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    android.graphics.BitmapFactory.decodeStream(stream, null, bounds)
                }
                var sample = 1
                while (bounds.outWidth / sample > 256 || bounds.outHeight / sample > 256) sample *= 2
                val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    android.graphics.BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                }
            } catch (_: Throwable) {
                null
            }?.also { bmp ->
                contactPhotoCache.put(photoUri, bmp)
            }
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap!!,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.40f).sp
            )
        }
    }
}

@Composable
fun AppleSmartFolderCard(
    title: String,
    count: Int,
    icon: ImageVector,
    iconTint: Color,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    // همیشه رنگ مات (Opaque) روی Surface سایه‌دار تا سایه از زیر کارت بیرون نزند!
    val bgColor = extra.cardBg
    val borderStroke = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, iconTint.copy(alpha = 0.55f)) else null
    Surface(
        modifier = modifier
            .iosPressScale(pressedScale = 0.96f, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = if (isDark) 0.dp else 1.5.dp,
        border = borderStroke,
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = PersianDate.toPersianDigits(count.toString()),
                    fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) Color(0xFFEBEBF5).copy(alpha = 0.78f) else Color(0xFF5C5C60),
                maxLines = 1
            )
        }
    }
}

@Composable
fun TypePill(type: EntryType) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val fg = if (!isDark && type == EntryType.NOTE) Color(0xFFB8860B) else extra.colorFor(type)
    Surface(
        color = extra.softFor(type),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = type.label,
            color = fg,
            fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SmallBadge(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = text,
            color = fg,
            fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun VoiceNoteBubble(
    isPlaying: Boolean,
    progress: Float,
    durationMs: Int?,
    onTogglePlay: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val waveHeights = listOf(0.35f, 0.7f, 0.5f, 0.9f, 0.45f, 0.8f, 0.6f, 0.95f, 0.4f, 0.75f, 0.55f, 0.85f, 0.5f, 0.65f, 0.35f, 0.7f, 0.45f, 0.8f)

    val inf = rememberInfiniteTransition(label = "voice")
    val pulse by inf.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "pulse"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = extra.noteSoft,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(extra.note)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "توقف" else "پخش",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                waveHeights.forEachIndexed { idx, baseH ->
                    val frac = idx.toFloat() / waveHeights.size
                    val active = frac <= progress
                    val animScale = if (isPlaying && active) pulse else 1f
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height((22f * baseH * animScale).dp.coerceAtLeast(4.dp))
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (active) extra.note else extra.mutedText.copy(alpha = 0.4f))
                    )
                }
            }

            Text(
                text = MediaUtils.formatDuration(durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// همه‌ی عکس‌ها یک اندازه‌اند، هر ابعادی که داشته باشند؛ عکس کامل با لمس باز می‌شود
private val PHOTO_WIDTH = 196.dp
private val PHOTO_HEIGHT = 147.dp

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun PhotoBubble(localPath: String?, onClick: (String) -> Unit, onLongClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = localPath) {
        value = withContext(Dispatchers.IO) { localPath?.takeIf { it.isNotBlank() }?.let { MediaUtils.loadBitmapThumbnail(it, 900) } }
    }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val touch = Modifier.size(PHOTO_WIDTH, PHOTO_HEIGHT).clip(RoundedCornerShape(20.dp)).combinedClickable(
        onLongClick = { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress); onLongClick() },
        onClick = { if (bitmap != null && localPath != null) onClick(localPath) }
    )
    val bmp = bitmap
    if (bmp != null) Image(
        bitmap = bmp.asImageBitmap(), contentDescription = "عکس", contentScale = ContentScale.Crop,
        modifier = touch
    ) else Box(touch.background(extra.searchBg), contentAlignment = Alignment.Center) {
        Text("عکس روی این گوشی نیست", fontSize = 14.sp, color = extra.mutedText)
    }
}

@Composable
fun ImageNotePreview(
    localPath: String?,
    onClick: (String) -> Unit
) {
    if (localPath.isNullOrBlank()) return
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = localPath) {
        value = withContext(Dispatchers.IO) { MediaUtils.loadBitmapThumbnail(localPath, 900) }
    }
    bitmap?.let { bmp ->
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "تصویر پیوست‌شده",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onClick(localPath) }
        )
    }
}

@Composable
fun ImageLightboxDialog(
    imagePath: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = imagePath) {
        value = withContext(Dispatchers.IO) { MediaUtils.loadBitmapThumbnail(imagePath, 1800) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 4f)
                        if (scale > 1f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            bitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "نمایش کامل تصویر",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = Color.White)
            }
        }
    }
}

fun categoryColor(key: String?): Color = when (key) {
    "customer" -> Color(0xFF248A3D)
    "employee" -> Color(0xFF5856D6)
    "supplier" -> Color(0xFFAF52DE)
    "colleague" -> Color(0xFF007AFF)
    "friend" -> Color(0xFFFF9500)
    "family" -> Color(0xFFFF2D55)
    "other" -> Color(0xFF6C6C70)
    else -> Color(0xFF8E8E93)
}

fun resolveCategoryLabel(key: String?, custom: List<ir.sarvak.app.data.model.CustomContactCategory>): String {
    if (key.isNullOrBlank()) return ""
    custom.firstOrNull { it.key == key }?.let { return it.label }
    val built = ir.sarvak.app.data.model.ContactCategory.fromKey(key)
    return if (built != ir.sarvak.app.data.model.ContactCategory.NONE) built.label else key
}

fun resolveCategoryColor(key: String?, custom: List<ir.sarvak.app.data.model.CustomContactCategory>): Color {
    if (key.isNullOrBlank()) return Color(0xFF8E8E93)
    custom.firstOrNull { it.key == key }?.let { return AvatarPalette[abs(it.colorIndex) % AvatarPalette.size] }
    return categoryColor(key)
}

@Composable
fun NewCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (label: String, colorIndex: Int) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var colorIdx by remember { mutableStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دسته جدید", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("نام دسته (مثلاً کارکنان، مشتریان ویژه)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarPalette.take(7).forEachIndexed { idx, col ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(col.copy(alpha = if (colorIdx == idx) 1f else 0.35f))
                                .then(if (colorIdx == idx) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { colorIdx = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (label.isNotBlank()) onCreate(label.trim(), colorIdx) }, enabled = label.isNotBlank()) {
                Text("ایجاد", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn) }
        }
    )
}

@Composable
fun EditCategoryDialog(
    initialLabel: String,
    initialColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (label: String, colorIndex: Int) -> Unit
) {
    var label by remember(initialLabel) { mutableStateOf(initialLabel) }
    var colorIdx by remember(initialColorIndex) { mutableStateOf(initialColorIndex) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش دسته", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("نام دسته") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarPalette.take(7).forEachIndexed { idx, col ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(col.copy(alpha = if (colorIdx == idx) 1f else 0.35f))
                                .then(if (colorIdx == idx) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { colorIdx = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (label.isNotBlank()) onSave(label.trim(), colorIdx) }, enabled = label.isNotBlank()) {
                Text("ذخیره", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn) }
        }
    )
}

@Composable
fun QuickCategoryPickerDialog(
    contactName: String,
    currentCategory: String?,
    customCategories: List<ir.sarvak.app.data.model.CustomContactCategory>,
    onDismiss: () -> Unit,
    onSelect: (categoryKey: String) -> Unit,
    onCreateNew: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val yellow = extra.note
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        SarvakMenuSurface(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = 10.dp)) {
                Text(
                    text = "انتقال «$contactName» به دسته",
                    fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                    fontSize = 17.sp, lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(bottom = 4.dp))
                val items = buildList {
                    add("" to "بدون دسته")
                    val overriddenKeys = customCategories.map { it.key }.toSet()
                    customCategories.forEach { add(it.key to it.label) }
                    ir.sarvak.app.data.model.ContactCategory.entries
                        .filter { it.key.isNotEmpty() && it.key !in overriddenKeys }
                        .forEach { add(it.key to it.label) }
                }
                items.forEachIndexed { idx, (key, label) ->
                    val selected = currentCategory == key
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosPressClickable { onSelect(key) }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                            fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = yellow, modifier = Modifier.size(19.dp))
                        }
                    }
                    if (idx < items.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 18.dp))
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(top = 4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosPressClickable { onCreateNew() }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = yellow, modifier = Modifier.size(19.dp))
                    Text(
                        text = "ساخت دسته جدید",
                        fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = yellow
                    )
                }
            }
        }
    }
}

fun galleryReadPermission(): String =
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        android.Manifest.permission.READ_MEDIA_IMAGES
    } else {
        android.Manifest.permission.READ_EXTERNAL_STORAGE
    }

fun openAppSettings(context: android.content.Context) {
    runCatching {
        val intent = Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }.onFailure {
        android.widget.Toast.makeText(context, "تنظیمات برنامه باز نشد.", android.widget.Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun PermissionSettingsDialog(
    title: String,
    message: String,
    fallbackLabel: String? = null,
    onFallback: (() -> Unit)? = null,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val yellow = extra.note
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        SarvakMenuSurface(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                Text(
                    text = title,
                    fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                    fontSize = 15.sp,
                    color = extra.mutedText
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = yellow, contentColor = Color(0xFF1C1C1E)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("باز کردن تنظیمات", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontWeight = FontWeight.SemiBold)
                }
                if (fallbackLabel != null && onFallback != null) {
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onFallback, modifier = Modifier.fillMaxWidth()) {
                        Text(fallbackLabel, fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, color = extra.action)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("انصراف", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, color = extra.mutedText)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditorSheet(
    existing: ContactEntity?,
    balance: ir.sarvak.app.data.model.ContactBalance? = null,
    customCategories: List<ir.sarvak.app.data.model.CustomContactCategory> = emptyList(),
    onCreateCustomCategory: ((String, Int) -> String)? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, company: String, category: String, tags: String, summary: String, avatarUri: String?) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val extra = LocalSarvakColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var company by remember { mutableStateOf(existing?.company ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var tags by remember { mutableStateOf(existing?.tags ?: "") }
    var summary by remember { mutableStateOf(existing?.summaryNote ?: "") }
    var avatarUri by remember { mutableStateOf(existing?.avatarUri) }
    var showNewCatDialog by remember { mutableStateOf(false) }
    var showGalleryPermDialog by remember { mutableStateOf(false) }

    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val saveAvatarUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                val saved = MediaUtils.saveCompressedImage(context, uri)
                if (saved != null) {
                    withContext(Dispatchers.Main) {
                        avatarUri = saved.second.absolutePath
                    }
                }
            }
        }
    }
    val avatarPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri -> saveAvatarUri(uri) }
    val avatarFallbackPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri -> saveAvatarUri(uri) }
    val launchAvatarPickerSafe: () -> Unit = {
        runCatching {
            avatarPicker.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }.onFailure {
            runCatching { avatarFallbackPicker.launch("image/*") }
                .onFailure {
                    android.widget.Toast.makeText(context, "باز کردن گالری امکان‌پذیر نیست.", android.widget.Toast.LENGTH_SHORT).show()
                }
        }
    }
    val avatarPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchAvatarPickerSafe()
        else showGalleryPermDialog = true
    }
    val requestAvatarGallery: () -> Unit = {
        val perm = galleryReadPermission()
        if (androidx.core.content.ContextCompat.checkSelfPermission(context, perm) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            launchAvatarPickerSafe()
        } else {
            runCatching { avatarPermLauncher.launch(perm) }
                .onFailure { launchAvatarPickerSafe() }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) { Text("انصراف") }
                Text(
                    text = if (existing == null) "فرد جدید" else "مشخصات",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = { onSave(name.trim(), phone.trim(), company.trim(), category, tags.trim(), summary.trim(), avatarUri) },
                    enabled = name.trim().isNotEmpty()
                ) {
                    Text("ذخیره", fontWeight = FontWeight.Bold)
                }
            }

            // پیش‌نمایش و انتخاب عکس مشخصات
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.iosPressScale(pressedScale = 0.94f) {
                        requestAvatarGallery()
                    }
                ) {
                    ContactAvatar(
                        name = name.ifBlank { "م" },
                        colorIndex = existing?.avatarColor ?: abs(name.hashCode()),
                        size = 82.dp,
                        photoUri = avatarUri
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = { requestAvatarGallery() }) {
                        Text(if (avatarUri.isNullOrBlank()) "افزودن عکس" else "تغییر عکس", color = extra.action)
                    }
                    if (!avatarUri.isNullOrBlank()) {
                        TextButton(onClick = { avatarUri = null }) {
                            Text("حذف عکس", color = extra.red)
                        }
                    }
                }
            }

            // نمایش مانده حساب در مشخصات (در صورت ثبت معامله)
            if (balance != null && balance.dealCount > 0) {
                val net = balance.netBalance
                val bCol = when {
                    net > 0L -> extra.sms
                    net < 0L -> extra.red
                    else -> extra.mutedText
                }
                val bLbl = when {
                    net > 0L -> "طلب از این فرد: ${PersianDate.formatMoney(net)}"
                    net < 0L -> "بدهی به این فرد: ${PersianDate.formatMoney(-net)}"
                    else -> "حساب تسویه‌شده"
                }
                Surface(
                    color = bCol.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(bLbl, fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = bCol)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "پرداختی: ${PersianDate.formatMoney(balance.paidTotal)}  ·  دریافتی: ${PersianDate.formatMoney(balance.receivedTotal)}",
                            fontFamily = ir.sarvak.app.ui.theme.Vazirmatn,
                            fontSize = 12.sp,
                            color = extra.bodyText
                        )
                    }
                }
            }

            // انتخاب دسته (پیش‌فرض + دسته‌های سفارشی کاربر + گزینه «کارمند» برای OKR)
            Text("دسته", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = extra.mutedText)
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val overriddenKeys = customCategories.map { it.key }.toSet()
                val builtIns = ir.sarvak.app.data.model.ContactCategory.entries.filter { it.key !in overriddenKeys }
                items(count = builtIns.size) { idx ->
                    val cat = builtIns[idx]
                    val active = category == cat.key
                    val cCol = categoryColor(cat.key)
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) cCol else extra.searchBg)
                            .iosPressScale { category = cat.key }
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cat.label, fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) Color.White else extra.bodyText)
                    }
                }
                items(count = customCategories.size) { idx ->
                    val cc = customCategories[idx]
                    val active = category == cc.key
                    val cCol = AvatarPalette[abs(cc.colorIndex) % AvatarPalette.size]
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) cCol else extra.searchBg)
                            .iosPressScale { category = cc.key }
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cc.label, fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontSize = 13.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) Color.White else extra.bodyText)
                    }
                }
                if (onCreateCustomCategory != null) {
                    item {
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(extra.actionSoft)
                                .iosPressScale { showNewCatDialog = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+ دسته جدید", fontFamily = ir.sarvak.app.ui.theme.Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = extra.action)
                        }
                    }
                }
            }

            if (showGalleryPermDialog) {
                PermissionSettingsDialog(
                    title = "دسترسی به گالری",
                    message = "برای انتخاب عکس این فرد، اجازه دسترسی به گالری را از تنظیمات گوشی فعال کنید یا از پنجره انتخاب سیستم استفاده کنید.",
                    fallbackLabel = "انتخاب با پنجره سیستم",
                    onFallback = {
                        showGalleryPermDialog = false
                        launchAvatarPickerSafe()
                    },
                    onOpenSettings = {
                        showGalleryPermDialog = false
                        openAppSettings(context)
                    },
                    onDismiss = { showGalleryPermDialog = false }
                )
            }

            if (showNewCatDialog && onCreateCustomCategory != null) {
                NewCategoryDialog(
                    onDismiss = { showNewCatDialog = false },
                    onCreate = { lbl, colIdx ->
                        val createdKey = onCreateCustomCategory(lbl, colIdx)
                        category = createdKey
                        showNewCatDialog = false
                    }
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("نام و نام خانوادگی") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("شماره موبایل / تلفن") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text("شرکت / سمت") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("برچسب‌ها (با ویرگول)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("یادداشت خلاصه خصوصی") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (existing != null && onDelete != null) {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("حذف این فرد و همه یادداشت‌هایش", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesImportSheet(
    onDismiss: () -> Unit,
    onPickAppleFile: () -> Unit,
    onImportAppleText: (String) -> Unit,
    onPickGoogleKeepFile: () -> Unit,
    onImportGoogleKeepText: (String) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSarvakColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isGoogleTab by remember { mutableStateOf(false) }
    var pastedText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isGoogleTab) extra.feedback else extra.note),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text("ایمپورت یادداشت‌ها", style = MaterialTheme.typography.titleLarge)
            }

            // انتخاب منبع: اپل نوت یا گوگل کیپ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extra.searchBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (!isGoogleTab) extra.cardBg else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isGoogleTab = false }
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Apple Notes",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!isGoogleTab) MaterialTheme.colorScheme.onSurface else extra.mutedText
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isGoogleTab) extra.cardBg else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isGoogleTab = true }
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Google Keep (گوگل نوت)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isGoogleTab) MaterialTheme.colorScheme.onSurface else extra.mutedText
                        )
                    }
                }
            }

            if (!isGoogleTab) {
                Surface(color = extra.groupedBg, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "روش ۱ (رسمی از سایت اپل): در privacy.apple.com وارد شوید ← Request a copy of your data ← iCloud Notes و فایل ZIP ارسال‌شده را اینجا انتخاب کنید.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "روش ۲ (سریع): از icloud.com/notes متن‌ها را کپی و پایین Paste کنید (با --- جدا کنید).",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://privacy.apple.com"))) } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("privacy.apple.com", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.icloud.com/notes"))) } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("icloud.com/notes", maxLines = 1)
                    }
                }

                Button(
                    onClick = onPickAppleFile,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.note, contentColor = Color(0xFF1C1C1E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("انتخاب فایل ZIP / HTML / TXT اپل")
                }
            } else {
                Surface(color = extra.groupedBg, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "روش ۱ (رسمی از Google Takeout): وارد takeout.google.com شوید، فقط گزینه Keep را تیک بزنید و فایل ZIP خروجی گوگل را اینجا انتخاب کنید (پشتیبانی کامل از عنوان، چک‌لیست، برچسب، تاریخ، عکس و ویس).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "روش ۲ (سریع): از keep.google.com یا اپ Google Keep متن یادداشت‌ها را کپی و پایین Paste کنید (با --- جدا کنید).",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://takeout.google.com"))) } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("takeout.google.com", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://keep.google.com"))) } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("keep.google.com", maxLines = 1)
                    }
                }

                Button(
                    onClick = onPickGoogleKeepFile,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.feedback),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("انتخاب فایل ZIP / JSON / HTML گوگل کیپ")
                }
            }

            OutlinedTextField(
                value = pastedText,
                onValueChange = { pastedText = it },
                label = { Text(if (isGoogleTab) "یا Paste سریع از Google Keep" else "یا Paste سریع از icloud.com/notes") },
                placeholder = { Text("یادداشت اول...\n---\nیادداشت دوم...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (pastedText.isNotBlank()) {
                        if (isGoogleTab) onImportGoogleKeepText(pastedText) else onImportAppleText(pastedText)
                        pastedText = ""
                    }
                },
                enabled = pastedText.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isGoogleTab) "ایمپورت متن به پوشه گوگل کیپ" else "ایمپورت متن به پوشه اپل")
            }
        }
    }
}
