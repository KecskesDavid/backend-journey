package com.householdwallet.identity.user.repository

import com.householdwallet.identity.user.entity.User
import com.householdwallet.identity.user.exception.EmailAlreadyUsedException
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryUserRepository : UserRepository {

    // A singleton shared by every request thread at once, so the maps must be thread-safe.
    private val users = ConcurrentHashMap<UUID, User>()
    private val idsByEmail = ConcurrentHashMap<String, UUID>()

    override fun save(user: User): User {
        // putIfAbsent claims the email atomically, so two sign-ups with the same email at the same moment
        // can't both succeed. A database does the same with a unique constraint (Phase 3).
        val owner = idsByEmail.putIfAbsent(user.email, user.id)
        if (owner != null && owner != user.id) throw EmailAlreadyUsedException(user.email)
        users[user.id] = user
        return user
    }

    override fun findById(id: UUID): User? = users[id]
}
