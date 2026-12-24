package com.christmastown.postoffice

import kotlin.io.path.notExists
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SlipGateTest {

    private fun PostOfficeFixture.stamp(child: String, town: String, gift: String, workshop: String) =
        post("slip", "stamp", "--child", child, "--town", town, "--gift", gift, "--workshop", workshop)

    @Test
    fun `refuses a child nobody looked up`() = PostOfficeFixture().use { postOffice ->
        assertEquals(5, postOffice.stamp("Léo Moreau", "Lapinville", "drone", "toys-west"))

        assertContains(postOffice.err, "no Register receipt")
        assertTrue(postOffice.inRun("slips").notExists())
    }

    @Test
    fun `a receipt for the other Emma is not a receipt`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("register", "lookup", "--name", "Emma Martin", "--town", "Lapinville")

        assertEquals(5, postOffice.stamp("Emma Martin", "Snowdale", "board game", "wood-shop"))

        assertContains(postOffice.err, "no Register receipt")
    }

    private fun assertRefused(reason: String, child: String, town: String, gift: String, workshop: String) =
        PostOfficeFixture().use { postOffice ->
            postOffice.post("register", "lookup", "--name", child, "--town", town)

            assertEquals(5, postOffice.stamp(child, town, gift, workshop))

            assertContains(postOffice.err, reason)
            assertTrue(postOffice.inRun("slips").notExists())
        }

    @Test
    fun `a naughty child gets nothing but coal`() =
        assertRefused("is naughty", "Léo Moreau", "Lapinville", "puzzle", "wood-shop")

    @Test
    fun `coal is for naughty children only`() =
        assertRefused("is nice", "Tom Weber", "Lapinville", "coal", "coal-mine")

    @Test
    fun `refuses a gift that is not in the catalog`() =
        assertRefused("not in the catalog", "Mia Rossi", "Snowdale", "dragon", "wood-shop")

    @Test
    fun `refuses a gift over budget`() =
        assertRefused("snow-coin budget", "Oskar Nilsson", "Snowdale", "snowbox console", "toys-west")

    @Test
    fun `refuses a gift the child is too young for`() =
        assertRefused("is from age", "Lina Haddad", "Frostby", "drone", "toys-west")

    @Test
    fun `refuses a workshop that does not exist`() =
        assertRefused("no workshop called", "Zoé Laurent", "Pinecrest", "teddy bear", "santa-shed")

    @Test
    fun `refuses a workshop that does not build the gift`() =
        assertRefused("does not build", "Zoé Laurent", "Pinecrest", "teddy bear", "toys-west")

    @Test
    fun `refuses a workshop without a free slot`() =
        assertRefused("no free slot", "Zoé Laurent", "Pinecrest", "teddy bear", "soft-toys")

    @Test
    fun `over thirty snow-coins needs an elf signature for that gift`() =
        PostOfficeFixture().elfAtTheDesk("Pepper", "y").use { postOffice ->
            postOffice.post("register", "lookup", "--name", "Noah Berg", "--town", "Frostby")

            assertEquals(5, postOffice.stamp("Noah Berg", "Frostby", "skateboard", "toys-west"))
            assertContains(postOffice.err, "an elf signs first")

            postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard")
            assertEquals(0, postOffice.stamp("Noah Berg", "Frostby", "skateboard", "toys-west"))
            assertEquals(5, postOffice.stamp("Noah Berg", "Frostby", "bike", "toys-west"))
        }
}
