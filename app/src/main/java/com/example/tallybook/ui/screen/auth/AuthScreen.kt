package com.example.tallybook.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.tallybook.R
import com.example.tallybook.domain.auth.AuthFieldError
import com.example.tallybook.ui.viewmodel.AuthFeedback
import com.example.tallybook.ui.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    isRegistration: Boolean,
    state: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onDisplayNameChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitchMode: () -> Unit
) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(contentPadding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.auth_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(36.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(
                        if (isRegistration) R.string.auth_sign_up_title else R.string.auth_sign_in_title
                    ),
                    style = MaterialTheme.typography.headlineSmall
                )

                if (isRegistration) {
                    OutlinedTextField(
                        value = state.displayName,
                        onValueChange = onDisplayNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.auth_display_name)) },
                        supportingText = state.displayNameError?.let {
                            { Text(stringResource(it.toMessageResource())) }
                        },
                        isError = state.displayNameError != null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )
                }

                OutlinedTextField(
                    value = state.email,
                    onValueChange = onEmailChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_email)) },
                    supportingText = state.emailError?.let {
                        { Text(stringResource(it.toMessageResource())) }
                    },
                    isError = state.emailError != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.auth_password)) },
                    supportingText = state.passwordError?.let {
                        { Text(stringResource(it.toMessageResource())) }
                    },
                    isError = state.passwordError != null,
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                state.message?.let { message ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.isMessageError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = when (message) {
                                    is AuthFeedback.Resource -> stringResource(message.resourceId)
                                    is AuthFeedback.ServerMessage -> message.text
                                },
                                color = if (state.isMessageError) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            state.authenticatedUser?.let { user ->
                                val identity = user.displayName?.takeIf(String::isNotBlank)
                                    ?: user.email
                                identity?.let {
                                    Text(
                                        text = it,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            stringResource(
                                if (isRegistration) R.string.auth_sign_up_button
                                else R.string.auth_sign_in_button
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (isRegistration) R.string.auth_have_account
                            else R.string.auth_need_account
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onSwitchMode, enabled = !state.isLoading) {
                        Text(
                            stringResource(
                                if (isRegistration) R.string.auth_go_sign_in
                                else R.string.auth_go_sign_up
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun AuthFieldError.toMessageResource(): Int = when (this) {
    AuthFieldError.EMAIL_REQUIRED -> R.string.auth_error_email_required
    AuthFieldError.EMAIL_INVALID -> R.string.auth_error_email_invalid
    AuthFieldError.EMAIL_TOO_LONG -> R.string.auth_error_email_too_long
    AuthFieldError.PASSWORD_REQUIRED -> R.string.auth_error_password_required
    AuthFieldError.PASSWORD_TOO_SHORT -> R.string.auth_error_password_too_short
    AuthFieldError.PASSWORD_TOO_LONG -> R.string.auth_error_password_too_long
    AuthFieldError.DISPLAY_NAME_REQUIRED -> R.string.auth_error_display_name_required
    AuthFieldError.DISPLAY_NAME_TOO_LONG -> R.string.auth_error_display_name_too_long
}
