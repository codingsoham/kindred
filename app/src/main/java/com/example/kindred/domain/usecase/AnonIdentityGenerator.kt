package com.example.kindred.domain.usecase

import com.example.kindred.domain.model.AnonProfile
import java.util.UUID
import javax.inject.Inject

class AnonIdentityGenerator @Inject constructor(){

    private val colors = listOf(
        Pair("Amber", "#FFC107"),
        Pair("Crimson", "#DC143C"),
        Pair("Azure", "#007FFF"),
        Pair("Jade", "#00A86B"),
        Pair("Violet", "#EE82EE"),
        Pair("Scarlet", "#FF2400"),
        Pair("Cobalt", "#0047AB"),
        Pair("Silver", "#C0C0C0"),
        Pair("Golden", "#FFD700"),
        Pair("Ivory", "#FFFFF0"),
        Pair("Emerald", "#50C878"),
        Pair("Sapphire", "#0F52BA"),
        Pair("Amethyst", "#9966CC"),
        Pair("Ruby", "#E0115F"),
        Pair("Coral", "#FF7F50"),
        Pair("Indigo", "#4B0082"),
        Pair("Onyx", "#353839"),
        Pair("Pearl", "#EAE0C8"),
        Pair("Bronze", "#CD7F32"),
        Pair("Mint", "#3EB489")
    )

    private val animals = listOf(
        Pair("Wolf", "🐺"),
        Pair("Penguin", "🐧"),
        Pair("Fox", "🦊"),
        Pair("Owl", "🦉"),
        Pair("Bear", "🐻"),
        Pair("Cat", "🐱"),
        Pair("Dolphin", "🐬"),
        Pair("Hawk", "🦅"),
        Pair("Lynx", "🐅"),
        Pair("Panda", "🐼"),
        Pair("Koala", "🐨"),
        Pair("Tiger", "🐯"),
        Pair("Lion", "🦁"),
        Pair("Monkey", "🐒"),
        Pair("Rabbit", "🐰"),
        Pair("Turtle", "🐢"),
        Pair("Octopus", "🐙"),
        Pair("Shark", "🦈"),
        Pair("Frog", "🐸"),
        Pair("Dragon", "🐉")
    )

    fun generate(mood: String = ""): AnonProfile {
        val randomColor = colors.random()
        val randomAnimal = animals.random()

        return AnonProfile(
            anonymousId = UUID.randomUUID().toString(),
            displayName = "${randomColor.first} ${randomAnimal.first}",
            mood = mood,
            avatarColor = randomColor.second,
            avatarAnimal = randomAnimal.second
        )
    }
}
