package com.example.template.features.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.template.core.navigation.generated.resources.Res
import com.example.template.core.navigation.generated.resources.uiGenerationFlashcardsScreenLabel
import com.example.template.core.navigation.generated.resources.uiLogout
import com.example.template.core.navigation.generated.resources.uiReviewFlashcardsScreenLabel
import com.example.template.core.navigation.generated.resources.uiSignIn
import com.example.template.core.navigation.generated.resources.uiSignInWithGoogle
import com.example.template.core.navigation.generated.resources.uiTopicsScreenLabel
import compose.icons.EvaIcons
import compose.icons.evaicons.Outline
import compose.icons.evaicons.outline.Archive
import compose.icons.evaicons.outline.LogOut
import compose.icons.evaicons.outline.Plus
import compose.icons.evaicons.outline.Repeat
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Suppress("TRANSIENT_IS_REDUNDANT")
@Serializable
sealed class Screen {

    @Transient
    val title: String
        @Composable
        get() = stringResource(this.titleRes).trim()

    @Transient
    abstract val titleRes: StringResource

    @Transient
    abstract val icon: ImageVector
    abstract val route: String


    data object FlashcardGeneration : Screen() {
        override val titleRes = Res.string.uiGenerationFlashcardsScreenLabel
        override val icon: ImageVector
            get() = EvaIcons.Outline.Plus
        override val route = "/flashcardGeneration"
    }


    data object Topics : Screen() {
        override val titleRes = Res.string.uiTopicsScreenLabel
        override val icon: ImageVector
            get() = EvaIcons.Outline.Archive
        override val route = "/topics"
    }

    @Serializable
    data class FlashcardReview(val id: String) : Screen() {
        @Transient
        override val titleRes = Res.string.uiReviewFlashcardsScreenLabel
        override val icon: ImageVector
            get() = EvaIcons.Outline.Repeat
        override val route = "/flashcard"
    }

    @Serializable
    data object SignIn : Screen() {
        override val titleRes = Res.string.uiSignIn
        override val icon: ImageVector
            get() = EvaIcons.Outline.Repeat
        override val route = "/signIn"
    }

    @Serializable
    data object AuthLogin : Screen() {
        override val titleRes = Res.string.uiSignIn
        override val icon: ImageVector
            get() = EvaIcons.Outline.Repeat
        override val route = "/auth/login"
    }


    @Serializable
    data object Logout : Screen() {
        override val titleRes: StringResource
            get() = Res.string.uiLogout
        override val icon: ImageVector
            get() = EvaIcons.Outline.LogOut
        override val route: String
            get() = "/auth/logout"

    }
}