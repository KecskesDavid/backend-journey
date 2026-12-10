package com.householdwallet.identity.user.repository

import com.householdwallet.identity.user.entity.User
import java.util.UUID

interface UserRepository {
    /** Throws EmailAlreadyUsedException when another User already has this email. */
    fun save(user: User): User
    fun findById(id: UUID): User?
}
