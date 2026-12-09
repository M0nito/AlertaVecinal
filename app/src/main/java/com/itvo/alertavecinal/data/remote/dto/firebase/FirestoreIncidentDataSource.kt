package com.itvo.alertavecinal.data.remote.firebase

import com.firebase.geofire.GeoFireUtils
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.itvo.alertavecinal.data.mapper.toFirestoreMap
import com.itvo.alertavecinal.data.mapper.toIncidentDto
import com.itvo.alertavecinal.data.remote.dto.IncidentDto
import com.itvo.alertavecinal.data.remote.dto.IncidentFields
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import com.firebase.geofire.GeoLocation as GeoFireLocation

/**
 * Acceso a la colección "incidents" de Cloud Firestore.
 * - Consultas por cercanía con geohash (GeoFire).
 * - Escucha en tiempo real con snapshot listeners.
 * - Voto único por usuario mediante transacción.
 * Lanza las excepciones de Firestore; el repositorio las traduce a DomainError.
 */
class FirestoreIncidentDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val incidents
        get() = firestore.collection(IncidentFields.COLLECTION)

    /** Calcula el geohash de una ubicación (se guarda en cada reporte). */
    fun geohashFor(location: GeoLocation): String =
        GeoFireUtils.getGeoHashForLocation(GeoFireLocation(location.latitude, location.longitude))

    /**
     * Emite en tiempo real los reportes dentro de los "cuadros" geohash
     * que cubren el círculo de [radiusKm] alrededor de [center].
     * Solo emite cuando TODOS los cuadros respondieron al menos una vez,
     * para no entregar listas incompletas.
     */
    fun observeNearby(center: GeoLocation, radiusKm: Int): Flow<List<IncidentDto>> = callbackFlow {
        val bounds = GeoFireUtils.getGeoHashQueryBounds(
            GeoFireLocation(center.latitude, center.longitude),
            radiusKm * 1000.0

        )

        // Resultado más reciente de cada cuadro y si ya respondió
        val resultsPerBound = MutableList(bounds.size) { emptyList<IncidentDto>() }
        val hasResponded = BooleanArray(bounds.size)

        val registrations = bounds.mapIndexed { index, bound ->
            incidents
                .orderBy(IncidentFields.GEOHASH)
                .startAt(bound.startHash)
                .endAt(bound.endHash)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener

                    // Sin conexión no usamos la caché interna de Firestore: el mapa se alimenta de Room
                    if (snapshot.metadata.isFromCache) return@addSnapshotListener

                    synchronized(resultsPerBound) {
                        resultsPerBound[index] = snapshot.documents.mapNotNull { it.toIncidentDto() }
                        hasResponded[index] = true

                        if (hasResponded.all { it }) {
                            trySend(resultsPerBound.flatten().distinctBy { it.id })
                        }
                    }
                }
        }

        awaitClose { registrations.forEach { it.remove() } }
    }

    /** Emite un reporte y sus cambios en tiempo real (null si no existe o fue borrado). */
    fun observeIncident(incidentId: String): Flow<IncidentDto?> = callbackFlow {
        val registration = incidents.document(incidentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.takeIf { it.exists() }?.toIncidentDto())
            }

        awaitClose { registration.remove() }
    }

    /** Crea o reemplaza el documento usando el id del DTO (el mismo id generado en el teléfono). */
    suspend fun saveIncident(dto: IncidentDto) {
        incidents.document(dto.id).set(dto.toFirestoreMap()).await()
    }

    /**
     * Registra el voto de [userId] y suma 1 al contador, todo en una transacción.
     * Si el voto ya existe lanza ALREADY_EXISTS (se traduce a DomainError.AlreadyVoted).
     */
    suspend fun confirmIncident(incidentId: String, userId: String) {
        val incidentRef = incidents.document(incidentId)
        val voteRef = incidentRef.collection(IncidentFields.CONFIRMATIONS_COLLECTION).document(userId)
        val now = System.currentTimeMillis()

        firestore.runTransaction { transaction ->
            // En una transacción, primero se leen todos los datos y después se escribe
            if (!transaction.get(incidentRef).exists()) {
                throw FirebaseFirestoreException(
                    "El reporte no existe",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }
            if (transaction.get(voteRef).exists()) {
                throw FirebaseFirestoreException(
                    "El usuario ya confirmó este reporte",
                    FirebaseFirestoreException.Code.ALREADY_EXISTS
                )
            }

            transaction.set(
                voteRef,
                mapOf(
                    IncidentFields.VOTER_ID to userId,
                    IncidentFields.CREATED_AT to now
                )
            )
            transaction.update(
                incidentRef,
                mapOf(
                    IncidentFields.CONFIRMATIONS to FieldValue.increment(1),
                    IncidentFields.UPDATED_AT to now
                )
            )
        }.await()
    }

    /** Emite true si existe el documento de voto de [userId] en ese reporte. */
    fun observeHasUserConfirmed(incidentId: String, userId: String): Flow<Boolean> = callbackFlow {
        val registration = incidents.document(incidentId)
            .collection(IncidentFields.CONFIRMATIONS_COLLECTION)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.exists() == true)
            }

        awaitClose { registration.remove() }
    }

    /** Cambia el estado del ciclo de vida del reporte. */
    suspend fun updateStatus(incidentId: String, newStatus: IncidentStatus) {
        incidents.document(incidentId)
            .update(
                mapOf(
                    IncidentFields.STATUS to newStatus.name,
                    IncidentFields.UPDATED_AT to System.currentTimeMillis()
                )
            )
            .await()
    }
}