package com.example.ratewise

import androidx.compose.ui.test.*
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.espresso.Espresso.pressBack
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CurrencySelectionScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun freshLaunchShowsEmptyFromAboveEmptyTo() {
        val from = compose.onNodeWithContentDescription("From, Select currency")
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val to = compose.onNodeWithContentDescription("To, Select currency")
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected From ($from) above To ($to)", from.bottom <= to.top)
    }

    private val dollar = "US Dollar (USD)"
    private val peso = "Argentine Peso (ARS)"
    private val euro = "Euro (EUR)"
    private val catalog = listOf(dollar, peso, euro)
    private val prompt = "Select currency"

    private fun control(role: String) = compose.onNode(hasContentDescription("$role, ", substring = true))

    private fun option(value: String) =
        compose.onNode(hasAnyAncestor(isPopup()) and hasContentDescription(value))

    @Test
    fun eachMenuShowsOneOrderedCatalog() {
        for (role in listOf("From", "To")) {
            control(role).performClick()
            compose.onAllNodes(isPopup()).assertCountEquals(1)
            val tops = catalog.map { option(it).assertIsDisplayed().fetchSemanticsNode().boundsInRoot.top }
            assertTrue("Expected $catalog in order for $role, got $tops", tops.zipWithNext().all { it.first < it.second })
            pressBack()
        }
    }

    private fun choose(role: String, value: String) {
        control(role).performClick()
        option(value).performClick()
    }

    private fun assertPair(from: String, to: String) {
        compose.onNode(isPopup()).assertDoesNotExist()
        compose.onNodeWithContentDescription("From, $from").assertIsDisplayed()
        compose.onNodeWithContentDescription("To, $to").assertIsDisplayed()
    }

    @Test
    fun choosingFromClosesMenuAndLeavesToEmpty() {
        choose("From", dollar)
        assertPair(dollar, prompt)
    }

    @Test
    fun choosingToClosesMenuAndLeavesFromEmpty() {
        choose("To", euro)
        assertPair(prompt, euro)
    }

    @Test
    fun dollarChosenForFromIsDisabledInTo() {
        assertDisabledOpposite("From", "To")
    }

    @Test
    fun dollarChosenForToIsDisabledInFrom() {
        assertDisabledOpposite("To", "From")
    }

    private fun assertDisabledOpposite(first: String, second: String) {
        choose(first, dollar)
        control(second).performClick()
        option(dollar).assertIsNotEnabled().performTouchInput { click() }
        option(peso).assertIsEnabled()
        option(euro).assertIsEnabled()
        pressBack()
        compose.onNodeWithContentDescription("$first, $dollar").assertIsDisplayed()
        compose.onNodeWithContentDescription("$second, $prompt").assertIsDisplayed()
    }

    private fun checkPairs(first: String, second: String, initial: String) {
        choose(first, initial)
        compose.onNodeWithContentDescription("$first, $initial").assertIsDisplayed()
        compose.onNodeWithContentDescription("$second, $prompt").assertIsDisplayed()
        for (other in catalog - initial) {
            choose(second, other)
            if (first == "From") assertPair(initial, other) else assertPair(other, initial)
        }
    }

    @Test
    fun dollarFirstForFromAllowsBothOtherCurrencies() {
        checkPairs("From", "To", dollar)
    }

    @Test
    fun pesoFirstForFromAllowsBothOtherCurrencies() {
        checkPairs("From", "To", peso)
    }

    @Test
    fun euroFirstForFromAllowsBothOtherCurrencies() {
        checkPairs("From", "To", euro)
    }

    @Test
    fun dollarFirstForToAllowsBothOtherCurrencies() {
        checkPairs("To", "From", dollar)
    }

    @Test
    fun pesoFirstForToAllowsBothOtherCurrencies() {
        checkPairs("To", "From", peso)
    }

    @Test
    fun euroFirstForToAllowsBothOtherCurrencies() {
        checkPairs("To", "From", euro)
    }

    @Test
    fun changingEachRoleReleasesItsPreviousCurrency() {
        choose("From", dollar)
        choose("To", peso)
        assertPair(dollar, peso)
        choose("To", euro)
        assertPair(dollar, euro)
        control("From").performClick()
        option(euro).assertIsNotEnabled()
        option(peso).assertIsEnabled().performClick()
        assertPair(peso, euro)
        control("To").performClick()
        option(peso).assertIsNotEnabled()
        option(dollar).assertIsEnabled()
        pressBack()
        assertPair(peso, euro)
    }

    @Test
    fun reselectingEitherCurrencyClosesTheMenuWithoutChangingThePair() {
        choose("From", dollar)
        choose("To", peso)
        choose("To", peso)
        assertPair(dollar, peso)
        choose("From", dollar)
        assertPair(dollar, peso)
    }

    @Test
    fun backAndOutsideTapsPreserveEmptyAndCompletePairs() {
        checkDismissals(prompt, prompt)
        choose("From", dollar)
        choose("To", peso)
        checkDismissals(dollar, peso)
    }

    private fun checkDismissals(from: String, to: String) {
        for (role in listOf("From", "To")) {
            control(role).performClick()
            compose.onNode(isPopup()).assertExists()
            pressBack()
            assertPair(from, to)
            control(role).performClick()
            compose.onNode(isPopup()).assertExists()
            val device = InstrumentationRegistry.getInstrumentation()
            val screen = device.targetContext.resources.displayMetrics
            val tap = "input tap ${screen.widthPixels / 2} ${screen.heightPixels * 4 / 5}"
            device.uiAutomation.executeShellCommand(tap).use {
                android.os.ParcelFileDescriptor.AutoCloseInputStream(it).use { stream -> stream.readBytes() }
            }
            assertPair(from, to)
        }
    }

    @Test
    fun recreationPreservesToWhenFromIsEmpty() {
        choose("To", euro)
        compose.activityRule.scenario.recreate()
        assertPair(prompt, euro)
    }

    @Test
    fun recreationRetainsBothCurrenciesInTheirOriginalRoles() {
        choose("From", dollar)
        choose("To", peso)
        compose.activityRule.scenario.recreate()
        assertPair(dollar, peso)
    }

    @Test
    fun recreationClosesTheMenuAndPreservesFrom() {
        choose("From", dollar)
        control("To").performClick()
        compose.onNode(isPopup()).assertExists()
        compose.activityRule.scenario.recreate()
        assertPair(dollar, prompt)
    }
}
