package com.householdwallet.identity.user.exception

import com.householdwallet.identity.common.exception.ConflictException

/** One email belongs to one User. */
class EmailAlreadyUsedException(email: String) : ConflictException("A User with email $email already exists")
