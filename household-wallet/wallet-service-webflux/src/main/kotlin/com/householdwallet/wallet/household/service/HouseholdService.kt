package com.householdwallet.wallet.household.service

import com.householdwallet.wallet.household.dto.CreateHouseholdRequestDto
import com.householdwallet.wallet.household.dto.HouseholdResponseDto
import com.householdwallet.wallet.household.exception.HouseholdNotFoundException
import com.householdwallet.wallet.household.mapper.HouseholdMapper
import com.householdwallet.wallet.household.repository.HouseholdRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import java.time.Clock
import java.util.UUID

// The logic for each Household operation. It takes and returns DTOs and works with entities in between,
// mapping inside the service so that, once a database arrives, it happens while the database transaction
// is still open. When something is wrong it throws; GlobalExceptionHandler turns that into the HTTP response.
// One result is a suspend function, many are a Flow: the same shape as the repository below.
@Service
class HouseholdService(
    private val householdRepository: HouseholdRepository,
    private val householdMapper: HouseholdMapper,
    private val clock: Clock,
) {

    suspend fun create(request: CreateHouseholdRequestDto, ownerUserId: UUID): HouseholdResponseDto {
        val household = householdMapper.toEntity(request, ownerUserId = ownerUserId, createdAt = clock.instant())
        return householdMapper.toResponseDto(householdRepository.save(household))
    }

    suspend fun get(id: UUID): HouseholdResponseDto {
        val household = householdRepository.findById(id) ?: throw HouseholdNotFoundException(id)
        return householdMapper.toResponseDto(household)
    }

    /** Only the Households the User belongs to, never every Household in the system. */
    fun listForMember(userId: UUID): Flow<HouseholdResponseDto> =
        householdRepository.findAllByMemberUserId(userId).map(householdMapper::toResponseDto)
}
