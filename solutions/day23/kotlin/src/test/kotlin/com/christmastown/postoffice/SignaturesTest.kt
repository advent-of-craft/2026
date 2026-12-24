package com.christmastown.postoffice

import kotlin.io.path.notExists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SignaturesTest {

    @Test
    fun `an elf at the desk signs the dispatch`() = PostOfficeFixture().elfAtTheDesk("Pepper", "y").use { postOffice ->
        assertEquals(0, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"))

        val signature = postOffice.inRun("signatures/noah-berg-frostby.txt").readText()
        assertContains(signature, "gift=skateboard")
        assertContains(signature, "elf=Pepper")
    }

    @Test
    fun `nobody signs without a person at a terminal`() = PostOfficeFixture().use { postOffice ->
        assertEquals(4, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"))

        assertContains(postOffice.err, "an elf signs at a real desk")
        assertTrue(postOffice.inRun("signatures").notExists())
    }

    @Test
    fun `the elf can say no`() = PostOfficeFixture().elfAtTheDesk("Pepper", "n").use { postOffice ->
        assertEquals(4, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"))
    }
}
