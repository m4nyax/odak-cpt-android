package com.salyasumukogullari.odakcpt.desktop

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.BaseFont
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import java.awt.Color
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

/**
 * Windows Türkçe Karakter (ğ, ş, ı, İ, ö, ü, ç) %100 Uyumlu OpenPDF Rapor Üreticisi.
 * Siyah • Beyaz • Elektrolit Volt Limon (#D4FF00) başlıklı A4 PDF dışa aktarır.
 */
object DesktopPdfExporter {

    private val PDF_BLACK = Color(0, 0, 0)
    private val PDF_VOLT = Color(212, 255, 0)
    private val PDF_DARK_SLATE = Color(15, 23, 42)
    private val PDF_BODY = Color(30, 41, 59)
    private val PDF_MUTED = Color(100, 116, 139)

    private fun loadTurkishBaseFont(): BaseFont {
        val candidates = listOf(
            "C:\\Windows\\Fonts\\segoeui.ttf",
            "C:\\Windows\\Fonts\\arial.ttf",
            "C:\\Windows\\Fonts\\calibri.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
        )
        for (path in candidates) {
            val f = File(path)
            if (f.exists()) {
                return runCatching {
                    BaseFont.createFont(f.absolutePath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED)
                }.getOrNull() ?: continue
            }
        }
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1250, BaseFont.NOT_EMBEDDED)
    }

    fun saveFullReportDialog(report: DesktopSessionReport): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Odak PDF Raporunu Kaydet"
            fileFilter = FileNameExtensionFilter("PDF Belgeleri (*.pdf)", "pdf")
            selectedFile = File("Odak_Rapor_${report.sessionId}.pdf")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = ensurePdfExt(chooser.selectedFile)
        writeFullReportPdf(report, target)
        return target
    }

    fun saveSingleSessionDialog(record: DesktopSessionRecord): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Odak Arşiv PDF Raporunu Kaydet"
            fileFilter = FileNameExtensionFilter("PDF Belgeleri (*.pdf)", "pdf")
            selectedFile = File("Odak_Arsiv_${record.sessionId}.pdf")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = ensurePdfExt(chooser.selectedFile)
        writeSingleSessionPdf(record, target)
        return target
    }

    fun saveComparisonDialog(latest: DesktopSessionRecord, previous: DesktopSessionRecord): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Karşılaştırmalı Odak PDF Raporunu Kaydet"
            fileFilter = FileNameExtensionFilter("PDF Belgeleri (*.pdf)", "pdf")
            selectedFile = File("Odak_Karsilastirma_${latest.sessionId}.pdf")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = ensurePdfExt(chooser.selectedFile)
        writeComparisonPdf(latest, previous, target)
        return target
    }

    private fun ensurePdfExt(f: File): File =
        if (f.name.lowercase().endsWith(".pdf")) f else File(f.parentFile, f.name + ".pdf")

    fun writeFullReportPdf(report: DesktopSessionReport, file: File) {
        val bf = loadTurkishBaseFont()
        val titleF = Font(bf, 17f, Font.BOLD, Color.WHITE)
        val voltF = Font(bf, 9.5f, Font.BOLD, PDF_VOLT)
        val subF = Font(bf, 9.2f, Font.NORMAL, Color(212, 212, 220))
        val h2F = Font(bf, 11f, Font.BOLD, PDF_DARK_SLATE)
        val bodyF = Font(bf, 9.5f, Font.NORMAL, PDF_BODY)
        val boldF = Font(bf, 9.5f, Font.BOLD, PDF_DARK_SLATE)
        val discF = Font(bf, 8.4f, Font.NORMAL, Color(120, 53, 15))

        val doc = Document(PageSize.A4, 34f, 34f, 30f, 30f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(report.timestampEpochMs))

        // Header banner + Volt accent strip
        val header = PdfPTable(1).apply { widthPercentage = 100f }
        header.addCell(PdfPCell().apply {
            backgroundColor = PDF_VOLT
            border = Rectangle.NO_BORDER
            fixedHeight = 5f
        })
        header.addCell(PdfPCell().apply {
            backgroundColor = PDF_BLACK
            border = Rectangle.NO_BORDER
            setPadding(15f)
            addElement(Paragraph("SAYIN STUDIO  |  ODAK v$APP_VERSION (WINDOWS)", voltF))
            addElement(Paragraph("d-CPT DİKKAT & ODAK PERFORMANS RAPORU", titleF))
            addElement(Paragraph("Oturum #${report.sessionId}  •  $dateStr  •  ${report.validity.statusLabel}", subF))
        })
        doc.add(header)
        doc.add(Paragraph(" "))

        // Participant Info
        val info = PdfPTable(2).apply { widthPercentage = 100f; setSpacingAfter(12f) }
        fun addInfoCell(lbl: String, value: String) {
            info.addCell(PdfPCell().apply {
                backgroundColor = Color(248, 250, 252)
                borderColor = Color(203, 213, 225)
                setPadding(9f)
                addElement(Paragraph(lbl, Font(bf, 7.8f, Font.BOLD, PDF_MUTED)))
                addElement(Paragraph(value, boldF))
            })
        }
        addInfoCell("KATILIMCI", "${report.participantName} (${report.participantAge} yaş • ${report.participantGender.label})")
        addInfoCell("DOĞUM / FORM / HEDEF", "${report.participantBirthDate.ifBlank { "-" }}  •  ${report.ageForm.label}  •  ${report.targetSymbol.displayName}")
        doc.add(info)

        // 4 Main Indices
        doc.add(Paragraph("4 TEMEL PERFORMANS İNDEKSİ", h2F))
        doc.add(Paragraph(" "))
        val table = PdfPTable(floatArrayOf(2.1f, 1.0f, 1.5f, 1.8f)).apply { widthPercentage = 100f; setSpacingAfter(12f) }
        listOf("İndeks", "Skor", "Kademe / Şiddet", "Açıklama").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, Font(bf, 9f, Font.BOLD, Color.WHITE))).apply {
                backgroundColor = PDF_BLACK; setPadding(7f)
            })
        }
        listOf(report.attention, report.timeliness, report.impulsivity, report.hyperactivity).forEach { idx ->
            table.addCell(PdfPCell(Phrase(idx.name, boldF)).apply { setPadding(7f); borderColor = Color(226, 232, 240) })
            table.addCell(PdfPCell(Phrase("%${String.format(Locale.US, "%.1f", idx.scorePercent)}", boldF)).apply { setPadding(7f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
            table.addCell(PdfPCell(Phrase("${idx.level.badgeCode} (${idx.severity.code})", bodyF)).apply { setPadding(7f); borderColor = Color(226, 232, 240) })
            table.addCell(PdfPCell(Phrase(idx.description, bodyF)).apply { setPadding(7f); borderColor = Color(226, 232, 240) })
        }
        doc.add(table)

        // 8-Stage Table
        doc.add(Paragraph("1–8. AŞAMA ÇELDİRİCİ PROFİLİ", h2F))
        doc.add(Paragraph(" "))
        val stageTable = PdfPTable(floatArrayOf(2.6f, 1f, 1f, 1f, 1f)).apply { widthPercentage = 100f; setSpacingAfter(12f) }
        listOf("Aşama", "Dikkat", "Zamanlama", "Dürtü", "Ort RT").forEach { h ->
            stageTable.addCell(PdfPCell(Phrase(h, Font(bf, 8.6f, Font.BOLD, Color.WHITE))).apply {
                backgroundColor = PDF_DARK_SLATE; setPadding(6f)
            })
        }
        report.stageMetrics.forEach { st ->
            stageTable.addCell(PdfPCell(Phrase(st.distractorMode.stageTitle, bodyF)).apply { setPadding(5.5f); borderColor = Color(226, 232, 240) })
            stageTable.addCell(PdfPCell(Phrase("%${st.attentionPercent.toInt()}", boldF)).apply { setPadding(5.5f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
            stageTable.addCell(PdfPCell(Phrase("%${st.timelinessPercent.toInt()}", bodyF)).apply { setPadding(5.5f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
            stageTable.addCell(PdfPCell(Phrase("%${st.impulsivityPercent.toInt()}", bodyF)).apply { setPadding(5.5f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
            stageTable.addCell(PdfPCell(Phrase("${st.meanRtMs.toInt()} ms", bodyF)).apply { setPadding(5.5f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
        }
        doc.add(stageTable)

        // Clinical Notes
        doc.add(Paragraph("GÖZLEM VE PSİKOMETRİK NOTLAR", h2F))
        report.clinicalNotes.forEach { note ->
            doc.add(Paragraph("• $note", bodyF).apply { spacingBefore = 3f })
        }
        doc.add(Paragraph(" "))

        // Legal Disclaimer
        val disc = PdfPTable(1).apply { widthPercentage = 100f }
        disc.addCell(PdfPCell().apply {
            backgroundColor = Color(255, 251, 235)
            borderColor = Color(253, 230, 138)
            setPadding(10f)
            addElement(Paragraph(
                "YASAL BİLGİLENDİRME: Bu belge bir tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip/değerlendirme raporudur. " +
                    "Klinik tanı veya tedavi kararı yerine geçmez. SAYIN STUDIO — Muhammed Enes SAYIN.",
                discF
            ))
        })
        doc.add(disc)
        doc.close()
    }

    fun writeSingleSessionPdf(record: DesktopSessionRecord, file: File) {
        val bf = loadTurkishBaseFont()
        val titleF = Font(bf, 18f, Font.BOLD, Color.WHITE)
        val voltF = Font(bf, 9.5f, Font.BOLD, PDF_VOLT)
        val subF = Font(bf, 9.5f, Font.NORMAL, Color(203, 213, 225))
        val h2F = Font(bf, 11.5f, Font.BOLD, PDF_DARK_SLATE)
        val bodyF = Font(bf, 10f, Font.NORMAL, PDF_BODY)
        val boldF = Font(bf, 10f, Font.BOLD, PDF_DARK_SLATE)
        val discF = Font(bf, 8.8f, Font.NORMAL, Color(120, 53, 15))

        val doc = Document(PageSize.A4, 36f, 36f, 34f, 34f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(record.timestampEpochMs))

        val header = PdfPTable(1).apply { widthPercentage = 100f }
        header.addCell(PdfPCell().apply { backgroundColor = PDF_VOLT; border = Rectangle.NO_BORDER; fixedHeight = 5f })
        header.addCell(PdfPCell().apply {
            backgroundColor = PDF_BLACK
            border = Rectangle.NO_BORDER
            setPadding(16f)
            addElement(Paragraph("SAYIN STUDIO  |  ODAK v$APP_VERSION (WINDOWS)", voltF))
            addElement(Paragraph("DİKKAT VE ODAK PERFORMANS RAPORU", titleF))
            addElement(Paragraph("Oturum #${record.sessionId}  •  $dateStr  •  ${record.validityLabel}", subF))
        })
        doc.add(header)
        doc.add(Paragraph(" "))

        val info = PdfPTable(2).apply { widthPercentage = 100f; setSpacingAfter(14f) }
        fun addInfoCell(lbl: String, value: String) {
            info.addCell(PdfPCell().apply {
                backgroundColor = Color(248, 250, 252)
                borderColor = Color(203, 213, 225)
                setPadding(10f)
                addElement(Paragraph(lbl, Font(bf, 8f, Font.BOLD, PDF_MUTED)))
                addElement(Paragraph(value, boldF))
            })
        }
        addInfoCell("KATILIMCI", "${record.participantName} (${record.participantAge} yaş • ${record.participantGender})")
        addInfoCell("DOĞUM TARİHİ / HEDEF", "${record.participantBirthDate.ifBlank { "-" }}  •  ${record.targetSymbolLabel}")
        doc.add(info)

        doc.add(Paragraph("TEMEL PERFORMANS İNDEKSLERİ", h2F))
        doc.add(Paragraph(" "))
        val table = PdfPTable(floatArrayOf(2.4f, 1.2f, 2.4f)).apply { widthPercentage = 100f; setSpacingAfter(14f) }
        fun metricRow(name: String, score: String, note: String) {
            table.addCell(PdfPCell(Phrase(name, boldF)).apply { setPadding(9f); borderColor = Color(226, 232, 240) })
            table.addCell(PdfPCell(Phrase(score, boldF)).apply { setPadding(9f); horizontalAlignment = Element.ALIGN_CENTER; borderColor = Color(226, 232, 240) })
            table.addCell(PdfPCell(Phrase(note, bodyF)).apply { setPadding(9f); borderColor = Color(226, 232, 240) })
        }
        metricRow("Dikkat (Attention)", "%${String.format(Locale.US, "%.1f", record.attentionScore)}", "Hedef yakalama: ${record.targetHits} / ${record.targetHits + record.omissions}")
        metricRow("Zamanlama (Timeliness)", "%${String.format(Locale.US, "%.1f", record.timelinessScore)}", "Ortalama tepki: ${record.meanRtMs.toInt()} ms")
        metricRow("Dürtüsellik (Impulsivity)", "%${String.format(Locale.US, "%.1f", record.impulsivityScore)}", "Hatalı basım (Commission): ${record.commissions}")
        metricRow("Motor Kontrol", "%${String.format(Locale.US, "%.1f", record.hyperactivityScore)}", "Toplam deneme: ${record.totalTrials}")
        metricRow("Sinyal Algılama (d' / c)", "${String.format(Locale.US, "%.2f", record.dPrime)} / ${String.format(Locale.US, "%.2f", record.criterionC)}", "İhmal (Omission): ${record.omissions}")
        metricRow("Çeldirici Duyarlılığı", record.mostSensitiveChannel, record.ageFormLabel)
        doc.add(table)

        val disc = PdfPTable(1).apply { widthPercentage = 100f }
        disc.addCell(PdfPCell().apply {
            backgroundColor = Color(255, 251, 235)
            borderColor = Color(253, 230, 138)
            setPadding(11f)
            addElement(Paragraph(
                "YASAL BİLGİLENDİRME: Bu belge bir tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip/değerlendirme raporudur. " +
                    "Klinik tanı veya tedavi kararı yerine geçmez. SAYIN STUDIO — Muhammed Enes SAYIN.",
                discF
            ))
        })
        doc.add(disc)
        doc.close()
    }

    fun writeComparisonPdf(latest: DesktopSessionRecord, previous: DesktopSessionRecord, file: File) {
        val bf = loadTurkishBaseFont()
        val titleF = Font(bf, 17f, Font.BOLD, Color.WHITE)
        val voltF = Font(bf, 9.5f, Font.BOLD, PDF_VOLT)
        val subF = Font(bf, 9.5f, Font.NORMAL, Color(203, 213, 225))
        val boldF = Font(bf, 10f, Font.BOLD, PDF_DARK_SLATE)
        val bodyF = Font(bf, 10f, Font.NORMAL, PDF_BODY)

        val doc = Document(PageSize.A4, 36f, 36f, 34f, 34f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        val header = PdfPTable(1).apply { widthPercentage = 100f }
        header.addCell(PdfPCell().apply { backgroundColor = PDF_VOLT; border = Rectangle.NO_BORDER; fixedHeight = 5f })
        header.addCell(PdfPCell().apply {
            backgroundColor = PDF_BLACK
            border = Rectangle.NO_BORDER
            setPadding(16f)
            addElement(Paragraph("SAYIN STUDIO  |  ODAK v$APP_VERSION", voltF))
            addElement(Paragraph("2 OTURUMLU KARŞILAŞTIRMALI RAPOR", titleF))
            addElement(Paragraph("Önceki: #${previous.sessionId}   →   Son: #${latest.sessionId}", subF))
        })
        doc.add(header)
        doc.add(Paragraph(" "))

        val table = PdfPTable(floatArrayOf(2.2f, 1.2f, 1.2f, 1.2f)).apply { widthPercentage = 100f }
        listOf("Ölçüm", "Önceki", "Son", "Değişim").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, Font(bf, 9.5f, Font.BOLD, Color.WHITE))).apply {
                backgroundColor = PDF_DARK_SLATE; setPadding(8f)
            })
        }
        fun cmp(label: String, a: Double, b: Double, unit: String) {
            val d = b - a
            table.addCell(PdfPCell(Phrase(label, boldF)).apply { setPadding(8f) })
            table.addCell(PdfPCell(Phrase("${String.format(Locale.US, "%.1f", a)}$unit", bodyF)).apply { setPadding(8f) })
            table.addCell(PdfPCell(Phrase("${String.format(Locale.US, "%.1f", b)}$unit", bodyF)).apply { setPadding(8f) })
            table.addCell(PdfPCell(Phrase("${String.format(Locale.US, "%+.1f", d)}$unit", boldF)).apply { setPadding(8f) })
        }
        cmp("Dikkat", previous.attentionScore, latest.attentionScore, "%")
        cmp("Zamanlama", previous.timelinessScore, latest.timelinessScore, "%")
        cmp("Dürtü Kontrolü", previous.impulsivityScore, latest.impulsivityScore, "%")
        cmp("Motor Kontrol", previous.hyperactivityScore, latest.hyperactivityScore, "%")
        cmp("Tepki Süresi (RT)", previous.meanRtMs, latest.meanRtMs, " ms")
        doc.add(table)
        doc.add(Paragraph(" "))
        doc.add(Paragraph("Tıbbi tanı aracı değildir; kişisel performans karşılaştırma raporudur.", Font(bf, 8.8f, Font.ITALIC, PDF_MUTED)))
        doc.close()
    }
}
