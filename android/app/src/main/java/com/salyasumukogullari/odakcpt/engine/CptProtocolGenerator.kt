package com.salyasumukogullari.odakcpt.engine

import com.salyasumukogullari.odakcpt.model.*
import kotlin.random.Random

/**
 * Gerçek d-CPT Bilimsel Standartlarına Uygun Protokol Üreticisi:
 * - Çocuk (6–12): 8 aşama × 53 deneme (33 hedef : 20 hedef-dışı = %62,3 hedef), 500/1000/3000 ms
 * - Yetişkin (13+): 8 aşama × 59 deneme (34 hedef : 25 hedef-dışı = %57,6 hedef), 500/1000/4000 ms
 * - Tüm 8 aşamada aynı deneme dizilimi & süre dağılımı (Stage Invariance); yalnızca çeldirici yükü değişir.
 * - Her testte farklı bir hedef simge (Yıldız, Kalp, Hilal, Altıgen, Elmas, Şimşek) kullanılır.
 */
object CptProtocolGenerator {

    val targetSymbols: List<StimulusSymbol> = listOf(
        StimulusSymbol.TARGET_FILLED_STAR,
        StimulusSymbol.TARGET_FILLED_HEART,
        StimulusSymbol.TARGET_FILLED_MOON,
        StimulusSymbol.TARGET_FILLED_HEXAGON,
        StimulusSymbol.TARGET_FILLED_DIAMOND,
        StimulusSymbol.TARGET_FILLED_BOLT,
        StimulusSymbol.TARGET_FILLED_CROWN,
        StimulusSymbol.TARGET_FILLED_LEAF,
        StimulusSymbol.TARGET_FILLED_SHIELD,
        StimulusSymbol.TARGET_FILLED_BULLSEYE
    )

    private val nonTargets: List<StimulusSymbol> = listOf(
        StimulusSymbol.NON_TARGET_HOLLOW_STAR,
        StimulusSymbol.NON_TARGET_DIAMOND_GRID,
        StimulusSymbol.NON_TARGET_CROSS_SHIELD,
        StimulusSymbol.NON_TARGET_TRIANGLE_INV,
        StimulusSymbol.NON_TARGET_RING_DOT,
        StimulusSymbol.NON_TARGET_SQUARE_FRAME,
        StimulusSymbol.NON_TARGET_DASHED_CIRCLE,
        StimulusSymbol.NON_TARGET_ARROWS_X,
        StimulusSymbol.NON_TARGET_HOURGLASS,
        StimulusSymbol.NON_TARGET_PLUS_FRAME
    )

    private val stageSequence = listOf(
        DistractorMode.NONE_START,
        DistractorMode.VISUAL_LOW,
        DistractorMode.VISUAL_HIGH,
        DistractorMode.AUDITORY_LOW,
        DistractorMode.AUDITORY_HIGH,
        DistractorMode.COMBINED_LOW,
        DistractorMode.COMBINED_HIGH,
        DistractorMode.NONE_END
    )

    /**
     * Önceki testte kullanılan simgeden farklı bir hedef simge seçer.
     */
    fun pickNextTargetSymbol(previousSymbolName: String? = null): StimulusSymbol {
        val candidates = if (previousSymbolName.isNullOrBlank()) {
            targetSymbols
        } else {
            targetSymbols.filter { it.name != previousSymbolName }.ifEmpty { targetSymbols }
        }
        return candidates.random()
    }

    /**
     * Manuel değiştirme için sıradaki farklı hedef simgeyi döndürür.
     */
    fun cycleNextTargetSymbol(current: StimulusSymbol): StimulusSymbol {
        val idx = targetSymbols.indexOf(current)
        return targetSymbols[(idx + 1).mod(targetSymbols.size)]
    }

    fun generateProtocol(
        ageForm: AgeForm,
        seed: Long = System.currentTimeMillis(),
        targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR
    ): List<TrialSpec> {
        val safeTarget = if (targetSymbol.isTarget) targetSymbol else StimulusSymbol.TARGET_FILLED_STAR
        val rng = Random(seed)
        val durationPool = when (ageForm) {
            AgeForm.CHILD_6_12 -> listOf(500L, 1000L, 3000L)
            AgeForm.ADULT_13_PLUS -> listOf(500L, 1000L, 4000L)
            AgeForm.QUICK_SCREENING -> listOf(500L, 1000L, 2000L)
        }

        // Seçili hedefle şekil olarak çok benzeyen hedef-dışı sembolü arka plana at
        val filteredNonTargets = nonTargets.filter { nt ->
            !(safeTarget == StimulusSymbol.TARGET_FILLED_DIAMOND && nt == StimulusSymbol.NON_TARGET_DIAMOND_GRID)
        }.ifEmpty { nonTargets }

        // Tek bir dengeli blok şablonu oluştur ve tüm 8 aşamada sabit tut (Stage Invariance)
        val count = ageForm.trialsPerStage
        val targetCount = ageForm.targetsPerStage
        val nonTargetCount = count - targetCount

        val baseSymbols = mutableListOf<StimulusSymbol>()
        repeat(targetCount) { baseSymbols.add(safeTarget) }
        repeat(nonTargetCount) { i -> baseSymbols.add(filteredNonTargets[i % filteredNonTargets.size]) }
        baseSymbols.shuffle(rng)

        val baseDurations = List(count) { i -> durationPool[i % durationPool.size] }.shuffled(rng)

        val allTrials = mutableListOf<TrialSpec>()
        var globalIdx = 0

        stageSequence.forEachIndexed { idx, mode ->
            val stageNumber = idx + 1
            for (t in 0 until count) {
                val stimMs = baseDurations[t]
                allTrials.add(
                    TrialSpec(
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

    fun generatePracticeProtocol(
        targetSymbol: StimulusSymbol = StimulusSymbol.TARGET_FILLED_STAR
    ): List<TrialSpec> {
        val safeTarget = if (targetSymbol.isTarget) targetSymbol else StimulusSymbol.TARGET_FILLED_STAR
        val ntA = if (safeTarget == StimulusSymbol.TARGET_FILLED_DIAMOND) StimulusSymbol.NON_TARGET_SQUARE_FRAME else StimulusSymbol.NON_TARGET_DIAMOND_GRID
        val seq = listOf(
            safeTarget to 1000L,
            StimulusSymbol.NON_TARGET_HOLLOW_STAR to 1000L,
            safeTarget to 500L,
            safeTarget to 1000L,
            ntA to 1000L,
            safeTarget to 1000L,
            StimulusSymbol.NON_TARGET_CROSS_SHIELD to 1000L,
            safeTarget to 1000L
        )
        return seq.mapIndexed { idx, (symbol, dur) ->
            TrialSpec(
                globalIndex = idx,
                stageIndex = 1,
                trialInStage = idx + 1,
                distractorMode = if (idx >= 4) DistractorMode.COMBINED_LOW else DistractorMode.NONE_START,
                symbol = symbol,
                stimulusDurationMs = dur,
                voidDurationMs = dur
            )
        }
    }
}
