package com.projekt.makyboo.ui.onboarding

import androidx.lifecycle.ViewModel
import com.projekt.makyboo.data.import.CatalogImportManager
import com.projekt.makyboo.data.import.ImportStatus
import com.projekt.makyboo.data.import.ImportTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(
    private val importManager: CatalogImportManager
) : ViewModel() {

    private val _selected = MutableStateFlow(ImportTier.SMALL)
    val selected : StateFlow<ImportTier> = _selected.asStateFlow()

    val status : StateFlow<ImportStatus> = importManager.status

    fun select(tier : ImportTier) {
        _selected.value = tier
    }

    fun start() {
        if (importManager.status.value is ImportStatus.Running) return
        importManager.start(_selected.value)
    }

}