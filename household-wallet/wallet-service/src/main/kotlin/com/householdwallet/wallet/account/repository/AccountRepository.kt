package com.householdwallet.wallet.account.repository

import com.householdwallet.wallet.account.entity.Account
import java.util.UUID

interface AccountRepository {
    fun save(account: Account): Account
    fun findById(id: UUID): Account?

    /** The Accounts of [householdId], oldest first. */
    fun findAllByHouseholdId(householdId: UUID): List<Account>
}
