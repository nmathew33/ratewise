package com.example.ratewise

import androidx.compose.foundation.layout.width
import com.example.ratewise.ui.components.Choice
import java.util.Locale
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import org.junit.rules.ExternalResource
import com.example.ratewise.rates.Currency
import com.example.ratewise.rates.*
import com.example.ratewise.rates.localized
import com.example.ratewise.rates.parseCatalog
import com.example.ratewise.rates.FixedSource
import org.junit.Test

class CurrencySelectionScreenTest {
    private lateinit var activitySource: FixedSource

    @get:Rule(order = 0)
    val fixture = object : ExternalResource() {
        override fun before() {
            MainActivity.sourceFactory = {
                FixedSource(
                    "test", listOf(Currency("USD", "US Dollar"), Currency("EUR", "Euro"), Currency("ARS", "Argentine Peso")),
                    mapOf("ARS" to 1000.toBigDecimal(), "EUR" to "0.80".toBigDecimal())
                ).also { activitySource = it }
            }
        }

        override fun after() { MainActivity.sourceFactory = null }
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun rotationAndWarmForegroundReuseTheOpeningDownloadBeforeAnyEdit() {
        val original = activitySource
        assertEquals(1, original.catalogCalls)
        assertEquals(1, original.quoteCalls)
        compose.activityRule.scenario.recreate()
        compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertTrue(original === activitySource)
        assertEquals(1, original.catalogCalls)
        assertEquals(1, original.quoteCalls)
    }

    @Test
    fun foregroundRetriesOnlyTheWriteUntilMidnightThenRefreshesAnUnusedPair() {
        var time = java.time.Instant.parse("2026-12-31T23:59:00Z")
        val clock = object : java.time.Clock() {
            override fun instant() = time
            override fun getZone() = java.time.ZoneOffset.UTC
            override fun withZone(zone: java.time.ZoneId) = this
        }
        var saved = Snapshot()
        var writes = 0
        val store = object : RateStore {
            override suspend fun read(id: String) = saved
            override suspend fun write(id: String, snapshot: Snapshot) {
                writes++
                if (writes == 1) error("disk full")
                saved = snapshot
            }
        }
        val source = sampleSource().apply {
            values = mapOf("EUR" to "0.80".toBigDecimal(), "ARS" to 1000.toBigDecimal())
        }
        val scenario = compose.activityRule.scenario
        fun replace() = scenario.onActivity {
            androidx.lifecycle.ViewModelProvider(it)[ConversionViewModel::class.java]
                .replaceRepository(RateRepository(source, clock, store))
        }
        fun returnAfter(seconds: Long) {
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
            time = time.plusSeconds(seconds)
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
            compose.waitForIdle()
        }
        replace()
        val original = time
        returnAfter(30)
        assertEquals(original, saved.fetchedAt)
        assertEquals(2, writes)
        replace()
        choose("First", euro)
        choose("Second", peso)
        amount("Second").performTextReplacement("5000")
        amount("First").assertAmount("4.00")
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
        compose.runOnIdle { source.values += "EUR" to "0.50".toBigDecimal() }
        returnAfter(30)
        amount("First").assertAmount("2.50")
        assertEquals(2, source.catalogCalls)
        assertEquals(2, source.quoteCalls)
    }

    @Test
    fun rotationPreservesPendingPartialAndFailedRefreshAndForegroundRetriesBothParts() {
        val source = sampleSource()
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        source.beforeQuotes = { gate.await() }
        val scenario = compose.activityRule.scenario
        scenario.onActivity {
            androidx.lifecycle.ViewModelProvider(it)[ConversionViewModel::class.java]
                .replaceRepository(RateRepository(source))
        }
        fun rotateAndCheck(calls: Int, message: String) {
            scenario.recreate()
            compose.onNodeWithText(message).assertExists()
            assertEquals(calls, source.catalogCalls)
            assertEquals(calls, source.quoteCalls)
        }
        fun foreground() {
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
            scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
            compose.waitForIdle()
        }
        rotateAndCheck(1, "Loading rates")
        compose.runOnIdle {
            source.values = mapOf("ARS" to 1000.toBigDecimal())
            gate.complete(Unit)
        }
        rotateAndCheck(1, "Some rates unavailable")
        choose("First", dollar)
        choose("Second", euro)
        amount("First").performTextReplacement("10")
        amount("Second").assertAmount("")
        compose.runOnIdle { source.beforeQuotes = { error("offline") } }
        foreground()
        rotateAndCheck(2, "Rates unavailable")
        compose.runOnIdle {
            source.beforeQuotes = {}
            source.values += "EUR" to "0.80".toBigDecimal()
        }
        compose.onNodeWithText("Retry").performScrollTo().performClick()
        amount("Second").assertAmount("8.00")
        choose("Second", peso)
        amount("Second").assertAmount("10000.00")
        assertEquals(3, source.catalogCalls)
        assertEquals(3, source.quoteCalls)
    }

    @Test
    fun focusAndCaretSurvivePartialRefreshCompletion() {
        val source = sampleSource()
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        compose.activityRule.scenario.onActivity {
            val model = androidx.lifecycle.ViewModelProvider(it)[ConversionViewModel::class.java]
            model.replaceRepository(RateRepository(source))
            model.select(Position.First, "USD")
            model.select(Position.Second, "ARS")
            source.beforeQuotes = { gate.await() }
            model.retry()
        }
        val first = amount("First")
        first.performClick().performTextReplacement("123")
        first.performTextInputSelection(androidx.compose.ui.text.TextRange(1))
        compose.runOnIdle {
            source.values = mapOf("ARS" to 1000.toBigDecimal())
            gate.complete(Unit)
        }
        first.assertIsFocused().assert(SemanticsMatcher.expectValue(
            androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange,
            androidx.compose.ui.text.TextRange(1)))
        amount("Second").assertAmount("123000.00")
        assertEquals(2, source.quoteCalls)
    }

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
            compose.onNodeWithContentDescription("$field amount").performScrollTo().performClick()
            compose.waitUntil(3000) {
                compose.onAllNodes(hasContentDescription("$field amount") and isFocused()).fetchSemanticsNodes().size == 1
            }
            compose.onNode(isPopup()).assertDoesNotExist()
            control(field).performClick()
            option(dollar).performClick()
            awaitTrigger(field)
            compose.onNodeWithContentDescription("$field amount, USD").assertExists()
            compose.onNodeWithText("$").assertExists()
            if (field == "First") {
                choose(field, euro)
                awaitTrigger(field)
            }
        }
    }

    private fun SemanticsNodeInteraction.assertAmount(value: String) = assert(
        SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.EditableText,
            androidx.compose.ui.text.AnnotatedString(value))
    )

    @OptIn(ExperimentalTestApi::class)
    private fun awaitTrigger(field: String) {
        compose.waitUntilDoesNotExist(isPopup(), timeoutMillis = 5000)
        compose.waitUntilAtLeastOneExists(isFocused() and hasContentDescription("$field, ", substring = true), timeoutMillis = 5000)
    }

    private fun amount(field: String) = compose.onNode(
        hasContentDescription("$field amount", substring = true) and hasSetTextAction()
    )

    @Test
    fun editingEitherSideUpdatesOnlyTheOtherAndRecreationIgnoresFocus() {
        choose("First", euro)
        choose("Second", peso)
        val first = amount("First")
        val second = amount("Second")
        first.performTextReplacement("10.00")
        second.assertAmount("12500.00")
        first.performTextInputSelection(androidx.compose.ui.text.TextRange(1))
        first.performTextInput("0")
        second.assertAmount("125000.00")
        first.assert(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.TextSelectionRange,
            androidx.compose.ui.text.TextRange(2)))
        first.performTextReplacement("10.00")
        second.performClick()
        compose.activityRule.scenario.recreate()
        first.assertAmount("10.00")
        second.performTextReplacement("5000")
        first.assertAmount("4.00")
        first.performClick()
        compose.activityRule.scenario.recreate()
        second.assertAmount("5000")
        first.assertAmount("4.00")
        second.performTextReplacement("1")
        first.assertAmount("0.00")
        first.performTextClearance()
        second.assertAmount("")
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
    fun warmEditsRenderWithinTwoHundredMillisecondsWithoutProviderCalls() {
        val catalog = com.example.ratewise.rates.fixture("currencies").use(::parseCatalog)
        val quotes = com.example.ratewise.rates.fixture("bulk-quotes").use(::parseQuotes)
        val source = FixedSource("warm", catalog.values.toList(), quotes + ("EUR" to "0.80".toBigDecimal()))
        val rendered = java.util.concurrent.ConcurrentHashMap<Pair<Position, String>, Long>()
        compose.setContent {
            val model = androidx.compose.runtime.remember {
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(), RateRepository(source), Locale.US).apply {
                    onStart()
                    select(Position.First, "USD")
                    select(Position.Second, "EUR")
                    edit(Position.First, "0")
                }
            }
            val state = model.state.collectAsStateWithLifecycle()
            val view = androidx.compose.ui.platform.LocalView.current
            RatewiseTheme {
                CurrencySelectionScreen(Modifier.drawWithContent {
                    val edit = state.value.conversion
                    drawContent()
                    val position = edit.edited
                    if (position != null && edit.status == Status.Ready) {
                        val key = position to edit.result
                        view.viewTreeObserver.registerFrameCommitCallback {
                            rendered.putIfAbsent(key, System.nanoTime())
                        }
                    }
                }, model)
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Retry").assertDoesNotExist()
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
        val first = compose.onNodeWithContentDescription("First amount, USD")
        val second = compose.onNodeWithContentDescription("Second amount, EUR")
        for (position in Position.entries) {
            val input = if (position == Position.First) first else second
            val output = if (position == Position.First) second else first
            val samples = (1..100).map { number ->
                val multiplier = if (position == Position.First) "0.80" else "1.25"
                val expected = (number.toBigDecimal() * multiplier.toBigDecimal()).toPlainString()
                val key = position to expected
                var start = 0L
                input.performSemanticsAction(SemanticsActions.SetText) { set ->
                    start = System.nanoTime()
                    set(androidx.compose.ui.text.AnnotatedString(number.toString()))
                }
                compose.waitUntil(3000) { rendered.containsKey(key) }
                output.assertTextContains(expected)
                (rendered.getValue(key) - start) / 1_000_000.0
            }
            android.util.Log.i("WarmEdits", "$position ms=$samples")
            assertTrue("$position timings $samples", samples.count { it in 0.0..200.0 } >= 95)
        }
        assertEquals(1, source.catalogCalls)
        assertEquals(1, source.quoteCalls)
    }
    @Test
    fun editorSupportsReplacementAndRetryWithoutAcceptingLateReplies() {
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val original = sampleSource().apply {
            values = mapOf("EUR" to "0.80".toBigDecimal())
            beforeQuotes = { error("initial outage") }
        }
        val other = FixedSource("alternative", original.currencies, mapOf("EUR" to "0.50".toBigDecimal()))
        lateinit var model: ConversionViewModel
        compose.setContent {
            model = androidx.compose.runtime.remember {
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(), RateRepository(original), Locale.US).apply {
                    onStart()
                    select(Position.First, "USD")
                    select(Position.Second, "EUR")
                    original.beforeQuotes = { gate.await() }
                    retry()
                }
            }
            RatewiseTheme { CurrencySelectionScreen(model = model) }
        }
        val first = compose.onNodeWithContentDescription("First amount, USD")
        val second = compose.onNodeWithContentDescription("Second amount, EUR")
        second.performTextReplacement("10")
        compose.onNodeWithText("Loading rates").assertIsDisplayed()
        compose.runOnIdle {
            other.beforeQuotes = { error("offline") }
            model.replaceRepository(RateRepository(other))
        }
        compose.runOnIdle { other.beforeQuotes = {} }
        compose.onNodeWithText("Retry").performClick()
        first.assertTextContains("20.00")
        compose.runOnIdle { gate.complete(Unit) }
        first.assertTextContains("20.00")
        compose.runOnIdle { model.replaceRepository(RateRepository(original)) }
        first.assertTextContains("12.50")
        second.assertTextContains("10")
        val catalogGate = kotlinx.coroutines.CompletableDeferred<Unit>()
        compose.runOnIdle {
            other.beforeCatalog = { catalogGate.await() }
            model.replaceRepository(RateRepository(other))
            model.replaceRepository(RateRepository(original))
            catalogGate.complete(Unit)
        }
        first.assertTextContains("12.50")
        assertEquals(3, other.catalogCalls)
        assertEquals(3, other.quoteCalls)
    }
    @Test
    fun delayedOfflineRestoreKeepsLowerTextAndReordersBothMenusOnLocaleChange() {
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val catalog = com.example.ratewise.rates.fixture("currencies").use { parseCatalog(it) }
        val source = FixedSource("offline", emptyList(), emptyMap())
        val now = java.time.Instant.EPOCH
        val clock = java.time.Clock.fixed(now, java.time.ZoneOffset.UTC)
        val store = object : RateStore {
            override suspend fun read(id: String): Snapshot {
                gate.await()
                val rates = (catalog.keys - "USD").associateWith { 1.toBigDecimal() } +
                    mapOf("EUR" to "0.80".toBigDecimal(), "ARS" to 1000.toBigDecimal())
                return Snapshot(id, catalog, rates, now)
            }
            override suspend fun write(id: String, snapshot: Snapshot) = error("Read only")
        }
        val locale = mutableStateOf(Locale.US)
        compose.setContent {
            val model = androidx.compose.runtime.remember {
                val saved = androidx.lifecycle.SavedStateHandle(mapOf("editor" to arrayListOf("EUR", "ARS", "Second", "5000")))
                ConversionViewModel(saved, RateRepository(source, clock, store), Locale.US).apply { onStart() }
            }
            val config = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current)
            config.setLocale(locale.value)
            CompositionLocalProvider(androidx.compose.ui.platform.LocalConfiguration provides config) {
                RatewiseTheme { CurrencySelectionScreen(model = model) }
            }
        }
        compose.onNodeWithContentDescription("Second amount").assertTextContains("5000")
        compose.runOnIdle { gate.complete(Unit) }
        compose.onNodeWithContentDescription("First amount, EUR").assertTextContains("4.00")
        for (language in listOf(Locale.US, Locale.GERMANY)) {
            compose.runOnIdle { locale.value = language }
            val expected = catalog.values.map { it.localized(language) }
                .sortedWith(compareBy<Currency, String>(java.text.Collator.getInstance(language)) { it.name }.thenBy { it.code })
                .map { "${it.name} (${it.code})" }
            for (field in listOf("First", "Second")) {
                compose.onNode(hasContentDescription("$field, ", substring = true)).performClick()
                val rows = compose.onAllNodes(hasAnyAncestor(isPopup()) and hasClickAction()).fetchSemanticsNodes()
                assertEquals(expected, rows.map { it.config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].first() })
                row(expected.single { it.endsWith(if (field == "First") "(ARS)" else "(EUR)") }).assertIsNotEnabled()
                pressBack()
            }
        }
        assertEquals(0, source.catalogCalls)
        assertEquals(0, source.quoteCalls)
    }
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun fullCatalogIsLocalizedAndKeyboardCanReachTheLastRowInBothMenus() {
        val catalog = com.example.ratewise.rates.fixture("currencies").use { parseCatalog(it) }
        val locale = Locale.getDefault()
        val collator = java.text.Collator.getInstance(locale)
        val expected = catalog.values.map { it.localized(locale) }
            .sortedWith(compareBy<Currency, String>(collator) { it.name }.thenBy { it.code })
            .map { "${it.name} (${it.code})" }
        val source = FixedSource("full", catalog.values.reversed(), emptyMap())
        compose.setContent {
            val model = androidx.compose.runtime.remember {
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(),
                    com.example.ratewise.rates.RateRepository(source), locale).apply { onStart() }
            }
            RatewiseTheme { CurrencySelectionScreen(model = model) }
        }
        for (field in listOf("First", "Second")) {
            compose.onNodeWithContentDescription("$field, Select currency").performClick()
            val rows = compose.onAllNodes(hasAnyAncestor(isPopup()) and hasClickAction())
                .fetchSemanticsNodes()
            assertEquals(expected, rows.map { it.config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].first() })
            row(expected.first()).assertIsFocused().performKeyInput {
                repeat(expected.lastIndex) { pressKey(androidx.compose.ui.input.key.Key.DirectionDown) }
            }
            row(expected.last()).assertIsFocused().assertIsDisplayed()
            pressBack()
            compose.waitUntilDoesNotExist(isPopup(), timeoutMillis = 5000)
        }
    }
    @Test
    fun offlineStartupAllowsTypingAndRetryUsesLatestInputAndUpdatedCatalog() {
        val source = sampleSource().apply {
            beforeCatalog = { error("offline") }
            values = mapOf("EUR" to "0.8".toBigDecimal())
        }
        var time = java.time.Instant.parse("2026-01-01T23:59:00Z")
        val clock = object : java.time.Clock() {
            override fun instant() = time
            override fun getZone() = java.time.ZoneOffset.UTC
            override fun withZone(zone: java.time.ZoneId) = this
        }
        lateinit var model: ConversionViewModel
        compose.setContent {
            model = androidx.compose.runtime.remember {
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(),
                    com.example.ratewise.rates.RateRepository(source, clock), Locale.US).apply { onStart() }
            }
            RatewiseTheme { CurrencySelectionScreen(model = model) }
        }
        val first = compose.onNode(hasContentDescription("First amount", substring = true))
        val second = compose.onNode(hasContentDescription("Second amount", substring = true))
        first.performTextReplacement("20")
        compose.onNodeWithText("Currencies unavailable").assertIsDisplayed()
        compose.runOnIdle { source.beforeCatalog = {} }
        compose.onNodeWithText("Retry").performClick()
        compose.runOnIdle {
            model.select(Position.First, "USD")
            model.select(Position.Second, "EUR")
        }
        second.assertTextContains("16.00")
        compose.runOnIdle {
            time = time.plusSeconds(60)
            source.beforeQuotes = { error("offline") }
        }
        first.performTextReplacement("10")
        second.assertTextContains("")
        compose.runOnIdle {
            source.beforeQuotes = {}
            source.currencies = listOf(Currency("USD"), Currency("JPY"))
            time = time.plusSeconds(86400)
        }
        compose.onNodeWithText("Retry").performClick()
        first.assertTextContains("10")
        compose.onNodeWithContentDescription("Second, Select currency").performClick()
        row("Japanese Yen (JPY)").assertIsDisplayed()
        row("Euro (EUR)").assertDoesNotExist()
    }
    @Test
    fun longAmountsKeepTheSymbolAtTheTrailingEdgeAndScrollWithoutValidationOnFocus() {
        val direction = mutableStateOf(LayoutDirection.Ltr)
        val scale = mutableStateOf(1f)
        val dark = mutableStateOf(false)
        compose.setContent {
            val model = androidx.compose.runtime.remember {
                val source = sampleSource().apply { values = mapOf("ARS" to 1000.toBigDecimal()) }
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(),
                    com.example.ratewise.rates.RateRepository(source), Locale.US).apply {
                    onStart()
                    select(Position.First, "USD")
                    select(Position.Second, "ARS")
                }
            }
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, scale.value),
                LocalLayoutDirection provides direction.value
            ) {
                RatewiseTheme(darkTheme = dark.value) { CurrencySelectionScreen(Modifier.width(320.dp), model) }
            }
        }
        val amount = compose.onNodeWithContentDescription("First amount, USD")
        val result = compose.onNodeWithContentDescription("Second amount, ARS")
        for (night in listOf(false, true)) for (layout in LayoutDirection.entries) for (font in listOf(1f, 2f)) {
            compose.runOnIdle {
                dark.value = night
                direction.value = layout
                scale.value = font
            }
            amount.performScrollTo().performTextReplacement("1")
            val symbol = compose.onNodeWithText("$", useUnmergedTree = true)
            val edge = symbol.getUnclippedBoundsInRoot()
            val bounds = amount.getUnclippedBoundsInRoot()
            if (layout == LayoutDirection.Ltr) assertTrue("Symbol at right", edge.left > (bounds.left + bounds.right) / 2)
            else assertTrue("Symbol at left", edge.right < (bounds.left + bounds.right) / 2)
            amount.performTextReplacement("999999999999999.00000000")
            assertEquals(edge.left, symbol.getUnclippedBoundsInRoot().left)
            result.performScrollTo().performClick().assertTextContains("999999999999999000.00")
            result.assert(SemanticsMatcher.keyNotDefined(androidx.compose.ui.semantics.SemanticsProperties.Error))
            amount.assertTextContains("999999999999999.00000000")
        }
    }
    @Test
    fun typingAndPasteShowAccessibleLimitsAndRecoverInEitherLocale() {
        val locale = mutableStateOf(Locale.US)
        compose.setContent {
            val model = androidx.compose.runtime.remember(locale.value) {
                val source = sampleSource().apply { values = mapOf("EUR" to "0.8".toBigDecimal()) }
                ConversionViewModel(androidx.lifecycle.SavedStateHandle(),
                    com.example.ratewise.rates.RateRepository(source), locale.value).apply {
                    onStart()
                    select(Position.First, "USD")
                    select(Position.Second, "EUR")
                }
            }
            RatewiseTheme { CurrencySelectionScreen(model = model) }
        }
        for (language in listOf(Locale.US, Locale.GERMANY)) {
            compose.runOnIdle { locale.value = language }
            val separator = if (language == Locale.US) "." else ","
            val valid = "123456789012345${separator}12345678"
            for (field in listOf("First", "Second")) {
                fun amount(label: String) = compose.onNode(hasContentDescription("$label amount", substring = true))
                val input = amount(field)
                val other = amount(if (field == "First") "Second" else "First")
                input.performTextReplacement(valid)
                input.performTextInputSelection(androidx.compose.ui.text.TextRange(valid.length))
                input.performTextInput("0")
                input.assertTextContains(valid + "0").assert(hasError("Use at most 8 fractional digits"))
                other.assertTextContains("")
                input.performTextReplacement("0$valid")
                input.assertTextContains("0$valid").assert(hasError("Use at most 15 integer digits"))
                other.assertTextContains("")
                input.performTextReplacement("10")
                other.assertTextContains(if (field == "First") "8${separator}00" else "12${separator}50")
            }
        }
    }

    private fun hasError(message: String) = SemanticsMatcher.expectValue(
        androidx.compose.ui.semantics.SemanticsProperties.Error, message
    )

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
