package com.example.ratewise

import androidx.compose.ui.test.*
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
}
