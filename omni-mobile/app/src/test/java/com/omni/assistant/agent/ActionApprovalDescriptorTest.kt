package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ActionApprovalDescriptorTest {
    @Test
    fun tapDescriptorBindsTargetLabelAndCoordinates() {
        val first = ActionApprovalDescriptor.create(
            AgentAction.Tap(x = 120, y = 240),
            "com.example.chat",
            "compose screen",
            "Send",
        )
        val changedLabel = ActionApprovalDescriptor.create(
            AgentAction.Tap(x = 120, y = 240),
            "com.example.chat",
            "compose screen",
            "Share",
        )
        val changedPoint = ActionApprovalDescriptor.create(
            AgentAction.Tap(x = 121, y = 240),
            "com.example.chat",
            "compose screen",
            "Send",
        )

        assertNotEquals(first.action, changedLabel.action)
        assertNotEquals(first.action, changedPoint.action)
    }

    @Test
    fun typedTextDescriptorBindsEntirePayload() {
        val first = ActionApprovalDescriptor.create(
            AgentAction.TypeText("Transfer 100 to Alice", nodeId = "amount"),
            "com.example.bank",
            "transfer form",
        )
        val changedAmount = ActionApprovalDescriptor.create(
            AgentAction.TypeText("Transfer 1000 to Alice", nodeId = "amount"),
            "com.example.bank",
            "transfer form",
        )
        assertNotEquals(first.action, changedAmount.action)
    }

    @Test
    fun screenDescriptorBindsPackageAndFullDescription() {
        val first = ActionApprovalDescriptor.create(
            AgentAction.Tap(nodeId = "send"),
            "com.example.chat",
            "Recipient: Alice",
            "Send",
        )
        val changedRecipient = ActionApprovalDescriptor.create(
            AgentAction.Tap(nodeId = "send"),
            "com.example.chat",
            "Recipient: Bob",
            "Send",
        )
        val changedPackage = ActionApprovalDescriptor.create(
            AgentAction.Tap(nodeId = "send"),
            "com.example.other",
            "Recipient: Alice",
            "Send",
        )

        assertNotEquals(first.screen, changedRecipient.screen)
        assertNotEquals(first.screen, changedPackage.screen)
    }

    @Test
    fun sameTypedActionProducesStableDescriptor() {
        val first = ActionApprovalDescriptor.create(
            AgentAction.OpenUrl("https://example.com/path?a=1"),
            "com.example.browser",
            "browser page",
        )
        val second = ActionApprovalDescriptor.create(
            AgentAction.OpenUrl("https://example.com/path?a=1"),
            "com.example.browser",
            "browser page",
        )
        assertEquals(first, second)
    }

    @Test(expected = IllegalArgumentException::class)
    fun refusesMissingForegroundPackage() {
        ActionApprovalDescriptor.create(
            AgentAction.Tap(nodeId = "send"),
            "",
            "compose screen",
            "Send",
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun refusesMissingScreenDescription() {
        ActionApprovalDescriptor.create(
            AgentAction.Tap(nodeId = "send"),
            "com.example.chat",
            "",
            "Send",
        )
    }
}
