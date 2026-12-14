package com.householdwallet.wallet.account.exception

import com.householdwallet.wallet.common.exception.NotFoundException
import java.util.UUID

class AccountNotFoundException(id: UUID) : NotFoundException("Account $id does not exist")
