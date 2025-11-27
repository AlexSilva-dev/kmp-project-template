package com.example.template.ui.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.template.core.ui.generated.resources.Res
import com.example.template.core.ui.generated.resources.uiSignInWarningPasswordLevel
import com.example.template.core.ui.generated.resources.uiSignInWarningPasswordLevelStrong
import com.example.template.core.ui.generated.resources.uiSignInWarningPasswordLevelWeak
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppPasswordTextField(
    value: String,
    modifier: Modifier = Modifier,
    semanticContentDescription: String = "",
    labelText: String = "",
    placeholderText: String = "",
    validateStrengthPassword: Boolean = false,
    hasError: Boolean = false,
    onHasStrongPassword: (isStrong: Boolean) -> Unit = {},
    onTextChanged: (text: String) -> Unit,
    togglePasswordVisibilityContentDescription: String = "Toggle password visibility",
    warningPasswordStrong: String = stringResource(Res.string.uiSignInWarningPasswordLevelStrong).trim(),
    warningPasswordWeak: String = stringResource(Res.string.uiSignInWarningPasswordLevelWeak).trim(),
    warningPasswordLevel: String = stringResource(Res.string.uiSignInWarningPasswordLevel).trim()
) {
    val focusManager = LocalFocusManager.current
    val showPassword = remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        AppTextField(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .semantics { contentDescription = semanticContentDescription },
            value = value,
            onValueChange = onTextChanged,
            placeholderText = placeholderText,
            labelText = labelText,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                }
            ),
            singleLine = true,
            isError = hasError,
            visualTransformation = if (showPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val (icon, tint) = if (showPassword.value) {
                    Pair(
                        Icons.Default.Visibility,
                        Color.White
                    )
                } else {
                    Pair(
                        Icons.Default.VisibilityOff,
                        Color.White
                    )
                }

                IconButton(onClick = { showPassword.value = !showPassword.value }) {
                    Icon(
                        imageVector = icon,
                        contentDescription = togglePasswordVisibilityContentDescription,
                        tint = tint
                    )
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (validateStrengthPassword && value.isNotEmpty()) {
            val strengthPasswordType = strengthChecker(value)
            if (strengthPasswordType == StrengthPasswordTypes.STRONG) {
                onHasStrongPassword(true)
            } else {
                onHasStrongPassword(false)
            }
            Text(
                modifier = Modifier.semantics { contentDescription = "StrengthPasswordMessage" },
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            color = Color.White,
                            fontSize = 10.sp,
                        )
                    ) {
                        append(warningPasswordLevel)
                        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.tertiary)) {
                            when (strengthPasswordType) {
                                StrengthPasswordTypes.STRONG ->
                                    append(
                                        "\n${warningPasswordStrong}"
                                    )

                                StrengthPasswordTypes.WEAK ->
                                    append(
                                        "\n${warningPasswordWeak}"
                                    )
                            }
                        }
                    }
                }
            )
        }
    }
}

fun strengthChecker(password: String): StrengthPasswordTypes {
    return if (password.length > 8) {
        StrengthPasswordTypes.STRONG
    } else {
        StrengthPasswordTypes.WEAK
    }
}


enum class StrengthPasswordTypes {
    STRONG,
    WEAK
}