package com.example.ratewise

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ratewise.ui.theme.RatewiseTheme
import org.junit.Assert.assertEquals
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

class CurrencySelectionLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun narrowSelectorsAndMenusKeepNamesAndCodesReadable() {
        val dark = mutableStateOf(false)
        val direction = mutableStateOf(LayoutDirection.Ltr)
        val scale = mutableStateOf(1f)
        compose.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, scale.value),
                LocalLayoutDirection provides direction.value
            ) {
                RatewiseTheme(darkTheme = dark.value) {
                    CurrencySelectionScreen(Modifier.width(320.dp))
                }
            }
        }
        val from = hasContentDescription("From, ", substring = true)
        val to = hasContentDescription("To, ", substring = true)
        compose.onNode(from).performClick()
        row("Argentine Peso (ARS)").performClick()
        compose.onNode(to).performClick()
        row("US Dollar (USD)").performClick()
        for (night in listOf(false, true)) {
            for (layout in LayoutDirection.entries) {
                for (font in listOf(1f, 2f)) {
                    compose.runOnIdle {
                        dark.value = night
                        direction.value = layout
                        scale.value = font
                    }
                    checkTarget(from, "Argentine Peso", "(ARS)", "From")
                    checkTarget(to, "US Dollar", "(USD)", "To")
                    compose.onNode(from).performClick()
                    for ((name, code) in listOf("US Dollar" to "(USD)", "Argentine Peso" to "(ARS)", "Euro" to "(EUR)")) {
                        val label = "$name $code"
                        val item = row(label).performScrollTo()
                        if (code == "(USD)") item.assertIsNotEnabled() else item.assertIsEnabled()
                        checkTarget(hasContentDescription(label), name, code)
                    }
                    pressBack()
                }
            }
        }
    }

    private fun row(label: String) =
        compose.onNode(hasAnyAncestor(isPopup()) and hasContentDescription(label))

    private fun checkTarget(target: SemanticsMatcher, name: String, code: String, role: String? = null) {
        val bounds = compose.onNode(target).assertIsDisplayed()
            .assertWidthIsEqualTo(280.dp).assertHeightIsAtLeast(48.dp).getUnclippedBoundsInRoot()
        fun text(value: String) = compose.onNode(
            hasAnyAncestor(target) and hasText(value), useUnmergedTree = true
        ).assertIsDisplayed()

        val value = text(name)
        val identifier = text(code)
        if (role != null) {
            assertTrue("$role above $name", text(role).getUnclippedBoundsInRoot().bottom <=
                value.getUnclippedBoundsInRoot().top)
        }
        val codeBounds = identifier.getUnclippedBoundsInRoot()
        assertTrue("$code below $name", codeBounds.top >= value.getUnclippedBoundsInRoot().bottom)
        assertTrue("$code inside target", codeBounds.bottom <= bounds.bottom)
        val result = layout(value)
        assertFits(name, result)
        val codeLayout = layout(identifier)
        assertFits(code, codeLayout)
        assertEquals("$code lines", 1, codeLayout.lineCount)
        assertEquals(code, ResolvedTextDirection.Ltr, codeLayout.getParagraphDirection(0))
    }

    private fun assertFits(text: String, result: TextLayoutResult) {
        // Compose can measure the paragraph at the full available width and shrink the node to its text.
        assertEquals(text, text.length, result.getLineEnd(result.lineCount - 1))
        assertTrue("$text height within ${result.size}", !result.didOverflowHeight)
        for (line in 0 until result.lineCount) {
            val width = result.getLineRight(line) - result.getLineLeft(line)
            assertTrue("$text line $line width $width within ${result.size}", width <= result.size.width + 1f)
        }
    }

    private fun layout(node: SemanticsNodeInteraction): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }
}
