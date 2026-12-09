package com.householdwallet.wallet.household.controller

import com.householdwallet.wallet.TestCaller
import com.householdwallet.wallet.household.dto.CreateHouseholdRequestDto
import com.householdwallet.wallet.household.dto.HouseholdResponseDto
import com.householdwallet.wallet.household.service.HouseholdService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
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
// @Tag, @Operation and @ApiResponse only feed the OpenAPI description (Swagger UI); they change no behaviour.
// springdoc can't see which exceptions a method leads to, so each method lists its error codes by hand. Once a method
// lists any response, springdoc stops adding the success one itself, so that one is listed too.
@Tag(name = "Households")
@RestController
@RequestMapping("/api/v1/households")
class HouseholdController(
    private val householdService: HouseholdService,
    private val testCaller: TestCaller,
) {

    // @Valid runs Bean Validation on the body before this method is entered.
    @PostMapping
    @Operation(summary = "Create a Household, with the caller as its Owner")
    @ApiResponse(responseCode = "201", description = "Created; the Location header points to the new Household")
    @ApiResponse(responseCode = "400", description = "Malformed JSON, or a field breaks a validation rule")
    @ApiResponse(responseCode = "422", description = "A User is listed more than once")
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
    @Operation(summary = "Get one Household")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No Household with this id")
    fun get(@PathVariable id: UUID): HouseholdResponseDto =
        householdService.get(id)

    // The caller's Households. Returns all of them at once; pagination comes in Phase 4.
    @GetMapping
    @Operation(summary = "List the caller's Households")
    fun list(): List<HouseholdResponseDto> =
        householdService.listForMember(testCaller.userId)
}
