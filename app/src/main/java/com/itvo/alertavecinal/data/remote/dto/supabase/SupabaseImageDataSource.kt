package com.itvo.alertavecinal.data.remote.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.io.File
import javax.inject.Inject

/**
 * Sube las fotos de evidencia al bucket público "incident-photos" de Supabase Storage.
 * Cada usuario escribe solo dentro de su carpeta: {userId}/{incidentId}.jpg
 * (las reglas del bucket validan que la carpeta coincida con el usuario del token).
 */
class SupabaseImageDataSource @Inject constructor(
    private val supabase: SupabaseClient
) {

    /**
     * Sube la foto local y devuelve su URL pública.
     * Si se reintenta (por ejemplo, tras perder la conexión), reemplaza el archivo anterior.
     */
    suspend fun uploadIncidentPhoto(userId: String, incidentId: String, localPath: String): String {
        val file = File(localPath)
        require(file.exists()) { "No se encontró la foto en el dispositivo: $localPath" }

        val remotePath = "$userId/$incidentId.jpg"
        val bucket = supabase.storage.from(BUCKET_NAME)

        bucket.upload(remotePath, file.readBytes()) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }

        return bucket.publicUrl(remotePath)
    }

    companion object {
        /** Debe coincidir exactamente con el nombre del bucket creado en Supabase. */
        const val BUCKET_NAME = "incident-photos"
    }
}