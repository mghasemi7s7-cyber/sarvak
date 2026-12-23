package ir.sarvak.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn

/**
 * شیت ورود و همگام‌سازی ابری دقیقاً مطابق اسکرین‌شات ۵ (iOS 26 Modal Sheet)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudSignInSheet(
    isLoggedIn: Boolean,
    connectedLabel: String,
    onContinueSupabase: () -> Unit,
    onUsePhpHost: () -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF5F5F7),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // نوار بالا: دکمه دایره‌ای ضربدر + عنوان وسط‌چین (مطابق اسکرین‌شات ۵)
            Box(modifier = Modifier.fillMaxWidth()) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 4.dp,
                    alphaLight = 0.95f,
                    alphaDark = 0.85f,
                    modifier = Modifier
                        .size(38.dp)
                        .align(Alignment.CenterStart)
                        .clickable(onClick = onDismiss)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "بستن",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = if (isLoggedIn) "همگام‌سازی ابری" else "ورود به فضای ابری",
                    fontFamily = Vazirmatn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.height(22.dp))

            // کارت گروه‌بندی‌شده با ۳ آیکون مربعی رنگی (سبز / آبی / بنفش) دقیقاً مطابق اسکرین‌شات ۵
            Surface(
                color = if (isDark) Color(0xFF2C2C2E) else Color(0xFFEBEBEF),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    CloudFeatureRow(
                        icon = Icons.Rounded.Sync,
                        badgeColor = Color(0xFF34C759),
                        title = "همگام‌سازی در همه دستگاه‌ها",
                        subtitle = "یادداشت‌ها، پوشه‌ها و مخاطبان روی همه گوشی‌هایتان به‌روز می‌مانند."
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = extra.hairline,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    CloudFeatureRow(
                        icon = Icons.Rounded.Cloud,
                        badgeColor = Color(0xFF007AFF),
                        title = "پشتیبان‌گیری خودکار رایگان",
                        subtitle = "تمام متن‌ها، عکس‌ها و ویس‌ها در فضای ابری رایگان ذخیره می‌شوند."
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = extra.hairline,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    CloudFeatureRow(
                        icon = Icons.Rounded.VerifiedUser,
                        badgeColor = Color(0xFF7B61FF),
                        title = "فضای اختصاصی و امن",
                        subtitle = if (isLoggedIn) "متصل به: $connectedLabel"
                        else "اطلاعات شما فقط برای حساب شخصی خودتان قابل دسترسی است."
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // دکمه آبی تمام‌عرض دقیقاً مطابق اسکرین‌شات ۵
            Button(
                onClick = onContinueSupabase,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF007AFF),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (isLoggedIn) "مدیریت و همگام‌سازی الان" else "ادامه با Supabase رایگان",
                    fontFamily = Vazirmatn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = onUsePhpHost) {
                Text(
                    text = "اتصال به هاست اشتراکی ایران (PHP)",
                    fontFamily = Vazirmatn,
                    fontSize = 13.sp,
                    color = Color(0xFF007AFF)
                )
            }

            Text(
                text = "هر زمان مایل باشید می‌توانید بدون پاک‌شدن داده‌ها به هاست شخصی خود منتقل شوید.",
                fontFamily = Vazirmatn,
                fontSize = 11.5.sp,
                color = extra.mutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CloudFeatureRow(
    icon: ImageVector,
    badgeColor: Color,
    title: String,
    subtitle: String
) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = Vazirmatn,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = Vazirmatn,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = extra.mutedText
            )
        }
    }
}
