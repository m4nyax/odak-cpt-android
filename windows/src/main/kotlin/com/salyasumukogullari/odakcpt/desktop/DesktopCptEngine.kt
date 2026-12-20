package com.salyasumukogullari.odakcpt.desktop

import java.util.Locale
import java.util.UUID
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Windows Masaüstü — Android ile %100 Bilimsel Eşitlikte d-CPT Protokol Üreticisi.
 * 8 Aşama × Stage Invariance + 500/1000/3000(4000) ms uyaran/boşluk pencereleri.
 */
object DesktopProtocolGenerator {

    val targetSymbols: List<DesktopStimulus> = DesktopStimulus.entries.filter { it.isTarget }
    private val nonTargets: List<DesktopStimulus> = DesktopStimulus.entries.filter { !it.isTarget }

    private val stageSequence = listOf(
        DesktopDistractorMode.NONE_START,
        DesktopDistractorMode.VISUAL_LOW,
        DesktopDistractorMode.VISUAL_HIGH,
        DesktopDistractorMode.AUDITORY_LOW,
        DesktopDistractorMode.AUDITORY_HIGH,
        DesktopDistractorMode.COMBINED_LOW,
        DesktopDistractorMode.COMBINED_HIGH,
        DesktopDistractorMode.NONE_END
    )

    fun pickNextTargetSymbol(previousName: String? = null): DesktopStimulus {
        val candidates = if (previousName.isNullOrBlank()) {
            targetSymbols
        } else {
            targetSymbols.filter { it.name != previousName }.ifEmpty { targetSymbols }
        }
        return candidates.random()
    }

    fun cycleNextTargetSymbol(current: DesktopStimulus): DesktopStimulus {
        val idx = targetSymbols.indexOf(current)
        return targetSymbols[(idx + 1).mod(targetSymbols.size)]
    }

    fun generateProtocol(
        ageForm: DesktopAgeForm,
        seed: Long = System.currentTimeMillis(),
        targetSymbol: DesktopStimulus = DesktopStimulus.TARGET_FILLED_STAR
    ): List<DesktopTrialSpec> {
        val safeTarget = if (targetSymbol.isTarget) targetSymbol else DesktopStimulus.TARGET_FILLED_STAR
        val rng = Random(seed)
        val durationPool = when (ageForm) {
            DesktopAgeForm.CHILD_6_12 -> listOf(500L, 1000L, 3000L)
            DesktopAgeForm.ADULT_13_PLUS -> listOf(500L, 1000L, 4000L)
            DesktopAgeForm.QUICK_SCREENING -> listOf(500L, 1000L, 2000L)
        }

        val filteredNonTargets = nonTargets.filter { nt ->
            !(safeTarget == DesktopStimulus.TARGET_FILLED_DIAMOND && nt == DesktopStimulus.NON_TARGET_DIAMOND_GRID)
        }.ifEmpty { nonTargets }

        val count = ageForm.trialsPerStage
        val targetCount = ageForm.targetsPerStage
        val nonTargetCount = count - targetCount

        val baseSymbols = mutableListOf<DesktopStimulus>()
        repeat(targetCount) { baseSymbols.add(safeTarget) }
        repeat(nonTargetCount) { i -> baseSymbols.add(filteredNonTargets[i % filteredNonTargets.size]) }
        baseSymbols.shuffle(rng)

        val baseDurations = List(count) { i -> durationPool[i % durationPool.size] }.shuffled(rng)

        val allTrials = mutableListOf<DesktopTrialSpec>()
        var globalIdx = 0
        stageSequence.forEachIndexed { idx, mode ->
            val stageNumber = idx + 1
            for (t in 0 until count) {
                val stimMs = baseDurations[t]
                allTrials.add(
                    DesktopTrialSpec(
                        globalIndex = globalIdx++,
                        stageIndex = stageNumber,
                        trialInStage = t + 1,
                        distractorMode = mode,
                        symbol = baseSymbols[t],
                        stimulusDurationMs = stimMs,
                        voidDurationMs = stimMs
                    )
                )
            }
        }
        return allTrials
    }

    fun generatePracticeProtocol(targetSymbol: DesktopStimulus = DesktopStimulus.TARGET_FILLED_STAR): List<DesktopTrialSpec> {
        val safeTarget = if (targetSymbol.isTarget) targetSymbol else DesktopStimulus.TARGET_FILLED_STAR
        val ntA = if (safeTarget == DesktopStimulus.TARGET_FILLED_DIAMOND) {
            DesktopStimulus.NON_TARGET_SQUARE_FRAME
        } else {
            DesktopStimulus.NON_TARGET_DIAMOND_GRID
        }
        val seq = listOf(
            safeTarget to 1000L,
            DesktopStimulus.NON_TARGET_HOLLOW_STAR to 1000L,
            safeTarget to 500L,
            safeTarget to 1000L,
            ntA to 1000L,
            safeTarget to 1000L,
            DesktopStimulus.NON_TARGET_CROSS_SHIELD to 1000L,
            safeTarget to 1000L
        )
        return seq.mapIndexed { idx, (symbol, dur) ->
            DesktopTrialSpec(
                globalIndex = idx,
                stageIndex = 1,
                trialInStage = idx + 1,
                distractorMode = if (idx >= 4) DesktopDistractorMode.COMBINED_LOW else DesktopDistractorMode.NONE_START,
                symbol = symbol,
                stimulusDurationMs = dur,
                voidDurationMs = dur
            )
        }
    }
}

/**
 * Windows Masaüstü — Android CptScoringEngine ile %100 Eşit Psikometrik Skorlama Motoru.
 */
object DesktopCptScoringEngine {

    fun evaluateSession(
        participantName: String,
        participantAge: Int,
        ageForm: DesktopAgeForm,
        participantGender: DesktopGender,
        participantBirthDate: String,
        targetSymbol: DesktopStimulus,
        trials: List<DesktopTrialRecord>,
        totalDurationSec: Int,
        preContext: DesktopPreContext,
        previousSessions: List<DesktopSessionRecord> = emptyList()
    ): DesktopSessionReport {
        val targetTrials = trials.filter { it.spec.symbol.isTarget }
        val nonTargetTrials = trials.filter { !it.spec.symbol.isTarget }

        val targetCount = targetTrials.size.coerceAtLeast(1)
        val nonTargetCount = nonTargetTrials.size.coerceAtLeast(1)

        val perseverationCount = trials.sumOf { r -> r.responses.count { it.isAnticipatory } }

        val attentionHits = targetTrials.count { r -> r.responses.any { !it.isAnticipatory } }
        val omissionErrors = targetTrials.size - attentionHits
        val attentionPct = (attentionHits * 100.0) / targetCount

        val timelyHits = targetTrials.count { r ->
            r.responses.firstOrNull { !it.isAnticipatory }?.phase == DesktopResponsePhase.STIMULUS_WINDOW
        }
        val timelinessPct = (timelyHits * 100.0) / targetCount

        val commissionErrors = nonTargetTrials.count { r -> r.responses.any { !it.isAnticipatory } }
        val impulsivityControlPct = (100.0 - (commissionErrors * 100.0 / nonTargetCount)).coerceIn(0.0, 100.0)

        val repeatHyperErrors = trials.sumOf { r -> r.responses.count { it.isRepeatPress } }
        val hyperRatePct = ((repeatHyperErrors * 100.0) / trials.size.coerceAtLeast(1)).coerceIn(0.0, 100.0)
        val hyperactivityControlPct = (100.0 - hyperRatePct * 2.5).coerceIn(0.0, 100.0)

        // SDT (Snodgrass-Corwin log-lineer düzeltmeli)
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

        fun avgRtByStim(pred: (Long) -> Boolean): Double {
            val list = targetTrials.filter { pred(it.spec.stimulusDurationMs) }
                .mapNotNull { r -> r.responses.firstOrNull { !it.isAnticipatory }?.reactionTimeMs }
            return if (list.isNotEmpty()) list.average() else meanRt
        }
        val rtShort = avgRtByStim { it <= 600L }
        val rtMed = avgRtByStim { it in 601L..1500L }
        val rtLong = avgRtByStim { it > 1500L }
        val hrtIsiChange = rtLong - rtShort

        // 1-8 Aşama Metrikleri
        val stageMetrics = (1..8).map { stageIdx ->
            val stTrials = trials.filter { it.spec.stageIndex == stageIdx }
            val mode = stTrials.firstOrNull()?.spec?.distractorMode ?: DesktopDistractorMode.NONE_START
            val stTargets = stTrials.filter { it.spec.symbol.isTarget }
            val stNonTargets = stTrials.filter { !it.spec.symbol.isTarget }

            val stAtt = if (stTargets.isNotEmpty()) stTargets.count { r -> r.responses.any { !it.isAnticipatory } } * 100.0 / stTargets.size else 100.0
            val stTime = if (stTargets.isNotEmpty()) stTargets.count { r -> r.responses.firstOrNull { !it.isAnticipatory }?.phase == DesktopResponsePhase.STIMULUS_WINDOW } * 100.0 / stTargets.size else 100.0
            val stImpErr = if (stNonTargets.isNotEmpty()) stNonTargets.count { r -> r.responses.any { !it.isAnticipatory } } * 100.0 / stNonTargets.size else 0.0
            val stHypErr = if (stTrials.isNotEmpty()) stTrials.sumOf { r -> r.responses.count { it.isRepeatPress } } * 100.0 / stTrials.size else 0.0
            val stRts = stTargets.mapNotNull { r -> r.responses.firstOrNull { !it.isAnticipatory }?.reactionTimeMs }

            DesktopStageMetrics(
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

        fun avgAtt(cat: DesktopDistractorCategory) = stageMetrics.filter { it.distractorMode.category == cat }
            .map { it.attentionPercent }.average().takeIf { !it.isNaN() } ?: attentionPct
        fun avgRtCat(cat: DesktopDistractorCategory) = stageMetrics.filter { it.distractorMode.category == cat && it.meanRtMs > 0 }
            .map { it.meanRtMs }.average().takeIf { !it.isNaN() } ?: meanRt

        val baseAtt = avgAtt(DesktopDistractorCategory.NONE)
        val vDelta = avgAtt(DesktopDistractorCategory.VISUAL) - baseAtt
        val aDelta = avgAtt(DesktopDistractorCategory.AUDITORY) - baseAtt
        val cDelta = avgAtt(DesktopDistractorCategory.COMBINED) - baseAtt

        val baseRt = avgRtCat(DesktopDistractorCategory.NONE)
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
        if (anticipatoryPct > 12.0) {
            eviFlags.add("Yüksek öngörüsel/rastgele basım (<100 ms oranı %${String.format(Locale.US, "%.1f", anticipatoryPct)}).")
        }
        if (attentionPct < 45.0 && impulsivityControlPct < 55.0) {
            eviFlags.add("Aşırı düşük isabet + yüksek yanlış alarm (olası yönerge uyumsuzluğu veya çaba eksikliği).")
        }
        val validity = DesktopValidityAssessment(
            isValid = eviFlags.isEmpty(),
            statusLabel = if (eviFlags.isEmpty()) "GEÇERLİ OTURUM" else "DİKKATLE YORUMLANMALI (EVI BAYRAĞI)",
            anticipatoryPercent = anticipatoryPct,
            flags = eviFlags
        )

        val isChildBand = participantAge <= 12
        val impNormMean = when {
            isChildBand && participantGender == DesktopGender.MALE -> 90.5
            isChildBand && participantGender == DesktopGender.FEMALE -> 92.0
            isChildBand -> 91.2
            participantGender == DesktopGender.MALE -> 93.2
            participantGender == DesktopGender.FEMALE -> 94.8
            else -> 94.0
        }
        val attNormMean = if (isChildBand) 92.0 else 94.5
        val timeNormMean = if (isChildBand) 79.0 else 82.5
        val hypNormMean = if (isChildBand) 93.0 else 95.0

        val attSummary = buildIndex("Dikkat", attentionPct, attNormMean, 6.0, "Hedef uyaranı kaçırmadan yakalama ve sürdürme.")
        val timeSummary = buildIndex("Zamanlama", timelinessPct, timeNormMean, 11.0, "Uyaran ekrandayken zamanında doğru tepki verme.")
        val impSummary = buildIndex("Dürtü Kontrolü", impulsivityControlPct, impNormMean, 5.5, "Hedef dışı kartlarda yanlış alarmı durdurabilme.")
        val hypSummary = buildIndex("Motor Kontrol", hyperactivityControlPct, hypNormMean, 5.0, "Tekrarlı basım ve aşırı motor tepkileri dizginleme.")

        val cleanName = participantName.ifBlank { "Adsız Katılımcı" }
        val prev = previousSessions.firstOrNull { it.participantName.equals(cleanName, ignoreCase = true) }
        val longDelta = prev?.let { p ->
            val attDiff = attentionPct - p.attentionScore
            val rtDiff = meanRt - p.meanRtMs
            val rci = attDiff / 4.2
            val interp = when {
                rci >= 1.645 -> "Anlamlı Pozitif Gelişim (RCI ≥ +1,65)"
                rci <= -1.645 -> "Anlamlı Performans Düşüşü (RCI ≤ -1,65)"
                else -> "İstatistiksel Olarak Kararlı Aralık"
            }
            DesktopLongitudinalDelta(
                previousSessionId = p.sessionId,
                attentionDelta = attDiff,
                rtDeltaMs = rtDiff,
                rciScore = rci,
                interpretation = interp
            )
        }

        val ageBandNote = if (isChildBand) "6–12 yaş çocuk referans bandı" else "13+ yaş ergen/yetişkin referans bandı"
        val notes = mutableListOf(
            "Yaş & Cinsiyet Referansı: $ageBandNote ($participantAge yaş • ${participantGender.label}). Klinik tanı yerine geçmez; kişisel takip ön-kalibrasyonudur.",
            "Dikkat %${String.format(Locale.US, "%.1f", attSummary.scorePercent)} (${attSummary.level.badgeCode}), Zamanlama %${String.format(Locale.US, "%.1f", timeSummary.scorePercent)} (${timeSummary.level.badgeCode}).",
            "Sinyal Algılama: Ayırt edicilik d' = ${String.format(Locale.US, "%.2f", dPrime)} • $responseStyle.",
            "Hata Profili: $omissionErrors atlama (omission), $commissionErrors yanlış alarm (commission), $perseverationCount öngörüsel (<100 ms) ve $repeatHyperErrors tekrarlı basım.",
            "Tepki Süresi: Ort. ${meanRt.toInt()} ms (Medyan: ${medianRt.toInt()} ms, SD: ${sdRt.toInt()} ms, CV: %${String.format(Locale.US, "%.1f", cvRt)}) • ISI Değişimi: ${String.format(Locale.US, "%+.0f", hrtIsiChange)} ms.",
            "Çeldirici Duyarlılığı: $mostSensitive • Yorgunluk (A1→A8): ${String.format(Locale.US, "%.1f", fatigueDrop)} puan.",
            "Test Öncesi Bağlam: Uyku ${preContext.sleepQuality.label} • Açlık ${preContext.hungerState.label} • Ortam ${preContext.ambientNoise.label}."
        )
        if (longDelta != null) {
            notes.add("Önceki Oturum (#${longDelta.previousSessionId}) ile Fark: Dikkat ${String.format(Locale.US, "%+.1f", longDelta.attentionDelta)} puan, RT ${String.format(Locale.US, "%+.0f", longDelta.rtDeltaMs)} ms • ${longDelta.interpretation}.")
        }

        return DesktopSessionReport(
            sessionId = UUID.randomUUID().toString().take(8).uppercase(),
            participantName = cleanName,
            participantAge = participantAge,
            participantGender = participantGender,
            participantBirthDate = participantBirthDate,
            targetSymbol = targetSymbol,
            ageForm = ageForm,
            timestampEpochMs = System.currentTimeMillis(),
            totalDurationSec = totalDurationSec.coerceAtLeast(1),
            preContext = preContext,
            validity = validity,
            attention = attSummary,
            timeliness = timeSummary,
            impulsivity = impSummary,
            hyperactivity = hypSummary,
            sdt = DesktopSdtMetrics(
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
            meanReactionTimeMs = meanRt,
            medianReactionTimeMs = medianRt,
            sdReactionTimeMs = sdRt,
            cvReactionTimePercent = cvRt,
            fatigueDropPercent = fatigueDrop,
            stageMetrics = stageMetrics,
            distractorSensitivity = DesktopDistractorSensitivity(
                baselineAttention = baseAtt,
                visualDelta = vDelta,
                auditoryDelta = aDelta,
                combinedDelta = cDelta,
                visualRtDeltaMs = avgRtCat(DesktopDistractorCategory.VISUAL) - baseRt,
                auditoryRtDeltaMs = avgRtCat(DesktopDistractorCategory.AUDITORY) - baseRt,
                combinedRtDeltaMs = avgRtCat(DesktopDistractorCategory.COMBINED) - baseRt,
                mostSensitiveChannel = mostSensitive
            ),
            longitudinalDelta = longDelta,
            clinicalNotes = notes,
            rawTrials = trials
        )
    }

    fun toArchiveRecord(report: DesktopSessionReport): DesktopSessionRecord {
        val targetHits = (report.rawTrials.count { it.spec.symbol.isTarget } - report.omissionErrors).coerceAtLeast(0)
        return DesktopSessionRecord(
            sessionId = report.sessionId,
            participantName = report.participantName,
            participantAge = report.participantAge,
            participantGender = report.participantGender.label,
            participantBirthDate = report.participantBirthDate,
            targetSymbolLabel = report.targetSymbol.displayName,
            ageFormLabel = report.ageForm.label,
            timestampEpochMs = report.timestampEpochMs,
            totalTrials = report.rawTrials.size,
            targetHits = targetHits,
            omissions = report.omissionErrors,
            commissions = report.commissionErrors,
            attentionScore = report.attention.scorePercent,
            timelinessScore = report.timeliness.scorePercent,
            impulsivityScore = report.impulsivity.scorePercent,
            hyperactivityScore = report.hyperactivity.scorePercent,
            meanRtMs = report.meanReactionTimeMs,
            dPrime = report.sdt.dPrime,
            criterionC = report.sdt.criterionC,
            validityLabel = report.validity.statusLabel,
            mostSensitiveChannel = report.distractorSensitivity.mostSensitiveChannel
        )
    }

    private fun buildIndex(
        name: String,
        scorePct: Double,
        normMean: Double,
        normSd: Double,
        desc: String
    ): DesktopIndexSummary {
        val z = (scorePct - normMean) / normSd
        val level = when {
            z >= 0.0 -> DesktopPerformanceLevel.LEVEL_1_GOOD
            z >= -0.825 -> DesktopPerformanceLevel.LEVEL_2_STANDARD
            z > -1.65 -> DesktopPerformanceLevel.LEVEL_3_WEAK
            else -> DesktopPerformanceLevel.LEVEL_4_DIFFICULTY
        }
        val severity = when {
            z > -1.65 -> DesktopSeverityBand.NONE
            z > -1.95 -> DesktopSeverityBand.S1_LOW
            z > -2.25 -> DesktopSeverityBand.S2_MODERATE
            z > -2.55 -> DesktopSeverityBand.S3_HIGH
            else -> DesktopSeverityBand.S4_EXTREME
        }
        return DesktopIndexSummary(
            name = name,
            scorePercent = scorePct.coerceIn(0.0, 100.0),
            zScoreEstimate = z,
            level = level,
            severity = severity,
            description = desc
        )
    }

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
