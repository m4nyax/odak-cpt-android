package com.salyasumukogullari.odakcpt.report

import android.content.Context
import com.salyasumukogullari.odakcpt.model.SessionReport
import java.io.File
import java.util.Locale

object CsvExporter {
    /**
     * Katılımcının tam deneme dökümünü (cinsiyet, doğum tarihi ve hedef simge dahil) CSV olarak dışa aktarır.
     */
    fun exportTrialsCsv(context: Context, report: SessionReport): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, "OdakCPT_HamVeri_${report.sessionId}.csv")
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(
            "OturumID,Katilimci,Yas,KatilimciCinsiyet,KatilimciDogumTarihi,HedefSimge,Form," +
                "DenemeNo,Asama,CeldiriciTuru,CeldiriciYuku,HedefMi,UyaranSuresiMs," +
                "TepkiSayisi,IlkTepkiMs,TepkiPenceresi,OngoruselMi,TekrarliBasim,KlavyeMi"
        )
        val safeName = report.participantName.replace(",", " ")
        val safeGender = report.participantGender.label.replace(",", " ")
        val safeDob = report.participantBirthDate.replace(",", " ")
        val safeTarget = report.targetSymbol.displayName.replace(",", " ")
        val safeForm = report.ageForm.label.replace(",", " ")

        report.rawTrials.forEach { r ->
            val first = r.responses.firstOrNull()
            val repeats = r.responses.count { it.isRepeatPress }
            sb.appendLine(
                listOf(
                    report.sessionId,
                    safeName,
                    report.participantAge,
                    safeGender,
                    safeDob,
                    safeTarget,
                    safeForm,
                    r.spec.globalIndex + 1,
                    r.spec.stageIndex,
                    r.spec.distractorMode.category.label,
                    r.spec.distractorMode.loadLevel,
                    if (r.spec.symbol.isTarget) "EVET" else "HAYIR",
                    r.spec.stimulusDurationMs,
                    r.responses.size,
                    first?.reactionTimeMs?.toInt() ?: "",
                    first?.phase?.name ?: "YOK",
                    if (first?.isAnticipatory == true) "EVET" else "HAYIR",
                    repeats,
                    if (first?.fromKeyboard == true) "EVET" else "HAYIR"
                ).joinToString(",")
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    /**
     * Gönüllü anonim normatif araştırma için kişisel veri içermeyen (ad ve tam doğum tarihi çıkarılmış) özet CSV.
     */
    fun exportAnonymousNormativeCsv(context: Context, report: SessionReport): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, "OdakCPT_AnonimNormatif_${report.sessionId}.csv")
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("YasGrubu,Cinsiyet,Form,HedefSimge,DikkatYuzde,ZamanlamaYuzde,DurtuYuzde,MotorYuzde,dPrime,OrtalamaRT_ms,Uyku,Ortam,Tutus")
        val ageBand = when {
            report.participantAge <= 8 -> "6-8"
            report.participantAge <= 12 -> "9-12"
            report.participantAge <= 17 -> "13-17"
            report.participantAge <= 30 -> "18-30"
            else -> "31+"
        }
        sb.appendLine(
            listOf(
                ageBand,
                report.participantGender.label,
                report.ageForm.name,
                report.targetSymbol.name,
                String.format(Locale.US, "%.2f", report.attention.scorePercent),
                String.format(Locale.US, "%.2f", report.timeliness.scorePercent),
                String.format(Locale.US, "%.2f", report.impulsivity.scorePercent),
                String.format(Locale.US, "%.2f", report.hyperactivity.scorePercent),
                String.format(Locale.US, "%.3f", report.sdt.dPrime),
                String.format(Locale.US, "%.1f", report.meanReactionTimeMs),
                report.preContext.sleepQuality.name,
                report.preContext.ambientNoise.name,
                report.preContext.mountMode.name
            ).joinToString(",")
        )
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }
}
