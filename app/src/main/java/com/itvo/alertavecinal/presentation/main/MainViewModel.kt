package com.itvo.alertavecinal.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.usecase.auth.ObserveCurrentUserUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.GetUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Estado global: ¿hay sesión? y ¿qué tema usar? */
data class MainUiState(
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

@HiltViewModel
class MainViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    getUserPreferences: GetUserPreferencesUseCase
) : ViewModel() {

    val uiState: StateFlow<MainUiState> =
        combine(observeCurrentUser(), getUserPreferences()) { user, preferences ->
            MainUiState(
                isLoading = false,
                isLoggedIn = user != null,
                themeMode = preferences.themeMode
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState()
        )
}
