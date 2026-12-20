package com.salyasumukogullari.odakcpt.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun DesktopNavIcon(screen: DesktopScreen, tint: Color, modifier: Modifier = Modifier.size(19.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; val cx = w / 2f; val cy = h / 2f
        val sw = 1.75.dp.toPx()
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (screen) {
            DesktopScreen.TODAY -> {
                val r = w * 0.19f
                drawCircle(tint, r, Offset(cx, cy), style = stroke)
                for (i in 0 until 8) {
                    val a = (i * (PI / 4.0)).toFloat()
                    drawLine(
                        tint,
                        Offset(cx + cos(a) * (w * 0.29f), cy + sin(a) * (w * 0.29f)),
                        Offset(cx + cos(a) * (w * 0.42f), cy + sin(a) * (w * 0.42f)),
                        sw * 0.9f,
                        StrokeCap.Round
                    )
                }
            }
            DesktopScreen.FOCUS -> {
                val r = w * 0.34f
                drawCircle(tint, r, Offset(cx, cy + h * 0.04f), style = stroke)
                drawLine(tint, Offset(cx - w * 0.12f, h * 0.12f), Offset(cx + w * 0.12f, h * 0.12f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx, cy - r * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + h * 0.04f), Offset(cx + r * 0.42f, cy + h * 0.04f), sw, StrokeCap.Round)
            }
            DesktopScreen.HOME -> {
                val r = w * 0.33f
                drawCircle(tint, r, Offset(cx, cy), style = stroke)
                drawCircle(tint, w * 0.085f, Offset(cx, cy))
                val tick = w * 0.14f
                drawLine(tint, Offset(cx, cy - r - tick * 0.7f), Offset(cx, cy - r + tick * 0.25f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx, cy + r - tick * 0.25f), Offset(cx, cy + r + tick * 0.7f), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx - r - tick * 0.7f, cy), Offset(cx - r + tick * 0.25f, cy), sw, StrokeCap.Round)
                drawLine(tint, Offset(cx + r - tick * 0.25f, cy), Offset(cx + r + tick * 0.7f, cy), sw, StrokeCap.Round)
            }
            DesktopScreen.GAMES_GATE, DesktopScreen.GAMES -> {
                val pad = w * 0.12f
                drawRoundRect(tint, Offset(pad, h * 0.23f), Size(w - pad * 2f, h * 0.54f), CornerRadius(w * 0.18f, w * 0.18f), style = stroke)
                drawLine(tint, Offset(w * 0.28f, cy), Offset(w * 0.42f, cy), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.35f, cy - h * 0.07f), Offset(w * 0.35f, cy + h * 0.07f), sw * 0.9f, StrokeCap.Round)
                drawCircle(tint, w * 0.048f, Offset(w * 0.64f, cy - h * 0.055f))
                drawCircle(tint, w * 0.048f, Offset(w * 0.72f, cy + h * 0.055f))
            }
            DesktopScreen.DISTRACTOR_LAB -> {
                val path = Path().apply {
                    moveTo(w * 0.16f, cy)
                    lineTo(w * 0.32f, cy)
                    lineTo(w * 0.42f, h * 0.22f)
                    lineTo(w * 0.56f, h * 0.78f)
                    lineTo(w * 0.68f, cy)
                    lineTo(w * 0.84f, cy)
                }
                drawPath(path, tint, style = stroke)
            }
            DesktopScreen.HISTORY, DesktopScreen.TRENDS -> {
                drawRoundRect(tint, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(w * 0.11f, w * 0.11f), style = stroke)
                drawLine(tint, Offset(w * 0.32f, h * 0.33f), Offset(w * 0.68f, h * 0.33f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.34f, h * 0.56f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.72f), Offset(w * 0.66f, h * 0.60f), sw, StrokeCap.Round)
            }
            DesktopScreen.PRIVACY -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.10f)
                    lineTo(w * 0.84f, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.64f)
                    lineTo(cx, h * 0.90f)
                    lineTo(w * 0.22f, h * 0.64f)
                    lineTo(w * 0.16f, h * 0.28f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawCircle(tint, w * 0.08f, Offset(cx, cy))
            }
            else -> {
                val r = w * 0.38f; val sides = 8; val path = Path()
                for (i in 0 until sides) {
                    val a = (-PI / 2.0 + i * (2.0 * PI / sides)).toFloat()
                    val px = cx + cos(a) * r; val py = cy + sin(a) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, tint, style = stroke)
                val d = r * 0.34f
                val inner = Path().apply { moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close() }
                drawPath(inner, tint)
            }
        }
    }
}

/**
 * Gerçek Windows Masaüstü Sol Gezinme Rayı (Sidebar Rail).
 */
@Composable
fun DesktopSideNavRail(
    current: DesktopScreen,
    ambientActive: Boolean,
    onSelect: (DesktopScreen) -> Unit,
    onOpenQuickDump: () -> Unit
) {
    val logo = remember {
        runCatching {
            val s = DesktopAudioEngine::class.java.getResourceAsStream("/images/odak_app_icon.png")
                ?: DesktopAudioEngine::class.java.getResourceAsStream("/images/studio_logo.png")
            if (s != null) loadImageBitmap(s) else null
        }.getOrNull()
    }

    val primaryItems = listOf(
        DesktopScreen.TODAY to "Bugün",
        DesktopScreen.FOCUS to "Odaklan",
        DesktopScreen.HOME to "d-CPT Test",
        DesktopScreen.GAMES_GATE to "Odak Oyunları",
        DesktopScreen.DISTRACTOR_LAB to "Çeldirici Lab"
    )
    val utilityItems = listOf(
        DesktopScreen.HISTORY to "Arşiv & Trend",
        DesktopScreen.PRIVACY to "Gizlilik & KVKK",
        DesktopScreen.STUDIO to "Stüdyo"
    )

    Column(
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
            .background(StudioObsidian)
            .border(1.dp, StudioBorder)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Brand Lockup
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                if (logo != null) {
                    Image(
                        bitmap = logo,
                        contentDescription = "Odak Studio",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.2.dp, VoltLemonBorder, RoundedCornerShape(10.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ODAK", color = StudioWhite, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Box(
                            modifier = Modifier
                                .background(VoltLemon, RoundedCornerShape(5.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("PC", color = StudioBlack, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Text("v$APP_VERSION • SAYIN STUDIO", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("ÇALIŞMA ALANI", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp, modifier = Modifier.padding(start = 10.dp, bottom = 2.dp))

            primaryItems.forEach { (target, label) ->
                val selected = isNavItemActive(current, target)
                DesktopSidebarNavItem(
                    screen = target,
                    label = label,
                    selected = selected,
                    showPulseDot = target == DesktopScreen.FOCUS && ambientActive,
                    onClick = { onSelect(target) }
                )
            }

            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(StudioBorder))
            Spacer(Modifier.height(10.dp))

            Text("VERİ & SİSTEM", color = StudioMuted, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp, modifier = Modifier.padding(start = 10.dp, bottom = 2.dp))

            utilityItems.forEach { (target, label) ->
                val selected = isNavItemActive(current, target)
                DesktopSidebarNavItem(
                    screen = target,
                    label = label,
                    selected = selected,
                    showPulseDot = false,
                    onClick = { onSelect(target) }
                )
            }
        }

        // Bottom Quick Action + Shortcut Hints
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(VoltLemonSurface)
                    .border(1.dp, VoltLemonBorder, CircleShape)
                    .clickable(onClick = onOpenQuickDump)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("+ Hızlı Not", color = VoltLemon, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Text("Ctrl+B", color = StudioSilver, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(StudioBlack, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text(
                "F11 Tam Ekran  •  Space Tepki",
                color = StudioMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

private fun isNavItemActive(current: DesktopScreen, target: DesktopScreen): Boolean = when (target) {
    DesktopScreen.HOME -> current in setOf(DesktopScreen.HOME, DesktopScreen.CALIBRATION, DesktopScreen.REPORT)
    DesktopScreen.GAMES_GATE -> current in setOf(DesktopScreen.GAMES_GATE, DesktopScreen.GAMES)
    DesktopScreen.HISTORY -> current in setOf(DesktopScreen.HISTORY, DesktopScreen.TRENDS)
    else -> current == target
}

@Composable
private fun DesktopSidebarNavItem(
    screen: DesktopScreen,
    label: String,
    selected: Boolean,
    showPulseDot: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (selected) VoltLemon else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            DesktopNavIcon(
                screen = screen,
                tint = if (selected) StudioBlack else StudioSilver,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = if (selected) StudioBlack else StudioWhite,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold
            )
        }
        if (showPulseDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (selected) StudioBlack else VoltLemon)
            )
        }
    }
}

/**
 * Stüdyo sayfasındaki her uygulama için monokrom + Volt Limon rozet simgesi (Android ile birebir).
 */
@Composable
fun DesktopStudioAppBadgeIcon(appKey: String, sizeDp: Dp = 46.dp, accent: Boolean = false) {
    Canvas(
        modifier = Modifier
            .size(sizeDp)
            .background(if (accent) VoltLemonSurface else StudioBlack, RoundedCornerShape(12.dp))
            .border(1.dp, if (accent) VoltLemonBorder else StudioBorderStrong, RoundedCornerShape(12.dp))
            .padding(9.dp)
    ) {
        val w = size.width; val h = size.height; val cx = w / 2f; val cy = h / 2f
        val sw = 1.9.dp.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val c = if (accent) VoltLemon else StudioWhite

        when (appKey) {
            "odak_cpt" -> {
                drawCircle(c, w * 0.36f, Offset(cx, cy), style = stroke)
                drawCircle(c, w * 0.11f, Offset(cx, cy))
                drawLine(c, Offset(cx, 0f), Offset(cx, h * 0.18f), sw, StrokeCap.Round)
                drawLine(c, Offset(cx, h * 0.82f), Offset(cx, h), sw, StrokeCap.Round)
            }
            "kyktagram" -> {
                drawRoundRect(c, Offset(w * 0.10f, h * 0.10f), Size(w * 0.80f, h * 0.80f), CornerRadius(w * 0.22f, w * 0.22f), style = stroke)
                drawCircle(c, w * 0.18f, Offset(cx, cy), style = stroke)
                drawCircle(VoltLemon, w * 0.065f, Offset(w * 0.72f, h * 0.28f))
            }
            "salyakasa" -> {
                drawRoundRect(c, Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.62f), CornerRadius(w * 0.12f, w * 0.12f), style = stroke)
                drawLine(c, Offset(w * 0.10f, h * 0.42f), Offset(w * 0.90f, h * 0.42f), sw, StrokeCap.Round)
                drawCircle(c, w * 0.06f, Offset(w * 0.70f, h * 0.62f))
            }
            "salyadpi" -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.08f); lineTo(w * 0.86f, h * 0.26f); lineTo(w * 0.80f, h * 0.64f)
                    lineTo(cx, h * 0.92f); lineTo(w * 0.20f, h * 0.64f); lineTo(w * 0.14f, h * 0.26f); close()
                }
                drawPath(p, c, style = stroke)
                drawCircle(c, w * 0.08f, Offset(cx, cy))
            }
            "vara" -> {
                val p = Path().apply { moveTo(w * 0.16f, h * 0.22f); lineTo(cx, h * 0.82f); lineTo(w * 0.84f, h * 0.22f) }
                drawPath(p, c, style = stroke)
                drawLine(c, Offset(w * 0.34f, h * 0.22f), Offset(cx, h * 0.56f), sw * 0.8f, StrokeCap.Round)
            }
            "spotlog" -> {
                drawLine(c, Offset(w * 0.16f, h * 0.78f), Offset(w * 0.16f, h * 0.46f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.40f, h * 0.78f), Offset(w * 0.40f, h * 0.22f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.64f, h * 0.78f), Offset(w * 0.64f, h * 0.38f), sw, StrokeCap.Round)
                drawLine(c, Offset(w * 0.86f, h * 0.78f), Offset(w * 0.86f, h * 0.16f), sw, StrokeCap.Round)
            }
            "salyabelge" -> {
                drawRoundRect(c, Offset(w * 0.18f, h * 0.08f), Size(w * 0.64f, h * 0.84f), CornerRadius(w * 0.10f, w * 0.10f), style = stroke)
                drawLine(c, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.68f, h * 0.34f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.32f, h * 0.52f), Offset(w * 0.68f, h * 0.52f), sw * 0.85f, StrokeCap.Round)
                drawLine(c, Offset(w * 0.32f, h * 0.70f), Offset(w * 0.56f, h * 0.70f), sw * 0.85f, StrokeCap.Round)
            }
            else -> drawCircle(c, w * 0.34f, Offset(cx, cy), style = stroke)
        }
    }
}

/**
 * 20 Şekilli Stüdyo Kalitesinde Uyaran Kartı (Android StimulusCanvas.kt ile %100 birebir).
 */
@Composable
fun DesktopStimulusCard(
    symbol: DesktopStimulus,
    cardSize: Dp = 220.dp,
    highlightBorder: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(cardSize)
            .background(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A1A20), StudioSurface, Color(0xFF0A0A0D))),
                shape = RoundedCornerShape(28.dp)
            )
            .border(
                width = if (highlightBorder) 2.2.dp else 2.dp,
                color = if (highlightBorder) VoltLemon else StudioBorderStrong,
                shape = RoundedCornerShape(28.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(cardSize * 0.68f)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = min(cx, cy) * 0.88f
            val strokeThin = Stroke(width = r * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val strokeMed = Stroke(width = r * 0.115f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val solidBrush = Brush.verticalGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFE5E5EC)),
                startY = cy - r,
                endY = cy + r
            )

            drawCircle(Color.White.copy(alpha = 0.045f), radius = r * 1.12f, center = Offset(cx, cy))

            when (symbol) {
                DesktopStimulus.TARGET_FILLED_STAR -> {
                    val star = buildDesktopStarPath(cx, cy, r * 1.02f, r * 0.44f, 5)
                    drawPath(star, solidBrush)
                    drawPath(star, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_HEART -> {
                    val heart = Path().apply {
                        moveTo(cx, cy + r * 0.78f)
                        cubicTo(cx - r * 1.18f, cy + r * 0.12f, cx - r * 0.96f, cy - r * 0.86f, cx, cy - r * 0.24f)
                        cubicTo(cx + r * 0.96f, cy - r * 0.86f, cx + r * 1.18f, cy + r * 0.12f, cx, cy + r * 0.78f)
                        close()
                    }
                    drawPath(heart, solidBrush)
                    drawPath(heart, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_MOON -> {
                    val outer = Path().apply { addOval(Rect(cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f)) }
                    val cut = Path().apply { addOval(Rect(cx - r * 0.42f, cy - r * 1.02f, cx + r * 1.16f, cy + r * 0.62f)) }
                    val moon = Path.combine(PathOperation.Difference, outer, cut)
                    drawPath(moon, solidBrush)
                    drawPath(moon, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_HEXAGON -> {
                    val hex = buildDesktopPolygonPath(cx, cy, r * 0.96f, 6, -90.0)
                    drawPath(hex, solidBrush)
                    drawPath(hex, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_DIAMOND -> {
                    val d = Path().apply {
                        moveTo(cx, cy - r * 0.98f); lineTo(cx + r * 0.80f, cy); lineTo(cx, cy + r * 0.98f); lineTo(cx - r * 0.80f, cy); close()
                    }
                    drawPath(d, solidBrush)
                    drawPath(d, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_BOLT -> {
                    val bolt = Path().apply {
                        moveTo(cx + r * 0.16f, cy - r * 0.96f)
                        lineTo(cx - r * 0.56f, cy + r * 0.10f)
                        lineTo(cx - r * 0.02f, cy + r * 0.10f)
                        lineTo(cx - r * 0.24f, cy + r * 0.96f)
                        lineTo(cx + r * 0.58f, cy - r * 0.14f)
                        lineTo(cx + r * 0.02f, cy - r * 0.14f)
                        close()
                    }
                    drawPath(bolt, solidBrush)
                    drawPath(bolt, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_CROWN -> {
                    val crown = Path().apply {
                        moveTo(cx - r * 0.84f, cy + r * 0.62f)
                        lineTo(cx - r * 0.92f, cy - r * 0.34f)
                        lineTo(cx - r * 0.38f, cy + r * 0.08f)
                        lineTo(cx, cy - r * 0.66f)
                        lineTo(cx + r * 0.38f, cy + r * 0.08f)
                        lineTo(cx + r * 0.92f, cy - r * 0.34f)
                        lineTo(cx + r * 0.84f, cy + r * 0.62f)
                        close()
                    }
                    drawPath(crown, solidBrush)
                    drawRoundRect(StudioWhite, Offset(cx - r * 0.86f, cy + r * 0.54f), Size(r * 1.72f, r * 0.22f), CornerRadius(r * 0.08f, r * 0.08f))
                }
                DesktopStimulus.TARGET_FILLED_LEAF -> {
                    val leaf = Path().apply {
                        moveTo(cx, cy - r * 0.96f)
                        cubicTo(cx + r * 0.92f, cy - r * 0.44f, cx + r * 0.86f, cy + r * 0.58f, cx, cy + r * 0.82f)
                        cubicTo(cx - r * 0.86f, cy + r * 0.58f, cx - r * 0.92f, cy - r * 0.44f, cx, cy - r * 0.96f)
                        close()
                    }
                    drawPath(leaf, solidBrush)
                    drawLine(Color(0xFF1A1A20), Offset(cx, cy - r * 0.60f), Offset(cx, cy + r * 0.94f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
                }
                DesktopStimulus.TARGET_FILLED_SHIELD -> {
                    val shield = Path().apply {
                        moveTo(cx, cy - r * 0.94f)
                        lineTo(cx + r * 0.82f, cy - r * 0.56f)
                        lineTo(cx + r * 0.72f, cy + r * 0.16f)
                        quadraticBezierTo(cx + r * 0.52f, cy + r * 0.72f, cx, cy + r * 0.98f)
                        quadraticBezierTo(cx - r * 0.52f, cy + r * 0.72f, cx - r * 0.72f, cy + r * 0.16f)
                        lineTo(cx - r * 0.82f, cy - r * 0.56f)
                        close()
                    }
                    drawPath(shield, solidBrush)
                    drawPath(shield, StudioWhite, style = strokeThin)
                }
                DesktopStimulus.TARGET_FILLED_BULLSEYE -> {
                    drawCircle(solidBrush, radius = r * 0.92f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF121216), radius = r * 0.58f, center = Offset(cx, cy))
                    drawCircle(solidBrush, radius = r * 0.30f, center = Offset(cx, cy))
                }

                // 10 Hedef-Dışı Şekil
                DesktopStimulus.NON_TARGET_HOLLOW_STAR -> {
                    drawPath(buildDesktopStarPath(cx, cy, r * 0.98f, r * 0.42f, 5), StudioWhite, style = strokeMed)
                }
                DesktopStimulus.NON_TARGET_DIAMOND_GRID -> {
                    drawPath(buildDesktopPolygonPath(cx, cy, r * 0.95f, 4, -90.0), StudioWhite, style = strokeMed)
                    drawPath(buildDesktopPolygonPath(cx, cy, r * 0.52f, 4, -90.0), StudioWhite, style = strokeThin)
                }
                DesktopStimulus.NON_TARGET_CROSS_SHIELD -> {
                    val box = r * 0.82f
                    drawRoundRect(StudioWhite, Offset(cx - box, cy - box), Size(box * 2, box * 2), CornerRadius(r * 0.24f, r * 0.24f), style = strokeMed)
                    val d = box * 0.56f
                    drawLine(StudioWhite, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx + d, cy - d), Offset(cx - d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                }
                DesktopStimulus.NON_TARGET_TRIANGLE_INV -> {
                    val tri = Path().apply {
                        moveTo(cx - r * 0.92f, cy - r * 0.72f); lineTo(cx + r * 0.92f, cy - r * 0.72f); lineTo(cx, cy + r * 0.92f); close()
                    }
                    drawPath(tri, StudioWhite, style = strokeMed)
                }
                DesktopStimulus.NON_TARGET_RING_DOT -> {
                    drawCircle(StudioWhite, radius = r * 0.86f, center = Offset(cx, cy), style = strokeMed)
                    drawCircle(StudioWhite, radius = r * 0.20f, center = Offset(cx, cy))
                }
                DesktopStimulus.NON_TARGET_SQUARE_FRAME -> {
                    val s = r * 0.80f
                    drawRect(StudioWhite, Offset(cx - s, cy - s), Size(s * 2, s * 2), style = strokeMed)
                    drawLine(StudioWhite, Offset(cx - s, cy), Offset(cx + s, cy), strokeWidth = r * 0.09f)
                    drawLine(StudioWhite, Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = r * 0.09f)
                }
                DesktopStimulus.NON_TARGET_DASHED_CIRCLE -> {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(r * 0.28f, r * 0.22f), 0f)
                    drawCircle(StudioWhite, radius = r * 0.86f, center = Offset(cx, cy), style = Stroke(width = r * 0.12f, cap = StrokeCap.Round, pathEffect = dash))
                }
                DesktopStimulus.NON_TARGET_ARROWS_X -> {
                    val d = r * 0.72f
                    drawLine(StudioWhite, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx + d, cy - d), Offset(cx - d, cy + d), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                    drawCircle(StudioWhite, radius = r * 0.16f, center = Offset(cx, cy), style = strokeThin)
                }
                DesktopStimulus.NON_TARGET_HOURGLASS -> {
                    val hg = Path().apply {
                        moveTo(cx - r * 0.74f, cy - r * 0.84f); lineTo(cx + r * 0.74f, cy - r * 0.84f)
                        lineTo(cx - r * 0.74f, cy + r * 0.84f); lineTo(cx + r * 0.74f, cy + r * 0.84f); close()
                    }
                    drawPath(hg, StudioWhite, style = strokeMed)
                }
                DesktopStimulus.NON_TARGET_PLUS_FRAME -> {
                    val s = r * 0.84f
                    drawLine(StudioWhite, Offset(cx - s, cy), Offset(cx + s, cy), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
                    drawLine(StudioWhite, Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
                }
            }
        }
    }
}

private fun buildDesktopStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int): Path {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val rad = if (i % 2 == 0) outerR else innerR
        val angle = Math.toRadians((i * 360.0 / total) - 90.0)
        val x = cx + (cos(angle) * rad).toFloat()
        val y = cy + (sin(angle) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun buildDesktopPolygonPath(cx: Float, cy: Float, radius: Float, sides: Int, startAngleDeg: Double): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angle = Math.toRadians(startAngleDeg + i * (360.0 / sides))
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
