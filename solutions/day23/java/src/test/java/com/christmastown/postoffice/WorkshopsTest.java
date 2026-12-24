package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorkshopsTest {

    @TempDir
    Path run;

    @Test
    void lists_every_workshop_that_builds_a_toy_with_its_free_slots() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(0, postOffice.post("workshop", "can-build", "drone"));

        assertTrue(postOffice.out().contains("gadgets-north   0 free slots"));
        assertTrue(postOffice.out().contains("toys-west       4 free slots"));
    }

    @Test
    void says_so_when_nobody_builds_it() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(3, postOffice.post("workshop", "can-build", "real", "dragon"));
    }
}
