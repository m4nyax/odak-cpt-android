package com.salyasumukogullari.odakcpt.report

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.salyasumukogullari.odakcpt.model.SessionReport
import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Salyasümükoğulları Studio — Renkli Veri Görselleştirmeli 4 Sayfalık A4 PDF Rapor Motoru.
 * - Dikkat: Mavi (#2563EB)
 * - Zamanlama: Zümrüt (#059669)
 * - Dürtü Kontrolü: Kehribar (#D97706)
 * - Motor Kontrol: Kırmızı (#DC2626)
 * + Doğrudan telefonun İndirilenler (Downloads) klasörüne indirme desteği!
 */
object PdfReportGenerator {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36f

    private val COL_BLUE = Color.parseColor("#2563EB")
    private val COL_GREEN = Color.parseColor("#059669")
    private val COL_AMBER = Color.parseColor("#D97706")
    private val COL_RED = Color.parseColor("#DC2626")
    private val COL_DARK = Color.parseColor("#0F172A")

    fun generatePdf(context: Context, report: SessionReport, colorblindSafeMode: Boolean = false): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, "OdakCPT_v45_Salyasumukogullari_${report.sessionId}.pdf")
        writeDocument(file, report, colorblindSafeMode)
        return file
    }

    /**
     * PDF'yi doğrudan telefonun İndirilenler (Downloads) klasörüne kaydeder.
     */
    fun savePdfToDownloads(context: Context, report: SessionReport, colorblindSafeMode: Boolean = false): String {
        val tempFile = generatePdf(context, report, colorblindSafeMode = colorblindSafeMode)
        val fileName = "OdakCPT_Rapor_${report.sessionId}.pdf"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/OdakCPT")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return tempFile.absolutePath
            resolver.openOutputStream(uri)?.use { out ->
                tempFile.inputStream().use { inp -> inp.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "İndirilenler/OdakCPT/$fileName"
        } else {
            val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val dest = File(dlDir, fileName)
            tempFile.copyTo(dest, overwrite = true)
            dest.absolutePath
        }
    }

    private fun writeDocument(file: File, report: SessionReport, colorblindSafeMode: Boolean) {
        val pdf = PdfDocument()
        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))
            .format(Date(report.timestampEpochMs))

        drawPage1(pdf, report, if (colorblindSafeMode) "$dateStr • [Yüksek Kontrast]" else dateStr)
        drawPage2(pdf, report, dateStr)
        drawPage3(pdf, report, dateStr)
        drawPage4(pdf, report, dateStr)

        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun drawHeader(c: Canvas, title: String, subtitle: String, pageNum: Int) {
        c.drawRect(0f, 0f, PAGE_W.toFloat(), 80f, Paint().apply { color = Color.BLACK })
        // İnce renkli stüdyo şeridi (Mavi + Kırmızı)
        c.drawRect(0f, 76f, PAGE_W * 0.5f, 80f, Paint().apply { color = COL_BLUE })
        c.drawRect(PAGE_W * 0.5f, 76f, PAGE_W.toFloat(), 80f, Paint().apply { color = COL_RED })

        c.drawText("SALYASÜMÜKOĞULLARI STUDIO  |  ODAK-CPT v1.0.0", MARGIN, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1"); textSize = 8.5f; letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
        c.drawText(title, MARGIN, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 17f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
        c.drawText(subtitle, MARGIN, 66f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8"); textSize = 9.2f
        })
        c.drawText("0$pageNum / 04", PAGE_W - MARGIN, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 9.5f; textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
    }

    private fun drawFooter(c: Canvas, sessionId: String) {
        c.drawLine(MARGIN, PAGE_H - 36f, PAGE_W - MARGIN, PAGE_H - 36f, Paint().apply { color = COL_DARK; strokeWidth = 0.8f })
        c.drawText(
            "SALYASÜMÜKOĞULLARI STUDIO • Odak-CPT Raporu • #$sessionId • Tek başına tıbbi tanı aracı değildir.",
            MARGIN, PAGE_H - 20f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 7.8f }
        )
    }

    private fun drawPage1(pdf: PdfDocument, report: SessionReport, dateStr: String) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
        val c = page.canvas
        drawHeader(c, "Dikkat Performans Değerlendirme Raporu", "Tarih: $dateStr • ${report.ageForm.label}", 1)

        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); textSize = 8.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 10.8f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val borderP = Paint().apply { color = Color.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val secP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 12.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }

        var y = 96f
        val infoRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 116f)
        c.drawRoundRect(infoRect, 8f, 8f, Paint().apply { color = Color.parseColor("#F8FAFC") })
        c.drawRoundRect(infoRect, 8f, 8f, borderP)

        // Satır 1: Katılımcı (tam genişlik — cihaz sütunuyla ASLA çakışmaz)
        c.drawText("KATILIMCI • ${report.participantGender.label.uppercase()}", MARGIN + 12f, y + 18f, lblP)
        val dobSuffix = if (report.participantBirthDate.isNotBlank()) "  •  Doğum: ${report.participantBirthDate}" else ""
        c.drawText(
            "${report.participantName.take(36)}  •  ${report.participantAge} yaş$dobSuffix",
            MARGIN + 12f, y + 34f,
            Paint(valP).apply { textSize = 10.2f }
        )

        // Satır 2: İnce ayırıcı + Cihaz & Tazeleme (sol) | Süre (sağ)
        c.drawLine(MARGIN + 12f, y + 43f, PAGE_W - MARGIN - 12f, y + 43f, Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.8f })
        c.drawText("CİHAZ & TAZELEME", MARGIN + 12f, y + 58f, lblP)
        c.drawText(
            "${report.deviceMeta.deviceModel.take(26)} • ${report.deviceMeta.refreshRateHz.toInt()} Hz",
            MARGIN + 12f, y + 73f,
            Paint(valP).apply { textSize = 9.8f }
        )
        c.drawText("TOPLAM SÜRE", MARGIN + 350f, y + 58f, lblP)
        c.drawText(
            "${report.totalDurationSec / 60} dk ${report.totalDurationSec % 60} sn",
            MARGIN + 350f, y + 73f,
            Paint(valP).apply { textSize = 9.8f }
        )

        // Satır 3: Test Öncesi Durum & Hedef Simge
        c.drawLine(MARGIN + 12f, y + 81f, PAGE_W - MARGIN - 12f, y + 81f, Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.8f })
        c.drawText("TEST ÖNCESİ DURUM & HEDEF SİMGE", MARGIN + 12f, y + 95f, lblP)
        c.drawText(
            "Hedef: ${report.targetSymbol.displayName}  •  Uyku: ${report.preContext.sleepQuality.label}  •  Ortam: ${report.preContext.ambientNoise.label}  •  Tutuş: ${report.preContext.mountMode.label}",
            MARGIN + 12f, y + 109f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155"); textSize = 8.9f }
        )

        y += 130f
        val eviColor = if (report.validity.isValid) COL_GREEN else COL_RED
        val eviBg = if (report.validity.isValid) Color.parseColor("#ECFDF5") else Color.parseColor("#FEF2F2")
        val eviRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 54f)
        c.drawRoundRect(eviRect, 8f, 8f, Paint().apply { color = eviBg })
        c.drawRoundRect(eviRect, 8f, 8f, Paint().apply { color = eviColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        c.drawText("GÖMÜLÜ GEÇERLİLİK PANELİ (EVI): ${report.validity.statusLabel}", MARGIN + 14f, y + 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = eviColor; textSize = 10.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
        val eviDesc = if (report.validity.flags.isEmpty()) {
            "Öngörüsel (<100 ms) basım oranı %${String.format(Locale.US, "%.1f", report.validity.anticipatoryPercent)}. Oturum yorumlamaya uygundur."
        } else report.validity.flags.joinToString(" ")
        c.drawText(eviDesc.take(92), MARGIN + 14f, y + 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155"); textSize = 8.5f })

        y += 78f
        c.drawText("01 / DÖRT TEMEL d-CPT PERFORMANS İNDEKSİ", MARGIN, y, secP)
        y += 14f

        val cardData = listOf(
            report.attention to COL_BLUE,
            report.timeliness to COL_GREEN,
            report.impulsivity to COL_AMBER,
            report.hyperactivity to COL_RED
        )
        val colW = (PAGE_W - 2 * MARGIN - 14f) / 2f
        val cardH = 122f
        cardData.forEachIndexed { i, (idx, color) ->
            val col = i % 2; val row = i / 2
            val left = MARGIN + col * (colW + 14f)
            val top = y + row * (cardH + 14f)
            val rect = RectF(left, top, left + colW, top + cardH)
            c.drawRoundRect(rect, 10f, 10f, Paint().apply { this.color = Color.WHITE })
            c.drawRoundRect(rect, 10f, 10f, borderP)
            c.drawRoundRect(RectF(left, top, left + 7f, top + cardH), 4f, 4f, Paint().apply { this.color = color })

            c.drawText(idx.name.uppercase(Locale("tr", "TR")), left + 16f, top + 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; textSize = 9.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            })
            c.drawText("%${String.format(Locale.US, "%.1f", idx.scorePercent)}", left + 16f, top + 58f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; textSize = 26f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            })
            c.drawRoundRect(RectF(left + 16f, top + 68f, left + 168f, top + 86f), 4f, 4f, Paint().apply { this.color = color })
            c.drawText(idx.level.badgeCode, left + 22f, top + 80f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = Color.WHITE; textSize = 8.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            })
            c.drawText(
                "Z: ${String.format(Locale.US, "%.2f", idx.zScoreEstimate)} • Şiddet: ${idx.severity.code}",
                left + 16f, top + 106f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.parseColor("#475569"); textSize = 8.5f }
            )
        }

        drawFooter(c, report.sessionId)
        pdf.finishPage(page)
    }

    private fun drawPage2(pdf: PdfDocument, report: SessionReport, dateStr: String) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 2).create())
        val c = page.canvas
        drawHeader(c, "İleri Sinyal Algılama (SDT) ve Sensör Analizi", "d', c, ISI Eğimi & Cihaz İçi Sensör Özeti • $dateStr", 2)

        val secP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 12.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); textSize = 8.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 11f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val borderP = Paint().apply { color = Color.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 1f }

        var y = 108f
        c.drawText("02 / SİNYAL ALGILAMA KURAMI (SDT) & TEPKİ SÜRESİ DİNAMİKLERİ", MARGIN, y, secP)
        y += 14f

        val sdtRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 170f)
        c.drawRoundRect(sdtRect, 8f, 8f, Paint().apply { color = Color.parseColor("#F8FAFC") })
        c.drawRoundRect(sdtRect, 8f, 8f, borderP)

        val cells = listOf(
            Triple("Ayırt Edicilik (d')", String.format(Locale.US, "%.2f", report.sdt.dPrime), COL_BLUE),
            Triple("Yanıt Kriteri (c)", String.format(Locale.US, "%+.2f", report.sdt.criterionC), COL_BLUE),
            Triple("Ortalama RT", "${report.meanReactionTimeMs.toInt()} ms", COL_DARK),
            Triple("Medyan RT", "${report.medianReactionTimeMs.toInt()} ms", COL_DARK),
            Triple("Standart Sapma (SD)", "${report.sdReactionTimeMs.toInt()} ms", COL_AMBER),
            Triple("Tutarlılık (CV%)", "%${String.format(Locale.US, "%.1f", report.cvReactionTimePercent)}", COL_AMBER),
            Triple("Atlama (Omission)", "${report.omissionErrors}", if (report.omissionErrors > 0) COL_RED else COL_GREEN),
            Triple("Yanlış Alarm", "${report.commissionErrors}", if (report.commissionErrors > 0) COL_RED else COL_GREEN),
            Triple("Perseverasyon (<100ms)", "${report.sdt.perseverationCount}", if (report.sdt.perseverationCount > 0) COL_RED else COL_GREEN),
            Triple("Tekrarlı Motor Basım", "${report.repeatHyperErrors}", if (report.repeatHyperErrors > 0) COL_RED else COL_GREEN),
            Triple("HRT Blok Eğimi", "${String.format(Locale.US, "%+.0f", report.sdt.hrtBlockSlopeMs)} ms", COL_BLUE),
            Triple("HRT ISI Değişimi", "${String.format(Locale.US, "%+.0f", report.sdt.hrtIsiChangeMs)} ms", COL_BLUE)
        )
        val cw = (PAGE_W - 2 * MARGIN) / 4f
        cells.forEachIndexed { idx, (k, v, col) ->
            val colIdx = idx % 4; val row = idx / 4
            val x = MARGIN + colIdx * cw + 10f
            val cy = y + 22f + row * 52f
            c.drawText(k, x, cy, lblP)
            c.drawText(v, x, cy + 19f, Paint(valP).apply { color = col })
        }

        y += 200f
        c.drawText("03 / UYARAN SÜRESİNE (ISI) GÖRE TEPKİ HIZI DEĞİŞİMİ", MARGIN, y, secP)
        y += 16f
        val isiRows = listOf(
            Triple("Kısa Pencere (500 ms)", report.sdt.hrtShortIsiMs, COL_BLUE),
            Triple("Orta Pencere (1000 ms)", report.sdt.hrtMediumIsiMs, COL_GREEN),
            Triple("Uzun Pencere (3000–4000 ms)", report.sdt.hrtLongIsiMs, COL_RED)
        )
        val maxRt = isiRows.maxOf { it.second }.coerceAtLeast(500.0)
        isiRows.forEach { (lbl, ms, col) ->
            c.drawText(lbl, MARGIN, y + 12f, valP)
            val track = RectF(MARGIN + 185f, y + 2f, PAGE_W - MARGIN - 65f, y + 18f)
            c.drawRoundRect(track, 4f, 4f, Paint().apply { color = Color.parseColor("#E2E8F0") })
            val w = (track.width() * (ms / maxRt).toFloat().coerceIn(0f, 1f))
            c.drawRoundRect(RectF(track.left, track.top, track.left + w, track.bottom), 4f, 4f, Paint().apply { color = col })
            c.drawText("${ms.toInt()} ms", PAGE_W - MARGIN - 55f, y + 14f, Paint(valP).apply { color = col })
            y += 32f
        }

        y += 26f
        c.drawText("04 / CİHAZ İÇİ EKOLOJİK SENSÖR TELEMETRİSİ", MARGIN, y, secP)
        y += 16f
        val senRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 120f)
        c.drawRoundRect(senRect, 8f, 8f, Paint().apply { color = Color.WHITE })
        c.drawRoundRect(senRect, 8f, 8f, borderP)

        val s = report.sensorSummary
        val camText = if (s.cameraEnabled) {
            "Aktif • Ekrandan Kopma Oranı: %${String.format(Locale.US, "%.1f", s.offScreenPercent)} • Baş-Dönüşü Sayısı: ${s.headTurnEvents} (Kare: ${s.totalCameraFrames})"
        } else "Bu oturumda kullanıcı tercihiyle kapalıydı."
        val imuText = if (s.imuEnabled) {
            "Aktif (${s.mountMode.label}) • Huzursuzluk: ${String.format(Locale.US, "%.1f", s.motorRestlessnessIndex)}/100 • Çarpıklık: ${String.format(Locale.US, "%.2f", s.axisSkewnessScore)} • Yön Değişimi: ${String.format(Locale.US, "%.1f", s.directionReversalsPerMin)}/dk"
        } else "Bu oturumda kapalıydı."

        c.drawText("ÖN KAMERA BAŞ-DÖNÜŞÜ İZLEME (ML KIT — SIFIR VİDEO KAYDI)", MARGIN + 14f, y + 24f, Paint(lblP).apply { color = COL_BLUE })
        c.drawText(camText, MARGIN + 14f, y + 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 9.2f })
        c.drawText("İVMEÖLÇER MOTOR HUZURSUZLUK (50 Hz • DOKUNMA DARBESİ MASKELİ)", MARGIN + 14f, y + 76f, Paint(lblP).apply { color = COL_RED })
        c.drawText(imuText, MARGIN + 14f, y + 94f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 9.2f })

        drawFooter(c, report.sessionId)
        pdf.finishPage(page)
    }

    private fun drawPage3(pdf: PdfDocument, report: SessionReport, dateStr: String) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 3).create())
        val c = page.canvas
        drawHeader(c, "1–8. Aşama Eğrileri ve Çeldirici Duyarlılığı", "Renkli Karşılaştırma Grafikleri • $dateStr", 3)

        val secP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 12.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        c.drawText("05 / AŞAMA BAZLI PERFORMANS EĞRİSİ (A1 → A8)", MARGIN, 108f, secP)

        val gLeft = MARGIN + 28f; val gTop = 132f; val gRight = PAGE_W - MARGIN - 10f; val gBottom = 352f
        val gW = gRight - gLeft; val gH = gBottom - gTop
        val gridP = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 0.9f }
        val axisP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); textSize = 8.5f }

        for (pct in listOf(0, 25, 50, 75, 100)) {
            val yPos = gBottom - (pct / 100f) * gH
            c.drawLine(gLeft, yPos, gRight, yPos, gridP)
            c.drawText("%$pct", MARGIN, yPos + 3f, axisP)
        }

        fun drawColorSeries(values: List<Double>, color: Int) {
            val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = 3f; style = Paint.Style.STROKE }
            val dp = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            val path = Path()
            values.forEachIndexed { idx, v ->
                val x = gLeft + (idx.toFloat() / (values.size - 1).coerceAtLeast(1)) * gW
                val y = gBottom - (v.toFloat().coerceIn(0f, 100f) / 100f) * gH
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                c.drawCircle(x, y, 4f, dp)
            }
            c.drawPath(path, lp)
        }

        if (report.stageMetrics.isNotEmpty()) {
            drawColorSeries(report.stageMetrics.map { it.attentionPercent }, COL_BLUE)
            drawColorSeries(report.stageMetrics.map { it.timelinessPercent }, COL_GREEN)
            drawColorSeries(report.stageMetrics.map { it.impulsivityPercent }, COL_AMBER)
            drawColorSeries(report.stageMetrics.map { it.hyperactivityPercent }, COL_RED)
            report.stageMetrics.forEachIndexed { idx, st ->
                val x = gLeft + (idx.toFloat() / (report.stageMetrics.size - 1).coerceAtLeast(1)) * gW
                c.drawText("A${st.stageIndex}", x - 6f, gBottom + 16f, axisP)
            }
        }

        listOf("Dikkat" to COL_BLUE, "Zamanlama" to COL_GREEN, "Dürtü Kontrolü" to COL_AMBER, "Motor Kontrol" to COL_RED)
            .forEachIndexed { i, (lbl, col) ->
                val lx = MARGIN + i * 130f
                c.drawRect(lx, 378f, lx + 12f, 388f, Paint().apply { color = col })
                c.drawText(lbl, lx + 16f, 387f, Paint(axisP).apply { color = col; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) })
            }

        c.drawText("06 / ÇELDİRİCİ KANALI DUYARLILIK MATRİSİ", MARGIN, 434f, secP)
        val ds = report.distractorSensitivity
        val bars = listOf(
            Triple("Çeldiricisiz Baz (A1 & A8)", ds.baselineAttention, COL_DARK),
            Triple("Görsel Çeldirici (A2 & A3)", ds.baselineAttention + ds.visualDelta, COL_BLUE),
            Triple("İşitsel Çeldirici (A4 & A5)", ds.baselineAttention + ds.auditoryDelta, COL_AMBER),
            Triple("Birleşik Çeldirici (A6 & A7)", ds.baselineAttention + ds.combinedDelta, COL_RED)
        )
        var by = 458f
        val barLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 9.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        bars.forEach { (label, score, col) ->
            c.drawText(label, MARGIN, by, barLbl)
            val track = RectF(MARGIN, by + 8f, PAGE_W - MARGIN - 62f, by + 25f)
            c.drawRoundRect(track, 4f, 4f, Paint().apply { color = Color.parseColor("#E2E8F0") })
            val fw = track.width() * (score.toFloat().coerceIn(0f, 100f) / 100f)
            c.drawRoundRect(RectF(MARGIN, by + 8f, MARGIN + fw, by + 25f), 4f, 4f, Paint().apply { color = col })
            c.drawText("%${String.format(Locale.US, "%.1f", score.coerceIn(0.0, 100.0))}", PAGE_W - MARGIN - 50f, by + 20f, Paint(barLbl).apply { color = col })
            by += 48f
        }

        drawFooter(c, report.sessionId)
        pdf.finishPage(page)
    }

    private fun drawPage4(pdf: PdfDocument, report: SessionReport, dateStr: String) {
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 4).create())
        val c = page.canvas
        drawHeader(c, "Aşama Tablosu, Gelişim Karşılaştırması & Beyan", "Renkli Tablo Dökümü • $dateStr", 4)

        val secP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 12.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        c.drawText("07 / AŞAMA BAZLI SAYISAL TABLO", MARGIN, 108f, secP)

        var y = 124f
        c.drawRect(MARGIN, y, PAGE_W - MARGIN, y + 24f, Paint().apply { color = COL_DARK })
        val hdrP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 8.4f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val cols = listOf(MARGIN + 6f, MARGIN + 46f, MARGIN + 200f, MARGIN + 270f, MARGIN + 340f, MARGIN + 410f, MARGIN + 472f)
        listOf("Aşama", "Çeldirici", "Dikkat", "Zamanlama", "Dürtü", "Motor", "Ort. RT").forEachIndexed { i, h -> c.drawText(h, cols[i], y + 15f, hdrP) }
        y += 24f

        fun metricColor(pct: Double): Int = when {
            pct >= 88.0 -> COL_GREEN
            pct >= 72.0 -> COL_BLUE
            pct >= 55.0 -> COL_AMBER
            else -> COL_RED
        }

        val rowP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 8.4f }
        val boldRow = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8.4f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        report.stageMetrics.forEachIndexed { i, st ->
            if (i % 2 == 1) c.drawRect(MARGIN, y, PAGE_W - MARGIN, y + 21f, Paint().apply { color = Color.parseColor("#F1F5F9") })
            c.drawText("A${st.stageIndex}", cols[0], y + 14f, Paint(boldRow).apply { color = COL_DARK })
            c.drawText("${st.distractorMode.category.label} (Yük ${st.distractorMode.loadLevel})", cols[1], y + 14f, rowP)
            c.drawText("%${String.format(Locale.US, "%.0f", st.attentionPercent)}", cols[2], y + 14f, Paint(boldRow).apply { color = metricColor(st.attentionPercent) })
            c.drawText("%${String.format(Locale.US, "%.0f", st.timelinessPercent)}", cols[3], y + 14f, Paint(boldRow).apply { color = metricColor(st.timelinessPercent) })
            c.drawText("%${String.format(Locale.US, "%.0f", st.impulsivityPercent)}", cols[4], y + 14f, Paint(boldRow).apply { color = metricColor(st.impulsivityPercent) })
            c.drawText("%${String.format(Locale.US, "%.0f", st.hyperactivityPercent)}", cols[5], y + 14f, Paint(boldRow).apply { color = metricColor(st.hyperactivityPercent) })
            c.drawText("${st.meanRtMs.toInt()} ms", cols[6], y + 14f, rowP)
            y += 21f
        }

        y += 22f
        report.longitudinalDelta?.let { ld ->
            c.drawText("08 / ÖNCEKİ OTURUMLA KARŞILAŞTIRMA (#${ld.previousSessionId})", MARGIN, y, secP)
            y += 16f
            c.drawText(
                "Dikkat Farkı: ${String.format(Locale.US, "%+.1f", ld.attentionDelta)} puan • RT Farkı: ${String.format(Locale.US, "%+.0f", ld.rtDeltaMs)} ms • RCI: ${String.format(Locale.US, "%+.2f", ld.rciScore)} (${ld.interpretation})",
                MARGIN, y, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (ld.attentionDelta >= 0) COL_GREEN else COL_RED; textSize = 9.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
            )
            y += 22f
        }

        c.drawText("09 / YAPILANDIRILMIŞ GÖZLEM NOTLARI", MARGIN, y, secP)
        y += 16f
        val bodyP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155"); textSize = 9f }
        report.clinicalNotes.forEach { note ->
            wrapText("• $note", bodyP, PAGE_W - 2 * MARGIN).forEach { line ->
                c.drawText(line, MARGIN, y, bodyP)
                y += 13f
            }
            y += 3f
        }

        val warnTop = (y + 14f).coerceAtLeast(660f)
        val warnRect = RectF(MARGIN, warnTop, PAGE_W - MARGIN, warnTop + 92f)
        c.drawRoundRect(warnRect, 8f, 8f, Paint().apply { color = Color.parseColor("#FEF2F2") })
        c.drawRoundRect(warnRect, 8f, 8f, Paint().apply { color = COL_RED; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        c.drawText("YASAL VE KLİNİK SORUMLULUK BEYANI", MARGIN + 12f, warnTop + 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COL_RED; textSize = 9.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        })
        val disclaimer = "Bu belge, Salyasümükoğulları Studio tarafından geliştirilen Odak-CPT uygulaması ile üretilmiş kişisel dikkat performansı öz-takip ve gözlem çıktısıdır. Tek başına tıbbi DEHB tanısı koymaz, tedavi veya ilaç dozu önerisi sunmaz. Kesin klinik değerlendirme için uzman hekime başvurunuz."
        var wy = warnTop + 34f
        wrapText(disclaimer, bodyP, PAGE_W - 2 * MARGIN - 24f).forEach { line ->
            c.drawText(line, MARGIN + 12f, wy, bodyP)
            wy += 12f
        }

        drawFooter(c, report.sessionId)
        pdf.finishPage(page)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (w in words) {
            val test = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(test) <= maxWidth) current = StringBuilder(test)
            else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    /**
     * İki farklı test oturumunu yan yana karşılaştıran tek sayfalık A4 PDF raporu üretir.
     */
    fun saveComparisonPdfToDownloads(
        context: Context,
        latest: com.salyasumukogullari.odakcpt.data.SavedSessionItem,
        previous: com.salyasumukogullari.odakcpt.data.SavedSessionItem
    ): String {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val fileName = "OdakCPT_Karsilastirma_${latest.sessionId}_${previous.sessionId}.pdf"
        val tempFile = File(dir, fileName)
        val pdf = PdfDocument()
        val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
        val c = page.canvas
        val df = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))
        drawHeader(
            c,
            "Karşılaştırmalı İlerleme Raporu",
            "${latest.participantName} • İki Oturum Yan Yana Analiz",
            1
        )
        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569"); textSize = 9f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COL_DARK; textSize = 11f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val borderP = Paint().apply { color = Color.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 1f }

        var y = 104f
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 66f), 8f, 8f, Paint().apply { color = Color.parseColor("#F8FAFC") })
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 66f), 8f, 8f, borderP)
        c.drawText("ÖNCEKİ OTURUM (#${previous.sessionId})", MARGIN + 14f, y + 22f, lblP)
        c.drawText(df.format(Date(previous.timestampEpochMs)), MARGIN + 14f, y + 42f, valP)
        c.drawText("SON OTURUM (#${latest.sessionId})", MARGIN + 290f, y + 22f, lblP)
        c.drawText(df.format(Date(latest.timestampEpochMs)), MARGIN + 290f, y + 42f, valP)
        y += 96f

        val metrics = listOf(
            Triple("Dikkat", previous.attention to latest.attention, COL_BLUE),
            Triple("Zamanlama", previous.timeliness to latest.timeliness, COL_GREEN),
            Triple("Dürtü Kontrolü", previous.impulsivity to latest.impulsivity, COL_AMBER),
            Triple("Motor Kontrol", previous.hyperactivity to latest.hyperactivity, COL_RED)
        )
        metrics.forEach { (title, pair, col) ->
            val (oldV, newV) = pair
            val delta = newV - oldV
            c.drawText(title, MARGIN, y, valP)
            val dStr = String.format(Locale.US, "%+.1f puan", delta)
            val dColor = if (delta >= 0) COL_GREEN else COL_RED
            c.drawText(
                String.format(Locale.US, "Önce: %%%.1f   →   Son: %%%.1f   (%s)", oldV, newV, dStr),
                PAGE_W - MARGIN, y,
                Paint(valP).apply { textAlign = Paint.Align.RIGHT; color = dColor; textSize = 10f }
            )
            y += 10f
            val barW = PAGE_W - 2 * MARGIN
            c.drawRoundRect(RectF(MARGIN, y, MARGIN + barW, y + 12f), 4f, 4f, Paint().apply { color = Color.parseColor("#E2E8F0") })
            c.drawRoundRect(RectF(MARGIN, y, MARGIN + barW * (oldV / 100.0).toFloat().coerceIn(0f, 1f), y + 12f), 4f, 4f, Paint().apply { color = col; alpha = 105 })
            y += 16f
            c.drawRoundRect(RectF(MARGIN, y, MARGIN + barW, y + 12f), 4f, 4f, Paint().apply { color = Color.parseColor("#E2E8F0") })
            c.drawRoundRect(RectF(MARGIN, y, MARGIN + barW * (newV / 100.0).toFloat().coerceIn(0f, 1f), y + 12f), 4f, 4f, Paint().apply { color = col })
            y += 38f
        }

        val rtDelta = latest.meanRtMs - previous.meanRtMs
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 54f), 8f, 8f, Paint().apply { color = Color.parseColor("#F1F5F9") })
        c.drawText("ORTALAMA TEPKİ SÜRESİ (RT)", MARGIN + 14f, y + 22f, lblP)
        c.drawText(
            "Önce: ${previous.meanRtMs.toInt()} ms   →   Son: ${latest.meanRtMs.toInt()} ms   (${String.format(Locale.US, "%+.0f ms", rtDelta)})",
            MARGIN + 14f, y + 40f, valP
        )
        drawFooter(c, latest.sessionId)
        pdf.finishPage(page)
        FileOutputStream(tempFile).use { pdf.writeTo(it) }
        pdf.close()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/OdakCPT")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return tempFile.absolutePath
            resolver.openOutputStream(uri)?.use { out -> tempFile.inputStream().use { inp -> inp.copyTo(out) } }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "İndirilenler/OdakCPT/$fileName"
        } else {
            val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val dest = File(dlDir, fileName)
            tempFile.copyTo(dest, overwrite = true)
            dest.absolutePath
        }
    }

    /**
     * Arşivdeki tek bir geçmiş oturum kaydından (özet veriler dahil) renkli,
     * Türkçe karakter uyumlu A4 PDF raporu üretir.
     */
    fun generateSummaryPdf(context: Context, item: SavedSessionItem): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "OdakCPT_Arsiv_${item.sessionId}.pdf")
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page = pdf.startPage(pageInfo)
        val c = page.canvas
        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))
            .format(Date(item.timestampEpochMs))

        drawHeader(c, "ARŞİV OTURUM RAPORU", "Tekil Test Özeti • $dateStr • #${item.sessionId}", 1)

        var y = 104f
        val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 9.2f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A"); textSize = 11.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
        val subP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155"); textSize = 9.5f }

        // Participant info card (3 non-overlapping rows)
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 96f), 10f, 10f, Paint().apply { color = Color.parseColor("#F8FAFC") })
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 96f), 10f, 10f, Paint().apply { style = Paint.Style.STROKE; color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })
        c.drawText("KATILIMCI", MARGIN + 14f, y + 20f, lblP)
        c.drawText("${item.participantName} (${item.participantAge} yaş • ${item.participantGenderLabel})", MARGIN + 14f, y + 36f, valP)
        c.drawText("Doğum Tarihi: ${item.participantBirthDate.ifBlank { "-" }}  •  Form: ${item.ageFormName.ifBlank { "-" }}", MARGIN + 14f, y + 58f, subP)
        c.drawText("Hedef Uyaran: ${item.targetSymbolLabel}  •  Cihaz: ${item.deviceModel.ifBlank { "Android" }}", MARGIN + 14f, y + 78f, subP)
        y += 116f

        // 4 Index Score Bars
        val metrics = listOf(
            Triple("DİKKAT", item.attention, COL_BLUE),
            Triple("ZAMANLAMA", item.timeliness, Color.parseColor("#0D9488")),
            Triple("DÜRTÜSELLİK", item.impulsivity, Color.parseColor("#F59E0B")),
            Triple("HİPERAKTİVİTE", item.hyperactivity, COL_RED)
        )
        metrics.forEach { (label, score, barColor) ->
            c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 48f), 8f, 8f, Paint().apply { color = Color.parseColor("#F8FAFC") })
            c.drawText(label, MARGIN + 14f, y + 18f, lblP)
            c.drawText("%${String.format(Locale.US, "%.1f", score)}", PAGE_W - MARGIN - 62f, y + 18f, valP)
            val trackL = MARGIN + 14f
            val trackR = PAGE_W - MARGIN - 14f
            c.drawRoundRect(RectF(trackL, y + 26f, trackR, y + 38f), 6f, 6f, Paint().apply { color = Color.parseColor("#E2E8F0") })
            val fillR = trackL + ((trackR - trackL) * (score.toFloat() / 100f).coerceIn(0f, 1f))
            c.drawRoundRect(RectF(trackL, y + 26f, fillR, y + 38f), 6f, 6f, Paint().apply { color = barColor })
            y += 58f
        }

        // RT & d' summary box
        y += 6f
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 60f), 8f, 8f, Paint().apply { color = Color.parseColor("#F1F5F9") })
        c.drawText("SİNYAL ALGILAMA VE TEPKİ SÜRESİ", MARGIN + 14f, y + 22f, lblP)
        c.drawText(
            "d' = ${String.format(Locale.US, "%.2f", item.dPrime)}    •    Ortalama Tepki Süresi (RT) = ${item.meanRtMs.toInt()} ms",
            MARGIN + 14f, y + 44f, valP
        )
        y += 80f

        // Non-diagnostic disclaimer
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 54f), 8f, 8f, Paint().apply { color = Color.parseColor("#FFFBEB") })
        c.drawRoundRect(RectF(MARGIN, y, PAGE_W - MARGIN, y + 54f), 8f, 8f, Paint().apply { style = Paint.Style.STROKE; color = Color.parseColor("#FDE68A"); strokeWidth = 1f })
        c.drawText("YASAL BİLGİLENDİRME", MARGIN + 14f, y + 19f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#92400E"); textSize = 8.5f; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) })
        c.drawText("Bu belge tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip raporudur.", MARGIN + 14f, y + 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#78350F"); textSize = 8.8f })

        drawFooter(c, item.sessionId)
        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    /**
     * Arşivdeki tek bir oturumun PDF raporunu İndirilenler/OdakCPT klasörüne kaydeder.
     */
    fun saveSummaryPdfToDownloads(context: Context, item: SavedSessionItem): String {
        val tempFile = generateSummaryPdf(context, item)
        val fileName = "OdakCPT_Arsiv_${item.sessionId}.pdf"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/OdakCPT")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@runCatching tempFile.absolutePath
                resolver.openOutputStream(uri)?.use { out ->
                    tempFile.inputStream().use { inp -> inp.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "İndirilenler/OdakCPT/$fileName"
            }.getOrElse {
                val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                val dest = File(dlDir, fileName)
                tempFile.copyTo(dest, overwrite = true)
                dest.absolutePath
            }
        } else {
            val dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val dest = File(dlDir, fileName)
            tempFile.copyTo(dest, overwrite = true)
            dest.absolutePath
        }
    }
}
