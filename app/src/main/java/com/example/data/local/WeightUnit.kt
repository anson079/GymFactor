package com.example.data.local

import java.util.Locale

enum class WeightUnit(
    val label: String,
    val shortLabel: String
) {
    KG("Kilograms (kg)", "kg"),
    LBS("Pounds (lbs)", "lbs");

    companion object {
        const val LBS_PER_KG = 2.20462262185

        fun kgToLbs(kg: Double): Double = kg * LBS_PER_KG
        fun lbsToKg(lbs: Double): Double = lbs / LBS_PER_KG

        fun convert(value: Double, from: WeightUnit, to: WeightUnit): Double {
            if (from == to) return value
            return if (from == KG && to == LBS) kgToLbs(value) else lbsToKg(value)
        }

        fun formatWeight(weight: Double): String {
            return if (weight <= 0.0) {
                "0"
            } else if (weight % 1.0 == 0.0) {
                "${weight.toInt()}"
            } else {
                String.format(Locale.US, "%.1f", weight)
            }
        }
    }
}
