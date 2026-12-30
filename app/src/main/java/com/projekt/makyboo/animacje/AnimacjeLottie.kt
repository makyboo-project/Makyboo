package com.projekt.makyboo.animacje

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.projekt.makyboo.R
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.animateLottieCompositionAsState
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter

@Composable
fun AnimacjeLottie(modifier: Modifier = Modifier) {
    val headphones = if (isSystemInDarkTheme()) R.raw.sluchawki_j_m else R.raw.sluchawki_c_m
    val bookmark = R.raw.bookmarktest

    val context = LocalContext.current

    val compositionH by rememberLottieComposition(
        LottieCompositionSpec.JsonString(
            context.resources.openRawResource(headphones)
                .bufferedReader()
                .use { it.readText() }
        )
    )

    val compositionB by rememberLottieComposition(
        LottieCompositionSpec.JsonString(
            context.resources.openRawResource(bookmark)
                .bufferedReader()
                .use { it.readText() }
        )
    )

    val progressB by animateLottieCompositionAsState(
        composition = compositionB,
        iterations = Compottie.IterateForever
    )

    val progressH by animateLottieCompositionAsState(
        composition = compositionH,
        iterations = Compottie.IterateForever
    )

    OutlinedButton(onClick = {}) {
        Row() {
            Image(
                painter = rememberLottiePainter(
                    composition = compositionB,
                    progress = { progressB }
                ),
                contentDescription = "",
                modifier = Modifier.size(32.dp)
            )
            Image(
                painter = rememberLottiePainter(
                    composition = compositionH,
                    progress = { progressH }
                ),
                contentDescription = "",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}