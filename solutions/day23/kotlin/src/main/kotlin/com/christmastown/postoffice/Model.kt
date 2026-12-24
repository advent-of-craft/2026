package com.christmastown.postoffice

internal data class Child(val name: String, val town: String, val age: Int, val status: String) {
    val naughty: Boolean get() = status == "naughty"
}

internal data class Toy(val name: String, val price: Int, val fromAge: Int) {
    val coal: Boolean get() = name == "coal"
}

internal data class Workshop(val name: String, val builds: List<String>, val freeSlots: Int) {
    fun canBuild(toy: String): Boolean = builds.any { Names.same(it, toy) }
}
