package com.householdwallet.wallet.household.exception

import com.householdwallet.wallet.common.exception.RuleViolationException
import java.util.UUID

/** A User has one place in a Household, so they can't be listed twice. */
class DuplicateMemberException(userId: UUID) :
    RuleViolationException("User $userId is listed more than once in the Household")
