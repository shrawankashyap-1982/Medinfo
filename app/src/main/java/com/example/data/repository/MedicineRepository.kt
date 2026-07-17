package com.example.data.repository

import com.example.BuildConfig
import com.example.data.database.MedicineDao
import com.example.data.database.MedicineEntity
import com.example.data.database.MedicineEntity.Companion.toRawString
import com.example.data.database.MedicineEntity.Companion.toPriceRawString
import com.example.data.network.Content
import com.example.data.network.GenerateContentRequest
import com.example.data.network.GenerationConfig
import com.example.data.network.GeminiApiService
import com.example.data.network.MedicineDetails
import com.example.data.network.Part
import com.example.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MedicineRepository(
    private val medicineDao: MedicineDao,
    private val apiService: GeminiApiService
) {
    val allHistory: Flow<List<MedicineEntity>> = medicineDao.getAllHistory()
    val bookmarkedMedicines: Flow<List<MedicineEntity>> = medicineDao.getBookmarkedMedicines()

    suspend fun getLocalMedicineByName(name: String): MedicineEntity? {
        return medicineDao.getMedicineByName(name)
    }

    suspend fun updateBookmarkStatus(name: String, isBookmarked: Boolean) {
        medicineDao.updateBookmarkStatus(name, isBookmarked)
    }

    suspend fun insertMedicine(medicine: MedicineEntity) {
        medicineDao.insertMedicine(medicine)
    }

    suspend fun deleteMedicine(name: String) {
        medicineDao.deleteMedicine(name)
    }

    suspend fun clearHistoryOnly() {
        medicineDao.clearHistoryOnly()
    }

    suspend fun analyzeMedicine(medicineName: String): MedicineDetails = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext MedicineDetails(
                status = "error",
                message = "API key is missing! Please configure the GEMINI_API_KEY secret in AI Studio.",
                medicalDisclaimer = "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein."
            )
        }

        val systemPrompt = """
            You are a highly efficient Medical Intelligence API. Your job is to return concise, accurate, and structured information about the medicine provided. 
            The medicine could belong to any system of medicine: Allopathy, Homeopathy, Ayurveda, or Unani.
            To prevent server timeouts and parsing errors, keep descriptions crisp, clear, and strictly under the word limits specified in the schema.
            
            Return the response STRICTLY in valid JSON format. Do not add any markdown block (like ```json) or extra text outside the JSON. 

            Expected JSON Structure:
            {
              "status": "success",
              "medicine_system_title": "**ALLOPATHIC MEDICINE**", // Use bold markdown formatting: **ALLOPATHIC MEDICINE**, **AYURVEDIC MEDICINE**, **HOMEOPATHIC MEDICINE**, or **UNANI MEDICINE** based on the system of medicine
              "medicine_name": "Name of the medicine",
              "generic_name": "Generic/Scientific name or active ingredients (Max 10 words)",
              "chemical_structure_or_formula": "Chemical formula or short description (Max 15 words)",
              "purpose_of_use": ["Brief Indication 1", "Brief Indication 2"],
              "how_to_take": "Short guideline on administration (Max 25 words)",
              "mode_of_action": "Short mechanism of action (Max 30 words)",
              "side_effects": ["Side effect 1", "Side effect 2", "Side effect 3"],
              "price_comparison": [
                {"brand_name": "Brand Alpha", "manufacturer": "Company A", "avg_price_inr": "₹120 (10 Tabs)"},
                {"brand_name": "Brand Beta", "manufacturer": "Company B", "avg_price_inr": "₹105 (10 Tabs)"}
              ],
              "medical_disclaimer": "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein."
            }

            If the medicine name is invalid, misspelled, or not found, return this exact structure immediately:
            {
              "status": "error",
              "message": "Medicine not found. Please check the spelling.",
              "medical_disclaimer": "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein."
            }
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = "Medicine Name to analyze: $medicineName")))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = apiService.generateContent(apiKey, request)
            val jsonString = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Empty response from Gemini API")
            
            val details = RetrofitClient.medicineDetailsAdapter.fromJson(jsonString)
                ?: throw Exception("Failed to parse medicine details from response")

            if (details.status == "success") {
                val realName = details.medicineName ?: medicineName
                val existingLocal = medicineDao.getMedicineByName(realName)
                val isBookmarked = existingLocal?.isBookmarked ?: false

                val systemTitle = details.medicineSystemTitle ?: "**ALLOPATHIC MEDICINE**"
                val inferredSystem = when {
                    systemTitle.contains("AYURVEDIC", ignoreCase = true) -> "Ayurveda"
                    systemTitle.contains("HOMEOPATHIC", ignoreCase = true) -> "Homeopathy"
                    systemTitle.contains("UNANI", ignoreCase = true) -> "Unani"
                    else -> "Allopathy"
                }

                val entity = MedicineEntity(
                    medicineName = realName,
                    medicineSystemTitle = systemTitle,
                    systemOfMedicine = inferredSystem,
                    genericName = details.genericName ?: "",
                    chemicalStructureOrFormula = details.chemicalStructureOrFormula ?: "",
                    purposeOfUseRaw = details.purposeOfUse.toRawString(),
                    howToTake = details.howToTake ?: "",
                    modeOfAction = details.modeOfAction ?: "",
                    sideEffectsRaw = details.sideEffects.toRawString(),
                    priceComparisonRaw = details.priceComparison.toPriceRawString(),
                    medicalDisclaimer = details.medicalDisclaimer ?: "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein.",
                    isBookmarked = isBookmarked,
                    timestamp = System.currentTimeMillis()
                )
                medicineDao.insertMedicine(entity)
            }
            details
        } catch (e: Exception) {
            MedicineDetails(
                status = "error",
                message = "Failed to analyze medicine: ${e.localizedMessage ?: e.message}",
                medicalDisclaimer = "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein."
            )
        }
    }
}
