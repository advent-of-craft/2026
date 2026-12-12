package com.christmastown.sleighteam;

import java.util.List;

public record Reindeer(String name, boolean healthy, List<Flight> flights) {
}
