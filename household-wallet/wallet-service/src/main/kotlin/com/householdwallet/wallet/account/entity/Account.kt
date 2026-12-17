package com.householdwallet.wallet.account.entity

import com.householdwallet.wallet.account.exception.UnsupportedCurrencyException
import com.householdwallet.wallet.common.newId
import java.math.BigDecimal
import java.time.Instant
import java.util.Currency
import java.util.UUID

/**
 * A store of money in one currency, fixed when it is opened, owned by exactly one Household.
 *
 * Not part of Household: it points to its Household by ID. Money movements will change Accounts all the time and
 * Households rarely, so keeping them apart means a Payment never has to load or lock the whole Household.
 *
 * Money is a BigDecimal, never a Double: binary floating point can't hold 0.10 exactly, so sums drift by fractions
 * of a cent. The scale is the currency's minor-unit digits (EUR 2, JPY 0), so every amount is stored the same way.
 */
data class Account(
    val id: UUID,
    val householdId: UUID,
    val name: String,
    val currency: Currency,
    val balance: BigDecimal,
    val openedAt: Instant,
) {
    init {
        // Can come from the API, so it gets its own exception and becomes a 422.
        // Units like gold (XAU) or "no currency" (XXX) have no minor units, so money can't be counted in them.
        if (currency.defaultFractionDigits < 0) throw UnsupportedCurrencyException(currency)

        // Can't come from the API (only Money movements change a Balance), so breaking these is a bug: plain require.
        require(balance.signum() >= 0) { "A Balance never goes below zero" }
        require(balance.scale() == currency.defaultFractionDigits) {
            "A $currency Balance has ${currency.defaultFractionDigits} decimal places, got $balance"
        }
    }

    companion object {
        /** A new Account starts empty; only Money movements change its Balance. */
        fun open(householdId: UUID, name: String, currency: Currency, openedAt: Instant) = Account(
            id = newId(),
            householdId = householdId,
            name = name,
            currency = currency,
            balance = BigDecimal.ZERO.setScale(currency.defaultFractionDigits),
            openedAt = openedAt,
        )
    }
}
