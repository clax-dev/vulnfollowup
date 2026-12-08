package com.intermodular.vulnfollowup.android.data.remote

// Copia en Kotlin de los DTO del backend (paquete dto/ de la API).
// Las fechas llegan como texto ISO-8601 y se dejan como String: solo se muestran.

data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val tokenType: String,
    val expiresIn: Long, // segundos
    val username: String,
    val role: String // ADMIN, ANALYST o VIEWER
)

data class VulnerabilityDto(
    val id: Long,
    val identifier: String, // ej. CVE-2021-44228
    val title: String,
    val description: String?,
    val references: String?,
    val status: String, // OPEN, PENDING_REMEDIATION, RESOLVED, CLOSED
    val createdAt: String?,
    val assigneeId: Long?,
    val targetDate: String?,
    val version: Long,
    val assetIds: List<Long>?,
    val cvss: CvssDto? // null si aún no está valorada
)

data class CvssDto(
    val cvssVersion: String,
    val vector: String,
    val score: Double,
    val severity: String, // NONE, LOW, MEDIUM, HIGH, CRITICAL
    val assessedAt: String?,
    val reassessedAt: String?
)

// Forma de todos los errores de la API (ProblemDetail)
data class ProblemDetail(
    val title: String?,
    val status: Int?,
    val detail: String?
)
