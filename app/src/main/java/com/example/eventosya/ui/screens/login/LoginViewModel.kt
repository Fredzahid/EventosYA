package com.example.eventosya.ui.screens.login

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventosya.data.model.User
import com.example.eventosya.data.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val showResetOption: Boolean = false
)

class LoginViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val TAG = "LoginViewModel"
    private val webClientId = "854526685865-3nj0f6ti3lkji74gasu098e99bvngrv0.apps.googleusercontent.com"

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(newValue: String) {
        _uiState.value = _uiState.value.copy(email = newValue, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(newValue: String) {
        _uiState.value = _uiState.value.copy(password = newValue, passwordError = null, errorMessage = null)
    }

    fun resetLoginState() {
        _uiState.value = _uiState.value.copy(isLoginSuccess = false, isLoading = false, errorMessage = null)
    }

    private fun findActivity(context: Context): Activity? {
        var currentContext = context
        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) return currentContext
            currentContext = currentContext.baseContext
        }
        return null
    }

    fun loginWithGoogle(context: Context) {
        val activity = findActivity(context) ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val credentialManager = CredentialManager.create(activity)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setServerClientId(webClientId)
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
                val result = credentialManager.getCredential(activity, request)
                handleGoogleSignInResult(result)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }

    private suspend fun handleGoogleSignInResult(result: GetCredentialResponse) {
        val credential = result.credential
        val googleIdTokenCredential = try { GoogleIdTokenCredential.createFrom(credential.data) } catch (e: Exception) { null }

        if (googleIdTokenCredential != null) {
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            try {
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                authResult.user?.let { syncUserInFirestore(it) }
                _uiState.value = _uiState.value.copy(isLoading = false, isLoginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }

    fun loginWithEmail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val authResult = auth.signInWithEmailAndPassword(_uiState.value.email, _uiState.value.password).await()
                authResult.user?.let { syncUserInFirestore(it) }
                _uiState.value = _uiState.value.copy(isLoading = false, isLoginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }

    private suspend fun syncUserInFirestore(firebaseUser: com.google.firebase.auth.FirebaseUser) {
        val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
        val email = firebaseUser.email ?: ""
        
        // Regla: fredfachin1234@gmail.com siempre es ADMIN
        val assignedRole = if (email == "fredfachin1234@gmail.com") UserRole.ADMIN else UserRole.USER
        
        if (!userDoc.exists()) {
            val newUser = User(
                id = firebaseUser.uid,
                email = email,
                role = assignedRole
            )
            firestore.collection("users").document(firebaseUser.uid).set(newUser).await()
            Log.d(TAG, "Nuevo usuario creado en Firestore con rol: $assignedRole")
        } else {
            // Si ya existe pero es tu cuenta de admin, nos aseguramos de que el rol sea ADMIN en la base de datos
            if (email == "fredfachin1234@gmail.com") {
                firestore.collection("users").document(firebaseUser.uid).update("role", UserRole.ADMIN).await()
                Log.d(TAG, "Rol de administrador verificado y actualizado para: $email")
            }
        }
    }

    fun sendPasswordReset() {
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(_uiState.value.email).await()
                _uiState.value = _uiState.value.copy(infoMessage = "Correo enviado")
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }
}
