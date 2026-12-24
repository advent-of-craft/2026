package com.christmastown.postoffice

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SlipTest {

    private fun slipFor(price: Int) =
        Slip(Child("Mia Rossi", "Snowdale", 7, "nice"), Toy("sled", price, 3), Workshop("wood-shop", listOf("sled"), 1))

    @Test
    fun `forty snow-coins is within budget`() = assertNull(slipFor(40).refusal())

    @Test
    fun `forty-one snow-coins is over budget`() {
        assertNotNull(slipFor(41).refusal())
    }

    @Test
    fun `thirty snow-coins needs no signature`() = assertFalse(slipFor(30).needsASignature)

    @Test
    fun `thirty-one snow-coins needs a signature`() = assertTrue(slipFor(31).needsASignature)
}
