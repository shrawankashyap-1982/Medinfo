package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.network.MedicineDetails
import com.example.data.network.PriceComparisonItem
import com.example.ui.screens.SearchResultPageContent
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.UiState
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockDetails = MedicineDetails(
        status = "success",
        medicineSystemTitle = "**ALLOPATHIC MEDICINE**",
        medicineName = "Aspirin",
        genericName = "Acetylsalicylic Acid",
        chemicalStructureOrFormula = "C9H8O4",
        purposeOfUse = listOf("Relief of pain and inflammation", "Reduction of fever", "Antiplatelet for cardiac care"),
        howToTake = "Take with food or water as directed by a doctor.",
        modeOfAction = "Inhibits cyclooxygenase (COX-1 and COX-2) enzymes, reducing prostaglandin synthesis.",
        sideEffects = listOf("Stomach upset", "Nausea", "Increased bleeding risk"),
        priceComparison = listOf(
            PriceComparisonItem("Bayer Aspirin", "Bayer Healthcare", "₹120 (10 Tablets)"),
            PriceComparisonItem("Ecotrin", "Mylan", "₹105 (10 Tablets)")
        ),
        medicalDisclaimer = "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein."
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        SearchResultPageContent(
            uiState = UiState.Success(mockDetails, isBookmarked = true),
            bookmarks = emptyList(),
            onToggleBookmark = { _, _ -> },
            onBack = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
