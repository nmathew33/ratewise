package com.example.ratewise

enum class Currency { USD, ARS, EUR }

enum class Role { From, To }

data class CurrencyPair(val from: Currency? = null, val to: Currency? = null) {
    fun isAvailable(role: Role, currency: Currency): Boolean = when (role) {
        Role.From -> currency != to
        Role.To -> currency != from
    }

    fun select(role: Role, currency: Currency): CurrencyPair {
        if (!isAvailable(role, currency)) return this
        return when (role) {
            Role.From -> copy(from = currency)
            Role.To -> copy(to = currency)
        }
    }

    companion object {
        fun restore(fromCode: String?, toCode: String?): CurrencyPair {
            val from = Currency.entries.find { it.name == fromCode }
            val to = Currency.entries.find { it.name == toCode }
            if (from?.name != fromCode || to?.name != toCode) return CurrencyPair()
            if (from == to) return CurrencyPair()
            return CurrencyPair(from, to)
        }
    }
}
