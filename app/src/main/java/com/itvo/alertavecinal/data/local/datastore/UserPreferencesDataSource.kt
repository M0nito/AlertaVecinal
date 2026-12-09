package com.itvo.alertavecinal.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.itvo.alertavecinal.data.mapper.enumOrDefault
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/**
 * Acceso a las preferencias del usuario guardadas con Jetpack DataStore.
 * La instancia de DataStore la proporciona Hilt (di/DatabaseModule).
 */
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    /** Nombres de las claves dentro del archivo de DataStore. */
    private object Keys {
        val SEARCH_RADIUS_KM = intPreferencesKey("search_radius_km")
        val VISIBLE_CATEGORIES = stringSetPreferencesKey("visible_categories")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    /**
     * Emite las preferencias actuales y cada cambio posterior.
     * Si el archivo no se puede leer, emite los valores por defecto en lugar de fallar.
     */
    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { stored -> stored.toUserPreferences() }

    suspend fun setSearchRadius(radiusKm: Int) {
        dataStore.edit { it[Keys.SEARCH_RADIUS_KM] = radiusKm }
    }

    suspend fun setVisibleCategories(categories: Set<IncidentCategory>) {
        dataStore.edit { it[Keys.VISIBLE_CATEGORIES] = categories.map { category -> category.name }.toSet() }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    /** Convierte lo guardado en DataStore al modelo del dominio, usando valores por defecto si falta algo. */
    private fun Preferences.toUserPreferences(): UserPreferences {
        val defaults = UserPreferences()

        val storedCategories = this[Keys.VISIBLE_CATEGORIES]
            ?.mapNotNull { name -> IncidentCategory.entries.firstOrNull { it.name == name } }
            ?.toSet()

        return UserPreferences(
            searchRadiusKm = this[Keys.SEARCH_RADIUS_KM] ?: defaults.searchRadiusKm,
            visibleCategories = storedCategories?.takeIf { it.isNotEmpty() } ?: defaults.visibleCategories,
            themeMode = this[Keys.THEME_MODE]?.let { enumOrDefault(it, defaults.themeMode) } ?: defaults.themeMode
        )
    }

    companion object {
        /** Nombre del archivo de DataStore en el almacenamiento interno de la app. */
        const val FILE_NAME = "user_preferences"
    }
}