package com.householdwallet.identity.user.mapper

import com.householdwallet.identity.user.dto.CreateUserRequestDto
import com.householdwallet.identity.user.dto.UserResponseDto
import com.householdwallet.identity.user.entity.User
import org.springframework.stereotype.Component
import java.time.Instant

// Converts DTOs ⇄ entities for the service, written by hand: the compiler flags any field left out,
// and nothing crosses between JSON and entity unless it's listed here.
@Component
class UserMapper {

    fun toEntity(request: CreateUserRequestDto, createdAt: Instant): User =
        User.create(email = request.email, displayName = request.displayName, createdAt = createdAt)

    fun toResponseDto(user: User): UserResponseDto =
        UserResponseDto(
            id = user.id,
            email = user.email,
            displayName = user.displayName,
            createdAt = user.createdAt,
        )
}
