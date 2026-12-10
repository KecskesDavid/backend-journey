package com.householdwallet.identity.user.service

import com.householdwallet.identity.user.dto.CreateUserRequestDto
import com.householdwallet.identity.user.dto.UserResponseDto
import com.householdwallet.identity.user.exception.UserNotFoundException
import com.householdwallet.identity.user.mapper.UserMapper
import com.householdwallet.identity.user.repository.UserRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.util.UUID

// The logic for each User operation. It takes and returns DTOs and works with entities in between.
// When something is wrong it throws; GlobalExceptionHandler turns that into the HTTP response.
@Service
class UserService(
    private val userRepository: UserRepository,
    private val userMapper: UserMapper,
    private val clock: Clock,
) {

    fun create(request: CreateUserRequestDto): UserResponseDto {
        val user = userMapper.toEntity(request, createdAt = clock.instant())
        return userMapper.toResponseDto(userRepository.save(user))
    }

    fun get(id: UUID): UserResponseDto {
        val user = userRepository.findById(id) ?: throw UserNotFoundException(id)
        return userMapper.toResponseDto(user)
    }
}
