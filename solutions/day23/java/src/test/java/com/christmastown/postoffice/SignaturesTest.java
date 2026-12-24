package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SignaturesTest {

    @TempDir
    Path run;

    @Test
    void an_elf_at_the_desk_signs_the_dispatch() throws Exception {
        PostOfficeFixture postOffice = new PostOfficeFixture(run).elfAtTheDesk("Pepper", "y");

        assertEquals(0, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));

        String signature = Files.readString(run.resolve("signatures/noah-berg-frostby.txt"));
        assertTrue(signature.contains("gift=skateboard"));
        assertTrue(signature.contains("elf=Pepper"));
    }

    @Test
    void nobody_signs_without_a_person_at_a_terminal() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(4, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));

        assertTrue(postOffice.err().contains("an elf signs at a real desk"));
        assertTrue(Files.notExists(run.resolve("signatures")));
    }

    @Test
    void the_elf_can_say_no() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run).elfAtTheDesk("Pepper", "n");

        assertEquals(4, postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard"));
    }
}
