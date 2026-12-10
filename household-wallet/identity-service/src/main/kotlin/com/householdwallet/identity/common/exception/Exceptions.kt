package com.householdwallet.identity.common.exception

// Base exceptions for the service and entity layers. They know nothing about HTTP;
// GlobalExceptionHandler decides which status each kind becomes, so features only pick the right base.
// Each service keeps its own copy: services share no code, so either can change without the other.

/** The thing asked for doesn't exist. */
abstract class NotFoundException(message: String) : RuntimeException(message)

/** The request clashes with data that already exists. */
abstract class ConflictException(message: String) : RuntimeException(message)
