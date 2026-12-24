package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SlipTest {

    private static Slip slipFor(int price) {
        return new Slip(new Child("Mia Rossi", "Snowdale", 7, "nice"), new Toy("sled", price, 3),
                new Workshop("wood-shop", List.of("sled"), 1));
    }

    @Test
    void forty_snow_coins_is_within_budget() {
        assertTrue(slipFor(40).refusal().isEmpty());
    }

    @Test
    void forty_one_snow_coins_is_over_budget() {
        assertTrue(slipFor(41).refusal().isPresent());
    }

    @Test
    void thirty_snow_coins_needs_no_signature() {
        assertFalse(slipFor(30).needsASignature());
    }

    @Test
    void thirty_one_snow_coins_needs_a_signature() {
        assertTrue(slipFor(31).needsASignature());
    }
}
