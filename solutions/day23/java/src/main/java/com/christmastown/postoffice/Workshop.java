package com.christmastown.postoffice;

import java.util.List;

record Workshop(String name, List<String> builds, int freeSlots) {

    boolean canBuild(String toy) {
        return builds.stream().anyMatch(b -> Names.same(b, toy));
    }
}
