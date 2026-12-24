package com.christmastown.postoffice

import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class SlipsTest {

    @Test
    fun `stamps a dispatch slip`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale")

        assertEquals(
            0,
            postOffice.post("slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale", "--gift", "Puzzle", "--workshop", "wood-shop"),
        )

        val slip = postOffice.inRun("slips/mia-rossi-snowdale.txt").readText()
        assertContains(slip, "gift=puzzle")
        assertContains(slip, "workshop=wood-shop")
        assertContains(postOffice.out, "12 snow-coins")
    }
}
