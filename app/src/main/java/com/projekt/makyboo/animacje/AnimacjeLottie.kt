package com.projekt.makyboo.animacje

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.projekt.makyboo.R

@Composable
fun AnimacjeLottie(modifier: Modifier = Modifier) {
    val icon = if (isSystemInDarkTheme()) R.raw.sluchawki_j_m else R.raw.sluchawki_c_m

    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(icon))

    OutlinedButton(onClick = {}) {
        Row() {
            LottieAnimation(
                modifier = Modifier.size(32.dp),
                composition = composition,
                iterations = LottieConstants.IterateForever
            )
        }
    }
}