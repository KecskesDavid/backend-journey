package com.householdwallet.identity.user.controller

import com.householdwallet.identity.user.dto.CreateUserRequestDto
import com.householdwallet.identity.user.dto.UserResponseDto
import com.householdwallet.identity.user.service.UserService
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

// The controller only handles HTTP: it passes DTOs to the service and returns what comes back.
// @Tag, @Operation and @ApiResponse only feed the OpenAPI description (Swagger UI); they change no behaviour.
// springdoc can't see which exceptions a method leads to, so each method lists its error codes by hand. Once a method
// lists any response, springdoc stops adding the success one itself, so that one is listed too.
@Tag(name = "Users")
@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
) {

    @PostMapping
    @Operation(summary = "Create a User")
    @ApiResponse(responseCode = "201", description = "Created; the Location header points to the new User")
    @ApiResponse(responseCode = "400", description = "Malformed JSON, or a field breaks a validation rule")
    @ApiResponse(responseCode = "409", description = "A User with this email already exists")
    fun create(@Valid @RequestBody request: CreateUserRequestDto): ResponseEntity<UserResponseDto> {
        val response = userService.create(request)
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id)
            .toUri()
        return ResponseEntity.created(location).body(response)
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one User")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "The id is not a UUID")
    @ApiResponse(responseCode = "404", description = "No User with this id")
    fun get(@PathVariable id: UUID): UserResponseDto =
        userService.get(id)
}
