package com.christmastown.postoffice;

record Child(String name, String town, int age, String status) {

    boolean naughty() {
        return "naughty".equals(status);
    }
}
