package com.householdwallet.wallet.household.mapper

import com.householdwallet.wallet.household.dto.CreateHouseholdRequestDto
import com.householdwallet.wallet.household.dto.HouseholdResponseDto
import com.householdwallet.wallet.household.dto.MemberResponseDto
import com.householdwallet.wallet.household.dto.NewMemberRequestDto
import com.householdwallet.wallet.household.entity.Household
import com.householdwallet.wallet.household.entity.Member
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

// Converts DTOs ⇄ entities for the service. A bean, as in most Spring codebases (MapStruct generates the same),
// so the service gets it injected. Written by hand: the targets have no default values, so the compiler flags
// any field left out, and nothing crosses between JSON and entity unless it's listed here.
@Component
class HouseholdMapper {

    /** The owner comes from the caller, never from the JSON. */
    fun toEntity(request: CreateHouseholdRequestDto, ownerUserId: UUID, createdAt: Instant): Household =
        Household.create(
            name = request.name,
            ownerUserId = ownerUserId,
            otherMembers = request.members.map(::toEntity),
            createdAt = createdAt,
        )

    fun toEntity(request: NewMemberRequestDto): Member =
        Member(userId = request.userId, role = request.role)

    fun toResponseDto(household: Household): HouseholdResponseDto =
        HouseholdResponseDto(
            id = household.id,
            name = household.name,
            members = household.members.map(::toResponseDto),
            createdAt = household.createdAt,
        )

    fun toResponseDto(member: Member): MemberResponseDto =
        MemberResponseDto(userId = member.userId, role = member.role)
}
