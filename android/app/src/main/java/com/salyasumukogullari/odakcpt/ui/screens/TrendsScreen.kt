package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salyasumukogullari.odakcpt.data.DailyCheckIn
import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import com.salyasumukogullari.odakcpt.ui.components.OdakCard
import com.salyasumukogullari.odakcpt.ui.components.OdakPillChip
import com.salyasumukogullari.odakcpt.ui.components.OdakSecondaryButton
import com.salyasumukogullari.odakcpt.ui.components.OdakSectionLabel
import com.salyasumukogullari.odakcpt.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TrendCyan = Color(0xFF38BDF8)

@Composable
fun TrendsScreen(
    items: List<SavedSessionItem>,
    checkIns: Map<String, DailyCheckIn> = emptyMap(),
    onBack: () -> Unit
) {
    var rangeFilter by remember { mutableIntStateOf(2) }
    val nowMs = System.currentTimeMillis()
    val filtered = when (rangeFilter) {
        0 -> items.filter { nowMs - it.timestampEpochMs <= 7L * 24 * 60 * 60 * 1000 }
        1 -> items.filter { nowMs - it.timestampEpochMs <= 30L * 24 * 60 * 60 * 1000 }
        else -> items
    }
    val recent = filtered.take(8).reversed()
    val df = SimpleDateFormat("dd.MM", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("UZUNLAMASINA TAKİP", color = VoltLemon, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                Text("GELİŞİM GRAFİĞİ", color = StudioWhite, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
            OdakSecondaryButton("Geri", height = 38.dp, onClick = onBack)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("7 Gün", "30 Gün", "Tümü").forEachIndexed { idx, label ->
                OdakPillChip(label, rangeFilter == idx, { rangeFilter = idx }, modifier = Modifier.weight(1f))
            }
        }

        if (recent.isEmpty()) {
            OdakCard(padding = 28.dp) {
                Text(
                    "Gelişim grafiği için en az 1 tamamlanmış test kaydı gereklidir.",
                    color = StudioSilver,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            return@Column
        }

        OdakCard(padding = 16.dp, spacing = 10.dp) {
            OdakSectionLabel("DİKKAT & ZAMANLAMA (%)")
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot(VoltLemon, "Dikkat %")
                LegendDot(StudioWhite, "Zamanlama %")
                LegendDot(TrendCyan, "Dürtü %")
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(165.dp)) {
                val w = size.width; val h = size.height
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    drawLine(StudioBorder, Offset(0f, h * frac), Offset(w, h * frac), strokeWidth = 1.4f)
                }
                fun drawSeries(vals: List<Float>, color: Color, sw: Float) {
                    if (vals.isEmpty()) return
                    val stepX = if (vals.size > 1) w / (vals.size - 1) else 0f
                    val path = Path()
                    vals.forEachIndexed { idx, v ->
                        val x = if (vals.size > 1) idx * stepX else w / 2f
                        val y = h - (v.coerceIn(0f, 100f) / 100f) * h
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color, radius = 6.5f, center = Offset(x, y))
                    }
                    if (vals.size > 1) {
                        drawPath(path, color = color, style = Stroke(width = sw, cap = StrokeCap.Round))
                    }
                }
                drawSeries(recent.map { it.impulsivity.toFloat() }, TrendCyan.copy(alpha = 0.75f), 2.8f)
                drawSeries(recent.map { it.timeliness.toFloat() }, StudioWhite.copy(alpha = 0.85f), 3.4f)
                drawSeries(recent.map { it.attention.toFloat() }, VoltLemon, 4.6f)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                recent.forEach { s -> Text(df.format(Date(s.timestampEpochMs)), color = StudioMuted, fontSize = 10.sp) }
            }
        }

        OdakCard(padding = 16.dp, spacing = 10.dp) {
            OdakSectionLabel("ORTALAMA TEPKİ SÜRESİ (ms)", trailing = "DÜŞÜK = HIZLI")
            val maxRt = (recent.maxOfOrNull { it.meanRtMs } ?: 600.0).coerceAtLeast(300.0)
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                recent.forEachIndexed { idx, s ->
                    val frac = (s.meanRtMs / maxRt).toFloat().coerceIn(0.12f, 1f)
                    val isLatest = idx == recent.lastIndex
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Text("${s.meanRtMs.toInt()}", color = if (isLatest) VoltLemon else StudioWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .fillMaxHeight(frac * 0.78f)
                                .background(if (isLatest) VoltLemon else StudioBorderStrong, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        )
                    }
                }
            }
        }

        // Uyku / Kafein / Stres ↔ d-CPT Korelasyon İçgörüleri (%100 Çevrimdışı)
        val dayKeyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
        val paired = remember(items, checkIns) {
            items.mapNotNull { s ->
                val ci = checkIns[dayKeyFmt.format(Date(s.timestampEpochMs))]
                if (ci != null) s to ci else null
            }
        }
        OdakCard(highlighted = paired.size >= 2, padding = 16.dp, spacing = 8.dp) {
            OdakSectionLabel("YAŞAM & PERFORMANS KORELASYONU", trailing = "${paired.size} EŞLEŞME")
            if (paired.size < 2) {
                Text(
                    "Bugün sekmesinde uyku, kafein ve stres durumunu kaydedip farklı günlerde test yaptıkça kişisel odak içgörülerin burada otomatik hesaplanır.",
                    color = StudioSilver,
                    fontSize = 11.5.sp
                )
            } else {
                val goodSleep = paired.filter { it.second.sleepHours >= 7f }
                val lowSleep = paired.filter { it.second.sleepHours < 7f }
                if (goodSleep.isNotEmpty() && lowSleep.isNotEmpty()) {
                    val attDiff = goodSleep.map { it.first.attention }.average() - lowSleep.map { it.first.attention }.average()
                    val rtDiff = lowSleep.map { it.first.meanRtMs }.average() - goodSleep.map { it.first.meanRtMs }.average()
                    Text(
                        "• Uyku (≥7 sa vs <7 sa): Dikkat ${String.format(Locale.US, "%+.1f", attDiff)} puan, Tepki Hızı ${String.format(Locale.US, "%+.0f", rtDiff)} ms fark.",
                        color = StudioWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                val lowStress = paired.filter { it.second.stressLevel <= 2 }
                val highStress = paired.filter { it.second.stressLevel >= 3 }
                if (lowStress.isNotEmpty() && highStress.isNotEmpty()) {
                    val impDiff = lowStress.map { it.first.impulsivity }.average() - highStress.map { it.first.impulsivity }.average()
                    Text(
                        "• Düşük Stres (1–2) Günlerinde: Dürtü kontrolü ${String.format(Locale.US, "%+.1f", impDiff)} puan farklı.",
                        color = StudioSilver,
                        fontSize = 11.5.sp
                    )
                }
                val avgSleep = paired.map { it.second.sleepHours }.average()
                val avgCaf = paired.map { it.second.caffeineCups }.average()
                Text(
                    "• Eşleşen Gün Ortalaması: ${String.format(Locale.US, "%.1f", avgSleep)} sa uyku • ${String.format(Locale.US, "%.1f", avgCaf)} fincan kafein.",
                    color = VoltLemon,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OdakSectionLabel("SON ${recent.size} OTURUM ÖZETİ")
        recent.reversed().forEach { s ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("${s.participantName} • Hedef: ${s.targetSymbolLabel}", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(
                    "Dikkat %${s.attention.toInt()} • Zamanlama %${s.timeliness.toInt()} • Dürtü %${s.impulsivity.toInt()} • RT ${s.meanRtMs.toInt()} ms",
                    color = StudioSilver,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, CircleShape))
        Text(label, color = StudioSilver, fontSize = 11.sp)
    }
}
