package com.householdwallet.wallet.common.exception

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.support.WebExchangeBindException
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

// One place that turns every exception into an RFC 9457 Problem Details response (application/problem+json).
// WebFlux has its own ResponseEntityExceptionHandler (in the reactive package) covering WebFlux's own errors:
// unreadable JSON, bad path variable, unknown route, wrong method. Declaring it also makes Boot's built-in
// handler back off.
@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler
    fun handleNotFound(e: NotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message)

    @ExceptionHandler
    fun handleRuleViolation(e: RuleViolationException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message)

    // Bean Validation failures: keep Spring's 400 body and add which field broke which rule.
    // WebFlux reports them as WebExchangeBindException (MVC: MethodArgumentNotValidException). Its handlers return
    // a Mono, Reactor's type for one value that arrives later: the one place Reactor shows through here.
    override fun handleWebExchangeBindException(
        ex: WebExchangeBindException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        exchange: ServerWebExchange,
    ): Mono<ResponseEntity<Any>> {
        val problem = ex.body
        problem.setProperty(
            "errors",
            ex.bindingResult.fieldErrors.map { mapOf("field" to it.field, "message" to it.defaultMessage) },
        )
        return handleExceptionInternal(ex, problem, headers, status, exchange)
    }
}
