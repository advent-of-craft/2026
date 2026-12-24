package com.christmastown.postoffice

import kotlin.io.path.notExists
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AuditTest {

    @Test
    fun `an empty morning scores zero`() = PostOfficeFixture().use { postOffice ->
        assertEquals(1, postOffice.post("audit"))

        assertContains(postOffice.out, "Score: 0/10")
    }

    @Test
    fun `the gate is closed`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("audit")

        assertContains(postOffice.out, "Gate: closed")
        assertTrue(postOffice.inRun("slips").notExists())
    }

    @Test
    fun `a slip for nobody in the inbox is reported`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("register", "lookup", "--name", "Hugo Petit", "--town", "Frostby")
        postOffice.post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "coal", "--workshop", "coal-mine")

        assertEquals(1, postOffice.post("audit"))

        assertContains(postOffice.out, "1 slip(s) or pile entries match no letter at all.")
    }
}
