package com.example.template.ui.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.template.core.ui.generated.resources.Res
import com.example.template.core.ui.generated.resources.ui_google_brand_web_dark_rd
import org.jetbrains.compose.resources.painterResource

@Composable
fun GoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Sign in with Google"
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
    ) {
        Image(
            painter = painterResource(Res.drawable.ui_google_brand_web_dark_rd),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
        )
    }
}