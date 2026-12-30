package com.example.ratewise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ratewise.rates.Currency
import com.example.ratewise.rates.RateRepository
import java.util.Locale
import com.example.ratewise.rates.digits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditorState(
    val conversion: Conversion = Conversion(),
    val currencies: Map<String, Currency> = emptyMap(),
    val loadingCatalog: Boolean = false
)

class ConversionViewModel(
    private val saved: SavedStateHandle,
    private var repository: RateRepository,
    private val locale: Locale
) : ViewModel() {
    private val current = MutableStateFlow(EditorState())
    val state = current.asStateFlow()

    private var revision = 0L
    private val conversion get() = current.value.conversion

    private val snapshot = saved.get<ArrayList<String>>("editor")
    private var restored = snapshot?.let { CurrencyPair(it[0].ifEmpty { null }, it[1].ifEmpty { null }) }

    init {
        if (snapshot != null) {
            val position = Position.entries.find { it.name == snapshot[2] }
            current.value = EditorState(Conversion(edited = position, text = snapshot[3]))
        }
        retry()
    }

    fun replaceRepository(next: RateRepository) {
        repository = next
        current.value = EditorState(conversion.copy(open = null, result = "", status = Status.Incomplete))
        retry()
    }

    fun retry() {
        if (current.value.loadingCatalog) return
        revision++
        current.value = current.value.copy(loadingCatalog = true, conversion = conversion.copy(result = ""))
        viewModelScope.launch {
            val owner = repository
            val catalog = owner.catalog()
            if (owner !== repository) return@launch
            current.value = current.value.copy(currencies = catalog, loadingCatalog = false)
            if (catalog.isEmpty()) return@launch
            val pair = restored?.let { CurrencyPair.restore(it.first, it.second, catalog.keys) }
                ?: CurrencyPair(conversion.pair.first?.takeIf { it in catalog },
                    conversion.pair.second?.takeIf { it in catalog })
            restored = null
            update(conversion.copy(pair = pair), refresh = false)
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

    private fun update(edit: Conversion, refresh: Boolean = true) {
        val request = ++revision
        val codes = restored ?: edit.pair
        saved["editor"] = arrayListOf(
            codes.first.orEmpty(), codes.second.orEmpty(), edit.edited?.name.orEmpty(), edit.text
        )
        val pending = edit.calculate(locale, emptyMap()) { 2 }
        current.value = current.value.copy(conversion = pending)
        if (current.value.loadingCatalog) return
        if (refresh && current.value.currencies.isNotEmpty() && !repository.catalogIsCurrent()) {
            retry()
            return
        }
        if (pending.status != Status.Loading) return
        viewModelScope.launch {
            val rates = repository.rates(setOfNotNull(edit.pair.first, edit.pair.second))
            if (request != revision || edit.pair != conversion.pair) return@launch
            val calculated = edit.calculate(locale, rates) { current.value.currencies.getValue(it).digits() }
            val result = if (calculated.status == Status.Loading) calculated.copy(status = Status.Unavailable) else calculated
            current.value = current.value.copy(conversion = result.copy(open = conversion.open))
        }
    }
}
