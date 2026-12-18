package com.omni.assistant.agent

import com.omni.assistant.data.AgentAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ActionSignatureTest {
    @Test
    fun typedTextIsNotIncludedInDeduplicationKey() {
        val first = ActionSignature.of(AgentAction.TypeText("private first message", nodeId = "message_field"))
        val second = ActionSignature.of(AgentAction.TypeText("private second message", nodeId = "message_field"))

        assertEquals(first, second)
        assertFalse(first.contains("private"))
    }

    @Test
    fun fullUrlAndQueryTokenAreNotIncluded() {
        val signature = ActionSignature.of(
            AgentAction.OpenUrl("https://example.test/reset?token=secret-token")
        )

        assertEquals("open_url:example.test", signature)
        assertFalse(signature.contains("secret-token"))
        assertFalse(signature.contains("/reset"))
    }

    @Test
    fun appPackageIsNotIncludedInDeduplicationKey() {
        val signature = ActionSignature.of(
            AgentAction.OpenApp("com.private.account", "Private Account")
        )

        assertEquals("open_app", signature)
        assertFalse(signature.contains("com.private.account"))
    }
}
