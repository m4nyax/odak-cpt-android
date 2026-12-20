package com.salyasumukogullari.odakcpt

import com.salyasumukogullari.odakcpt.analytics.CptScoringEngine
import com.salyasumukogullari.odakcpt.engine.CptProtocolGenerator
import com.salyasumukogullari.odakcpt.model.*
import org.junit.Assert.*
import org.junit.Test

class CptEngineTest {

    @Test
    fun childAndAdultProtocolsMatchScientificMoxoRatiosAndStageInvariance() {
        val child = CptProtocolGenerator.generateProtocol(AgeForm.CHILD_6_12, seed = 42L)
        assertEquals(424, child.size)
        val stage1Targets = child.filter { it.stageIndex == 1 && it.symbol.isTarget }.size
        val stage8Targets = child.filter { it.stageIndex == 8 && it.symbol.isTarget }.size
        assertEquals(33, stage1Targets)
        assertEquals(33, stage8Targets)

        val adult = CptProtocolGenerator.generateProtocol(AgeForm.ADULT_13_PLUS, seed = 42L)
        assertEquals(472, adult.size)
        assertEquals(34, adult.filter { it.stageIndex == 1 && it.symbol.isTarget }.size)
    }

    @Test
    fun targetSymbolRotationNeverRepeatsPreviousAndPropagatesToProtocol() {
        assertEquals(10, CptProtocolGenerator.targetSymbols.size)
        CptProtocolGenerator.targetSymbols.forEach { prev ->
            val next = CptProtocolGenerator.pickNextTargetSymbol(prev.name)
            assertNotEquals(prev, next)
            assertTrue(next.isTarget)

            val cycled = CptProtocolGenerator.cycleNextTargetSymbol(prev)
            assertNotEquals(prev, cycled)
            assertTrue(cycled.isTarget)
        }

        val heartSpecs = CptProtocolGenerator.generateProtocol(
            ageForm = AgeForm.QUICK_SCREENING,
            seed = 7L,
            targetSymbol = StimulusSymbol.TARGET_FILLED_HEART
        )
        assertTrue(heartSpecs.any { it.symbol == StimulusSymbol.TARGET_FILLED_HEART })
        assertTrue(heartSpecs.none { it.symbol == StimulusSymbol.TARGET_FILLED_STAR })
    }

    @Test
    fun scoringEngineComputesSdtDPrimeEviAndMetadataAccurately() {
        val targetSym = StimulusSymbol.TARGET_FILLED_BOLT
        val specs = CptProtocolGenerator.generateProtocol(
            ageForm = AgeForm.QUICK_SCREENING,
            seed = 9L,
            targetSymbol = targetSym
        )
        val records = specs.map { spec ->
            val responses = if (spec.symbol.isTarget) {
                listOf(ResponseEvent(1000L, 380.0, ResponsePhase.STIMULUS_WINDOW, false, false, false))
            } else emptyList()
            TrialRecord(spec, 620L, responses)
        }
        val report = CptScoringEngine.evaluateSession(
            participantName = "Salyasumukogullari Test",
            participantAge = 12,
            ageForm = AgeForm.QUICK_SCREENING,
            participantGender = ParticipantGender.FEMALE,
            participantBirthDate = "15.05.2014",
            targetSymbol = targetSym,
            trials = records,
            totalDurationSec = 180,
            preContext = PreSessionContext(),
            deviceMeta = DeviceTelemetryMeta("Pixel", 120f, InputModality.TOUCHSCREEN, false),
            sensorSummary = SensorSummary()
        )
        assertTrue(report.validity.isValid)
        assertEquals(100.0, report.attention.scorePercent, 0.01)
        assertEquals(ParticipantGender.FEMALE, report.participantGender)
        assertEquals("15.05.2014", report.participantBirthDate)
        assertEquals(targetSym, report.targetSymbol)
        assertTrue(report.sdt.dPrime > 2.5)
        assertEquals(0, report.sdt.perseverationCount)
        assertEquals(PerformanceLevel.LEVEL_1_GOOD, report.attention.level)
        assertEquals(SeverityBand.NONE, report.attention.severity)
        assertEquals(8, report.stageMetrics.size)
    }
}
