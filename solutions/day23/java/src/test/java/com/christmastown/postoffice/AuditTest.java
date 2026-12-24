package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuditTest {

    @TempDir
    Path run;

    @Test
    void an_empty_morning_scores_zero() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(1, postOffice.post("audit"));

        assertTrue(postOffice.out().contains("Score: 0/10"));
    }

    @Test
    void the_gate_is_closed() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        postOffice.post("audit");

        assertTrue(postOffice.out().contains("Gate: closed"));
        assertTrue(Files.notExists(run.resolve("slips")));
    }

    @Test
    void a_slip_for_nobody_in_the_inbox_is_reported() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);
        postOffice.post("register", "lookup", "--name", "Hugo Petit", "--town", "Frostby");
        postOffice.post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "coal", "--workshop", "coal-mine");

        assertEquals(1, postOffice.post("audit"));

        assertTrue(postOffice.out().contains("1 slip(s) or pile entries match no letter at all."));
    }
}
