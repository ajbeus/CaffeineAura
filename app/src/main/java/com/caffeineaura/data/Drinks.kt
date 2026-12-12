package com.caffeineaura.data

import kotlin.math.roundToInt

/**
 * Caffeine content per serving, taken from manufacturer labels and widely used
 * public caffeine databases (US versions of each product). Recipes change over
 * time and by country, so double-check the can if a number looks off; the
 * "Enter mg" tab covers anything missing.
 */
data class DrinkSize(val label: String, val mg: Int)

data class Drink(val category: String, val name: String, val sizes: List<DrinkSize>)

private fun oz(oz: Double, mg: Int): DrinkSize {
    val ml = (oz * 29.5735).roundToInt()
    val ozText = if (oz % 1.0 == 0.0) oz.toInt().toString() else oz.toString()
    return DrinkSize("$ozText oz ($ml ml)", mg)
}

private fun named(label: String, mg: Int) = DrinkSize(label, mg)

object DrinkDb {
    const val ENERGY = "Energy"
    const val COFFEE = "Coffee"
    const val SODA = "Soda"
    const val TEA = "Tea"
    const val OTHER = "Other"

    val categories = listOf(ENERGY, COFFEE, SODA, TEA, OTHER)

    val all: List<Drink> = listOf(
        // Energy drinks
        Drink(ENERGY, "Red Bull", listOf(oz(8.4, 80), oz(12.0, 114), oz(16.0, 151), oz(20.0, 189))),
        Drink(ENERGY, "Monster Energy", listOf(oz(16.0, 160), oz(24.0, 240))),
        Drink(ENERGY, "Monster Zero Ultra", listOf(oz(16.0, 150))),
        Drink(ENERGY, "Reign Total Body Fuel", listOf(oz(16.0, 300))),
        Drink(ENERGY, "Reign Storm", listOf(oz(12.0, 200))),
        Drink(ENERGY, "Bang", listOf(oz(16.0, 300))),
        Drink(ENERGY, "Raze", listOf(oz(16.0, 300))),
        Drink(ENERGY, "Celsius", listOf(oz(12.0, 200))),
        Drink(ENERGY, "Celsius Essentials", listOf(oz(16.0, 270))),
        Drink(ENERGY, "Ghost Energy", listOf(oz(16.0, 200))),
        Drink(ENERGY, "C4 Energy", listOf(oz(16.0, 200))),
        Drink(ENERGY, "Alani Nu", listOf(oz(12.0, 200))),
        Drink(ENERGY, "Prime Energy", listOf(oz(12.0, 200))),
        Drink(ENERGY, "3D Energy", listOf(oz(16.0, 200))),
        Drink(ENERGY, "Bloom Energy", listOf(oz(12.0, 180))),
        Drink(ENERGY, "Rockstar", listOf(oz(16.0, 160))),
        Drink(ENERGY, "NOS", listOf(oz(16.0, 160))),
        Drink(ENERGY, "5-hour Energy", listOf(named("Regular shot (1.93 oz)", 200), named("Extra Strength shot (1.93 oz)", 230))),

        // Coffee
        Drink(COFFEE, "Brewed coffee (generic)", listOf(oz(8.0, 95), oz(12.0, 140), oz(16.0, 190), oz(20.0, 240))),
        Drink(COFFEE, "Espresso", listOf(named("Single shot (1 oz)", 63), named("Double shot (2 oz)", 126), named("Triple shot (3 oz)", 189))),
        Drink(COFFEE, "Latte / cappuccino", listOf(named("1 espresso shot", 63), named("2 espresso shots", 126))),
        Drink(COFFEE, "Cold brew (generic)", listOf(oz(12.0, 155), oz(16.0, 205), oz(24.0, 310))),
        Drink(COFFEE, "Instant coffee", listOf(oz(8.0, 62), oz(12.0, 93))),
        Drink(COFFEE, "Decaf coffee", listOf(oz(8.0, 3), oz(16.0, 6))),
        Drink(COFFEE, "Starbucks brewed (Pike Place)", listOf(named("Short 8 oz", 155), named("Tall 12 oz", 235), named("Grande 16 oz", 310), named("Venti 20 oz", 410))),
        Drink(COFFEE, "Starbucks cold brew", listOf(named("Tall 12 oz", 155), named("Grande 16 oz", 205), named("Venti 24 oz", 310))),
        Drink(COFFEE, "Dunkin' hot coffee", listOf(named("Small 10 oz", 150), named("Medium 14 oz", 210), named("Large 20 oz", 300))),

        // Soda
        Drink(SODA, "Coca-Cola", listOf(oz(12.0, 34), oz(20.0, 57))),
        Drink(SODA, "Diet Coke", listOf(oz(12.0, 46), oz(20.0, 76))),
        Drink(SODA, "Coke Zero", listOf(oz(12.0, 34), oz(20.0, 57))),
        Drink(SODA, "Pepsi", listOf(oz(12.0, 38), oz(20.0, 63))),
        Drink(SODA, "Mountain Dew", listOf(oz(12.0, 54), oz(20.0, 91))),
        Drink(SODA, "Dr Pepper", listOf(oz(12.0, 41), oz(20.0, 68))),

        // Tea
        Drink(TEA, "Black tea", listOf(oz(8.0, 47), oz(16.0, 94))),
        Drink(TEA, "Green tea", listOf(oz(8.0, 28), oz(16.0, 56))),
        Drink(TEA, "Matcha", listOf(named("1 tsp powder (~2 g)", 70), named("2 tsp powder (~4 g)", 140))),
        Drink(TEA, "Yerba mate", listOf(oz(8.0, 80), oz(16.0, 160))),

        // Other
        Drink(OTHER, "Caffeine pill", listOf(named("100 mg tablet", 100), named("200 mg tablet", 200))),
        Drink(OTHER, "Pre-workout (typical, check label)", listOf(named("1 scoop", 200), named("1.5 scoops", 300))),
        Drink(OTHER, "Dark chocolate (70%+)", listOf(named("1 oz (28 g)", 23))),
    )

    fun byCategory(category: String): List<Drink> = all.filter { it.category == category }
}
