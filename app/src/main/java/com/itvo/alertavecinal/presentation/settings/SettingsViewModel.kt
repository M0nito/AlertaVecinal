package com.itvo.alertavecinal.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itvo.alertavecinal.domain.usecase.auth.LogoutUseCase
import com.itvo.alertavecinal.domain.usecase.auth.ObserveCurrentUserUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.GetUserPreferencesUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateSearchRadiusUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateThemeModeUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateVisibleCategoriesUseCase
import com.itvo.alertavecinal.domain.util.onError
import com.itvo.alertavecinal.presentation.util.toMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    getUserPreferences: GetUserPreferencesUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val updateSearchRadius: UpdateSearchRadiusUseCase,
    private val updateVisibleCategories: UpdateVisibleCategoriesUseCase,
    private val updateThemeMode: UpdateThemeModeUseCase,
    private val logout: LogoutUseCase
) : ViewModel() {

    /** Valor temporal del radio mientras el usuario arrastra el control. */
    private val draftRadius = MutableStateFlow<Int?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        getUserPreferences(),
        observeCurrentUser(),
        draftRadius,
        errorMessage
    ) { preferences, user, draft, error ->
        SettingsUiState(
            isLoading = false,
            userName = user?.displayName.orEmpty(),
            userEmail = user?.email.orEmpty(),
            radiusKm = draft ?: preferences.searchRadiusKm,
            visibleCategories = preferences.visibleCategories,
            themeMode = preferences.themeMode,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.RadiusChanged -> draftRadius.value = event.radiusKm

            SettingsUiEvent.RadiusChangeFinished -> {
                val radius = draftRadius.value ?: return
                viewModelScope.launch {
                    updateSearchRadius(radius).onError { errorMessage.value = it.toMessage() }
                    draftRadius.value = null
                }
            }

            is SettingsUiEvent.CategoryToggled -> {
                val current = uiState.value.visibleCategories
                val updated = if (event.category in current) current - event.category else current + event.category
                viewModelScope.launch {
                    updateVisibleCategories(updated).onError { errorMessage.value = it.toMessage() }
                }
            }

            is SettingsUiEvent.ThemeSelected -> viewModelScope.launch { updateThemeMode(event.mode) }

            SettingsUiEvent.Logout -> viewModelScope.launch { logout() }

            SettingsUiEvent.ErrorShown -> errorMessage.value = null
        }
    }
}