package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction

/**
 * Ephemeral, UI-safe presentation data for a pending consequential action.
 *
 * This contains the exact action payload so a person can review what will happen.
 * Keep it in memory only: never persist it, log it, or send it to analytics.
 * Creating a prompt does not approve or authorize the action.
 */
data class ActionApprovalPrompt(
    val ticketId: String,
    val appPackage: String,
    val actionTitle: String,
    val targetDescription: String,
    val consequenceDescription: String,
    val expiresAtElapsedRealtime: Long,
) {
    init {
        require(ticketId.isNotBlank()) { "Ticket ID is required" }
        require(appPackage.isNotBlank()) { "App package is required" }
        require(actionTitle.isNotBlank()) { "Action title is required" }
        require(targetDescription.isNotBlank()) { "Target description is required" }
        require(consequenceDescription.isNotBlank()) { "Consequence description is required" }
        require(expiresAtElapsedRealtime > 0L) { "Expiry must be a positive elapsed-realtime value" }
    }

    companion object {
        fun create(
            ticketId: String,
            appPackage: String,
            action: AgentAction,
            targetLabel: String?,
            expiresAtElapsedRealtime: Long,
        ): ActionApprovalPrompt {
            val (title, target, consequence) = when (action) {
                is AgentAction.Tap -> {
                    val label = targetLabel?.trim().orEmpty()
                    require(label.isNotBlank()) { "A visible target label is required for tap approval" }
                    Triple("Tap “$label”", label, "Activate the “$label” control in $appPackage.")
                }
                is AgentAction.TypeText -> {
                    val destination = targetLabel?.trim().takeUnless { it.isNullOrBlank() }
                        ?: "the currently identified input field"
                    Triple("Enter text", destination, "Enter the exact text shown below into $destination:\n${action.text}")
                }
                is AgentAction.OpenUrl -> Triple(
                    "Open web address",
                    action.url,
                    "Open this exact address: ${action.url}",
                )
                is AgentAction.OpenApp -> {
                    val appName = action.name?.takeIf { it.isNotBlank() } ?: action.packageName
                    Triple("Open app", appName, "Launch $appName (${action.packageName}).")
                }
                is AgentAction.Swipe -> Triple(
                    "Swipe ${action.direction}",
                    "Current screen",
                    "Perform a ${action.direction} swipe.",
                )
                is AgentAction.Scroll -> Triple(
                    "Scroll ${action.direction}",
                    targetLabel?.takeIf { it.isNotBlank() } ?: action.nodeId ?: "identified scroll area",
                    "Scroll ${action.direction} in the selected area.",
                )
                AgentAction.PressBack -> Triple("Press Back", "Current app", "Navigate back from the current screen.")
                AgentAction.PressHome -> Triple("Go Home", "Device home screen", "Leave the current app and open the home screen.")
                AgentAction.PressRecents -> Triple("Open recent apps", "System navigation", "Open the recent-apps overview.")
                is AgentAction.Wait -> Triple("Wait", "Current app", "Wait ${action.ms} milliseconds.")
                is AgentAction.Done -> Triple("Finish task", "Current task", action.reason)
            }
            return ActionApprovalPrompt(
                ticketId = ticketId,
                appPackage = appPackage,
                actionTitle = title,
                targetDescription = target,
                consequenceDescription = consequence,
                expiresAtElapsedRealtime = expiresAtElapsedRealtime,
            )
        }
    }
}