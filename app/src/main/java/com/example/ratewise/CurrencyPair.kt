package com.example.ratewise

enum class Currency { USD, ARS, EUR }

enum class Position { First, Second }

data class CurrencyPair(val first: Currency? = null, val second: Currency? = null) {
    fun isAvailable(position: Position, currency: Currency): Boolean = when (position) {
        Position.First -> currency != second
        Position.Second -> currency != first
    }

    fun select(position: Position, currency: Currency): CurrencyPair {
        if (!isAvailable(position, currency)) return this
        return when (position) {
            Position.First -> copy(first = currency)
            Position.Second -> copy(second = currency)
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
