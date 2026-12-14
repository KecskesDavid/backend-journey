package com.householdwallet.wallet.account.service

import com.householdwallet.wallet.account.dto.AccountResponseDto
import com.householdwallet.wallet.account.dto.OpenAccountRequestDto
import com.householdwallet.wallet.account.exception.AccountNotFoundException
import com.householdwallet.wallet.account.mapper.AccountMapper
import com.householdwallet.wallet.account.repository.AccountRepository
import com.householdwallet.wallet.household.exception.HouseholdNotFoundException
import com.householdwallet.wallet.household.repository.HouseholdRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.util.UUID

// Who may open or see an Account (Owners open, every Member sees) is checked once callers are real Users: Phase 5.
@Service
class AccountService(
    private val accountRepository: AccountRepository,
    private val householdRepository: HouseholdRepository,
    private val accountMapper: AccountMapper,
    private val clock: Clock,
) {

    fun open(householdId: UUID, request: OpenAccountRequestDto): AccountResponseDto {
        requireHouseholdExists(householdId)
        val account = accountMapper.toEntity(request, householdId = householdId, openedAt = clock.instant())
        return accountMapper.toResponseDto(accountRepository.save(account))
    }

    fun get(id: UUID): AccountResponseDto {
        val account = accountRepository.findById(id) ?: throw AccountNotFoundException(id)
        return accountMapper.toResponseDto(account)
    }

    /** An unknown Household is a 404, not an empty list, so a typo in the id doesn't look like "no Accounts". */
    fun listForHousehold(householdId: UUID): List<AccountResponseDto> {
        requireHouseholdExists(householdId)
        return accountRepository.findAllByHouseholdId(householdId).map(accountMapper::toResponseDto)
    }

    private fun requireHouseholdExists(householdId: UUID) {
        if (!householdRepository.existsById(householdId)) throw HouseholdNotFoundException(householdId)
    }
}
