package com.salyasumukogullari.odakcpt.analytics

import com.salyasumukogullari.odakcpt.data.SavedSessionItem
import com.salyasumukogullari.odakcpt.model.*
import java.util.Locale
import java.util.UUID
import kotlin.math.*

/**
 * Gelişmiş Klinik Psikometri Motoru:
 * - 4 Ana d-CPT İndeksi (Level 1–4 + S1–S4 Şiddet Alt Kademeleri)
 * - SDT: d' (Snodgrass-Corwin log-lineer düzeltmeli) ve Yanıt Tarzı c
 * - Perseverasyon (<100 ms), HRT Blok Eğimi, HRT ISI Değişimi (500 vs 1000 vs 3000/4000 ms)
 * - Gömülü Geçerlilik Paneli (EVI)
 * - Aynı Cihazda Uzunlamasına Karşılaştırma & RCI_p
 */
object CptScoringEngine {

    fun evaluateSession(
        participantName: String,
        participantAge: Int,
        ageForm: AgeForm,
        participantGender: ParticipantGender = ParticipantGender.UNSPECIFIED,
        participantBirthDate: String = "",
        targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR,
        trials: List<TrialRecord>,
        totalDurationSec: Int,
        preContext: PreSessionContext,
        deviceMeta: DeviceTelemetryMeta,
        sensorSummary: SensorSummary,
        previousSessions: List<SavedSessionItem> = emptyList(),
        wrongKeyPresses: Int = 0,
        focusLossEvents: Int = 0
    ): SessionReport {
        val targetTrials = trials.filter { it.spec.symbol.isTarget }
        val nonTargetTrials = trials.filter { !it.spec.symbol.isTarget }

        val targetCount = targetTrials.size.coerceAtLeast(1)
        val nonTargetCount = nonTargetTrials.size.coerceAtLeast(1)

        // Geçerli ilk yanıtlar (<100 ms öngörüsel basımlar perseverasyon olarak ayrılır)
        val perseverationCount = trials.sumOf { r -> r.responses.count { it.isAnticipatory } }

        val attentionHits = targetTrials.count { r -> r.responses.any { !it.isAnticipatory } }
        val omissionErrors = targetTrials.size - attentionHits
        val attentionPct = (attentionHits * 100.0) / targetCount

        val timelyHits = targetTrials.count { r ->
            r.responses.firstOrNull { !it.isAnticipatory }?.phase == ResponsePhase.STIMULUS_WINDOW
        }
        val timelinessPct = (timelyHits * 100.0) / targetCount

        val commissionErrors = nonTargetTrials.count { r -> r.responses.any { !it.isAnticipatory } }
        val impulsivityControlPct = (100.0 - (commissionErrors * 100.0 / nonTargetCount)).coerceIn(0.0, 100.0)

        val repeatHyperErrors = trials.sumOf { r -> r.responses.count { it.isRepeatPress } }
        val totalMotorErrors = repeatHyperErrors + wrongKeyPresses
        val hyperRatePct = ((totalMotorErrors * 100.0) / trials.size.coerceAtLeast(1)).coerceIn(0.0, 100.0)
        val hyperactivityControlPct = (100.0 - hyperRatePct * 2.5).coerceIn(0.0, 100.0)

        // SDT (d' ve Yanıt Tarzı c) — log-lineer uç düzeltmeli (Stanislaw & Todorov 1999)
        val hitRateAdj = (attentionHits + 0.5) / (targetCount + 1.0)
        val faRateAdj = (commissionErrors + 0.5) / (nonTargetCount + 1.0)
        val zHr = inverseNormalCdf(hitRateAdj)
        val zFar = inverseNormalCdf(faRateAdj)
        val dPrime = zHr - zFar
        val criterionC = -0.5 * (zHr + zFar)
        val responseStyle = when {
            criterionC < -0.35 -> "Aceleci / Dürtüsel Eğilim (c < -0,35)"
            criterionC > 0.35 -> "Temkinli / Çekimser Eğilim (c > +0,35)"
            else -> "Dengeli Yanıt Tarzı"
        }

        // RT İstatistikleri
        val validTargetRts = targetTrials.mapNotNull { r ->
            r.responses.firstOrNull { !it.isAnticipatory }?.reactionTimeMs
        }.sorted()
        val meanRt = if (validTargetRts.isNotEmpty()) validTargetRts.average() else 0.0
        val medianRt = if (validTargetRts.isNotEmpty()) validTargetRts[validTargetRts.size / 2] else 0.0
        val sdRt = if (validTargetRts.size > 1) sqrt(validTargetRts.map { (it - meanRt).pow(2) }.average()) else 0.0
        val cvRt = if (meanRt > 1.0) (sdRt / meanRt) * 100.0 else 0.0

        // HRT ISI Değişimi (500 ms vs 1000 ms vs >=2000 ms)
        fun avgRtByStim(pred: (Long) -> Boolean): Double {
            val list = targetTrials.filter { pred(it.spec.stimulusDurationMs) }
                .mapNotNull { r -> r.responses.firstOrNull { !it.isAnticipatory }?.reactionTimeMs }
            return if (list.isNotEmpty()) list.average() else meanRt
        }
        val rtShort = avgRtByStim { it <= 600L }
        val rtMed = avgRtByStim { it in 601L..1500L }
        val rtLong = avgRtByStim { it > 1500L }
        val hrtIsiChange = rtLong - rtShort

        // 1–8. Aşama Metrikleri
        val stageMetrics = (1..8).map { stageIdx ->
            val stTrials = trials.filter { it.spec.stageIndex == stageIdx }
            val mode = stTrials.firstOrNull()?.spec?.distractorMode ?: DistractorMode.NONE_START
            val stTargets = stTrials.filter { it.spec.symbol.isTarget }
            val stNonTargets = stTrials.filter { !it.spec.symbol.isTarget }

            val stAtt = if (stTargets.isNotEmpty()) stTargets.count { r -> r.responses.any { !it.isAnticipatory } } * 100.0 / stTargets.size else 100.0
            val stTime = if (stTargets.isNotEmpty()) stTargets.count { r -> r.responses.firstOrNull { !it.isAnticipatory }?.phase == ResponsePhase.STIMULUS_WINDOW } * 100.0 / stTargets.size else 100.0
            val stImpErr = if (stNonTargets.isNotEmpty()) stNonTargets.count { r -> r.responses.any { !it.isAnticipatory } } * 100.0 / stNonTargets.size else 0.0
            val stHypErr = if (stTrials.isNotEmpty()) stTrials.sumOf { r -> r.responses.count { it.isRepeatPress } } * 100.0 / stTrials.size else 0.0
            val stRts = stTargets.mapNotNull { r -> r.responses.firstOrNull { !it.isAnticipatory }?.reactionTimeMs }

            StageMetrics(
                stageIndex = stageIdx,
                distractorMode = mode,
                targetCount = stTargets.size,
                nonTargetCount = stNonTargets.size,
                attentionPercent = stAtt,
                timelinessPercent = stTime,
                impulsivityPercent = (100.0 - stImpErr).coerceIn(0.0, 100.0),
                hyperactivityPercent = (100.0 - stHypErr * 2.5).coerceIn(0.0, 100.0),
                meanRtMs = if (stRts.isNotEmpty()) stRts.average() else 0.0
            )
        }

        val hrtBlockSlope = (stageMetrics.lastOrNull()?.meanRtMs ?: meanRt) - (stageMetrics.firstOrNull()?.meanRtMs ?: meanRt)

        // Çeldirici Kanalı Duyarlılık Matrisi
        fun avgAtt(cat: DistractorCategory) = stageMetrics.filter { it.distractorMode.category == cat }
            .map { it.attentionPercent }.average().takeIf { !it.isNaN() } ?: attentionPct
        fun avgRtCat(cat: DistractorCategory) = stageMetrics.filter { it.distractorMode.category == cat && it.meanRtMs > 0 }
            .map { it.meanRtMs }.average().takeIf { !it.isNaN() } ?: meanRt

        val baseAtt = avgAtt(DistractorCategory.NONE)
        val vDelta = avgAtt(DistractorCategory.VISUAL) - baseAtt
        val aDelta = avgAtt(DistractorCategory.AUDITORY) - baseAtt
        val cDelta = avgAtt(DistractorCategory.COMBINED) - baseAtt

        val baseRt = avgRtCat(DistractorCategory.NONE)
        val mostSensitive = listOf(
            "Görsel Çeldiriciler" to vDelta,
            "İşitsel Çeldiriciler" to aDelta,
            "Birleşik Çeldiriciler" to cDelta
        ).minByOrNull { it.second }?.let {
            if (it.second < -4.0) "${it.first} (${String.format(Locale.US, "%.1f", it.second)} puan)"
            else "Dengeli — Belirgin kırılma yok"
        } ?: "Dengeli"

        val fatigueDrop = (stageMetrics.firstOrNull()?.attentionPercent ?: 0.0) - (stageMetrics.lastOrNull()?.attentionPercent ?: 0.0)

        // Gömülü Geçerlilik Paneli (EVI)
        val totalResponses = trials.sumOf { it.responses.size }.coerceAtLeast(1)
        val anticipatoryPct = (perseverationCount * 100.0) / totalResponses
        val eviFlags = mutableListOf<String>()
        if (anticipatoryPct > 12.0) eviFlags.add("Yüksek öngörüsel/rastgele basım (<100 ms oranı %${String.format(Locale.US, "%.1f", anticipatoryPct)}).")
        if (attentionPct < 45.0 && impulsivityControlPct < 55.0) eviFlags.add("Aşırı düşük isabet + yüksek yanlış alarm (olası yönerge uyumsuzluğu veya çaba eksikliği).")
        if (deviceMeta.bluetoothAudioDetected) eviFlags.add("Bluetooth ses cihazı algılandı; işitsel çeldirici gecikmesi oluşmuş olabilir.")
        if (focusLossEvents > 0) eviFlags.add("Test sırasında $focusLossEvents kez odak/ekran kesintisi algılandı.")
        val validity = ValidityAssessment(
            isValid = eviFlags.isEmpty(),
            statusLabel = if (eviFlags.isEmpty()) "GEÇERLİ OTURUM" else "DİKKATLE YORUMLANMALI (EVI BAYRAĞI)",
            anticipatoryPercent = anticipatoryPct,
            flags = eviFlags
        )

        // 9-Bant Yaş × Cinsiyet Gelişimsel Referans Ön-Kalibrasyonu (d-CPT / CCPT-3 literatür eğrileri; tanısal değildir)
        val norm = resolveDevelopmentalNorm(participantAge)
        val genderImpDelta = when (participantGender) {
            ParticipantGender.MALE -> -1.1
            ParticipantGender.FEMALE -> +0.8
            ParticipantGender.UNSPECIFIED -> 0.0
        }
        val impNormMean = (norm.impMean + genderImpDelta).coerceIn(82.0, 97.5)

        val attSummary = buildIndex("Dikkat", attentionPct, norm.attMean, norm.attSd, "Hedef uyaranı kaçırmadan yakalama ve sürdürme.")
        val timeSummary = buildIndex("Zamanlama", timelinessPct, norm.timeMean, norm.timeSd, "Uyaran ekrandayken zamanında doğru tepki verme.")
        val impSummary = buildIndex("Dürtü Kontrolü", impulsivityControlPct, impNormMean, 5.5, "Hedef dışı kartlarda yanlış alarmı durdurabilme.")
        val hypSummary = buildIndex("Motor Kontrol", hyperactivityControlPct, norm.hypMean, 5.0, "Tekrarlı basım ve yanlış tuş motor tepkilerini dizginleme.")

        // Aynı katılımcı için önceki oturumla karşılaştırma & RCI_p
        val prev = previousSessions.firstOrNull {
            it.participantName.equals(participantName.ifBlank { "Adsız Katılımcı" }, ignoreCase = true)
        }
        val longDelta = prev?.let { p ->
            val attDiff = attentionPct - p.attention
            val rtDiff = meanRt - p.meanRtMs
            val rci = attDiff / 4.2 // Referans test-tekrar test standart hata kestirimi
            val interp = when {
                rci >= 1.645 -> "Anlamlı Pozitif Gelişim (RCI ≥ +1,65)"
                rci <= -1.645 -> "Anlamlı Performans Düşüşü (RCI ≤ -1,65)"
                else -> "İstatistiksel Olarak Kararlı Aralık"
            }
            LongitudinalDelta(
                previousSessionId = p.sessionId,
                sameDeviceMatch = p.deviceModel == deviceMeta.deviceModel,
                attentionDelta = attDiff,
                rtDeltaMs = rtDiff,
                rciScore = rci,
                interpretation = interp
            )
        }

        val ageBandNote = norm.label
        val sexNote = when (participantGender) {
            ParticipantGender.MALE -> "Literatürde (PMC12406707, 2025) erkek katılımcılarda dürtüsellik/komisyon hatası eğilimi hafifçe daha yüksek gözlendiğinden küçük bir referans düzeltmesi uygulanmıştır."
            ParticipantGender.FEMALE -> "Literatürde (CCPT-3 / MOXO d-CPT) kadın/kız katılımcılarda dürtü kontrolü hafifçe daha yüksek ve tepki süresi az miktarda daha uzun raporlanır."
            ParticipantGender.UNSPECIFIED -> "Cinsiyet belirtilmediği için nötr yaş bandı referansı kullanılmıştır."
        }
        val notes = mutableListOf(
            "Yaş & Cinsiyet Referansı: $ageBandNote (${participantAge} yaş • ${participantGender.label}). $sexNote Bu 9-bantlı referans ön-kalibrasyon amaçlıdır; klinik norm/tanı yerine geçmez.",
            "Dikkat %${String.format(Locale.US, "%.1f", attSummary.scorePercent)} (${attSummary.level.badgeCode}), Zamanlama %${String.format(Locale.US, "%.1f", timeSummary.scorePercent)} (${timeSummary.level.badgeCode}).",
            "Sinyal Algılama: Ayırt edicilik d' = ${String.format(Locale.US, "%.2f", dPrime)} • $responseStyle.",
            "Hata Profili: $omissionErrors atlama, $commissionErrors yanlış alarm, $perseverationCount öngörüsel (<100 ms), $repeatHyperErrors tekrarlı basım ve $wrongKeyPresses yanlış tuş.",
            "Tepki Süresi: Ort. ${meanRt.toInt()} ms (SD: ${sdRt.toInt()} ms, CV: %${String.format(Locale.US, "%.1f", cvRt)}) • ISI Değişimi (Uzun-Kısa): ${String.format(Locale.US, "%+.0f", hrtIsiChange)} ms.",
            "Çeldirici Duyarlılığı: $mostSensitive • Yorgunluk (A1→A8): ${String.format(Locale.US, "%.1f", fatigueDrop)} puan."
        )
        if (focusLossEvents > 0) {
            notes.add("Oturum Kesintisi (EVI): Test sırasında $focusLossEvents kez odak/ekran kesintisi kaydedildi.")
        }
        if (sensorSummary.cameraEnabled && sensorSummary.totalCameraFrames > 0) {
            notes.add("Ön Kamera Baş-Dönüşü İzleme: Ekrandan kopma %${String.format(Locale.US, "%.1f", sensorSummary.offScreenPercent)} (${sensorSummary.headTurnEvents} kopma olayı).")
        }
        if (sensorSummary.imuEnabled) {
            notes.add("İvmeölçer Motor Huzursuzluk (${sensorSummary.mountMode.label}): İndeks ${String.format(Locale.US, "%.1f", sensorSummary.motorRestlessnessIndex)}/100 • Yön Değişimi: ${String.format(Locale.US, "%.1f", sensorSummary.directionReversalsPerMin)}/dk.")
        }

        return SessionReport(
            sessionId = UUID.randomUUID().toString().take(8).uppercase(),
            participantName = participantName.ifBlank { "Adsız Katılımcı" },
            participantAge = participantAge,
            participantGender = participantGender,
            participantBirthDate = participantBirthDate,
            targetSymbol = targetSymbol,
            ageForm = ageForm,
            timestampEpochMs = System.currentTimeMillis(),
            totalDurationSec = totalDurationSec,
            preContext = preContext,
            deviceMeta = deviceMeta,
            validity = validity,
            attention = attSummary,
            timeliness = timeSummary,
            impulsivity = impSummary,
            hyperactivity = hypSummary,
            sdt = SdtMetrics(
                dPrime = dPrime,
                criterionC = criterionC,
                responseStyleLabel = responseStyle,
                perseverationCount = perseverationCount,
                hrtBlockSlopeMs = hrtBlockSlope,
                hrtShortIsiMs = rtShort,
                hrtMediumIsiMs = rtMed,
                hrtLongIsiMs = rtLong,
                hrtIsiChangeMs = hrtIsiChange
            ),
            omissionErrors = omissionErrors,
            commissionErrors = commissionErrors,
            repeatHyperErrors = repeatHyperErrors,
            wrongKeyErrors = wrongKeyPresses,
            focusLossEvents = focusLossEvents,
            meanReactionTimeMs = meanRt,
            medianReactionTimeMs = medianRt,
            sdReactionTimeMs = sdRt,
            cvReactionTimePercent = cvRt,
            fatigueDropPercent = fatigueDrop,
            stageMetrics = stageMetrics,
            distractorSensitivity = DistractorSensitivity(
                baselineAttention = baseAtt,
                visualDelta = vDelta,
                auditoryDelta = aDelta,
                combinedDelta = cDelta,
                visualRtDeltaMs = avgRtCat(DistractorCategory.VISUAL) - baseRt,
                auditoryRtDeltaMs = avgRtCat(DistractorCategory.AUDITORY) - baseRt,
                combinedRtDeltaMs = avgRtCat(DistractorCategory.COMBINED) - baseRt,
                mostSensitiveChannel = mostSensitive
            ),
            sensorSummary = sensorSummary,
            longitudinalDelta = longDelta,
            clinicalNotes = notes,
            rawTrials = trials
        )
    }

    private data class NormBand(
        val label: String,
        val attMean: Double,
        val attSd: Double,
        val timeMean: Double,
        val timeSd: Double,
        val impMean: Double,
        val hypMean: Double
    )

    private fun resolveDevelopmentalNorm(age: Int): NormBand = when {
        age <= 7 -> NormBand("6–7 yaş erken çocukluk bandı", 86.5, 7.5, 71.0, 12.5, 86.5, 89.0)
        age <= 9 -> NormBand("8–9 yaş orta çocukluk bandı", 90.0, 6.8, 76.0, 11.8, 89.5, 91.5)
        age <= 12 -> NormBand("10–12 yaş geç çocukluk bandı", 92.8, 6.0, 80.0, 11.0, 91.8, 93.5)
        age <= 15 -> NormBand("13–15 yaş erken ergenlik bandı", 94.0, 5.6, 82.0, 10.5, 93.0, 94.5)
        age <= 18 -> NormBand("16–18 yaş geç ergenlik bandı", 95.0, 5.2, 83.5, 10.0, 94.0, 95.2)
        age <= 30 -> NormBand("19–30 yaş genç yetişkin bandı", 95.5, 5.0, 84.5, 9.8, 94.6, 95.8)
        age <= 45 -> NormBand("31–45 yaş yetişkin bandı", 94.8, 5.3, 83.0, 10.2, 94.2, 95.4)
        age <= 60 -> NormBand("46–60 yaş orta ileri yaş bandı", 93.2, 5.8, 80.5, 10.8, 93.4, 94.6)
        else -> NormBand("61+ yaş ileri yetişkin bandı", 91.0, 6.5, 77.5, 11.5, 92.2, 93.5)
    }

    fun buildShortSummaryText(report: SessionReport): String = buildString {
        appendLine("ODAK d-CPT ÖZETİ • #${report.sessionId} (SAYIN STUDIO)")
        appendLine("Katılımcı: ${report.participantName} (${report.participantAge} yaş • ${report.participantGender.label}) • ${report.ageForm.label}")
        appendLine("Dikkat: %${String.format(Locale.US, "%.1f", report.attention.scorePercent)} | Zamanlama: %${String.format(Locale.US, "%.1f", report.timeliness.scorePercent)} | Dürtü: %${String.format(Locale.US, "%.1f", report.impulsivity.scorePercent)} | Motor: %${String.format(Locale.US, "%.1f", report.hyperactivity.scorePercent)}")
        appendLine("d'=${String.format(Locale.US, "%.2f", report.sdt.dPrime)} • Ort RT: ${report.meanReactionTimeMs.toInt()} ms • İhmal: ${report.omissionErrors} • Dürtü: ${report.commissionErrors} • Yanlış Tuş: ${report.wrongKeyErrors}")
        append("Geçerlilik: ${report.validity.statusLabel} • (Tıbbi tanı aracı değildir)")
    }

    private fun buildIndex(
        name: String,
        scorePct: Double,
        normMean: Double,
        normSd: Double,
        desc: String
    ): IndexSummary {
        val z = (scorePct - normMean) / normSd
        val level = when {
            z >= 0.0 -> PerformanceLevel.LEVEL_1_GOOD
            z >= -0.825 -> PerformanceLevel.LEVEL_2_STANDARD
            z > -1.65 -> PerformanceLevel.LEVEL_3_WEAK
            else -> PerformanceLevel.LEVEL_4_DIFFICULTY
        }
        val severity = when {
            z > -1.65 -> SeverityBand.NONE
            z > -1.95 -> SeverityBand.S1_LOW
            z > -2.25 -> SeverityBand.S2_MODERATE
            z > -2.55 -> SeverityBand.S3_HIGH
            else -> SeverityBand.S4_EXTREME
        }
        return IndexSummary(
            name = name,
            scorePercent = scorePct.coerceIn(0.0, 100.0),
            zScoreEstimate = z,
            level = level,
            severity = severity,
            description = desc
        )
    }

    /**
     * Peter John Acklam rasyonel yaklaşımı ile standart normal ters CDF (Z-değeri).
     */
    fun inverseNormalCdf(pRaw: Double): Double {
        val p = pRaw.coerceIn(1e-6, 1.0 - 1e-6)
        val a = doubleArrayOf(-3.969683028665376e+01, 2.209460984245205e+02, -2.759285104469687e+02, 1.383577518672690e+02, -3.066479806614716e+01, 2.506628277459239e+00)
        val b = doubleArrayOf(-5.447609879822406e+01, 1.615858368580409e+02, -1.556989798598866e+02, 6.680131188771972e+01, -1.328068155288572e+01)
        val c = doubleArrayOf(-7.784894002430293e-03, -3.223964580411365e-01, -2.400758277161838e+00, -2.549732539343734e+00, 4.374664141464968e+00, 2.938163982698783e+00)
        val d = doubleArrayOf(7.784695709041462e-03, 3.224671290700398e-01, 2.445134137142996e+00, 3.754408661907416e+00)
        val pLow = 0.02425
        val pHigh = 1.0 - pLow
        return when {
            p < pLow -> {
                val q = sqrt(-2.0 * ln(p))
                (((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5]) /
                    ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1.0)
            }
            p <= pHigh -> {
                val q = p - 0.5
                val r = q * q
                (((((a[0] * r + a[1]) * r + a[2]) * r + a[3]) * r + a[4]) * r + a[5]) * q /
                    (((((b[0] * r + b[1]) * r + b[2]) * r + b[3]) * r + b[4]) * r + 1.0)
            }
            else -> {
                val q = sqrt(-2.0 * ln(1.0 - p))
                -(((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5]) /
                    ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1.0)
            }
        }
    }
}
