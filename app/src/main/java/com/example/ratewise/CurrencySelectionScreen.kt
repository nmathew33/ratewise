package com.example.ratewise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.ratewise.ui.components.Choice
import com.example.ratewise.ui.components.LabeledSelector
import com.example.ratewise.ui.theme.RatewiseTheme

@Composable
fun CurrencySelectionScreen(modifier: Modifier = Modifier) {
    var pair by rememberSaveable(stateSaver = pairSaver) { mutableStateOf(CurrencyPair()) }
    var openPosition by remember { mutableStateOf<Position?>(null) }
    val dimensions = RatewiseTheme.dimensions
    Column(
        modifier.padding(dimensions.pageInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
    ) {
        for (position in Position.entries) {
            LabeledSelector(
                label = stringResource(if (position == Position.First) R.string.currency_from else R.string.currency_to),
                prompt = stringResource(R.string.select_currency),
                choices = currencyNames.map { (currency, name) ->
                    Choice(
                        id = currency,
                        name = stringResource(name),
                        code = currency,
                        available = pair.isAvailable(position, currency)
                    )
                },
                selectedId = (if (position == Position.First) pair.first else pair.second),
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
