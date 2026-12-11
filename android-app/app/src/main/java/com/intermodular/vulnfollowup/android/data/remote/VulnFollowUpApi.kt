package com.intermodular.vulnfollowup.android.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Endpoints de la API que usa la app (ver docs/api/GUIA_API.md).
// El token lo añade AuthInterceptor, así que aquí no aparece.
interface VulnFollowUpApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("vulnerabilities")
    suspend fun getVulnerabilities(): List<VulnerabilityDto>

    @GET("vulnerabilities/{id}")
    suspend fun getVulnerability(@Path("id") id: Long): VulnerabilityDto
}
