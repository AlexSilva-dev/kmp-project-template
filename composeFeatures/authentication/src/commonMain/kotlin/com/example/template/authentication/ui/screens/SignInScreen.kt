package com.example.template.authentication.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.ui.viewModels.SignInViewModel
import com.example.template.features.authentication.authentication.generated.resources.Res
import com.example.template.features.authentication.authentication.generated.resources.background_login
import com.example.template.features.authentication.authentication.generated.resources.dialogButtonOk
import com.example.template.features.authentication.authentication.generated.resources.loginBackgroundImageContentDescription
import com.example.template.features.authentication.authentication.generated.resources.loginEmailNotConfirmedMessage
import com.example.template.features.authentication.authentication.generated.resources.loginEmailNotConfirmedTitle
import com.example.template.features.authentication.authentication.generated.resources.loginPassTextFieldPlaceholder
import com.example.template.features.authentication.authentication.generated.resources.loginScreenCreateAccount
import com.example.template.features.authentication.authentication.generated.resources.loginScreenPageCreateAccount
import com.example.template.features.authentication.authentication.generated.resources.loginTitle
import com.example.template.features.authentication.authentication.generated.resources.loginUserTextFieldPlaceholder
import com.example.template.ui.ui.components.AppButton
import com.example.template.ui.ui.components.AppPasswordTextField
import com.example.template.ui.ui.components.AppSurface
import com.example.template.ui.ui.components.AppText
import com.example.template.ui.ui.components.AppTextField
import com.example.template.ui.ui.components.GoogleButton
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.compose.auth.composable.NativeSignInResult
import io.github.jan.supabase.compose.auth.composable.rememberSignInWithGoogle
import io.github.jan.supabase.compose.auth.composeAuth
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject


@Composable
fun SignInScreen(
    signInViewModel: SignInViewModel = koinInject(),
    supabase: SupabaseClient = koinInject(),
    onHomeNavigate: () -> Unit,
    onSignInNavigate: () -> Unit
) {
    val loginData by signInViewModel.loginData.collectAsState()
    val loginState = loginData.loginState
    val sessionStatus by supabase.auth.sessionStatus.collectAsState()

    LaunchedEffect(sessionStatus) {
        if (sessionStatus is SessionStatus.Authenticated) {
            signInViewModel.onLoginWithGoogle()
        }
    }
    // Handles navigation on successful login
    LaunchedEffect(loginState) {
        if (loginState is BaseState.Success) {
            onHomeNavigate()
        }
    }

    // Dialog for "Email not confirmed"
    if (loginData.showEmailNotConfirmedMessage) {
        AlertDialog(
            onDismissRequest = { signInViewModel.onConfirmationMessageDismissed() },
            title = { AppText(stringResource(Res.string.loginEmailNotConfirmedTitle)) },
            text = { AppText(stringResource(Res.string.loginEmailNotConfirmedMessage)) },
            confirmButton = {
                TextButton(onClick = { signInViewModel.onConfirmationMessageDismissed() }) {
                    AppText(stringResource(Res.string.dialogButtonOk))
                }
            }
        )
    }

    // Dialog for general errors
    if (loginState is BaseState.Error) {
        AlertDialog(
            onDismissRequest = { signInViewModel.onResetLoginState() },
            title = { AppText("Login Failed") },
            text = { AppText(loginState.message ?: "An unknown error occurred.") },
            confirmButton = {
                TextButton(onClick = { signInViewModel.onResetLoginState() }) {
                    AppText(stringResource(Res.string.dialogButtonOk))
                }
            }
        )
    }

    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {

        Image(
            painter = painterResource(Res.drawable.background_login),
            contentDescription = stringResource(Res.string.loginBackgroundImageContentDescription),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        AppSurface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .size(width = 450.dp, height = 500.dp)
                .padding(horizontal = 4.dp)
        ) {
            if (loginState is BaseState.Loading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = Color.Black.copy(alpha = 0.3f))
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    AppText(
                        text = stringResource(Res.string.loginTitle),
                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    AppTextField(
                        value = loginData.email,
                        onValueChange = { signInViewModel.onEmailChange(it) },
                        labelText = stringResource(Res.string.loginUserTextFieldPlaceholder),
                        placeholderText = "email@example.com",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    AppPasswordTextField(
                        value = loginData.password,
                        onTextChanged = { signInViewModel.onPasswordChange(it) },
                        labelText = stringResource(Res.string.loginPassTextFieldPlaceholder),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))

                    AppButton(
                        onClick = { signInViewModel.onLoginClick() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppText(stringResource(Res.string.loginTitle))
                    }
                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppText(text = stringResource(Res.string.loginScreenCreateAccount))
                        AppText(
                            text = stringResource(Res.string.loginScreenPageCreateAccount),
                            textAlign = TextAlign.Start,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(start = 5.dp)
                                .clickable(onClick = onSignInNavigate)
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        thickness = 2.dp,
                        modifier = Modifier
                            .width(80.dp)
                            .padding(vertical = 20.dp)
                            .clip(MaterialTheme.shapes.extraLarge)
                    )

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val action = supabase.composeAuth.rememberSignInWithGoogle(
                            onResult = { result ->
                                if (result is NativeSignInResult.Success) {
                                    onHomeNavigate()
                                }
                            },
                        )
                        GoogleButton(onClick = { action.startFlow() })
                    }
                }
            }
        }
    }
}

