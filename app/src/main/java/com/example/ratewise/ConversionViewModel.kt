package com.example.ratewise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ratewise.rates.Currency
import com.example.ratewise.rates.RateRepository
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditorState(
    val conversion: Conversion = Conversion(),
    val currencies: Map<String, Currency> = emptyMap()
)

class ConversionViewModel(
    private val saved: SavedStateHandle,
    private val repository: RateRepository,
    private val locale: Locale
) : ViewModel() {
    private val current = MutableStateFlow(EditorState())
    val state = current.asStateFlow()

    private var revision = 0L
    private val conversion get() = current.value.conversion

    init {
        val snapshot = saved.get<ArrayList<String>>("editor")
        if (snapshot != null) {
            val position = Position.entries.find { it.name == snapshot[2] }
            current.value = EditorState(Conversion(edited = position, text = snapshot[3]))
        }
        viewModelScope.launch {
            val catalog = repository.catalog()
            current.value = current.value.copy(currencies = catalog)
            if (snapshot != null) {
                val pair = CurrencyPair.restore(
                    snapshot[0].ifEmpty { null }, snapshot[1].ifEmpty { null }, catalog.keys
                )
                update(conversion.copy(pair = pair))
            }
        }
    }

    fun edit(position: Position, text: String) {
        update(conversion.copy(edited = position, text = text))
    }

    fun select(position: Position, code: String) {
        if (code !in current.value.currencies) return
        update(conversion.copy(pair = conversion.pair.select(position, code), open = null))
    }

    fun open(position: Position?) {
        current.value = current.value.copy(conversion = conversion.copy(open = position))
    }

    private fun update(edit: Conversion) {
        val request = ++revision
        saved["editor"] = arrayListOf(
            edit.pair.first.orEmpty(), edit.pair.second.orEmpty(), edit.edited?.name.orEmpty(), edit.text
        )
        val pending = edit.calculate(locale, emptyMap()) { 2 }
        current.value = current.value.copy(conversion = pending)
        if (pending.status != Status.Loading) return
        viewModelScope.launch {
            val rates = repository.rates(setOfNotNull(edit.pair.first, edit.pair.second))
            if (request != revision || edit.pair != conversion.pair) return@launch
            val calculated = edit.calculate(locale, rates) { 2 }
            val result = if (calculated.status == Status.Loading) calculated.copy(status = Status.Unavailable) else calculated
            current.value = current.value.copy(conversion = result.copy(open = conversion.open))
        }
    }
}
