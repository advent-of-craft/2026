package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SlipsTest {

    @TempDir
    Path run;

    @Test
    void stamps_a_dispatch_slip() throws Exception {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);
        postOffice.post("register", "lookup", "--name", "Mia Rossi", "--town", "Snowdale");

        assertEquals(0, postOffice.post("slip", "stamp", "--child", "Mia Rossi", "--town", "Snowdale",
                "--gift", "Puzzle", "--workshop", "wood-shop"));

        String slip = Files.readString(run.resolve("slips/mia-rossi-snowdale.txt"));
        assertTrue(slip.contains("gift=puzzle"));
        assertTrue(slip.contains("workshop=wood-shop"));
        assertTrue(postOffice.out().contains("12 snow-coins"));
    }
}
