package com.itvo.alertavecinal.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.itvo.alertavecinal.BuildConfig
import com.itvo.alertavecinal.data.remote.firebase.FirebaseAuthDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import javax.inject.Singleton

/** Servicios en la nube: Firebase (Auth, Firestore) y Supabase (Storage). */
@Module
@InstallIn(SingletonComponent::class)
object CloudModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Cliente de Supabase solo con Storage.
     * Cada petición envía el token de Firebase del usuario (Third-Party Auth).
     */
    @Provides
    @Singleton
    fun provideSupabaseClient(authDataSource: FirebaseAuthDataSource): SupabaseClient =
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            accessToken = { authDataSource.getIdToken() }
            install(Storage)
        }
}