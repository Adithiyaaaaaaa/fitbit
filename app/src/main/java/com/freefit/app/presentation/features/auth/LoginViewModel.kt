package com.freefit.app.presentation.features.auth

import androidx.lifecycle.viewModelScope
import com.freefit.app.domain.repository.AuthRepository
import com.freefit.app.presentation.base.BaseViewModel
import com.freefit.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : BaseViewModel<LoginState, LoginEvent>() {

    override fun initialState() = LoginState()

    override fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> updateState { copy(email = event.email) }
            is LoginEvent.PasswordChanged -> updateState { copy(password = event.password) }
            is LoginEvent.RememberMeChanged -> updateState { copy(rememberMe = event.checked) }
            LoginEvent.LoginClicked -> login()
        }
    }

    private fun login() {
        viewModelScope.launch {
            authRepository.login(state.value.email, state.value.password).onEach { result ->
                when (result) {
                    is Resource.Loading -> updateState { copy(isLoading = true, error = null) }
                    is Resource.Success -> updateState { copy(isLoading = false, isSuccess = true) }
                    is Resource.Error -> updateState { copy(isLoading = false, error = result.message) }
                }
            }.launchIn(this)
        }
    }
}
