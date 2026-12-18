package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction

/**
 * Redacts user-entered payloads before action history is persisted as task memory.
 * Only action categories and low-risk navigation metadata are retained.
 */
internal object ActionMemorySanitizer {
    fun summarize(action: AgentAction): Map<String, Any?> = when (action) {
        is AgentAction.Tap -> mapOf("action" to "tap")
        is AgentAction.TypeText -> mapOf(
            "action" to "type",
            "params" to mapOf("payload_redacted" to true),
        )
        is AgentAction.Swipe -> mapOf(
            "action" to "swipe",
            "params" to mapOf("direction" to action.direction),
        )
        is AgentAction.Scroll -> mapOf(
            "action" to "scroll",
            "params" to mapOf("direction" to action.direction),
        )
        AgentAction.PressBack -> mapOf("action" to "press_back")
        AgentAction.PressHome -> mapOf("action" to "press_home")
        AgentAction.PressRecents -> mapOf("action" to "press_recents")
        is AgentAction.OpenApp -> mapOf("action" to "open_app")
        is AgentAction.OpenUrl -> mapOf(
            "action" to "open_url",
            "params" to mapOf("url_redacted" to true),
        )
        is AgentAction.Wait -> mapOf(
            "action" to "wait",
            "params" to mapOf("milliseconds" to action.ms),
        )
        is AgentAction.Done -> mapOf(
            "action" to "done",
            "params" to mapOf("success" to action.success),
        )
    }
}
