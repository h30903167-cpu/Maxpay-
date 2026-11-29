package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MaxBgDark
import com.example.ui.theme.MaxBluePrimary
import com.example.ui.theme.MaxBorderDark
import com.example.ui.theme.MaxCyanAccent
import com.example.ui.theme.MaxDividerDark
import com.example.ui.theme.MaxSuccessGreen
import com.example.ui.theme.MaxSurfaceDark
import com.example.ui.theme.MaxSurfaceElevated
import com.example.ui.theme.MaxTextMuted
import com.example.ui.theme.MaxTextPrimary
import com.example.ui.theme.MaxTextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MaxPayTopBar(
    title: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    trailing: @Composable () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaxBgDark)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp)
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .minimumInteractiveComponentSize()
                        .testTag("topbar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = MaxTextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = title,
                color = MaxTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailing()
            }
        }
        HorizontalDivider(color = MaxDividerDark, thickness = 0.7.dp)
    }
}

@Composable
fun MaxPayLogoCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp),
        color = Color(0xFFF6F8FC),
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Custom M + payment wave mark matching brand aesthetic
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0052B4), Color(0xFF0B84FF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_maxpay_icon),
                    contentDescription = "MaxPay Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "MaxPay",
                    color = Color(0xFF004C97),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = "UPI NATIVE AGENT",
                    color = Color(0xFF4A6B8C),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }
        }
    }
}

@Composable
fun UserAvatarBadge(sizeDp: Int = 52) {
    Image(
        painter = painterResource(id = R.drawable.img_user_avatar),
        contentDescription = "Agent Avatar",
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(1.5.dp, MaxBorderDark, CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun FloatingSupportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(54.dp)
            .shadow(8.dp, CircleShape)
            .testTag("floating_support_button"),
        shape = CircleShape,
        color = Color(0xFFEBF3FF)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF67E8F9), Color(0xFFDBEAFE))
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Default.HeadsetMic,
                contentDescription = "Customer Service",
                tint = Color(0xFF4338CA),
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    BUY("buy", "Buy"),
    UPI("upi", "UPI"),
    TEAM("team", "Team"),
    MINE("mine", "Mine")
}

@Composable
fun MaxPayBottomBar(
    currentRoute: String,
    onSelectTab: (MainTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF13161C))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = MaxDividerDark, thickness = 0.8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                val tint = if (selected) MaxBluePrimary else MaxTextMuted
                val icon = when (tab) {
                    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                    MainTab.BUY -> if (selected) Icons.Filled.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
                    MainTab.UPI -> if (selected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle
                    MainTab.TEAM -> if (selected) Icons.Filled.IosShare else Icons.Outlined.IosShare
                    MainTab.MINE -> if (selected) Icons.Filled.PersonOutline else Icons.Outlined.PersonOutline
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectTab(tab) }
                        .testTag("bottom_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun PuzzleSliderCaptcha(
    isVerified: Boolean,
    onVerifiedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val targetRatio = 0.56f
    var sliderProgress by remember { mutableFloatStateOf(if (isVerified) targetRatio else 0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Puzzle canvas matching Screenshot 8
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaxBorderDark, RoundedCornerShape(8.dp))
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val pieceSizePx = with(density) { 46.dp.toPx() }
            val maxTravelPx = (widthPx - pieceSizePx - 16f).coerceAtLeast(1f)
            val targetX = 8f + maxTravelPx * targetRatio
            val currentX = 8f + maxTravelPx * sliderProgress
            val pieceY = (heightPx - pieceSizePx) / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft colorful abstract mesh background
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE2E8F0),
                            Color(0xFFDBEAFE),
                            Color(0xFFF3E8FF),
                            Color(0xFFDCFCE7)
                        )
                    )
                )
                // Decorative geometric lines and bokeh dots
                val dots = listOf(
                    Offset(size.width * 0.12f, size.height * 0.25f) to Color(0x553B82F6),
                    Offset(size.width * 0.35f, size.height * 0.72f) to Color(0x55EC4899),
                    Offset(size.width * 0.68f, size.height * 0.20f) to Color(0x5510B981),
                    Offset(size.width * 0.85f, size.height * 0.65f) to Color(0x55F59E0B),
                    Offset(size.width * 0.24f, size.height * 0.38f) to Color(0x448B5CF6),
                    Offset(size.width * 0.78f, size.height * 0.38f) to Color(0x4406B6D4)
                )
                dots.forEachIndexed { i, (center, col) ->
                    drawCircle(col, radius = (14 + i * 4).toFloat(), center = center)
                }
                drawLine(
                    color = Color(0x443B82F6),
                    start = Offset(0f, size.height * 0.8f),
                    end = Offset(size.width, size.height * 0.2f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = Color(0x4410B981),
                    start = Offset(size.width * 0.1f, 0f),
                    end = Offset(size.width * 0.9f, size.height),
                    strokeWidth = 3f
                )

                // Target cutout slot
                drawRoundRect(
                    color = Color(0xBBFFFFFF),
                    topLeft = Offset(targetX, pieceY),
                    size = Size(pieceSizePx, pieceSizePx),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = if (isVerified) MaxSuccessGreen else Color(0xFF475569),
                    topLeft = Offset(targetX, pieceY),
                    size = Size(pieceSizePx, pieceSizePx),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 4f)
                )

                // Movable puzzle piece
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = if (isVerified) {
                            listOf(Color(0xFF22C55E), Color(0xFF16A34A))
                        } else {
                            listOf(Color(0xFF93C5FD), Color(0xFF3B82F6))
                        },
                        start = Offset(currentX, pieceY),
                        end = Offset(currentX + pieceSizePx, pieceY + pieceSizePx)
                    ),
                    topLeft = Offset(currentX, pieceY),
                    size = Size(pieceSizePx, pieceSizePx),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(currentX, pieceY),
                    size = Size(pieceSizePx, pieceSizePx),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 3.5f)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .background(Color(0x99000000), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isVerified) "Verified ✓" else "Slide to fit",
                    color = if (isVerified) Color(0xFF86EFAC) else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Slider track
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaxSurfaceElevated)
                .border(
                    1.dp,
                    if (isVerified) MaxSuccessGreen else MaxBorderDark,
                    RoundedCornerShape(18.dp)
                )
                .testTag("captcha_slider_track"),
            contentAlignment = Alignment.CenterStart
        ) {
            val density = LocalDensity.current
            val trackWidthPx = with(density) { maxWidth.toPx() }
            val thumbSizePx = with(density) { 44.dp.toPx() }
            val usablePx = (trackWidthPx - thumbSizePx).coerceAtLeast(1f)

            Text(
                text = if (isVerified) "Puzzle Verified" else "Drag the puzzle piece horizontally to fit the gap",
                color = if (isVerified) MaxSuccessGreen else MaxTextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 46.dp)
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset((sliderProgress * usablePx).roundToInt(), 0) }
                    .size(width = 44.dp, height = 34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(if (isVerified) MaxSuccessGreen else MaxBluePrimary)
                    .pointerInput(isVerified) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                if (!isVerified) {
                                    val next = (sliderProgress + dragAmount / usablePx).coerceIn(0f, 1f)
                                    sliderProgress = next
                                    if (abs(next - targetRatio) <= 0.055f) {
                                        sliderProgress = targetRatio
                                        onVerifiedChange(true)
                                    }
                                }
                            },
                            onDragEnd = {
                                if (!isVerified) {
                                    if (abs(sliderProgress - targetRatio) <= 0.065f) {
                                        sliderProgress = targetRatio
                                        onVerifiedChange(true)
                                    } else {
                                        sliderProgress = 0f
                                    }
                                }
                            }
                        )
                    }
                    .clickable {
                        // Accessible tap fallback to snap-verify for keyboard/switch users
                        if (!isVerified) {
                            sliderProgress = targetRatio
                            onVerifiedChange(true)
                        }
                    }
                    .testTag("captcha_slider_thumb"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVerified) Icons.Default.Check else Icons.Default.AccountBalanceWallet,
                    contentDescription = "Slider Verification Handle",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
