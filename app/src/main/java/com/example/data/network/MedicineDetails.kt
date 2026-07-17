package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PriceComparisonItem(
    @Json(name = "brand_name") val brandName: String,
    @Json(name = "manufacturer") val manufacturer: String,
    @Json(name = "avg_price_inr") val avgPriceInr: String
)

@JsonClass(generateAdapter = true)
data class MedicineDetails(
    @Json(name = "status") val status: String,
    @Json(name = "medicine_system_title") val medicineSystemTitle: String? = null,
    @Json(name = "medicine_name") val medicineName: String? = null,
    @Json(name = "generic_name") val genericName: String? = null,
    @Json(name = "chemical_structure_or_formula") val chemicalStructureOrFormula: String? = null,
    @Json(name = "purpose_of_use") val purposeOfUse: List<String>? = null,
    @Json(name = "how_to_take") val howToTake: String? = null,
    @Json(name = "mode_of_action") val modeOfAction: String? = null,
    @Json(name = "side_effects") val sideEffects: List<String>? = null,
    @Json(name = "price_comparison") val priceComparison: List<PriceComparisonItem>? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "medical_disclaimer") val medicalDisclaimer: String? = null
)
