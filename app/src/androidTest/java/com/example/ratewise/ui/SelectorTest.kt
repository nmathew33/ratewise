package com.example.ratewise.ui

import android.content.res.Configuration
import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasNoClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ratewise.R
import com.example.ratewise.ui.components.Choice
import com.example.ratewise.ui.components.ChoiceRow
import com.example.ratewise.ui.components.LabeledSelector
import com.example.ratewise.ui.theme.Dimensions
import com.example.ratewise.ui.theme.RatewiseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class SelectorTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun systemThemeSwitchUsesRatewiseColorsRegardlessOfWallpaper() {
        val nightMode = mutableStateOf(Configuration.UI_MODE_NIGHT_NO)
        var ink = Color.Unspecified
        var surface = Color.Unspecified
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightMode.value
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                RatewiseTheme {
                    val colors = MaterialTheme.colorScheme
                    SideEffect {
                        ink = colors.onSurface
                        surface = colors.surface
                    }
                }
            }
        }

        compose.runOnIdle {
            assertEquals("Light Ink", Color(0xFF202633), ink)
            assertEquals("Light Surface", Color.White, surface)
            nightMode.value = Configuration.UI_MODE_NIGHT_YES
        }
        compose.runOnIdle {
            assertEquals("Dark Ink", Color(0xFFF5F7FA), ink)
            assertEquals("Dark Surface", Color(0xFF242834), surface)
        }
    }

    @Test
    fun overridingTheControlInsetMovesBothEdgesOfTheValueAndAction() {
        val override = mutableStateOf(false)
        compose.setContent {
            val dimensions = if (override.value) Dimensions(controlInset = 20.dp) else Dimensions()
            RatewiseTheme(dimensions = dimensions) {
                val inset = RatewiseTheme.dimensions.controlInset
                Column {
                    Box(Modifier.testTag("value").padding(horizontal = inset)) {
                        Text("USD", Modifier.testTag("valueText"))
                    }
                    Button(
                        onClick = {},
                        modifier = Modifier.testTag("action"),
                        contentPadding = PaddingValues(horizontal = inset)
                    ) {
                        Text("Choose", Modifier.testTag("actionText"))
                    }
                }
            }
        }
        assertInsets("value", 16.dp)
        assertInsets("action", 16.dp)
        compose.runOnIdle { override.value = true }
        assertInsets("value", 20.dp)
        assertInsets("action", 20.dp)
    }

    private fun assertInsets(tag: String, expected: Dp) {
        val outer = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val inner = compose.onNodeWithTag("${tag}Text", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("$tag left inset", expected.value, (inner.left - outer.left).value, 0.5f)
        assertEquals("$tag right inset", expected.value, (outer.right - inner.right).value, 0.5f)
    }

    @Test
    fun emptyToAnnouncesRoleAndPromptTogether() {
        compose.setContent {
            RatewiseTheme {
                LabeledSelector(
                    label = "To",
                    prompt = stringResource(R.string.select_currency),
                    choices = emptyList(),
                    selectedId = null,
                    expanded = false,
                    onOpen = {},
                    onDismiss = {},
                    onSelect = {}
                )
            }
        }
        compose.onNodeWithContentDescription("To, Select currency").assertExists()
    }

    @Test
    fun populatedFromDisplaysAndAnnouncesTheChoiceResolvedById() {
        compose.setContent { CurrencyPair() }
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithText("US Dollar", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("(USD)", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithContentDescription("To, Select currency").assertExists()
    }

    @Composable
    private fun CurrencyPair(
        from: String? = "USD",
        to: String? = null,
        choices: List<Choice> = listOf(
            Choice("USD", "US Dollar", "USD"),
            Choice("ARS", "Argentine Peso", "ARS"),
            Choice("EUR", "Euro", "EUR")
        ),
        onSelect: (String) -> Unit = {}
    ) {
        var source by remember { mutableStateOf(from) }
        var destination by remember { mutableStateOf(to) }
        var openRole by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(choices) {
            val availableIds = choices.filter { it.available }.map { it.id }
            if (source !in availableIds) source = null
            if (destination !in availableIds) destination = null
        }
        RatewiseTheme {
            Column(
                Modifier.padding(horizontal = RatewiseTheme.dimensions.pageInset),
                verticalArrangement = Arrangement.spacedBy(RatewiseTheme.dimensions.groupGap)
            ) {
                for (label in listOf("From", "To")) {
                    val isSource = label == "From"
                    val opposite = if (isSource) destination else source
                    LabeledSelector(
                        label = label,
                        prompt = stringResource(R.string.select_currency),
                        choices = choices.map { it.copy(available = it.available && it.id != opposite) },
                        selectedId = if (isSource) source else destination,
                        expanded = openRole == label,
                        onOpen = { openRole = label },
                        onDismiss = { openRole = null },
                        onSelect = { id ->
                            if (isSource) source = id else destination = id
                            openRole = null
                            onSelect(id)
                        },
                        modifier = Modifier.testTag(label)
                    )
                }
            }
        }
    }

    @Test
    fun populatedToKeepsFromEmptyAndAnnouncesTheDestination() {
        compose.setContent { CurrencyPair(from = null, to = "EUR") }
        compose.onNodeWithContentDescription("From, Select currency").assertExists()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertExists()
        compose.onNodeWithText("Euro", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("(EUR)", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun expandedSelectorAnnouncesItsOpenState() {
        compose.setContent {
            RatewiseTheme {
                LabeledSelector(
                    label = "To",
                    prompt = stringResource(R.string.select_currency),
                    choices = emptyList(),
                    selectedId = null,
                    expanded = true,
                    onOpen = {},
                    onDismiss = {},
                    onSelect = {}
                )
            }
        }
        compose.onNodeWithContentDescription("To, Select currency").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Expanded")
        )
    }

    @Test
    fun unavailableRowAnnouncesItsNameCodeAndDisabledState() {
        compose.setContent {
            RatewiseTheme {
                ChoiceRow(Choice("USD", "US Dollar", "USD", available = false), selected = false, onSelect = {})
            }
        }
        compose.onNodeWithContentDescription("US Dollar (USD)").assertIsNotEnabled().assert(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Unavailable")
        )
        compose.onNodeWithText("Unavailable", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun openingToShowsChoicesInCallerOrder() {
        compose.setContent { CurrencyPair() }
        compose.onNodeWithTag("To").performClick()
        val labels = listOf("US Dollar (USD)", "Argentine Peso (ARS)", "Euro (EUR)")
        val positions = labels.map { option(it).assertIsDisplayed().getUnclippedBoundsInRoot().top }
        assertEquals("Visible menu order", positions.sorted(), positions)
    }

    private fun option(label: String) =
        compose.onNode(hasAnyAncestor(isPopup()) and hasContentDescription(label))

    @Test
    fun longMenuScrollsToTheLastChoice() {
        val choices = List(80) { Choice("$it", "Choice $it") }
        compose.setContent { CurrencyPair(from = null, choices = choices) }
        compose.onNodeWithTag("To").performClick()
        option("Choice 79").assertIsNotDisplayed().performScrollTo().assertIsDisplayed()
    }

    @Test
    fun dismissingEmptyToRestoresFocusWithoutSelecting() {
        checkDismissals(null, "Select currency")
    }

    private fun checkDismissals(to: String?, expected: String) {
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(to = to, onSelect = selections::add) }
        val trigger = compose.onNodeWithTag("To")
        fun dismiss(action: () -> Unit) {
            trigger.performClick()
            compose.onNode(isPopup()).assertExists()
            action()
            awaitReturnTo("To")
            compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
            compose.onNodeWithContentDescription("To, $expected").assertIsFocused()
            assertEquals("Dismissal must emit no selection", emptyList<String>(), selections)
        }
        dismiss { pressBack() }
        dismiss { option("Euro (EUR)").performKeyInput { pressKey(Key.Escape) } }
        dismiss { tapOutsideMenu() }
    }

    private fun awaitReturnTo(role: String) {
        compose.waitUntilDoesNotExist(isPopup(), timeoutMillis = 5000)
        compose.waitUntilAtLeastOneExists(isFocused() and hasTestTag(role), timeoutMillis = 5000)
    }

    private fun tapOutsideMenu() {
        val device = InstrumentationRegistry.getInstrumentation()
        val screen = device.targetContext.resources.displayMetrics
        val time = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action,
                screen.widthPixels / 2f, screen.heightPixels * 0.8f, 0)
            device.sendPointerSync(event)
            event.recycle()
        }
    }

    @Test
    fun dismissingPopulatedToRestoresFocusWithoutSelecting() {
        checkDismissals("EUR", "Euro (EUR)")
    }

    @Test
    fun choosingEuroReportsOneIdAndChangesOnlyTo() {
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        option("Euro (EUR)").performClick()
        assertEquals("One destination ID", listOf("EUR"), selections)
        awaitReturnTo("To")
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertIsFocused()
    }

    @Test
    fun reselectingEuroReportsItOnceAndRestoresFocusWithoutChangingEitherValue() {
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(to = "EUR", onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        option("Euro (EUR)").performClick()
        assertEquals("Reselection", listOf("EUR"), selections)
        awaitReturnTo("To")
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertIsFocused()
    }

    @Test
    fun translatedChoiceWithoutCodeReportsItsStableIdWhenSelectingFrom() {
        val selections = mutableListOf<String>()
        val choices = listOf(Choice("JPY", "円"), Choice("EUR", "Euro", "EUR"))
        compose.setContent { CurrencyPair(from = null, to = "EUR", choices = choices, onSelect = selections::add) }
        compose.onNodeWithTag("From").performClick()
        option("円").performClick()
        assertEquals("Stable identifier", listOf("JPY"), selections)
        awaitReturnTo("From")
        compose.onNodeWithContentDescription("From, 円").assertIsFocused()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertExists()
    }

    @Test
    fun pressingUnavailableDollarLeavesToOpenWithoutReportingAnId() {
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        option("US Dollar (USD)").assertIsNotEnabled().performTouchInput { click() }
        option("US Dollar (USD)").performClick()
        assertEquals("Disabled row events", emptyList<String>(), selections)
        compose.onNode(isPopup()).assertExists()
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithContentDescription("To, Select currency").assertExists()
    }

    @Test
    fun tabEnterAndArrowsSelectAvailableRowsAndRestoreTriggerFocus() {
        compose.setContent { CurrencyPair() }
        val from = compose.onNodeWithTag("From")
        val to = compose.onNodeWithTag("To")
        from.performSemanticsAction(SemanticsActions.RequestFocus)
        from.performKeyInput { pressKey(Key.Tab) }
        to.assertIsFocused().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        from.assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        to.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        val peso = option("Argentine Peso (ARS)")
        val euro = option("Euro (EUR)")
        peso.assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        euro.assertIsFocused().performKeyInput { pressKey(Key.DirectionUp) }
        peso.assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        euro.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        to.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        euro.assertIsFocused().performKeyInput { pressKey(Key.Escape) }
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertIsFocused()
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
    }

    @Test
    fun arrowKeysSkipAnUnavailableRowBetweenChoices() {
        val choices = listOf(Choice("ARS", "Peso"), Choice("USD", "Dollar"), Choice("EUR", "Euro"))
        compose.setContent { CurrencyPair(choices = choices) }
        compose.onNodeWithTag("To").performClick()
        option("Peso").assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        option("Euro").assertIsFocused().performKeyInput { pressKey(Key.DirectionUp) }
        option("Peso").assertIsFocused()
    }

    @Test
    fun selectedRowShowsFillAndTrailingCheckmark() {
        compose.setContent {
            RatewiseTheme(darkTheme = false) {
                ChoiceRow(Choice("EUR", "Euro", "EUR"), selected = true, onSelect = {})
            }
        }
        val row = compose.onNodeWithContentDescription("Euro (EUR)").assertIsSelected()
        val pixels = row.captureToImage().toPixelMap()
        assertEquals("Selected fill", Color(0xFFD9F4F3), pixels[2, pixels.height / 2])
        assertTrue("Checkmark at the trailing edge", pixels.hasTrailingAccent())
    }

    private fun PixelMap.hasTrailingAccent(): Boolean {
        for (x in width * 3 / 4 until width) {
            for (y in height / 4 until height * 3 / 4) {
                if (this[x, y] == Color(0xFF006D70)) return true
            }
        }
        return false
    }

    @Test
    fun focusedSelectionKeepsItsCheckmarkAndAddsAnIndependentOutline() {
        compose.setContent {
            RatewiseTheme(darkTheme = false) {
                ChoiceRow(Choice("EUR", "Euro"), selected = true, onSelect = {})
            }
        }
        val row = compose.onNodeWithContentDescription("Euro")
        row.performSemanticsAction(SemanticsActions.RequestFocus)
        val pixels = row.assertIsSelected().assertIsFocused().captureToImage().toPixelMap()
        assertEquals("Focus outline", Color(0xFF006D70), pixels[1, pixels.height / 2])
        assertTrue("Checkmark remains visible", pixels.hasTrailingAccent())
    }

    @Test
    fun selectorReversesChevronAndShowsFocusOutline() {
        compose.setContent {
            CurrencyPair()
        }
        val trigger = compose.onNodeWithTag("To")
        val closed = trigger.captureToImage().toPixelMap()
        assertTrue("Downward chevron", closed.hasTrailingAccent())
        trigger.performSemanticsAction(SemanticsActions.RequestFocus)
        val focused = trigger.captureToImage().toPixelMap()
        assertEquals("Trigger focus outline", Color(0xFF006D70), focused[1, focused.height / 2])
        trigger.performClick()
        val expanded = trigger.captureToImage().toPixelMap()
        assertTrue("Upward chevron", expanded.hasTrailingAccent())
        assertTrue("Chevron reverses on opening", closed.chevronSlope() > 0 && expanded.chevronSlope() < 0)
    }

    private fun PixelMap.chevronSlope(): Int {
        val center = width - with(compose.density) { 26.dp.roundToPx() }
        val radius = with(compose.density) { 9.dp.roundToPx() }
        var slope = 0
        for (x in center - radius..center + radius) {
            for (y in height / 4 until height * 3 / 4) {
                if (this[x, y] == Color(0xFF006D70)) {
                    slope += (radius / 2 - kotlin.math.abs(x - center)) * (y - height / 2)
                }
            }
        }
        return slope
    }

    @Test
    fun pressingSelectorsAndRowsPreservesReadableTextAndBoundariesInBothThemes() {
        val dark = mutableStateOf(false)
        compose.setContent {
            RatewiseTheme(darkTheme = dark.value) {
                Column {
                    LabeledSelector("To", "Select currency", emptyList(), null, false, {}, {}, {})
                    ChoiceRow(Choice("EUR", "Euro"), selected = true, onSelect = {})
                }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            val text = if (night) Color(0xFFC0CAD4) else Color(0xFF4D5A67)
            val ink = if (night) Color(0xFFF5F7FA) else Color(0xFF202633)
            val accent = if (night) Color(0xFF59D2D5) else Color(0xFF006D70)
            val outline = if (night) Color(0xFF90A0B2) else Color(0xFF677884)
            val trigger = compose.onNodeWithContentDescription("To, Select currency")
            val row = compose.onNodeWithContentDescription("Euro")
            val pressed = pressedPixels(trigger)
            assertContrast("Pressed label", text, pressed, 4.5f)
            assertContrast("Pressed indicator", accent, pressed, 3f)
            assertContrast("Pressed outline", outline, pressed, 3f)
            assertContrast("Pressed selected row", ink, pressedPixels(row), 4.5f)
        }
    }

    private fun pressedPixels(target: SemanticsNodeInteraction): Color {
        fun sample(): Color {
            val pixels = target.captureToImage().toPixelMap()
            return pixels[pixels.width / 2, pixels.height / 6]
        }
        val resting = sample()
        target.performTouchInput { down(center) }
        try {
            compose.mainClock.advanceTimeBy(300)
            target.assertIsEnabled().assertIsDisplayed()
            val pressed = sample()
            assertTrue("Press feedback must change $resting", resting != pressed)
            return pressed
        } finally {
            target.performTouchInput { cancel() }
        }
    }

    private fun assertContrast(label: String, foreground: Color, background: Color, minimum: Float) {
        val first = foreground.luminance()
        val second = background.luminance()
        val ratio = (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
        assertTrue("$label expected $minimum:1, measured $ratio:1 on $background", ratio >= minimum)
    }

    @Test
    fun triggerAndPopupFillTheUsableWidthOfANarrowPage() {
        compose.setContent {
            Box(Modifier.width(320.dp)) { CurrencyPair(to = "EUR") }
        }
        val to = compose.onNodeWithTag("To")
        to.assertWidthIsEqualTo(280.dp).assertHeightIsAtLeast(48.dp).performClick()
        compose.onNode(isPopup()).assertWidthIsEqualTo(280.dp)
        option("Euro (EUR)").assertWidthIsEqualTo(280.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun namesWrapAndCodesStayIntactAtBothWidthsAndScalesInEachThemeAndDirection() {
        val name = "Dólar de los Estados Unidos de América"
        val choice = Choice("USD", name, "USD")
        val page = mutableStateOf(320.dp)
        val rtl = mutableStateOf(false)
        val scale = mutableStateOf(1f)
        val dark = mutableStateOf(false)
        compose.setContent {
            val density = Density(LocalDensity.current.density, scale.value)
            val direction = if (rtl.value) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalDensity provides density, LocalLayoutDirection provides direction) {
                RatewiseTheme(darkTheme = dark.value) {
                    val dimensions = RatewiseTheme.dimensions
                    Column(Modifier.width(page.value).padding(horizontal = dimensions.pageInset)) {
                        LabeledSelector("From", "Select currency", listOf(choice), "USD", false, {}, {}, {},
                            modifier = Modifier.testTag("trigger"))
                        ChoiceRow(choice, selected = true, onSelect = {}, modifier = Modifier.testTag("row"))
                    }
                }
            }
        }
        for (night in listOf(false, true)) {
            for (rightToLeft in listOf(false, true)) {
                for (fontScale in listOf(1f, 2f)) {
                    for (width in listOf(320.dp, 360.dp)) {
                        compose.runOnIdle {
                            page.value = width
                            rtl.value = rightToLeft
                            scale.value = fontScale
                            dark.value = night
                        }
                        val case = "$width, scale $fontScale, RTL $rightToLeft, dark $night"
                        for (tag in listOf("trigger", "row")) {
                            val target = compose.onNodeWithTag(tag)
                            target.assertWidthIsEqualTo(width - 40.dp).assertHeightIsAtLeast(48.dp)
                            val bounds = target.getUnclippedBoundsInRoot()
                            val value = childText(tag, name)
                            val code = childText(tag, "(USD)")
                            val nameBounds = value.getUnclippedBoundsInRoot()
                            val codeBounds = code.getUnclippedBoundsInRoot()
                            val start = if (rightToLeft) bounds.right - nameBounds.right else nameBounds.left - bounds.left
                            assertEquals("$case $tag inset", 16f, start.value, 0.5f)
                            assertTrue("$case $tag code below value", codeBounds.top >= nameBounds.bottom)
                            assertTrue("$case $tag within target", codeBounds.bottom <= bounds.bottom)
                            assertTrue("$case $tag name fits", !layoutResult(value).hasVisualOverflow)
                            val codeLayout = layoutResult(code)
                            assertEquals("$case $tag code lines", 1, codeLayout.lineCount)
                            assertEquals("$case $tag code direction", ResolvedTextDirection.Ltr,
                                codeLayout.getParagraphDirection(0))
                            if (width == 320.dp && fontScale == 2f) {
                                assertTrue("$case $tag wraps", layoutResult(value).lineCount > 1)
                            }
                        }
                        val role = childText("trigger", "From")
                        assertTrue("$case role above value", role.getUnclippedBoundsInRoot().bottom <=
                            childText("trigger", name).getUnclippedBoundsInRoot().top)
                    }
                }
            }
        }
    }

    private fun childText(tag: String, text: String) =
        compose.onNode(hasAnyAncestor(hasTestTag(tag)) and hasText(text), useUnmergedTree = true)

    private fun layoutResult(node: SemanticsNodeInteraction): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    @Test
    fun removingEuroClearsOnlyToAndAllowsAReplacement() {
        checkReplacement { choices -> choices.filterNot { it.id == "EUR" } }
    }

    @Test
    fun disablingEuroClearsOnlyToAndAllowsAReplacement() {
        checkReplacement { choices ->
            choices.map { if (it.id == "EUR") it.copy(available = false) else it }
        }
    }

    private fun checkReplacement(update: (List<Choice>) -> List<Choice>) {
        val choices = mutableStateOf(
            listOf(Choice("USD", "US Dollar", "USD"), Choice("EUR", "Euro", "EUR"), Choice("ARS", "Peso", "ARS"))
        )
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(choices = choices.value, onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        option("Euro (EUR)").performClick()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertExists()
        compose.runOnIdle { choices.value = update(choices.value) }
        compose.onNodeWithContentDescription("To, Select currency").assertExists()
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithTag("To").performClick()
        option("Peso (ARS)").performClick()
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithContentDescription("To, Peso (ARS)").assertIsFocused()
        assertEquals("Only user selections are reported", listOf("EUR", "ARS"), selections)
    }

    @Test
    fun emptyListFocusesOnlyTheStatusAndDismissesWithoutSelecting() {
        val selections = mutableListOf<String>()
        compose.setContent { CurrencyPair(from = null, choices = emptyList(), onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        val status = compose.onNodeWithText("No currencies available")
        status.assertIsDisplayed().assertIsFocused().assert(hasNoClickAction())
        status.assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        compose.onAllNodes(hasAnyAncestor(isPopup()) and hasClickAction()).assertCountEquals(0)
        status.performKeyInput { pressKey(Key.Enter) }
        compose.onNode(isPopup()).assertExists()
        status.performKeyInput { pressKey(Key.Escape) }
        awaitReturnTo("To")
        compose.onNodeWithContentDescription("To, Select currency").assertIsFocused()
        assertEquals("No available selections", emptyList<String>(), selections)
    }

    @Test
    fun disabledListKeepsItsRowsBelowTheFocusedStatus() {
        val selections = mutableListOf<String>()
        val choices = listOf(Choice("USD", "US Dollar", "USD"))
        compose.setContent { CurrencyPair(choices = choices, onSelect = selections::add) }
        compose.onNodeWithTag("To").performClick()
        val status = compose.onNodeWithText("No currencies available").assertIsDisplayed().assertIsFocused()
        val row = option("US Dollar (USD)").assertIsDisplayed().assertIsNotEnabled()
        assertTrue("Status precedes disabled rows",
            status.getUnclippedBoundsInRoot().bottom <= row.getUnclippedBoundsInRoot().top)
        row.performTouchInput { click() }
        compose.onNode(isPopup()).assertExists()
        pressBack()
        awaitReturnTo("To")
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertExists()
        compose.onNodeWithContentDescription("To, Select currency").assertIsFocused()
        assertEquals("No available selections", emptyList<String>(), selections)
    }

    @Test
    fun studyPreviewShowsBothValuesTheDisabledSourceAndFocusedDestination() {
        val example = PairExamples().values.single { it.name.startsWith("SC-005") }
        compose.setContent { Box(Modifier.width(320.dp)) { CurrencyPairExample(example) } }
        compose.onNodeWithContentDescription("From, US Dollar (USD)").assertIsDisplayed()
        compose.onNodeWithContentDescription("To, Euro (EUR)").assertIsDisplayed()
        compose.onNodeWithContentDescription("US Dollar (USD)").assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithContentDescription("Euro (EUR)").assertIsDisplayed().assertIsSelected().assertIsFocused()
    }

    @Test
    fun previewInsetOverrideMovesBothSelectorsAndMenuRowsTogether() {
        val examples = PairExamples().values.filter { it.toOpen && it.to?.id == "EUR" }.toList()
        val example = mutableStateOf(examples.single { it.inset == 16.dp })
        compose.setContent { Box(Modifier.width(320.dp)) { CurrencyPairExample(example.value) } }
        for (inset in listOf(16.dp, 20.dp)) {
            compose.runOnIdle { example.value = examples.single { it.inset == inset } }
            for (label in listOf("From, US Dollar (USD)", "To, Euro (EUR)", "US Dollar (USD)", "Euro (EUR)")) {
                val target = compose.onNodeWithContentDescription(label)
                val name = compose.onNode(
                    hasAnyAncestor(hasContentDescription(label)) and hasText(label.substringBefore(" (").substringAfter(", ")),
                    useUnmergedTree = true
                )
                val actual = name.getUnclippedBoundsInRoot().left - target.getUnclippedBoundsInRoot().left
                assertEquals("$label inset", inset.value, actual.value, 0.5f)
            }
        }
    }

    @Test
    fun oneMinimumTargetOverrideReachesBothSelectorsAndRows() {
        compose.setContent {
            RatewiseTheme(dimensions = Dimensions(minimumTarget = 120.dp)) {
                Column {
                    LabeledSelector("To", "Select currency", emptyList(), null, false, {}, {}, {})
                    ChoiceRow(Choice("ARS", "Peso"), selected = false, onSelect = {})
                }
            }
        }
        compose.onNodeWithContentDescription("To, Select currency").assertHeightIsAtLeast(120.dp)
        compose.onNodeWithContentDescription("Peso").assertHeightIsAtLeast(120.dp)
    }

    @Test
    fun openMenuUsesTheSameCornerShapeAsItsTrigger() {
        compose.setContent { CurrencyPair() }
        val to = compose.onNodeWithTag("To")
        val shape = SemanticsMatcher.expectValue(SemanticsProperties.Shape, RoundedCornerShape(12.dp))
        to.assert(shape).performClick()
        compose.onNode(hasAnyAncestor(isPopup()) and shape, useUnmergedTree = true).assertExists()
    }
}
