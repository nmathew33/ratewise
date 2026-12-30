package com.example.ratewise

enum class Position { First, Second }

data class CurrencyPair(val first: String? = null, val second: String? = null) {
    fun isAvailable(position: Position, currency: String): Boolean = when (position) {
        Position.First -> currency != second
        Position.Second -> currency != first
    }

    fun select(position: Position, currency: String): CurrencyPair {
        if (!isAvailable(position, currency)) return this
        return when (position) {
            Position.First -> copy(first = currency)
            Position.Second -> copy(second = currency)
        }
    }

    companion object {
        fun restore(first: String?, second: String?, catalog: Set<String>): CurrencyPair {
            if (first != null && first !in catalog) return CurrencyPair()
            if (second != null && second !in catalog) return CurrencyPair()
            if (first == second) return CurrencyPair()
            return CurrencyPair(first, second)
        }
    }
}
