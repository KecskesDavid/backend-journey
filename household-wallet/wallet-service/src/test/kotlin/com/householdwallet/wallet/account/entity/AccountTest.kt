package com.householdwallet.wallet.account.entity

import com.householdwallet.wallet.account.exception.UnsupportedCurrencyException
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.Currency
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AccountTest {

    private val householdId = UUID.randomUUID()
    private val openedAt = Instant.parse("2026-12-14T10:00:00Z")

    @Test
    fun `a new Account starts at zero with the currency's decimal places`() {
        val euros = Account.open(householdId, "Groceries", Currency.getInstance("EUR"), openedAt)
        val yen = Account.open(householdId, "Trip", Currency.getInstance("JPY"), openedAt)

        assertEquals("0.00", euros.balance.toPlainString())
        assertEquals("0", yen.balance.toPlainString())
    }

    @Test
    fun `a currency that isn't money is rejected`() {
        assertFailsWith<UnsupportedCurrencyException> {
            Account.open(householdId, "Gold", Currency.getInstance("XAU"), openedAt)
        }
    }
}
