package com.householdwallet.wallet.household.controller

import com.householdwallet.wallet.TestCaller
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.util.UUID

// @SpringBootTest starts the whole app (storage is still in memory), and MockMvc sends requests through Spring MVC
// without opening a port: validation, the controller and GlobalExceptionHandler all run for real. Slower than
// @WebMvcTest, which loads only the web layer, but needs no mocks.
@SpringBootTest
@AutoConfigureMockMvc
class HouseholdApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val testCaller: TestCaller,
) {

    @Test
    fun `creating a Household returns 201 with the caller as Owner`() {
        mockMvc.post("/api/v1/households") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Home"}"""
        }.andExpect {
            status { isCreated() }
            header { exists(HttpHeaders.LOCATION) }
            jsonPath("$.name") { value("Home") }
            jsonPath("$.members[0].userId") { value(testCaller.userId.toString()) }
            jsonPath("$.members[0].role") { value("OWNER") }
        }
    }

    @Test
    fun `a blank name is a 400 naming the field`() {
        mockMvc.post("/api/v1/households") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": ""}"""
        }.andExpect {
            status { isBadRequest() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
            jsonPath("$.errors[0].field") { value("name") }
        }
    }

    @Test
    fun `an unknown Household is a 404 Problem Details`() {
        mockMvc.get("/api/v1/households/{id}", UUID.randomUUID()).andExpect {
            status { isNotFound() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
        }
    }
}
