package com.example.template.authentication.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.ui.viewModels.SignUpWithEmailViewModel
import com.example.template.features.authentication.authentication.generated.resources.Res
import com.example.template.features.authentication.authentication.generated.resources.background_login
import com.example.template.features.authentication.authentication.generated.resources.dialogButtonOk
import com.example.template.features.authentication.authentication.generated.resources.loginBackgroundImageContentDescription
import com.example.template.features.authentication.authentication.generated.resources.loginPassTextFieldPlaceholder
import com.example.template.features.authentication.authentication.generated.resources.loginUserTextFieldPlaceholder
import com.example.template.features.authentication.authentication.generated.resources.signUpButtonText
import com.example.template.features.authentication.authentication.generated.resources.signUpConfirmPassword
import com.example.template.features.authentication.authentication.generated.resources.signUpEmailConfirmationMessage
import com.example.template.features.authentication.authentication.generated.resources.signUpEmailConfirmationTitle
import com.example.template.features.authentication.authentication.generated.resources.signUpIncorrectData
import com.example.template.features.authentication.authentication.generated.resources.signUpNameAndLastName
import com.example.template.features.authentication.authentication.generated.resources.signUpPasswordStrengthMessage
import com.example.template.features.authentication.authentication.generated.resources.signUpTitle
import com.example.template.ui.ui.components.AppAlertDialog
import com.example.template.ui.ui.components.AppButton
import com.example.template.ui.ui.components.AppButton
import com.example.template.ui.ui.components.AppCard
import com.example.template.ui.ui.components.AppLoadingOverlay
import com.example.template.ui.ui.components.AppPasswordTextField
import com.example.template.ui.ui.components.AppText
import com.example.template.ui.ui.components.AppTextField
import com.example.template.ui.ui.components.ScreenHeader
import compose.icons.EvaIcons
import compose.icons.evaicons.Outline
import compose.icons.evaicons.outline.ArrowBack
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpWithEmailScreen(
    onLoginNavigate: () -> Unit,
    signUpWithEmailViewModel: SignUpWithEmailViewModel = koinInject<SignUpWithEmailViewModel>()
) {
    // O estado do ViewModel é a única fonte da verdade.
    val signUpViewModelData by signUpWithEmailViewModel.signInViewModelData.collectAsState()
    val tooltipState: TooltipState = rememberTooltipState()

    if (signUpViewModelData.showConfirmationMessage) {
        AppAlertDialog(
            onDismissRequest = {
                signUpWithEmailViewModel.onConfirmationMessageDismissed()
            },
            onConfirmation = {
                signUpWithEmailViewModel.onConfirmationMessageDismissed()
                onLoginNavigate()
            },
            title = stringResource(Res.string.signUpEmailConfirmationTitle),
            text = stringResource(Res.string.signUpEmailConfirmationMessage),
            confirmButtonText = stringResource(Res.string.dialogButtonOk)
        )
    }

    val signInState = signUpViewModelData.signInState
    if (signInState is BaseState.Error) {
        AppAlertDialog(
            onDismissRequest = { signUpWithEmailViewModel.onResetSignInState() },
            onConfirmation = { signUpWithEmailViewModel.onResetSignInState() },
            title = "Error",
            text = signInState.message ?: "An unknown error occurred.",
            confirmButtonText = stringResource(Res.string.dialogButtonOk)
        )
    }


    LaunchedEffect(signUpViewModelData.signInState) {
        if (signUpViewModelData.signInState is BaseState.Success<*>) {
            // This will now only trigger if email confirmation is NOT required
            onLoginNavigate()
        }
    }
    Box(
        Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.background_login),
            contentDescription = stringResource(Res.string.loginBackgroundImageContentDescription),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
        )

        AppCard(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
            ),
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .size(width = 450.dp, height = 500.dp)
                .padding(horizontal = 4.dp)

        ) {
            if (signUpViewModelData.signInState is BaseState.Loading) {
                AppLoadingOverlay(
                    backgroundColor = Color.Black.copy(alpha = 0.3f),
                    indicatorColor = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(15.dp)
                ) {
                    ScreenHeader(
                        title = stringResource(Res.string.signUpTitle),
                        onBackClick = onLoginNavigate
                    )

                    AppTextField(
                        value = signUpViewModelData.fullName,
                        onValueChange = { newValue ->
                            signUpWithEmailViewModel.onUpdateName(name = newValue)
                        },
                        singleLine = true,
                        labelText = stringResource(
                            Res.string.signUpNameAndLastName
                        ),
                        placeholderText = "Gustavo Delvale",
                        isError = signUpViewModelData.nameError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                    )

                    AppTextField(
                        value = signUpViewModelData.email,
                        onValueChange = { newValue ->
                            signUpWithEmailViewModel.onUpdateEmail(email = newValue)
                        },
                        isError = signUpViewModelData.emailError != null && signUpViewModelData.email.isNotEmpty(),
                        singleLine = true,
                        labelText = stringResource(
                            Res.string.loginUserTextFieldPlaceholder
                        ),
                        placeholderText = "email@exemple.com",
                        modifier = Modifier
                            .fillMaxWidth()
                    )

                    AppPasswordTextField(
                        value = signUpViewModelData.password,
                        labelText = stringResource(
                            Res.string.loginPassTextFieldPlaceholder
                        ),
                        placeholderText = "******",
                        onTextChanged = { newValue ->
                            signUpWithEmailViewModel.onUpdatePassword(password = newValue)
                        },
                        semanticContentDescription = stringResource(Res.string.signUpPasswordStrengthMessage),
                        validateStrengthPassword = true,
                        onHasStrongPassword = { isStrong ->
                            signUpWithEmailViewModel.onUpdatePasswordStrength(isStrong)
                        },
                        modifier = Modifier
                            .fillMaxWidth(),
                    )

                    AppPasswordTextField(
                        value = signUpViewModelData.confirmPassword,
                        labelText = stringResource(
                            Res.string.signUpConfirmPassword
                        ),
                        placeholderText = "******",
                        onTextChanged = { newValue ->
                            signUpWithEmailViewModel.onUpdateConfirmPassword(confirmPassword = newValue)
                        },
                        hasError = signUpViewModelData.confirmPasswordError != null,
                        modifier = Modifier
                            .fillMaxWidth(),
                    )

                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
                        tooltip = {
                            if (!signUpViewModelData.isFormValid) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = MaterialTheme.shapes.large,
                                ) {
                                    AppText(
                                        text = stringResource(Res.string.signUpIncorrectData),
                                        modifier = Modifier
                                            .padding(10.dp)
                                    )
                                }
                            }
                        },
                        state = tooltipState,
                    ) {
                        AppButton(
                            onClick = {
                                signUpWithEmailViewModel.onSignUp()
                            },
                            // O botão é habilitado com base no estado `isFormValid` do ViewModel.
                            enabled = signUpViewModelData.isFormValid,
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            AppText(
                                text = stringResource(Res.string.signUpButtonText)
                            )
                        }
                    }
                }
            }
        }
    }
}


// @Preview
// @Composable
// fun SignInScreenP() {
//     CleanLayout(
//         currentRoute = null,
//         onNavigate = {}
//     ) {
//         SignInScreen(
//             signInViewModel = SignInViewModel(),
//             onLoginNavigate = {},
//         )
//     }
// }