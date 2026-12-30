package com.example.ratewise.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ratewise.R
import com.example.ratewise.ui.components.Choice
import com.example.ratewise.ui.components.ChoiceListContent
import com.example.ratewise.ui.components.ChoiceRow
import com.example.ratewise.ui.components.LabeledSelector
import com.example.ratewise.ui.components.SelectorButton
import com.example.ratewise.ui.theme.Dimensions
import com.example.ratewise.ui.theme.RatewiseTheme

@Preview(group = "Spacing", name = "Light", widthDp = 320)
@Composable
private fun LightSpacing() = SpacingExamples(darkTheme = false)

@Preview(group = "Spacing", name = "Dark", widthDp = 320)
@Composable
private fun DarkSpacing() = SpacingExamples(darkTheme = true)

@Composable
private fun SpacingExamples(darkTheme: Boolean) {
    RatewiseTheme(darkTheme = darkTheme) {
        val dimensions = RatewiseTheme.dimensions
        Column(
            Modifier.background(MaterialTheme.colorScheme.background).padding(dimensions.pageInset),
            verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
        ) {
            ValueAndAction()
            RatewiseTheme(darkTheme = darkTheme, dimensions = dimensions.copy(controlInset = 20.dp)) {
                ValueAndAction()
            }
        }
    }
}

@Composable
private fun ValueAndAction() {
    val dimensions = RatewiseTheme.dimensions
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    Column(
        Modifier.background(colors.surface).padding(horizontal = dimensions.controlInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.labelGap)
    ) {
        Text("From", style = type.labelMedium, color = colors.onSurfaceVariant)
        Text("US Dollar", style = type.bodyLarge, color = colors.onSurface)
    }
    OutlinedButton(onClick = {}, contentPadding = PaddingValues(horizontal = dimensions.controlInset)) {
        Text("Select currency", style = type.bodySmall, color = colors.onSurface)
    }
}

private val dollar = Choice("USD", "US Dollar", "USD")
private val peso = Choice("ARS", "Argentine Peso", "ARS")
private val euro = Choice("EUR", "Euro", "EUR")
private val currencies = listOf(dollar, peso, euro)

@Preview(name = "Light", group = "Selectors", widthDp = 320)
@Preview(name = "Dark", group = "Selectors", widthDp = 320, uiMode = Configuration.UI_MODE_NIGHT_YES)
private annotation class SelectorThemes

@Preview(name = "Light", group = "Choices", widthDp = 320)
@Preview(name = "Dark", group = "Choices", widthDp = 320, uiMode = Configuration.UI_MODE_NIGHT_YES)
private annotation class ChoiceThemes

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    RatewiseTheme {
        val dimensions = RatewiseTheme.dimensions
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(dimensions.pageInset),
            verticalArrangement = Arrangement.spacedBy(dimensions.groupGap),
            content = content
        )
    }
}

@Composable
private fun Pressed(): MutableInteractionSource {
    val source = remember { MutableInteractionSource() }
    LaunchedEffect(source) { source.emit(PressInteraction.Press(Offset.Zero)) }
    return source
}

@Composable
private fun Focused(): Modifier {
    val requester = remember { FocusRequester() }
    LaunchedEffect(requester) { requester.requestFocus() }
    return Modifier.focusRequester(requester)
}

@SelectorThemes
@Composable
private fun EmptyPopulatedAndExpanded() = Page {
    val prompt = stringResource(R.string.select_currency)
    SelectorButton("To", prompt, null, expanded = false, onOpen = {})
    SelectorButton("To", prompt, euro, expanded = false, onOpen = {})
    SelectorButton("To", prompt, euro, expanded = true, onOpen = {})
}

@SelectorThemes
@Composable
private fun FocusedAndPressedSelectors() = Page {
    val prompt = stringResource(R.string.select_currency)
    SelectorButton("From", prompt, dollar, false, {}, modifier = Focused())
    SelectorButton("To", prompt, null, false, {}, interactionSource = Pressed())
}

@ChoiceThemes
@Composable
private fun AvailablePressedAndFocusedRows() = Page {
    ChoiceRow(peso, selected = false, onSelect = {})
    ChoiceRow(euro, selected = false, onSelect = {}, interactionSource = Pressed())
    ChoiceRow(dollar, selected = false, onSelect = {}, modifier = Focused())
}

@ChoiceThemes
@Composable
private fun SelectedAndUnavailableRows() = Page {
    ChoiceRow(euro, selected = true, onSelect = {})
    ChoiceRow(dollar.copy(available = false), selected = false, onSelect = {})
    ChoiceRow(peso, selected = true, onSelect = {}, modifier = Focused())
}

@Composable
private fun Menu(choices: List<Choice>, selectedId: String?) {
    val dimensions = RatewiseTheme.dimensions
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(dimensions.controlRadius),
        shadowElevation = dimensions.menuElevation
    ) {
        Column(Modifier.fillMaxWidth()) {
            ChoiceListContent(choices, selectedId, expanded = true, onSelect = {})
        }
    }
}

@ChoiceThemes
@Composable
private fun EmptyList() = Page { Menu(emptyList(), null) }

@ChoiceThemes
@Composable
private fun DisabledList() = Page { Menu(listOf(dollar.copy(available = false)), null) }

@ChoiceThemes
@Composable
private fun SelectedList() = Page { Menu(currencies, "EUR") }

@Preview(name = "Light · LTR · 1×", group = "Layout", widthDp = 320,
    locale = "es", fontScale = 1f, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Light · LTR · 2×", group = "Layout", widthDp = 320,
    locale = "es", fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Light · RTL · 1×", group = "Layout", widthDp = 320,
    locale = "ar", fontScale = 1f, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Light · RTL · 2×", group = "Layout", widthDp = 320,
    locale = "ar", fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark · LTR · 1×", group = "Layout", widthDp = 320,
    locale = "es", fontScale = 1f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Dark · LTR · 2×", group = "Layout", widthDp = 320,
    locale = "es", fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Dark · RTL · 1×", group = "Layout", widthDp = 320,
    locale = "ar", fontScale = 1f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Dark · RTL · 2×", group = "Layout", widthDp = 320,
    locale = "ar", fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TranslatedName() = Page {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val name = if (rtl) "دولار الولايات المتحدة الأمريكية" else "Dólar de los Estados Unidos de América"
    val choice = dollar.copy(name = name)
    SelectorButton("From", stringResource(R.string.select_currency), choice, false, {})
    ChoiceRow(choice, selected = true, onSelect = {})
}

internal data class PairExample(
    val name: String,
    val from: Choice?,
    val to: Choice?,
    val toOpen: Boolean = false,
    val inset: Dp = Dimensions().controlInset
)

internal class PairExamples : PreviewParameterProvider<PairExample> {
    override val values = sequenceOf(
        PairExample("Empty pair", null, null),
        PairExample("USD with To open", dollar, null, toOpen = true),
        PairExample("USD to ARS", dollar, peso),
        PairExample("Reversed roles", peso, dollar),
        PairExample("20 dp inset", dollar, euro, toOpen = true, inset = 20.dp),
        PairExample("SC-005 · USD to EUR", dollar, euro, toOpen = true)
    )

    override fun getDisplayName(index: Int) = values.elementAt(index).name
}

@Preview(name = "Light", group = "Pairs", widthDp = 320)
@Preview(name = "Dark", group = "Pairs", widthDp = 320, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun CurrencyPairExample(@PreviewParameter(PairExamples::class) example: PairExample) = Page {
    val prompt = stringResource(R.string.select_currency)
    val dimensions = RatewiseTheme.dimensions.copy(controlInset = example.inset)
    RatewiseTheme(dimensions = dimensions) {
        LabeledSelector("From", prompt, currencies, example.from?.id, false, {}, {}, {})
        SelectorButton("To", prompt, example.to, example.toOpen, {})
        if (example.toOpen) {
            val choices = currencies.map { it.copy(available = it.id != example.from?.id) }
            Menu(choices, example.to?.id)
        }
    }
}
