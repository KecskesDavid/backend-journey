package com.householdwallet.wallet.common.exception

// Base exceptions for the service and domain layers. They know nothing about HTTP;
// GlobalExceptionHandler decides which status each kind becomes, so features only pick the right base.

/** The thing asked for doesn't exist. */
abstract class NotFoundException(message: String) : RuntimeException(message)

/** The request is well-formed but breaks a domain rule. */
abstract class RuleViolationException(message: String) : RuntimeException(message)
