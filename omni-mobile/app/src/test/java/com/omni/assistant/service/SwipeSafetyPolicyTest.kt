package com.omni.assistant.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeSafetyPolicyTest {
    @Test
    fun blocksSwipeToCommitControls() {
        assertTrue(SwipeSafetyPolicy.requiresManualReview("Slide to send"))
        assertTrue(SwipeSafetyPolicy.requiresManualReview("Swipe to confirm payment"))
        assertTrue(SwipeSafetyPolicy.requiresManualReview("Desliza para pagar"))
        assertTrue(SwipeSafetyPolicy.requiresManualReview("スライドして送信"))
        assertTrue(SwipeSafetyPolicy.requiresManualReview("滑动支付"))
        assertTrue(SwipeSafetyPolicy.requiresManualReview("밀어서 결제"))
    }

    @Test
    fun allowsOrdinarySwipeAndScrollScreens() {
        assertFalse(SwipeSafetyPolicy.requiresManualReview("Swipe to unlock"))
        assertFalse(SwipeSafetyPolicy.requiresManualReview("Scroll down to see more"))
        assertFalse(SwipeSafetyPolicy.requiresManualReview("Gallery photos"))
        assertFalse(SwipeSafetyPolicy.requiresManualReview(""))
    }
}
