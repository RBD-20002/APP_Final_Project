package com.example.finalproject.page.auth.register

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.component.ActionButtons
import com.example.finalproject.component.CustomInputField
import com.example.finalproject.component.PasswordInputField
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onEvent: (RegisterUiEvent) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(GlassStyles.Background)
                .border(width = 1.dp, brush = GlassStyles.Border, shape = cardShape)
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.register_title),
                    fontSize = 28.sp,
                    letterSpacing = 1.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                CustomInputField(
                    value = uiState.name,
                    onValueChange = { onEvent(RegisterUiEvent.OnNameChanged(it)) },
                    label = stringResource(id = R.string.register_name_label),
                    placeholder = stringResource(id = R.string.register_name_placeholder),
                    leadingIcon = Icons.Outlined.Person,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                CustomInputField(
                    value = uiState.email,
                    onValueChange = { onEvent(RegisterUiEvent.OnEmailChanged(it)) },
                    label = stringResource(id = R.string.register_email_label),
                    placeholder = stringResource(id = R.string.register_email_placeholder),
                    leadingIcon = Icons.Outlined.Email,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                PasswordInputField(
                    value = uiState.password,
                    onValueChange = { onEvent(RegisterUiEvent.OnPasswordChanged(it)) },
                    label = stringResource(id = R.string.register_password_label),
                    placeholder = stringResource(id = R.string.register_password_placeholder),
                    leadingIcon = Icons.Outlined.Lock,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                PasswordInputField(
                    value = uiState.confirmPassword,
                    onValueChange = { onEvent(RegisterUiEvent.OnConfirmPasswordChanged(it)) },
                    label = stringResource(id = R.string.register_confirm_label),
                    placeholder = stringResource(id = R.string.register_password_placeholder),
                    leadingIcon = Icons.Outlined.Lock,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = uiState.errorMessage,
                        fontSize = 13.sp,
                        color = GlassStyles.ErrorRed
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                ActionButtons(
                    cancelText = stringResource(id = R.string.register_btn_back),
                    submitText = stringResource(id = R.string.register_btn_submit),
                    onCancel = onNavigateToLogin,
                    onSubmit = { onEvent(RegisterUiEvent.OnRegisterClick) },
                    isSubmitEnabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = GlassStyles.CyanAccent
            )
        }
    }
}