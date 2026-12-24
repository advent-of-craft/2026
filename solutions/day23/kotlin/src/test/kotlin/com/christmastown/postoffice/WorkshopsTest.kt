package com.christmastown.postoffice

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class WorkshopsTest {

    @Test
    fun `lists every workshop that builds a toy with its free slots`() = PostOfficeFixture().use { postOffice ->
        assertEquals(0, postOffice.post("workshop", "can-build", "drone"))

        assertContains(postOffice.out, "gadgets-north   0 free slots")
        assertContains(postOffice.out, "toys-west       4 free slots")
    }

    @Test
    fun `says so when nobody builds it`() = PostOfficeFixture().use { postOffice ->
        assertEquals(3, postOffice.post("workshop", "can-build", "real", "dragon"))
    }
}
