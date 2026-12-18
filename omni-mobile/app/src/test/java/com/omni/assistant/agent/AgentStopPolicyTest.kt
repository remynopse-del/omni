package com.omni.assistant.agent

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentStopPolicyTest {
    @Test
    fun unchangedScreenStopsAtThreeObservations() {
        assertFalse(AgentStopPolicy.shouldStopForUnchangedScreen(0))
        assertFalse(AgentStopPolicy.shouldStopForUnchangedScreen(1))
        assertFalse(AgentStopPolicy.shouldStopForUnchangedScreen(2))
        assertTrue(AgentStopPolicy.shouldStopForUnchangedScreen(3))
        assertTrue(AgentStopPolicy.shouldStopForUnchangedScreen(4))
    }

    @Test
    fun repeatedActionStopsBeforeThirdAttempt() {
        assertFalse(AgentStopPolicy.shouldStopForRepeatedAction(0))
        assertFalse(AgentStopPolicy.shouldStopForRepeatedAction(1))
        assertTrue(AgentStopPolicy.shouldStopForRepeatedAction(2))
        assertTrue(AgentStopPolicy.shouldStopForRepeatedAction(3))
    }
}
