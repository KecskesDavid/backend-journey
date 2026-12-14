package com.householdwallet.wallet.account.controller

import com.householdwallet.wallet.account.dto.AccountResponseDto
import com.householdwallet.wallet.account.dto.OpenAccountRequestDto
import com.householdwallet.wallet.account.service.AccountService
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

// Accounts are opened and listed under their Household, which they can't exist without, then addressed on their own:
// an Account id is unique system-wide, so a client needs only that one id, and a Transfer between two Households
// can name both Accounts without either Household.
@Tag(name = "Accounts")
@RestController
@RequestMapping("/api/v1")
class AccountController(
    private val accountService: AccountService,
) {

    @PostMapping("/households/{householdId}/accounts")
    @Operation(summary = "Open an Account in a Household, with a zero Balance")
    @ApiResponse(responseCode = "201", description = "Opened; the Location header points to the new Account")
    @ApiResponse(responseCode = "400", description = "Malformed JSON, an unknown currency code, or a field breaks a validation rule")
    @ApiResponse(responseCode = "404", description = "No Household with this id")
    @ApiResponse(responseCode = "422", description = "The currency isn't money, such as gold (XAU)")
    fun open(
        @PathVariable householdId: UUID,
        @Valid @RequestBody request: OpenAccountRequestDto,
    ): ResponseEntity<AccountResponseDto> {
        val response = accountService.open(householdId, request)
        // From the context path, not the current request: the new Account lives at /accounts/{id}, not under the Household.
        val location = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/accounts/{id}")
            .buildAndExpand(response.id)
            .toUri()
        return ResponseEntity.created(location).body(response)
    }

    // All at once; pagination comes in Phase 4.
    @GetMapping("/households/{householdId}/accounts")
    @Operation(summary = "List a Household's Accounts, oldest first")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No Household with this id")
    fun list(@PathVariable householdId: UUID): List<AccountResponseDto> =
        accountService.listForHousehold(householdId)

    @GetMapping("/accounts/{id}")
    @Operation(summary = "Get one Account")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No Account with this id")
    fun get(@PathVariable id: UUID): AccountResponseDto =
        accountService.get(id)
}
