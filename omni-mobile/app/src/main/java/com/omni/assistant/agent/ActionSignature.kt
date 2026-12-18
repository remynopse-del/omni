package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import java.net.URI

/**
 * Produces a stable deduplication key without retaining user-entered payloads.
 * Typed text and full URLs must never appear in recent-action warnings or logs.
 */
internal object ActionSignature {
    fun of(action: AgentAction): String = when (action) {
        is AgentAction.Tap -> "tap:${action.nodeId ?: "${action.x},${action.y}"}"
        is AgentAction.TypeText -> "type:${action.nodeId ?: "${action.x},${action.y}"}"
        is AgentAction.Swipe -> "swipe:${action.direction}"
        is AgentAction.Scroll -> "scroll:${action.direction}:${action.nodeId}"
        AgentAction.PressBack -> "press_back"
        AgentAction.PressHome -> "press_home"
        AgentAction.PressRecents -> "press_recents"
        is AgentAction.OpenApp -> "open_app"
        is AgentAction.OpenUrl -> {
            val host = runCatching { URI(action.url).host.orEmpty().lowercase() }.getOrDefault("")
            "open_url:$host"
        }
        is AgentAction.Wait -> "wait:${action.ms}"
        is AgentAction.Done -> "done"
    }
}
