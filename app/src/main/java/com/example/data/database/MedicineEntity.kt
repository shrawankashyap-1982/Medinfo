package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.network.PriceComparisonItem

@Entity(tableName = "searched_medicines")
data class MedicineEntity(
    @PrimaryKey val medicineName: String,
    val medicineSystemTitle: String, // e.g. "**ALLOPATHIC MEDICINE**"
    val systemOfMedicine: String,     // e.g. "Allopathy"
    val genericName: String,
    val chemicalStructureOrFormula: String,
    val purposeOfUseRaw: String,      // String separated by ||
    val howToTake: String,
    val modeOfAction: String,
    val sideEffectsRaw: String,       // String separated by ||
    val priceComparisonRaw: String,   // String separated by ||. Each brand: brand;manufacturer;price
    val medicalDisclaimer: String,
    val isBookmarked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    // Helper to get purposes list
    fun getPurposeOfUse(): List<String> = purposeOfUseRaw.split("||").filter { it.isNotEmpty() }
    
    // Helper to get side effects list
    fun getSideEffects(): List<String> = sideEffectsRaw.split("||").filter { it.isNotEmpty() }

    // Helper to get price comparisons
    fun getPriceComparison(): List<PriceComparisonItem> {
        if (priceComparisonRaw.isEmpty()) return emptyList()
        return priceComparisonRaw.split("||").filter { it.isNotEmpty() }.mapNotNull {
            val parts = it.split(";")
            if (parts.size >= 3) {
                PriceComparisonItem(parts[0], parts[1], parts[2])
            } else null
        }
    }

    companion object {
        fun List<String>?.toRawString(): String = this?.joinToString("||") ?: ""

        fun List<PriceComparisonItem>?.toPriceRawString(): String {
            if (this == null) return ""
            return this.joinToString("||") { "${it.brandName};${it.manufacturer};${it.avgPriceInr}" }
        }
    }
}
