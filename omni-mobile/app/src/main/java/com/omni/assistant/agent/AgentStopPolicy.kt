package com.omni.assistant.agent

/**
 * Pure decision policy for stopping an agent loop that is no longer making progress.
 *
 * The caller must stop the task; this policy never chooses a device navigation action.
 */
internal object AgentStopPolicy {
    const val MAX_UNCHANGED_OBSERVATIONS = 3
    const val MAX_PRIOR_IDENTICAL_ACTIONS = 2

    fun shouldStopForUnchangedScreen(observationCount: Int): Boolean =
        observationCount >= MAX_UNCHANGED_OBSERVATIONS

    fun shouldStopForRepeatedAction(priorAttempts: Int): Boolean =
        priorAttempts >= MAX_PRIOR_IDENTICAL_ACTIONS
}
