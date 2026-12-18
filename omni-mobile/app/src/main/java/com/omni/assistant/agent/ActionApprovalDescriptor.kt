package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction

/**
 * Canonical, deterministic inputs for ActionApprovalGate.
 *
 * Values are length-prefixed to avoid delimiter ambiguity. The canonical action
 * is held only in memory by the caller; ActionApprovalGate stores its SHA-256
 * fingerprint rather than the raw descriptor.
 */
data class ActionApprovalDescriptor(
    val action: String,
    val screen: String,
) {
    companion object {
        fun create(
            action: AgentAction,
            packageName: String,
            screenDescription: String,
            targetLabel: String? = null,
        ): ActionApprovalDescriptor {
            require(packageName.isNotBlank()) { "Foreground package is required" }
            require(screenDescription.isNotBlank()) { "Screen description is required" }

            val canonicalAction = buildString {
                field("package", packageName)
                when (action) {
                    is AgentAction.Tap -> {
                        field("type", "tap")
                        field("nodeId", action.nodeId)
                        field("x", action.x?.toString())
                        field("y", action.y?.toString())
                        field("targetLabel", targetLabel)
                    }
                    is AgentAction.TypeText -> {
                        field("type", "type_text")
                        field("nodeId", action.nodeId)
                        field("x", action.x?.toString())
                        field("y", action.y?.toString())
                        field("text", action.text)
                    }
                    is AgentAction.Swipe -> {
                        field("type", "swipe")
                        field("direction", action.direction)
                    }
                    is AgentAction.Scroll -> {
                        field("type", "scroll")
                        field("direction", action.direction)
                        field("nodeId", action.nodeId)
                    }
                    AgentAction.PressBack -> field("type", "press_back")
                    AgentAction.PressHome -> field("type", "press_home")
                    AgentAction.PressRecents -> field("type", "press_recents")
                    is AgentAction.OpenApp -> {
                        field("type", "open_app")
                        field("packageName", action.packageName)
                        field("name", action.name)
                    }
                    is AgentAction.OpenUrl -> {
                        field("type", "open_url")
                        field("url", action.url)
                    }
                    is AgentAction.Wait -> {
                        field("type", "wait")
                        field("milliseconds", action.ms.toString())
                    }
                    is AgentAction.Done -> {
                        field("type", "done")
                        field("success", action.success.toString())
                        field("reason", action.reason)
                    }
                }
            }

            val canonicalScreen = buildString {
                field("package", packageName)
                field("description", screenDescription)
            }
            return ActionApprovalDescriptor(canonicalAction, canonicalScreen)
        }

        private fun StringBuilder.field(name: String, value: String?) {
            append(name.length).append(':').append(name)
            if (value == null) {
                append("-1:")
            } else {
                append(value.length).append(':').append(value)
            }
        }
    }
}
