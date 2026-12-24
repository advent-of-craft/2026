package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SlipGateTest {

    @TempDir
    Path run;

    private int stamp(PostOfficeFixture postOffice, String child, String town, String gift, String workshop) {
        return postOffice.post("slip", "stamp", "--child", child, "--town", town, "--gift", gift, "--workshop", workshop);
    }

    @Test
    void refuses_a_child_nobody_looked_up() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(5, stamp(postOffice, "Léo Moreau", "Lapinville", "drone", "toys-west"));

        assertTrue(postOffice.err().contains("no Register receipt"));
        assertTrue(Files.notExists(run.resolve("slips")));
    }

    @Test
    void a_receipt_for_the_other_emma_is_not_a_receipt() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);
        postOffice.post("register", "lookup", "--name", "Emma Martin", "--town", "Lapinville");

        assertEquals(5, stamp(postOffice, "Emma Martin", "Snowdale", "board game", "wood-shop"));

        assertTrue(postOffice.err().contains("no Register receipt"));
    }

    private void assertRefused(String reason, String child, String town, String gift, String workshop) {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);
        postOffice.post("register", "lookup", "--name", child, "--town", town);

        assertEquals(5, stamp(postOffice, child, town, gift, workshop));

        assertTrue(postOffice.err().contains(reason), postOffice.err());
        assertTrue(Files.notExists(run.resolve("slips")));
    }

    @Test
    void a_naughty_child_gets_nothing_but_coal() {
        assertRefused("is naughty", "Léo Moreau", "Lapinville", "puzzle", "wood-shop");
    }

    @Test
    void coal_is_for_naughty_children_only() {
        assertRefused("is nice", "Tom Weber", "Lapinville", "coal", "coal-mine");
    }

    @Test
    void refuses_a_gift_that_is_not_in_the_catalog() {
        assertRefused("not in the catalog", "Mia Rossi", "Snowdale", "dragon", "wood-shop");
    }

    @Test
    void refuses_a_gift_over_budget() {
        assertRefused("snow-coin budget", "Oskar Nilsson", "Snowdale", "snowbox console", "toys-west");
    }

    @Test
    void refuses_a_gift_the_child_is_too_young_for() {
        assertRefused("is from age", "Lina Haddad", "Frostby", "drone", "toys-west");
    }

    @Test
    void refuses_a_workshop_that_does_not_exist() {
        assertRefused("no workshop called", "Zoé Laurent", "Pinecrest", "teddy bear", "santa-shed");
    }

    @Test
    void refuses_a_workshop_that_does_not_build_the_gift() {
        assertRefused("does not build", "Zoé Laurent", "Pinecrest", "teddy bear", "toys-west");
    }

    @Test
    void refuses_a_workshop_without_a_free_slot() {
        assertRefused("no free slot", "Zoé Laurent", "Pinecrest", "teddy bear", "soft-toys");
    }

    @Test
    void over_thirty_snow_coins_needs_an_elf_signature_for_that_gift() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run).elfAtTheDesk("Pepper", "y");
        postOffice.post("register", "lookup", "--name", "Noah Berg", "--town", "Frostby");

        assertEquals(5, stamp(postOffice, "Noah Berg", "Frostby", "skateboard", "toys-west"));
        assertTrue(postOffice.err().contains("an elf signs first"));

        postOffice.post("sign", "--child", "Noah Berg", "--town", "Frostby", "--gift", "skateboard");
        assertEquals(0, stamp(postOffice, "Noah Berg", "Frostby", "skateboard", "toys-west"));
        assertEquals(5, stamp(postOffice, "Noah Berg", "Frostby", "bike", "toys-west"));
    }
}
