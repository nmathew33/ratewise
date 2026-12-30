package com.example.ratewise

enum class Currency { USD, ARS, EUR }

enum class Role { From, To }

data class CurrencyPair(val first: Currency? = null, val second: Currency? = null) {
    fun isAvailable(position: Role, currency: Currency): Boolean = when (position) {
        Role.From -> currency != second
        Role.To -> currency != first
    }

    fun select(position: Role, currency: Currency): CurrencyPair {
        if (!isAvailable(position, currency)) return this
        return when (position) {
            Role.From -> copy(first = currency)
            Role.To -> copy(second = currency)
        }
    }

    companion object {
        fun restore(firstCode: String?, secondCode: String?): CurrencyPair {
            val first = Currency.entries.find { it.name == firstCode }
            val second = Currency.entries.find { it.name == secondCode }
            if (first?.name != firstCode || second?.name != secondCode) return CurrencyPair()
            if (first == second) return CurrencyPair()
            return CurrencyPair(first, second)
        }
    }
}
