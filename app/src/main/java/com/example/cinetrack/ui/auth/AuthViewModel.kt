package com.example.cinetrack.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinetrack.model.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableLiveData<Resource<FirebaseUser>>()
    val authState: LiveData<Resource<FirebaseUser>> = _authState

    fun login(email: String, password: String) {
        _authState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                result.user?.let {
                    _authState.value = Resource.Success(it)
                } ?: run {
                    _authState.value = Resource.Error("Login failed. Please try again.")
                }
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun register(email: String, password: String, displayName: String) {
        _authState.value = Resource.Loading
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                result.user?.let { user ->
                    // Save display name to Firebase profile
                    val profileUpdate = UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build()
                    user.updateProfile(profileUpdate).await()
                    _authState.value = Resource.Success(user)
                } ?: run {
                    _authState.value = Resource.Error("Registration failed. Please try again.")
                }
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun resetState() {
        _authState.value = null
    }
}
