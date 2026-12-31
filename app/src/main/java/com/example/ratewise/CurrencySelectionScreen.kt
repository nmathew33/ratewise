package com.example.ratewise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.imePadding
import com.example.ratewise.rates.localized
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ratewise.rates.Currency
import com.example.ratewise.rates.FixedSource
import com.example.ratewise.rates.RateRepository
import com.example.ratewise.ui.components.Choice
import com.example.ratewise.ui.components.CurrencyAmountField
import com.example.ratewise.ui.theme.RatewiseTheme
import java.text.Collator
import java.util.Locale

internal fun sampleSource() = FixedSource(
    "sample", listOf(Currency("USD", "US Dollar"), Currency("ARS", "Argentine Peso"), Currency("EUR", "Euro")),
    emptyMap()
)

@Composable
fun CurrencySelectionScreen(
    modifier: Modifier = Modifier,
    model: ConversionViewModel = remember {
        ConversionViewModel(SavedStateHandle(), RateRepository(sampleSource()), Locale.getDefault()).apply { onStart() }
    }
) {
    DisposableEffect(model) { onDispose { model.open(null) } }
    val state by model.state.collectAsStateWithLifecycle()
    val edit = state.conversion
    val validation = when (edit.error) {
        InputError.Invalid -> stringResource(R.string.invalid_amount)
        InputError.IntegerLimit -> stringResource(R.string.integer_limit)
        InputError.FractionLimit -> stringResource(R.string.fraction_limit)
        null -> null
    }
    val dimensions = RatewiseTheme.dimensions
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val localized = remember(state.currencies, locale) {
        state.currencies.mapValues { it.value.localized(locale) }
    }
    val sorted = remember(localized, locale) {
        sortedChoices(localized.values.map { Choice(it.code, it.name, it.code) }, locale)
    }
    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(dimensions.pageInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
    ) {
        for (position in Position.entries) {
            val selected = if (position == Position.First) edit.pair.first else edit.pair.second
            val choices = remember(sorted, edit.pair, position) {
                sorted.map { it.copy(available = edit.pair.isAvailable(position, it.id)) }
            }
            CurrencyAmountField(
                label = stringResource(if (position == Position.First) R.string.first_currency else R.string.second_currency),
                choices = choices,
                selectedId = selected,
                symbol = localized[selected]?.symbol,
                amount = edit.display(position),
                validation = if (edit.edited == position) validation else null,
                onEdit = { model.edit(position, it) },
                expanded = edit.open == position,
                onOpen = { model.open(position) },
                onDismiss = { model.open(null) },
                onSelect = { model.select(position, it) }
            )
            if (validation != null && edit.edited == position) {
                Text(validation, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error)
            }
        }
        val announcement = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        when {
            state.loadingCatalog || edit.status == Status.Loading ->
                Text(stringResource(R.string.loading_rates), announcement)
            state.needsRetry || state.currencies.isEmpty() || edit.status == Status.Unavailable -> {
                val message = when {
                    state.currencies.isEmpty() -> R.string.currencies_unavailable
                    edit.status == Status.Unavailable -> R.string.rates_unavailable
                    else -> R.string.some_rates_unavailable
                }
                Text(stringResource(message), announcement)
                Button(onClick = model::retry) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}

internal fun sortedChoices(choices: List<Choice>, locale: Locale): List<Choice> {
    val collator = Collator.getInstance(locale)
    return choices.sortedWith(compareBy<Choice, String>(collator) { it.name }.thenBy { it.id })
}
