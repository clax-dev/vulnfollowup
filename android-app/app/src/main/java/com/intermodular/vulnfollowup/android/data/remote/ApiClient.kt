package com.intermodular.vulnfollowup.android.data.remote

import com.intermodular.vulnfollowup.android.data.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Añade "Authorization: Bearer <token>" a todas las peticiones menos al login.
class AuthInterceptor(private val session: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = session.token
        if (token == null || request.url().encodedPath().endsWith("/auth/login")) {
            return chain.proceed(request)
        }
        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        )
    }
}

object ApiClient {
    // Desde el emulador, 10.0.2.2 es el localhost del PC donde corre el backend.
    // En un móvil físico, cambiar por la IP del PC en la red local (ej. http://192.168.1.20:8080/api/)
    const val BASE_URL = "http://10.0.2.2:8080/api/"

    fun create(session: SessionManager): VulnFollowUpApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VulnFollowUpApi::class.java)
    }
}
