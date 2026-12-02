package com.rodrixlf3.zlibandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rodrixlf3.zlibandroid.ui.doctor.DoctorScreen
import com.rodrixlf3.zlibandroid.ui.login.LoginScreen
import com.rodrixlf3.zlibandroid.ui.theme.ZlibTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ZlibApplication).container
        setContent {
            ZlibTheme {
                val navController = rememberNavController()
                val startDestination = if (container.eapiClient.session != null) "doctor" else "login"
                NavHost(navController = navController, startDestination = startDestination) {
                    composable("login") {
                        LoginScreen(
                            container = container,
                            onLoggedIn = {
                                container.eapiClient.session?.let {
                                    container.sessionStore.save(container.eapiClient.domain, it)
                                }
                                navController.navigate("doctor") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                        )
                    }
                    composable("doctor") {
                        DoctorScreen(
                            container = container,
                            onLogout = {
                                container.sessionStore.clear()
                                container.eapiClient.session = null
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
