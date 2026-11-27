package com.householdwallet.wallet.household.controller

import com.householdwallet.wallet.TestCaller
import com.householdwallet.wallet.household.dto.CreateHouseholdRequestDto
import com.householdwallet.wallet.household.dto.HouseholdResponseDto
import com.householdwallet.wallet.household.service.HouseholdService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

// @RestController = @Controller + @ResponseBody: return values are written as JSON, not resolved as view names.
// The controller only handles HTTP: it passes DTOs to the service and returns what comes back.
@RestController
@RequestMapping("/api/v1/households")
class HouseholdController(
    private val householdService: HouseholdService,
    private val testCaller: TestCaller,
) {

    // @Valid runs Bean Validation on the body before this method is entered.
    @PostMapping
    fun create(@Valid @RequestBody request: CreateHouseholdRequestDto): ResponseEntity<HouseholdResponseDto> {
        val response = householdService.create(request, ownerUserId = testCaller.userId)
        // Built from the incoming request, so the Location is absolute and correct on any host or port.
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id)
            .toUri()
        return ResponseEntity.created(location).body(response)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: UUID): HouseholdResponseDto =
        householdService.get(id)

    // The caller's Households. Returns all of them at once; pagination comes in Phase 4.
    @GetMapping
    fun list(): List<HouseholdResponseDto> =
        householdService.listForMember(testCaller.userId)
}
