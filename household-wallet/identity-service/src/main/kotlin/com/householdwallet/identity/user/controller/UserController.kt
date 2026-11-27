package com.householdwallet.identity.user.controller

import com.householdwallet.identity.user.dto.CreateUserRequestDto
import com.householdwallet.identity.user.dto.UserResponseDto
import com.householdwallet.identity.user.service.UserService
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
@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
) {

    @PostMapping
    fun create(@Valid @RequestBody request: CreateUserRequestDto): ResponseEntity<UserResponseDto> {
        val response = userService.create(request)
        val location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id)
            .toUri()
        return ResponseEntity.created(location).body(response)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: UUID): UserResponseDto =
        userService.get(id)
}
