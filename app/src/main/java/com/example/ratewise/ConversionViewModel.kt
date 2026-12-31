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
    val loadingCatalog: Boolean = false,
    val needsRetry: Boolean = false
)

class ConversionViewModel(
    private val saved: SavedStateHandle,
    private var repository: RateRepository,
    private val locale: Locale
) : ViewModel() {
    private val current = MutableStateFlow(EditorState())
    val state = current.asStateFlow()

    private var started = false
    private var rates = emptyMap<String, java.math.BigDecimal>()
    private val conversion get() = current.value.conversion

    private val snapshot = saved.get<ArrayList<String>>("editor")
    private var restored = snapshot?.let { CurrencyPair(it[0].ifEmpty { null }, it[1].ifEmpty { null }) }

    init {
        if (snapshot != null) {
            val position = Position.entries.find { it.name == snapshot[2] }
            current.value = EditorState(Conversion(edited = position, text = snapshot[3]))
        }
    }

    fun replaceRepository(next: RateRepository) {
        repository = next
        current.value = EditorState(conversion.copy(open = null, result = "", status = Status.Incomplete))
        retry()
    }

    fun onStart() {
        if (started) return
        started = true
        retry()
    }

    fun onBackground() {
        started = false
    }

    fun retry() {
        if (current.value.loadingCatalog) return
        val owner = repository
        rates = emptyMap()
        current.value = current.value.copy(
            loadingCatalog = true,
            conversion = conversion.calculate(locale, rates) { 2 }
        )
        viewModelScope.launch {
            val data = owner.refresh { cached ->
                if (owner === repository) {
                    val pair = restored?.let { CurrencyPair.restore(it.first, it.second, cached.keys) }
                        ?: conversion.pair
                    current.value = current.value.copy(currencies = cached, conversion = conversion.copy(pair = pair))
                }
            }
            if (owner !== repository) return@launch
            val catalog = data.currencies
            rates = data.rates + ("USD" to java.math.BigDecimal.ONE)
            current.value = current.value.copy(
                currencies = catalog, loadingCatalog = false, needsRetry = data.fetchedAt == null
            )
            if (catalog.isEmpty()) {
                update(conversion, refresh = false)
                return@launch
            }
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
        restored = null
        update(conversion.copy(pair = conversion.pair.select(position, code), open = null))
    }

    fun open(position: Position?) {
        current.value = current.value.copy(conversion = conversion.copy(open = position))
    }

    private fun update(edit: Conversion, refresh: Boolean = true) {
        val codes = restored ?: edit.pair
        saved["editor"] = arrayListOf(
            codes.first.orEmpty(), codes.second.orEmpty(), edit.edited?.name.orEmpty(), edit.text
        )
        if (refresh && started && !current.value.loadingCatalog && !repository.catalogIsCurrent()) {
            current.value = current.value.copy(conversion = edit.copy(result = ""))
            retry()
            return
        }
        val calculated = edit.calculate(locale, rates) { current.value.currencies.getValue(it).digits() }
        val result = if (calculated.status == Status.Loading && !current.value.loadingCatalog) {
            calculated.copy(status = Status.Unavailable)
        } else calculated
        current.value = current.value.copy(conversion = result)
    }
}
