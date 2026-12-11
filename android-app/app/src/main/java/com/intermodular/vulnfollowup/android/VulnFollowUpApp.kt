package com.intermodular.vulnfollowup.android

import android.app.Application
import com.intermodular.vulnfollowup.android.data.SessionManager
import com.intermodular.vulnfollowup.android.data.VulnerabilityRepository
import com.intermodular.vulnfollowup.android.data.remote.ApiClient

// Crea una sola vez la sesión, el cliente de la API y el repositorio,
// y los comparte con todas las pantallas (inyección de dependencias manual).
class VulnFollowUpApp : Application() {

    lateinit var session: SessionManager
        private set
    lateinit var repository: VulnerabilityRepository
        private set

    override fun onCreate() {
        super.onCreate()
        session = SessionManager(this)
        repository = VulnerabilityRepository(ApiClient.create(session), session)
    }
}
