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
 * Yerel Windows "Farklı Kaydet" penceresiyle tek tıkla A4 PDF dışa aktarır.
 */
object DesktopPdfExporter {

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

    fun saveSingleSessionDialog(record: DesktopSessionRecord): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Odak-CPT PDF Raporunu Kaydet"
            fileFilter = FileNameExtensionFilter("PDF Belgeleri (*.pdf)", "pdf")
            selectedFile = File("OdakCPT_Rapor_${record.sessionId}.pdf")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = if (chooser.selectedFile.name.lowercase().endsWith(".pdf")) {
            chooser.selectedFile
        } else {
            File(chooser.selectedFile.parentFile, chooser.selectedFile.name + ".pdf")
        }
        writeSingleSessionPdf(record, target)
        return target
    }

    fun saveComparisonDialog(latest: DesktopSessionRecord, previous: DesktopSessionRecord): File? {
        val chooser = JFileChooser().apply {
            dialogTitle = "Karşılaştırmalı Odak-CPT PDF Raporunu Kaydet"
            fileFilter = FileNameExtensionFilter("PDF Belgeleri (*.pdf)", "pdf")
            selectedFile = File("OdakCPT_Karsilastirma_${latest.sessionId}.pdf")
        }
        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
        val target = if (chooser.selectedFile.name.lowercase().endsWith(".pdf")) {
            chooser.selectedFile
        } else {
            File(chooser.selectedFile.parentFile, chooser.selectedFile.name + ".pdf")
        }
        writeComparisonPdf(latest, previous, target)
        return target
    }

    fun writeSingleSessionPdf(record: DesktopSessionRecord, file: File) {
        val bf = loadTurkishBaseFont()
        val titleF = Font(bf, 18f, Font.BOLD, Color.WHITE)
        val subF = Font(bf, 9.5f, Font.NORMAL, Color(203, 213, 225))
        val h2F = Font(bf, 11.5f, Font.BOLD, Color(15, 23, 42))
        val bodyF = Font(bf, 10f, Font.NORMAL, Color(30, 41, 59))
        val boldF = Font(bf, 10f, Font.BOLD, Color(15, 23, 42))
        val discF = Font(bf, 8.8f, Font.NORMAL, Color(120, 53, 15))

        val doc = Document(PageSize.A4, 36f, 36f, 34f, 34f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(record.timestampEpochMs))

        // Header banner
        val header = PdfPTable(1).apply { widthPercentage = 100f }
        header.addCell(PdfPCell().apply {
            backgroundColor = Color.BLACK
            border = Rectangle.NO_BORDER
            setPadding(16f)
            addElement(Paragraph("SALYASÜMÜKOĞULLARI STUDIO  |  ODAK-CPT v$APP_VERSION (WINDOWS)", subF))
            addElement(Paragraph("DİKKAT VE ODAK PERFORMANS RAPORU", titleF))
            addElement(Paragraph("Oturum #${record.sessionId}  •  $dateStr", subF))
        })
        doc.add(header)
        doc.add(Paragraph(" "))

        // Participant Info
        val info = PdfPTable(2).apply { widthPercentage = 100f; setSpacingAfter(14f) }
        fun addInfoCell(lbl: String, value: String) {
            info.addCell(PdfPCell().apply {
                backgroundColor = Color(248, 250, 252)
                borderColor = Color(203, 213, 225)
                setPadding(10f)
                addElement(Paragraph(lbl, Font(bf, 8f, Font.BOLD, Color(100, 116, 139))))
                addElement(Paragraph(value, boldF))
            })
        }
        addInfoCell("KATILIMCI", "${record.participantName} (${record.participantAge} yaş • ${record.participantGender})")
        addInfoCell("DOĞUM TARİHİ / HEDEF", "${record.participantBirthDate.ifBlank { "-" }}  •  ${record.targetSymbolLabel}")
        doc.add(info)

        // Metrics table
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
        metricRow("Hiperaktivite Kontrolü", "%${String.format(Locale.US, "%.1f", record.hyperactivityScore)}", "Toplam deneme: ${record.totalTrials}")
        metricRow("Sinyal Algılama (d')", String.format(Locale.US, "%.2f", record.dPrime), "İhmal (Omission): ${record.omissions}")
        doc.add(table)

        // Legal disclaimer
        val disc = PdfPTable(1).apply { widthPercentage = 100f }
        disc.addCell(PdfPCell().apply {
            backgroundColor = Color(255, 251, 235)
            borderColor = Color(253, 230, 138)
            setPadding(11f)
            addElement(Paragraph(
                "YASAL BİLGİLENDİRME: Bu belge bir tıbbi tanı aracı değildir; kişisel dikkat ve odak performansı takip/değerlendirme raporudur. " +
                    "Klinik tanı veya tedavi kararı yerine geçmez. Salyasümükoğulları Studio — Muhammed Enes SAYIN.",
                discF
            ))
        })
        doc.add(disc)
        doc.close()
    }

    fun writeComparisonPdf(latest: DesktopSessionRecord, previous: DesktopSessionRecord, file: File) {
        val bf = loadTurkishBaseFont()
        val titleF = Font(bf, 17f, Font.BOLD, Color.WHITE)
        val subF = Font(bf, 9.5f, Font.NORMAL, Color(203, 213, 225))
        val boldF = Font(bf, 10f, Font.BOLD, Color(15, 23, 42))
        val bodyF = Font(bf, 10f, Font.NORMAL, Color(30, 41, 59))

        val doc = Document(PageSize.A4, 36f, 36f, 34f, 34f)
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        val header = PdfPTable(1).apply { widthPercentage = 100f }
        header.addCell(PdfPCell().apply {
            backgroundColor = Color.BLACK
            border = Rectangle.NO_BORDER
            setPadding(16f)
            addElement(Paragraph("SALYASÜMÜKOĞULLARI STUDIO  |  ODAK-CPT v$APP_VERSION", subF))
            addElement(Paragraph("2 OTURUMLU KARŞILAŞTIRMALI RAPOR", titleF))
            addElement(Paragraph("Önceki: #${previous.sessionId}   →   Son: #${latest.sessionId}", subF))
        })
        doc.add(header)
        doc.add(Paragraph(" "))

        val table = PdfPTable(floatArrayOf(2.2f, 1.2f, 1.2f, 1.2f)).apply { widthPercentage = 100f }
        listOf("Ölçüm", "Önceki", "Son", "Değişim").forEach { h ->
            table.addCell(PdfPCell(Phrase(h, Font(bf, 9.5f, Font.BOLD, Color.WHITE))).apply {
                backgroundColor = Color(15, 23, 42); setPadding(8f)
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
        cmp("Dürtüsellik", previous.impulsivityScore, latest.impulsivityScore, "%")
        cmp("Hiperaktivite", previous.hyperactivityScore, latest.hyperactivityScore, "%")
        cmp("Tepki Süresi (RT)", previous.meanRtMs, latest.meanRtMs, " ms")
        doc.add(table)
        doc.add(Paragraph(" "))
        doc.add(Paragraph("Tıbbi tanı aracı değildir; kişisel performans karşılaştırma raporudur.", Font(bf, 8.8f, Font.ITALIC, Color(100, 116, 139))))
        doc.close()
    }
}
