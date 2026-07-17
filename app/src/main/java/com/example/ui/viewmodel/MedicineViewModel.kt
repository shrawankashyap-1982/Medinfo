package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.MedicineEntity
import com.example.data.database.MedicineEntity.Companion.toPriceRawString
import com.example.data.database.MedicineEntity.Companion.toRawString
import com.example.data.network.MedicineDetails
import com.example.data.network.PriceComparisonItem
import com.example.data.network.RetrofitClient
import com.example.data.repository.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    LOGIN,
    HOME,
    DETAILS,
    ADMIN
}

sealed interface UiState {
    object Idle : UiState
    data class Loading(val tip: String) : UiState
    data class Success(val details: MedicineDetails, val isBookmarked: Boolean) : UiState
    data class Error(val message: String) : UiState
}

class MedicineViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MedicineRepository(database.medicineDao(), RetrofitClient.geminiApiService)

    val history: StateFlow<List<MedicineEntity>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val bookmarks: StateFlow<List<MedicineEntity>> = repository.bookmarkedMedicines
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Global navigation/screen flow
    private val _currentScreen = MutableStateFlow(Screen.LOGIN)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Global User state
    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Interactive static medical datasets
    val healthTips = listOf(
        "Ayurvedic Tip: Keep a copper water vessel overnight and drink early in the morning to balance all three doshas (Vata, Pitta, Kapha).",
        "Dosage Discipline: Always take antibiotics for the full duration prescribed, even if symptoms vanish early, to prevent microbial resistance.",
        "Homeopathy Note: Take homeopathic pills on a clean palate. Refrain from coffee, mint, or tobacco 30 minutes before and after taking medicines.",
        "Unani Guide: A balanced lifestyle with proper rest, clean air, fresh water, and balanced physical exercise is crucial for body temperament (Mizaj).",
        "Allopathy Rule: Never take Ibuprofen or Naproxen on an empty stomach to avoid peptic ulcers or gastrointestinal pain."
    )

    val newDrugApprovals = listOf(
        MapEntry("Donanemab (Kisunla)", "FDA approved monoclonal antibody for targeting amyloid plaques in Early Alzheimer's disease.", "July 2024"),
        MapEntry("Resmetirom (Rezdiffra)", "First ever FDA approved oral therapy for Non-Alcoholic Steatohepatitis (NASH) with liver fibrosis.", "March 2024"),
        MapEntry("Xolair (Omalizumab)", "FDA approved for reducing severe allergic reactions after accidental exposure to multiple food allergens.", "Feb 2024")
    )

    val basicFirstAid = listOf(
        MapEntry("Minor Burns", "Cool the burn immediately under running tap water for 10-15 minutes. Avoid butter, toothpaste, or ice.", "Immediate"),
        MapEntry("Choking (Heimlich)", "Stand behind the person, wrap arms around waist, make a fist above navel, press hard in and up.", "Emergency"),
        MapEntry("Sprains (R.I.C.E.)", "Rest the limb, Ice with covered cold pack, Compress with elastic bandage, and Elevate above heart level.", "First 48h")
    )

    fun login(email: String, name: String) {
        if (name.trim().isNotEmpty()) {
            _userName.value = name.trim()
        } else {
            _userName.value = email.substringBefore("@")
        }
        _currentScreen.value = Screen.HOME
    }

    fun logout() {
        _userName.value = ""
        _currentScreen.value = Screen.LOGIN
        _uiState.value = UiState.Idle
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun searchMedicine(name: String) {
        if (name.trim().isEmpty()) return
        
        viewModelScope.launch {
            val randomTip = healthTips.random()
            _uiState.value = UiState.Loading(randomTip)
            
            // Try fetching from local DB first
            val localMed = repository.getLocalMedicineByName(name.trim())
            if (localMed != null) {
                val details = MedicineDetails(
                    status = "success",
                    medicineSystemTitle = localMed.medicineSystemTitle,
                    medicineName = localMed.medicineName,
                    genericName = localMed.genericName,
                    chemicalStructureOrFormula = localMed.chemicalStructureOrFormula,
                    purposeOfUse = localMed.getPurposeOfUse(),
                    howToTake = localMed.howToTake,
                    modeOfAction = localMed.modeOfAction,
                    sideEffects = localMed.getSideEffects(),
                    priceComparison = localMed.getPriceComparison(),
                    medicalDisclaimer = localMed.medicalDisclaimer
                )
                _uiState.value = UiState.Success(details, localMed.isBookmarked)
                _currentScreen.value = Screen.DETAILS
                return@launch
            }

            // Otherwise, fetch from Gemini API
            val result = repository.analyzeMedicine(name.trim())
            if (result.status == "success") {
                _uiState.value = UiState.Success(result, false)
                _currentScreen.value = Screen.DETAILS
            } else {
                _uiState.value = UiState.Error(result.message ?: "Unknown error occurred.")
                _currentScreen.value = Screen.DETAILS
            }
        }
    }

    fun selectLocalMedicine(localMed: MedicineEntity) {
        val details = MedicineDetails(
            status = "success",
            medicineSystemTitle = localMed.medicineSystemTitle,
            medicineName = localMed.medicineName,
            genericName = localMed.genericName,
            chemicalStructureOrFormula = localMed.chemicalStructureOrFormula,
            purposeOfUse = localMed.getPurposeOfUse(),
            howToTake = localMed.howToTake,
            modeOfAction = localMed.modeOfAction,
            sideEffects = localMed.getSideEffects(),
            priceComparison = localMed.getPriceComparison(),
            medicalDisclaimer = localMed.medicalDisclaimer
        )
        _uiState.value = UiState.Success(details, localMed.isBookmarked)
        _currentScreen.value = Screen.DETAILS
    }

    fun toggleBookmark(name: String, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.updateBookmarkStatus(name, !isCurrentlyBookmarked)
            val currentState = _uiState.value
            if (currentState is UiState.Success && currentState.details.medicineName == name) {
                _uiState.value = currentState.copy(isBookmarked = !isCurrentlyBookmarked)
            }
        }
    }

    // Admin Custom Data Entry Form Saving
    fun saveCustomMedicine(
        name: String,
        systemTitle: String,
        genericName: String,
        formula: String,
        purposes: List<String>,
        howToTake: String,
        modeOfAction: String,
        sideEffects: List<String>,
        brands: List<PriceComparisonItem>,
        disclaimer: String
    ): Boolean {
        if (name.trim().isEmpty()) return false
        
        viewModelScope.launch {
            val inferredSystem = when {
                systemTitle.contains("AYURVEDIC", ignoreCase = true) -> "Ayurveda"
                systemTitle.contains("HOMEOPATHIC", ignoreCase = true) -> "Homeopathy"
                systemTitle.contains("UNANI", ignoreCase = true) -> "Unani"
                else -> "Allopathy"
            }

            val entity = MedicineEntity(
                medicineName = name.trim(),
                medicineSystemTitle = systemTitle.trim(),
                systemOfMedicine = inferredSystem,
                genericName = genericName.trim(),
                chemicalStructureOrFormula = formula.trim(),
                purposeOfUseRaw = purposes.toRawString(),
                howToTake = howToTake.trim(),
                modeOfAction = modeOfAction.trim(),
                sideEffectsRaw = sideEffects.toRawString(),
                priceComparisonRaw = brands.toPriceRawString(),
                medicalDisclaimer = if (disclaimer.trim().isNotEmpty()) disclaimer.trim() else "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein.",
                isBookmarked = false,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMedicine(entity)
        }
        return true
    }

    fun deleteFromHistory(name: String) {
        viewModelScope.launch {
            repository.deleteMedicine(name)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistoryOnly()
        }
    }

    fun resetToIdle() {
        _uiState.value = UiState.Idle
        _currentScreen.value = Screen.HOME
    }
}

data class MapEntry(
    val title: String,
    val detail: String,
    val extra: String
)
