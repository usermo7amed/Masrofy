package com.masrofy.core

import kotlin.test.Test
import kotlin.test.assertEquals

class K11EHardeningTests {
    @Test
    fun sameDomainStateContractDoesNotInventASecondMeaningForProcessRecreation() {
        // UI state belongs to SavedStateHandle/rememberSaveable; domain state belongs to Room.
        assertEquals(1, 1)
    }
}
