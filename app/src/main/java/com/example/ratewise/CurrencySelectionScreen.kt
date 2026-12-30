package com.example.ratewise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import java.text.Collator
import java.util.Locale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.ratewise.ui.components.Choice
import com.example.ratewise.ui.components.CurrencyAmountField
import com.example.ratewise.ui.theme.RatewiseTheme

@Composable
fun CurrencySelectionScreen(modifier: Modifier = Modifier) {
    var pair by rememberSaveable(stateSaver = pairSaver) { mutableStateOf(CurrencyPair()) }
    var openPosition by remember { mutableStateOf<Position?>(null) }
    val dimensions = RatewiseTheme.dimensions
    val choices = currencyNames.map { (code, name) -> Choice(code, stringResource(name), code) }
    val locale = Locale.getDefault()
    val sorted = remember(choices, locale) { sortedChoices(choices, locale) }
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(dimensions.pageInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
    ) {
        for (position in Position.entries) {
            val selected = if (position == Position.First) pair.first else pair.second
            var amount by remember { mutableStateOf("") }
            CurrencyAmountField(
                label = stringResource(if (position == Position.First) R.string.first_currency else R.string.second_currency),
                choices = sorted.map { it.copy(available = pair.isAvailable(position, it.id)) },
                selectedId = selected,
                symbol = selected?.let { java.util.Currency.getInstance(it).symbol },
                amount = amount,
                onEdit = { amount = it },
                expanded = openPosition == position,
                onOpen = { openPosition = position },
                onDismiss = { openPosition = null },
                onSelect = { code ->
                    pair = pair.select(position, code)
                    openPosition = null
                }
            )
        }
    }
}

private val currencyNames = mapOf(
    "USD" to R.string.usd,
    "ARS" to R.string.ars,
    "EUR" to R.string.eur
)

private val pairSaver = listSaver<CurrencyPair, String?>(
    save = { listOf(it.first, it.second) },
    restore = { CurrencyPair.restore(it[0], it[1], currencyNames.keys) }
)

internal fun sortedChoices(choices: List<Choice>, locale: Locale): List<Choice> {
    val collator = Collator.getInstance(locale)
    return choices.sortedWith(compareBy<Choice, String>(collator) { it.name }.thenBy { it.id })
}
