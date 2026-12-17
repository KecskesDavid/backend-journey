package com.householdwallet.wallet.common

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class NewIdTest {

    @Test
    fun `new IDs are v7`() {
        assertEquals(7, newId().version())
    }
}
