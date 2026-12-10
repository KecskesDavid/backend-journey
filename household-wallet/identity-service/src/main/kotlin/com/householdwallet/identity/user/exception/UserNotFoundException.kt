package com.householdwallet.identity.user.exception

import com.householdwallet.identity.common.exception.NotFoundException
import java.util.UUID

class UserNotFoundException(id: UUID) : NotFoundException("User $id does not exist")
