package com.intermodular.vulnfollowup.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.intermodular.vulnfollowup.android.ui.navigation.AppNavigation
import com.intermodular.vulnfollowup.android.ui.theme.VulnFollowUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VulnFollowUpApp
        setContent {
            VulnFollowUpTheme {
                AppNavigation(app.repository, app.session)
            }
        }
    }
}
