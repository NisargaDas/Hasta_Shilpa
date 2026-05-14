package com.example.hasta_shilpa.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hastashilpa.app.MainActivity
import com.example.hasta_shilpa.ui.screens.LoginScreen
import com.hastashilpa.app.ui.theme.Hasta_ShilpaTheme

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Hasta_ShilpaTheme {
                val authViewModel: AuthViewModel = viewModel()
                LoginScreen(
                    onLoginSuccess = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    onNavigateToRegister = {
                        startActivity(Intent(this, RegisterActivity::class.java))
                    },
                    viewModel = authViewModel
                )
            }
        }
    }
}
