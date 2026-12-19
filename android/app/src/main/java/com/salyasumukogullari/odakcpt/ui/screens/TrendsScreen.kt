package com.salyasumukogullari.odakcpt.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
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
import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import com.salyasumukogullari.odakcpt.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TrendBlue = Color(0xFF3B82F6)
private val TrendEmerald = Color(0xFF10B981)
private val TrendRed = Color(0xFFEF4444)

@Composable
fun TrendsScreen(
    items: List<SavedSessionItem>,
    onBack: () -> Unit
) {
    var rangeFilter by remember { mutableIntStateOf(2) } // 0: 7g, 1: 30g, 2: Tümü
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
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("UZUNLAMASINA TAKİP", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("GELİŞİM GRAFİĞİ", color = StudioWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorderStrong)
            ) { Text("Geri", color = StudioWhite, fontSize = 12.sp) }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Haftalık (7g)", "Aylık (30g)", "Tümü").forEachIndexed { idx, label ->
                val active = rangeFilter == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) StudioWhite else StudioSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, if (active) StudioWhite else StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { rangeFilter = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (active) StudioBlack else StudioSilver, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (recent.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface, RoundedCornerShape(16.dp))
                    .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Gelişim grafiği için en az 1 tamamlanmış test kaydı gereklidir.",
                    color = StudioSilver,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
            return@Column
        }

        // Dikkat & Zamanlama Eğrisi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("DİKKAT & ZAMANLAMA (%)", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot(TrendBlue, "Dikkat %")
                LegendDot(TrendEmerald, "Zamanlama %")
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val w = size.width
                val h = size.height
                // 0 / 50 / 100 rehber çizgileri
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = h * frac
                    drawLine(StudioBorder, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }
                fun drawSeries(vals: List<Float>, color: Color) {
                    if (vals.isEmpty()) return
                    val stepX = if (vals.size > 1) w / (vals.size - 1) else 0f
                    val path = Path()
                    vals.forEachIndexed { idx, v ->
                        val x = if (vals.size > 1) idx * stepX else w / 2f
                        val y = h - (v.coerceIn(0f, 100f) / 100f) * h
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color, radius = 7f, center = Offset(x, y))
                    }
                    if (vals.size > 1) {
                        drawPath(path, color = color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                    }
                }
                drawSeries(recent.map { it.attention.toFloat() }, TrendBlue)
                drawSeries(recent.map { it.timeliness.toFloat() }, TrendEmerald)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                recent.forEach { s ->
                    Text(df.format(Date(s.timestampEpochMs)), color = StudioMuted, fontSize = 10.sp)
                }
            }
        }

        // Ortalama Tepki Süresi (ms)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface, RoundedCornerShape(16.dp))
                .border(1.dp, StudioBorderStrong, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ORTALAMA TEPKİ SÜRESİ (ms)", color = StudioWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            LegendDot(TrendRed, "Daha düşük süre = daha hızlı tepki")
            val maxRt = (recent.maxOfOrNull { it.meanRtMs } ?: 600.0).coerceAtLeast(300.0)
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                recent.forEach { s ->
                    val frac = (s.meanRtMs / maxRt).toFloat().coerceIn(0.1f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text("${s.meanRtMs.toInt()}", color = StudioWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .fillMaxHeight(frac * 0.78f)
                                .background(TrendRed, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        )
                    }
                }
            }
        }

        // Özet Oturum Kartları
        Text("SON ${recent.size} OTURUM ÖZETİ", color = StudioMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        recent.reversed().forEach { s ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioObsidian, RoundedCornerShape(12.dp))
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
        Box(modifier = Modifier.size(10.dp).background(color, RoundedCornerShape(3.dp)))
        Text(label, color = StudioSilver, fontSize = 11.sp)
    }
}
