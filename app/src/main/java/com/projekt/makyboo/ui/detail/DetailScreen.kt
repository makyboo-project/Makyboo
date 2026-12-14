package com.projekt.makyboo.ui.detail

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projekt.makyboo.ui.home.HomeViewModel

@Composable
fun DetailScreen(
    modifier: Modifier = Modifier,
    onBack : () -> Unit,
    viewModel : HomeViewModel = viewModel(),
    onItemClick : (Int) -> Unit
) {

    Scaffold() { }
}