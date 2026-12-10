package com.example.tallybook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.annotation.StringRes
import com.example.tallybook.R
import com.example.tallybook.domain.auth.AuthError
import com.example.tallybook.domain.auth.AuthException
import com.example.tallybook.domain.auth.AuthFieldError
import com.example.tallybook.domain.auth.AuthInputValidator
import com.example.tallybook.domain.auth.AuthRepository
import com.example.tallybook.domain.auth.AuthSessionStore
import com.example.tallybook.domain.auth.AuthenticatedUser
import com.google.gson.JsonParseException
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthFeedback {
    data class Resource(@field:StringRes val resourceId: Int) : AuthFeedback
    data class ServerMessage(val text: String) : AuthFeedback
}

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isLoading: Boolean = false,
    val emailError: AuthFieldError? = null,
    val passwordError: AuthFieldError? = null,
    val displayNameError: AuthFieldError? = null,
    val message: AuthFeedback? = null,
    val isMessageError: Boolean = false,
    val authenticatedUser: AuthenticatedUser? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val authSessionStore: AuthSessionStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, message = null, authenticatedUser = null)
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, message = null, authenticatedUser = null)
        }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update {
            it.copy(
                displayName = value,
                displayNameError = null,
                message = null,
                authenticatedUser = null
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, isMessageError = false, authenticatedUser = null) }
    }

    fun submit(isRegistration: Boolean) {
        val current = _uiState.value
        if (current.isLoading) return

        val errors = AuthInputValidator.validate(
            isRegistration = isRegistration,
            email = current.email,
            password = current.password,
            displayName = current.displayName
        )
        if (!errors.isValid) {
            _uiState.update {
                it.copy(
                    emailError = errors.email,
                    passwordError = errors.password,
                    displayNameError = errors.displayName,
                    message = null,
                    authenticatedUser = null
                )
            }
            return
        }

        val email = current.email.trim()
        val password = current.password
        val displayName = current.displayName.trim()
        _uiState.update {
            it.copy(
                isLoading = true,
                emailError = null,
                passwordError = null,
                displayNameError = null,
                message = null,
                authenticatedUser = null
            )
        }

        viewModelScope.launch {
            try {
                if (isRegistration) {
                    val message = authRepository.signUp(email, password, displayName)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            message = message?.let(AuthFeedback::ServerMessage)
                                ?: AuthFeedback.Resource(R.string.auth_signup_success),
                            isMessageError = false
                        )
                    }
                } else {
                    val session = authRepository.signIn(email, password)
                    authSessionStore.setSession(session)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            message = AuthFeedback.Resource(R.string.auth_login_success),
                            isMessageError = false,
                            authenticatedUser = session.user
                        )
                    }
                }
            } catch (exception: AuthException) {
                val feedback = exception.serverMessage
                    ?.takeIf(String::isNotBlank)
                    ?.let(AuthFeedback::ServerMessage)
                    ?: AuthFeedback.Resource(exception.reason.toMessageResource())
                showError(feedback)
            } catch (exception: IOException) {
                showError(AuthFeedback.Resource(R.string.auth_error_network))
            } catch (exception: JsonParseException) {
                showError(AuthFeedback.Resource(R.string.auth_error_invalid_response))
            }
        }
    }

    private fun showError(message: AuthFeedback) {
        _uiState.update {
            it.copy(isLoading = false, message = message, isMessageError = true)
        }
    }

    @StringRes
    private fun AuthError.toMessageResource(): Int = when (this) {
        AuthError.API_NOT_CONFIGURED -> R.string.auth_error_api_unconfigured
        AuthError.API_URL_INVALID -> R.string.auth_error_api_url
        AuthError.EMPTY_RESPONSE -> R.string.auth_error_empty_response
        AuthError.SIGN_UP_FAILED -> R.string.auth_error_sign_up
        AuthError.SIGN_IN_FAILED -> R.string.auth_error_sign_in
        AuthError.REQUEST_FAILED -> R.string.auth_error_request
        AuthError.INVALID_ERROR_RESPONSE -> R.string.auth_error_unreadable_error
        AuthError.TOKEN_MISSING -> R.string.auth_error_token_missing
        AuthError.ACCESS_TOKEN_INVALID -> R.string.auth_error_token_invalid
        AuthError.TOKEN_EXPIRY_INVALID -> R.string.auth_error_token_expiry
        AuthError.TOKEN_TYPE_INVALID -> R.string.auth_error_token_type
        AuthError.USER_MISSING -> R.string.auth_error_user_missing
        AuthError.USER_INVALID -> R.string.auth_error_user_invalid
    }
}
