package io.ladderairport.agent

import io.ladderairport.agent.util.TrafficRateSampler
import org.junit.Assert.assertEquals
import org.junit.Test

class TrafficRateSamplerTest {
    @Test
    fun unsupportedCounterNeedsTwoValidSamples() {
        val sampler = TrafficRateSampler()
        assertEquals(0L, sampler.sample(1_000L, 0L))
        assertEquals(800L, sampler.sample(1_100L, 1_000L))
        assertEquals(0L, sampler.sample(-1L, 2_000L))
        assertEquals(0L, sampler.sample(900_000L, 3_000L))
        assertEquals(1_600L, sampler.sample(900_100L, 3_500L))
    }

    @Test
    fun resetOnlyRestartsTheAffectedCounter() {
        val rx = TrafficRateSampler()
        val tx = TrafficRateSampler()
        rx.sample(10_000L, 10_000L)
        tx.sample(20_000L, 10_000L)
        assertEquals(0L, rx.sample(5L, 11_000L))
        assertEquals(400L, tx.sample(20_050L, 11_000L))
        assertEquals(80L, rx.sample(15L, 12_000L))
    }

    @Test
    fun samplesInTheSameMillisecondPreserveThePreviousBaseline() {
        val sampler = TrafficRateSampler()
        sampler.sample(100L, 2_000L)
        assertEquals(0L, sampler.sample(105L, 2_000L))
        assertEquals(80L, sampler.sample(110L, 3_000L))
    }
}
