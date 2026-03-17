package com.example.eventosya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventosya.data.model.UserRole
import com.example.eventosya.data.preferences.ThemePreferences
import com.example.eventosya.ui.screens.admin.AdminNavigation
import com.example.eventosya.ui.screens.login.LoginScreen
import com.example.eventosya.ui.screens.login.LoginViewModel
import com.example.eventosya.ui.screens.user.UserNavigation
import com.example.eventosya.ui.theme.EventosYATheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current
            val preferences = remember { ThemePreferences(context.applicationContext) }
            val auth = FirebaseAuth.getInstance()
            
            var userRole by remember { mutableStateOf<UserRole?>(null) }
            var isLoadingRole by remember { mutableStateOf(false) }

            // Listener de autenticación y carga de roles
            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    val user = firebaseAuth.currentUser
                    if (user == null) {
                        userRole = null
                        isLoadingRole = false
                    } else {
                        isLoadingRole = true
                        val firestore = FirebaseFirestore.getInstance()
                        firestore.collection("users").document(user.uid).get()
                            .addOnSuccessListener { doc ->
                                val roleStr = doc.getString("role")
                                userRole = try {
                                    UserRole.valueOf(roleStr ?: "USER")
                                } catch (e: Exception) {
                                    UserRole.USER
                                }
                                isLoadingRole = false
                            }
                            .addOnFailureListener {
                                userRole = UserRole.USER
                                isLoadingRole = false
                            }
                    }
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            val dynamicColorEnabled by preferences.dynamicColorEnabled.collectAsState(initial = true)

            EventosYATheme(dynamicColor = dynamicColorEnabled) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        isLoadingRole -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                        userRole == UserRole.ADMIN -> {
                            AdminNavigation()
                        }
                        userRole == UserRole.USER -> {
                            // Cambiado a UserNavigation para permitir varias pestañas
                            UserNavigation()
                        }
                        else -> {
                            val loginViewModel: LoginViewModel = viewModel()
                            LoginScreen(viewModel = loginViewModel)
                        }
                    }
                }
            }
        }
    }
}
