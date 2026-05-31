package it.uninsubria.melanomatnm.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import it.uninsubria.melanomatnm.MainActivity
import it.uninsubria.melanomatnm.R
import org.junit.Rule
import org.junit.Test

/**
 * Test dell'interfaccia utente (UI Test) per MainActivity.
 */
class MainActivityTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAppLaunchAndTitle() {
        // Verifica che il titolo dell'app sia visualizzato
        val appName = composeTestRule.activity.getString(R.string.app_name)
        composeTestRule.onNodeWithText(appName).assertIsDisplayed()
    }

    @Test
    fun testCalculatorScreenElements() {
        // Verifica che i campi principali del calcolatore siano presenti
        val breslowLabel = composeTestRule.activity.getString(R.string.label_breslow)
        val calculateButton = composeTestRule.activity.getString(R.string.btn_calculate)
        
        composeTestRule.onNodeWithText(breslowLabel).assertIsDisplayed()
        // Scorri fino al pulsante e verifica che sia visualizzato
        composeTestRule.onNodeWithText(calculateButton).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testBreslowInput() {
        // Verifica l'inserimento di un valore nel campo Breslow
        val breslowLabel = composeTestRule.activity.getString(R.string.label_breslow)
        
        composeTestRule.onNodeWithText(breslowLabel).performTextInput("1.2")
        // Verifica che il testo inserito sia presente
        composeTestRule.onNodeWithText("1.2").assertIsDisplayed()
    }

    @Test
    fun testNavigation() {
        // Naviga alla lista pazienti
        composeTestRule.onNodeWithContentDescription("Storico").performClick()
        
        // Verifica che siamo nella lista pazienti usando il tag
        composeTestRule.onNodeWithTag("PatientsListScreen").assertIsDisplayed()
        
        // Torna al calcolatore
        composeTestRule.onNodeWithContentDescription("Home").performClick()
        val breslowLabel = composeTestRule.activity.getString(R.string.label_breslow)
        composeTestRule.onNodeWithText(breslowLabel).assertIsDisplayed()
    }
}
