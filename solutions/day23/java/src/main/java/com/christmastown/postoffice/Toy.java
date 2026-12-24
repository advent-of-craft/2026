package com.christmastown.postoffice;

record Toy(String name, int price, int fromAge) {

    boolean coal() {
        return "coal".equals(name);
    }
}
