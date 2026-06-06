package com.example.sentry.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "breach_checks")
data class BreachCheckEntity(
    @PrimaryKey val email: String,
    val breachesCsv: String,
    val checkedAt: Long
)

fun BreachCheckEntity.breachList(): List<String> =
    if (breachesCsv.isEmpty()) emptyList() else breachesCsv.split("|")

fun newBreachCheck(
    email: String,
    breaches: List<String>,
    checkedAt: Long = System.currentTimeMillis()
): BreachCheckEntity = BreachCheckEntity(
    email = email,
    breachesCsv = breaches.joinToString("|"),
    checkedAt = checkedAt
)
