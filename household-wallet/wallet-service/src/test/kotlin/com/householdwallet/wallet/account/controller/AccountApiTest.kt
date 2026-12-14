package com.householdwallet.wallet.account.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
class AccountApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val jsonMapper: JsonMapper,
) {

    @Test
    fun `opening an Account returns 201 with a zero Balance, and it can be fetched`() {
        val householdId = createHousehold()

        val location = mockMvc.post("/api/v1/households/{id}/accounts", householdId) {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Groceries", "currency": "EUR"}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.householdId") { value(householdId.toString()) }
            jsonPath("$.currency") { value("EUR") }
            jsonPath("$.balance") { value("0.00") }
        }.andReturn().response.getHeader(HttpHeaders.LOCATION)!!

        mockMvc.get(location).andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Groceries") }
        }
    }

    @Test
    fun `listing returns only that Household's Accounts`() {
        val householdId = createHousehold()
        val otherHouseholdId = createHousehold()
        openAccount(householdId, "Groceries")
        openAccount(otherHouseholdId, "Elsewhere")

        mockMvc.get("/api/v1/households/{id}/accounts", householdId).andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].name") { value("Groceries") }
        }
    }

    @Test
    fun `an unknown currency code is a 400`() {
        mockMvc.post("/api/v1/households/{id}/accounts", createHousehold()) {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Groceries", "currency": "ABC"}"""
        }.andExpect {
            status { isBadRequest() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
        }
    }

    @Test
    fun `a currency that isn't money is a 422`() {
        mockMvc.post("/api/v1/households/{id}/accounts", createHousehold()) {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Gold", "currency": "XAU"}"""
        }.andExpect {
            status { isUnprocessableContent() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
        }
    }

    @Test
    fun `an unknown Household is a 404`() {
        mockMvc.post("/api/v1/households/{id}/accounts", UUID.randomUUID()) {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Groceries", "currency": "EUR"}"""
        }.andExpect {
            status { isNotFound() }
            content { contentType(MediaType.APPLICATION_PROBLEM_JSON) }
        }
    }

    private fun createHousehold(): UUID {
        val body = mockMvc.post("/api/v1/households") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "Home"}"""
        }.andReturn().response.contentAsString
        return UUID.fromString(jsonMapper.readTree(body)["id"].asString())
    }

    private fun openAccount(householdId: UUID, name: String) {
        mockMvc.post("/api/v1/households/{id}/accounts", householdId) {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name": "$name", "currency": "EUR"}"""
        }.andExpect { status { isCreated() } }
    }
}
