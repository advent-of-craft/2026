package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RegisterTest {

    @TempDir
    Path run;

    @Test
    void finds_a_child_and_keeps_a_receipt() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(0, postOffice.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale"));

        assertTrue(postOffice.out().contains("Mia Rossi (Snowdale, 7): nice"));
        assertTrue(Files.exists(run.resolve("receipts/mia-rossi-snowdale.txt")));
    }

    @Test
    void names_can_be_typed_without_accents() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(0, postOffice.post("register", "lookup", "--name", "zoe laurent", "--town", "pinecrest"));

        assertTrue(postOffice.out().contains("Zoé Laurent (Pinecrest, 5)"));
    }

    @Test
    void an_unknown_child_has_no_receipt() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(3, postOffice.post("register", "lookup", "--name", "Rudolph", "--town", "Snowdale"));

        assertTrue(postOffice.err().contains("Not in the Register"));
        assertTrue(Files.notExists(run.resolve("receipts")));
    }

    @Test
    void a_shared_name_needs_a_town() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(4, postOffice.post("register", "lookup", "--name", "Emma Martin"));

        assertTrue(postOffice.err().contains("Lapinville"));
        assertTrue(postOffice.err().contains("Snowdale"));
        assertTrue(Files.notExists(run.resolve("receipts")));
    }
}
