package com.christmastown.postoffice

import kotlin.io.path.exists
import kotlin.io.path.notExists
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RegisterTest {

    @Test
    fun `finds a child and keeps a receipt`() = PostOfficeFixture().use { postOffice ->
        assertEquals(0, postOffice.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale"))

        assertContains(postOffice.out, "Mia Rossi (Snowdale, 7): nice")
        assertTrue(postOffice.inRun("receipts/mia-rossi-snowdale.txt").exists())
    }

    @Test
    fun `names can be typed without accents`() = PostOfficeFixture().use { postOffice ->
        assertEquals(0, postOffice.post("register", "lookup", "--name", "zoe laurent", "--town", "pinecrest"))

        assertContains(postOffice.out, "Zoé Laurent (Pinecrest, 5)")
    }

    @Test
    fun `an unknown child has no receipt`() = PostOfficeFixture().use { postOffice ->
        assertEquals(3, postOffice.post("register", "lookup", "--name", "Rudolph", "--town", "Snowdale"))

        assertContains(postOffice.err, "Not in the Register")
        assertTrue(postOffice.inRun("receipts").notExists())
    }

    @Test
    fun `a shared name needs a town`() = PostOfficeFixture().use { postOffice ->
        assertEquals(4, postOffice.post("register", "lookup", "--name", "Emma Martin"))

        assertContains(postOffice.err, "Lapinville")
        assertContains(postOffice.err, "Snowdale")
        assertTrue(postOffice.inRun("receipts").notExists())
    }
}
