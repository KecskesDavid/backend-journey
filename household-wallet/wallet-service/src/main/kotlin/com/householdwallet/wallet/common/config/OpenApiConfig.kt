package com.householdwallet.wallet.common.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.media.ArraySchema
import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.IntegerSchema
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.ObjectSchema
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.media.StringSchema
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE

// springdoc builds the API description from the controllers and DTOs. This class adds what it can't see in them:
// the API's title, and the shape of the error bodies GlobalExceptionHandler writes.
@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI().info(
        Info()
            .title("Wallet API")
            .version("v1")
            .description(
                "Households and their Members; Accounts and Money movements follow. Money is simulated. " +
                    "Until sign-in exists, every request acts as the test caller set in configuration.",
            ),
    )

    // Each controller method lists the error codes it can return. This gives all of them the same Problem Details
    // body, so the error shape is declared once instead of on every annotation.
    @Bean
    fun problemDetailErrorBodies(): OpenApiCustomizer = OpenApiCustomizer { openApi ->
        openApi.components.addSchemas(PROBLEM_DETAIL, problemDetailSchema())
        val body = Content().addMediaType(
            APPLICATION_PROBLEM_JSON_VALUE,
            MediaType().schema(Schema<Any>().`$ref`(PROBLEM_DETAIL)),
        )
        openApi.paths.values
            .flatMap { it.readOperations() }
            .flatMap { operation -> operation.responses.filterKeys { it.startsWith("4") }.values }
            .forEach { it.content = body }
    }

    private fun problemDetailSchema(): Schema<*> = ObjectSchema()
        .description("RFC 9457 Problem Details")
        .addProperty("type", StringSchema().format("uri"))
        .addProperty("title", StringSchema())
        .addProperty("status", IntegerSchema())
        .addProperty("detail", StringSchema())
        .addProperty("instance", StringSchema().format("uri"))
        .addProperty(
            "errors",
            ArraySchema()
                .description("Only on Bean Validation failures (400): which field broke which rule")
                .items(ObjectSchema().addProperty("field", StringSchema()).addProperty("message", StringSchema())),
        )

    private companion object {
        const val PROBLEM_DETAIL = "ProblemDetail"
    }
}
