package com.householdwallet.wallet.account.mapper

import com.householdwallet.wallet.account.dto.AccountResponseDto
import com.householdwallet.wallet.account.dto.OpenAccountRequestDto
import com.householdwallet.wallet.account.entity.Account
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class AccountMapper {

    /** The Household comes from the URL, never from the JSON. */
    fun toEntity(request: OpenAccountRequestDto, householdId: UUID, openedAt: Instant): Account =
        Account.open(householdId = householdId, name = request.name, currency = request.currency, openedAt = openedAt)

    fun toResponseDto(account: Account): AccountResponseDto =
        AccountResponseDto(
            id = account.id,
            householdId = account.householdId,
            name = account.name,
            currency = account.currency,
            // toPlainString, not toString: toString can switch to exponent form ("0E-8") for some values.
            balance = account.balance.toPlainString(),
            openedAt = account.openedAt,
        )
}
