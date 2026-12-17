package com.householdwallet.wallet.common

import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

/**
 * ID for a new entity: a v7 UUID, which starts with the current time, so new rows go to the end of the primary key
 * index instead of a random place in it. The trade-off is that the ID reveals when it was made.
 *
 * Java's UUID.randomUUID() only makes v4 (fully random), so this uses Kotlin's generator.
 */
@OptIn(ExperimentalUuidApi::class)
fun newId(): UUID = Uuid.generateV7().toJavaUuid()
