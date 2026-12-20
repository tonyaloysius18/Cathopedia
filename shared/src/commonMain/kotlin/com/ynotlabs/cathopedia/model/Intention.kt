package com.ynotlabs.cathopedia.model

import kotlinx.datetime.LocalDate

/** A person or need the reader prays for. Private: see Intention.sq. */
data class Intention(
    val id: String,
    val body: String,
    val createdAt: Long,
    val timesPrayed: Int,
    val lastPrayedOn: LocalDate?,
    val answeredAt: Long?,
)
