package com.householdwallet.wallet.account.repository

import com.householdwallet.wallet.account.entity.Account
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryAccountRepository : AccountRepository {

    private val accounts = ConcurrentHashMap<UUID, Account>()

    override fun save(account: Account): Account {
        accounts[account.id] = account
        return account
    }

    override fun findById(id: UUID): Account? = accounts[id]

    // Scans every Account: a database will need an index on the household id (Phase 2).
    override fun findAllByHouseholdId(householdId: UUID): List<Account> =
        accounts.values
            .filter { it.householdId == householdId }
            .sortedBy { it.openedAt }
}
