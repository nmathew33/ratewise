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
    var openRole by remember { mutableStateOf<Role?>(null) }
    val dimensions = RatewiseTheme.dimensions
    Column(
        modifier.padding(dimensions.pageInset),
        verticalArrangement = Arrangement.spacedBy(dimensions.groupGap)
    ) {
        for (role in Role.entries) {
            LabeledSelector(
                label = stringResource(if (role == Role.From) R.string.currency_from else R.string.currency_to),
                prompt = stringResource(R.string.select_currency),
                choices = Currency.entries.map { currency ->
                    Choice(
                        id = currency.name,
                        name = currency.displayName(),
                        code = currency.name,
                        available = pair.isAvailable(role, currency)
                    )
                },
                selectedId = (if (role == Role.From) pair.from else pair.to)?.name,
                expanded = openRole == role,
                onOpen = { openRole = role },
                onDismiss = { openRole = null },
                onSelect = { code ->
                    pair = pair.select(role, Currency.valueOf(code))
                    openRole = null
                }
            )
        }
    }
}

@Composable
private fun Currency.displayName() = stringResource(
    when (this) {
        Currency.USD -> R.string.usd
        Currency.ARS -> R.string.ars
        Currency.EUR -> R.string.eur
    }
)

private val pairSaver = listSaver<CurrencyPair, String?>(
    save = { listOf(it.from?.name, it.to?.name) },
    restore = { CurrencyPair.restore(it[0], it[1]) }
)
