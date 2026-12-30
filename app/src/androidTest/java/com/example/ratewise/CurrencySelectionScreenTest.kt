package com.example.ratewise

import androidx.compose.foundation.layout.width
import com.example.ratewise.ui.components.Choice
import java.util.Locale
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
    fun freshLaunchShowsEmptyFirstAboveEmptySecond() {
        val from = compose.onNodeWithContentDescription("First, Select currency")
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val to = compose.onNodeWithContentDescription("Second, Select currency")
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected First ($from) above Second ($to)", from.bottom <= to.top)
    }

    @Test
    fun amountsFocusIndependentlyAndOnlySelectorsOpenMenus() {
        for (field in listOf("First", "Second")) {
            compose.onNodeWithContentDescription("$field amount").performClick().assertIsFocused()
            compose.onNode(isPopup()).assertDoesNotExist()
            control(field).performClick()
            option(dollar).performClick()
            control(field).assertIsFocused()
            compose.onNodeWithContentDescription("$field amount, USD").assertExists()
            compose.onNodeWithText("$").assertExists()
            if (field == "First") choose(field, euro)
        }
    }

    private val dollar = "US Dollar (USD)"
    private val peso = "Argentine Peso (ARS)"
    private val euro = "Euro (EUR)"
    private val catalog = listOf(peso, euro, dollar)
    private val prompt = "Select currency"

    private fun control(role: String) = compose.onNode(hasContentDescription("$role, ", substring = true))

    private fun option(value: String) =
        compose.onNode(hasAnyAncestor(isPopup()) and hasContentDescription(value))

    @Test
    fun accentedNamesUseLocaleOrderAndTiesUseCodeEvenWhenDisabled() {
        val choices = listOf(Choice("ZZZ", "Euro"), Choice("USD", "Dollar"),
            Choice("AAA", "Euro", available = false), Choice("ARS", "Árgentine Peso"))
        val sorted = sortedChoices(choices, Locale.US)
        assertEquals(listOf("ARS", "USD", "AAA", "ZZZ"), sorted.map { it.id })
        assertEquals(false, sorted[2].available)
    }

    @Test
    fun eachMenuShowsOneOrderedCatalog() {
        for (role in listOf("First", "Second")) {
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
        compose.onNodeWithContentDescription("First, $from").assertIsDisplayed()
        compose.onNodeWithContentDescription("Second, $to").assertIsDisplayed()
    }

    @Test
    fun choosingFirstClosesMenuAndLeavesSecondEmpty() {
        choose("First", dollar)
        assertPair(dollar, prompt)
    }

    @Test
    fun choosingSecondClosesMenuAndLeavesFirstEmpty() {
        choose("Second", euro)
        assertPair(prompt, euro)
    }

    @Test
    fun dollarChosenForFirstIsDisabledInSecond() {
        assertDisabledOpposite("First", "Second")
    }

    @Test
    fun dollarChosenForSecondIsDisabledInFirst() {
        assertDisabledOpposite("Second", "First")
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
            if (first == "First") assertPair(initial, other) else assertPair(other, initial)
        }
    }

    @Test
    fun dollarFirstForFirstAllowsBothOtherCurrencies() {
        checkPairs("First", "Second", dollar)
    }

    @Test
    fun pesoFirstForFirstAllowsBothOtherCurrencies() {
        checkPairs("First", "Second", peso)
    }

    @Test
    fun euroFirstForFirstAllowsBothOtherCurrencies() {
        checkPairs("First", "Second", euro)
    }

    @Test
    fun dollarFirstForSecondAllowsBothOtherCurrencies() {
        checkPairs("Second", "First", dollar)
    }

    @Test
    fun pesoFirstForSecondAllowsBothOtherCurrencies() {
        checkPairs("Second", "First", peso)
    }

    @Test
    fun euroFirstForSecondAllowsBothOtherCurrencies() {
        checkPairs("Second", "First", euro)
    }

    @Test
    fun changingEachRoleReleasesItsPreviousCurrency() {
        choose("First", dollar)
        choose("Second", peso)
        assertPair(dollar, peso)
        choose("Second", euro)
        assertPair(dollar, euro)
        control("First").performClick()
        option(euro).assertIsNotEnabled()
        option(peso).assertIsEnabled().performClick()
        assertPair(peso, euro)
        control("Second").performClick()
        option(peso).assertIsNotEnabled()
        option(dollar).assertIsEnabled()
        pressBack()
        assertPair(peso, euro)
    }

    @Test
    fun reselectingEitherCurrencyClosesTheMenuWithoutChangingThePair() {
        choose("First", dollar)
        choose("Second", peso)
        choose("Second", peso)
        assertPair(dollar, peso)
        choose("First", dollar)
        assertPair(dollar, peso)
    }

    @Test
    fun backAndOutsideTapsPreserveEmptyAndCompletePairs() {
        checkDismissals(prompt, prompt)
        choose("First", dollar)
        choose("Second", peso)
        checkDismissals(dollar, peso)
    }

    private fun checkDismissals(from: String, to: String) {
        for (role in listOf("First", "Second")) {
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
    fun recreationPreservesSecondWhenFirstIsEmpty() {
        choose("Second", euro)
        compose.activityRule.scenario.recreate()
        assertPair(prompt, euro)
    }

    @Test
    fun recreationRetainsBothCurrenciesInTheirOriginalRoles() {
        choose("First", dollar)
        choose("Second", peso)
        compose.activityRule.scenario.recreate()
        assertPair(dollar, peso)
    }

    @Test
    fun recreationClosesTheMenuAndPreservesFirst() {
        choose("First", dollar)
        control("Second").performClick()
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
        val from = hasContentDescription("First, ", substring = true)
        val to = hasContentDescription("Second, ", substring = true)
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
                    checkTarget(from, "Argentine Peso", "(ARS)", "First")
                    checkTarget(to, "US Dollar", "(USD)", "Second")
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
