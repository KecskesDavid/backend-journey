package com.householdwallet.wallet.household.exception

import com.householdwallet.wallet.common.exception.NotFoundException
import java.util.UUID

class HouseholdNotFoundException(id: UUID) : NotFoundException("Household $id does not exist")
