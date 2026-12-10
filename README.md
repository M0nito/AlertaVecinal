AlertaVecinal 📍
Plataforma de reporte ciudadano geolocalizado para Android. Permite a los ciudadanos reportar incidencias urbanas (baches, alumbrado, basura, fugas de agua, seguridad) con foto y ubicación GPS, validarlas de forma comunitaria y dar seguimiento a su ciclo de vida en tiempo real, incluso sin conexión a internet.
> Proyecto integrador · Desarrollo de Aplicaciones para Dispositivos Móviles
> Unidad temática: Persistencia de datos · Docente: Ambrosio Cardoso Jiménez
> Instituto Tecnológico del Valle de Oaxaca (ITVO)
---
Contenido
Funcionalidades
Stack tecnológico
Arquitectura
Persistencia híbrida y modo sin conexión
Seguridad
Configuración del proyecto (credenciales)
Pruebas unitarias
Notas importantes
---
Funcionalidades
Flujo	Descripción
Autenticación	Registro e inicio de sesión con correo y contraseña (Firebase Auth). La sesión se conserva al cerrar la app.
Ajustes	Radio de búsqueda (1–20 km), categorías visibles y tema (sistema/claro/oscuro), persistidos con Jetpack DataStore.
Mapa interactivo	Incidencias cercanas en OpenStreetMap con marcadores de color por categoría. Los resueltos y los no sincronizados se ven semitransparentes. Filtro por categoría desde el propio mapa. Funciona sin conexión con los datos guardados en Room.
Nuevo reporte	Título, descripción, categoría, GPS automático y foto desde cámara o galería. La imagen se comprime (máx. 1280 px, JPEG 75 %) antes de subirse.
Validación comunitaria	Cada ciudadano puede confirmar una incidencia una sola vez (voto único por usuario). El autor no puede votar su propio reporte.
Seguimiento	Ciclo de vida Pendiente → En revisión → Resuelto, actualizado en tiempo real en todos los dispositivos.
---
Stack tecnológico
Área	Tecnología
Lenguaje / UI	Kotlin 2.1 · Jetpack Compose · Material 3 · Navigation Compose (rutas tipadas)
Arquitectura	Clean Architecture (`presentation`, `domain`, `data`, `di`) · MVVM · Flujo unidireccional (UDF)
Inyección de dependencias	Dagger Hilt (`@Binds` para contratos del dominio)
Asincronía	Kotlin Coroutines · `Flow` / `StateFlow`
Nube	Firebase Authentication · Cloud Firestore (tiempo real, consultas por geohash con GeoFire) · Supabase Storage (fotos)
Local	Room (caché de reportes + cola de sincronización) · Jetpack DataStore (preferencias)
Segundo plano	WorkManager (sincroniza la cola offline cuando vuelve la red)
Mapas y sensores	OpenStreetMap (osmdroid) · Fused Location Provider · Cámara / Photo Picker
Imágenes	Coil
Pruebas	JUnit 4 · MockK · Turbine · kotlinx-coroutines-test
> **¿Por qué Supabase Storage y OpenStreetMap?** Desde 2026, Firebase Storage exige el plan de pago Blaze y Google Maps exige una cuenta de facturación. Ambas alternativas son gratuitas y no requieren tarjeta. Gracias a Clean Architecture, el dominio no depende de ninguna de estas decisiones.
---
Arquitectura
Diagrama de capas
```mermaid
flowchart TB
    subgraph presentation["presentation · Jetpack Compose"]
        UI["Pantallas<br/>Auth · Mapa · Nuevo reporte · Detalle · Ajustes"]
        VM["ViewModels<br/>UiState · UiEvent"]
    end

    subgraph domain["domain · Kotlin puro (sin Android ni SDKs)"]
        UC["Casos de uso<br/>CreateReport · GetNearbyIncidents · VoteIncident<br/>UpdateIncidentStatus · Login · Register · ..."]
        CONTRACTS["Contratos<br/>IncidentRepository · AuthRepository<br/>PreferencesRepository · LocationTracker"]
        MODELS["Modelos<br/>IncidentReport · UserPreferences · GeoLocation"]
    end

    subgraph data["data · implementaciones"]
        REPOS["Repositorios Impl + Mappers<br/>toDomain() · toEntity() · toDto()"]
        ROOM[("Room<br/>caché + cola offline")]
        DS[("DataStore<br/>preferencias")]
        FS[("Cloud Firestore")]
        AUTH["Firebase Auth"]
        SB[("Supabase Storage")]
        GPS["Fused Location"]
        WM["WorkManager"]
    end

    DI["di · Hilt<br/>CloudModule · DatabaseModule · LocationModule<br/>RepositoryModule · UseCaseModule"]

    UI --> VM --> UC --> CONTRACTS
    UC --> MODELS
    REPOS -. implementa .-> CONTRACTS
    REPOS --> ROOM
    REPOS --> DS
    REPOS --> FS
    REPOS --> AUTH
    REPOS --> SB
    GPS -. implementa .-> CONTRACTS
    WM --> UC
    DI -. provee .-> VM
    DI -. provee .-> UC
    DI -. provee .-> REPOS
```
Regla de dependencia
`presentation` → depende de `domain`.
`data` → depende de `domain` (implementa sus interfaces).
`domain` → no depende de nadie: solo `kotlin.*` y `kotlinx.coroutines`.
`di` → conecta las implementaciones de `data` con los contratos de `domain`.
Esta regla se verifica automáticamente con la prueba `DomainPurityTest`, que falla si algún archivo de `domain` importa `android.*`, `androidx.*`, `com.google.*`, `javax.*` o paquetes de otras capas.
Además, los casos de uso no usan `@Inject` (librería externa `javax.inject`): se crean en `di/UseCaseModule`, de modo que el dominio queda 100 % libre de frameworks.
Estructura de paquetes
```
app/src/main/java/com/itvo/alertavecinal/
├── AlertaVecinalApp.kt          # @HiltAndroidApp, WorkManager y osmdroid
├── MainActivity.kt              # @AndroidEntryPoint
├── domain/                      # Kotlin puro
│   ├── model/                   # IncidentReport, NewIncidentReport, UserPreferences, GeoLocation…
│   ├── repository/              # IncidentRepository, AuthRepository, PreferencesRepository
│   ├── location/                # LocationTracker
│   ├── usecase/                 # auth/, incident/, preferences/
│   └── util/                    # DomainResult, DomainError
├── data/
│   ├── local/                   # Room (entity, dao, db) y DataStore
│   ├── remote/                  # DTOs, Firebase (Auth, Firestore) y Supabase
│   ├── mapper/                  # toDomain(), toEntity(), toIncidentDto()…
│   ├── repository/              # Implementaciones de los contratos
│   ├── location/                # FusedLocationTracker
│   ├── sync/                    # SyncPendingReportsWorker + SyncScheduler
│   └── util/                    # safeCall, GeoBounds, ImageCompressor
├── di/                          # Módulos de Hilt
└── presentation/
    ├── auth/ · map/ · newreport/ · detail/ · settings/
    ├── navigation/ · theme/ · components/ · util/
    └── main/                    # MainViewModel (sesión y tema)
```
Cada pantalla sigue el mismo patrón: `XContract.kt` (`UiState` + `UiEvent` sellado), `XViewModel.kt` y `XScreen.kt`.
---
Persistencia híbrida y modo sin conexión
Room es la fuente única de verdad: la interfaz siempre lee de Room. Firestore actualiza Room en tiempo real cuando hay conexión; sin conexión, el mapa sigue mostrando lo último guardado.
Creación de un reporte (con o sin internet)
```mermaid
sequenceDiagram
    actor U as Ciudadano
    participant VM as NewReportViewModel
    participant UC as CreateReportUseCase
    participant R as IncidentRepositoryImpl
    participant DB as Room
    participant WM as WorkManager
    participant SB as Supabase Storage
    participant FS as Cloud Firestore

    U->>VM: Enviar reporte
    VM->>UC: invoke(NewIncidentReport)
    UC->>UC: Validar reglas de negocio
    UC->>R: createIncident(reporte, autor)
    R->>R: Comprimir foto (1280 px, JPEG 75 %)
    R->>DB: Guardar en cola y caché (PENDING)
    DB-->>U: El reporte aparece en el mapa al instante
    R->>WM: Programar sincronización (requiere red)
    Note over WM: Se ejecuta en cuanto hay conexión
    WM->>R: syncPendingIncidents()
    R->>SB: Subir foto a {uid}/{id}.jpg
    R->>FS: Guardar documento con geohash
    R->>DB: Marcar como SYNCED
    FS-->>U: Otros dispositivos lo reciben en tiempo real
```
Modelo de datos en Firestore
```
incidents/{incidentId}
    title, description, category, status
    latitude, longitude, geohash
    photoUrl, authorId, authorName
    confirmations, createdAt, updatedAt
    └── confirmations/{userId}      ← un documento por votante (voto único)
            userId, createdAt
```
Búsqueda por cercanía: se guarda el `geohash` de cada reporte y se consultan los rangos que cubren el círculo de búsqueda (GeoFire). El caso de uso recorta el resultado exacto con la fórmula de Haversine.
Voto único: el id del documento de voto es el `uid` del usuario, y el voto se registra con una transacción que crea el voto y suma +1 de forma atómica.
---
Seguridad
Cloud Firestore — `firestore.rules`
Lectura controlada: solo usuarios autenticados.
Creación: solo autenticados, con `authorId` igual a su `uid`, estado inicial `PENDIENTE`, 0 votos y campos validados (longitud de título y descripción, categoría válida, coordenadas en rango).
Validación de autoría: solo el autor cambia el estado, y solo un paso adelante.
Voto: solo +1, solo si no es el autor y no había votado (documento de voto creado en la misma operación).
Borrado: prohibido.
Comprobación: una petición sin sesión a la API REST de Firestore responde `403 PERMISSION_DENIED`.
Supabase Storage — `supabase/storage_policies.sql`
Lectura pública de las fotos (bucket público).
Subida y reemplazo solo con un token válido de Firebase del proyecto y solo dentro de la carpeta del propio usuario (`{uid}/...`).
---
Configuración del proyecto (credenciales)
Por seguridad, las credenciales no están en el repositorio. Para ejecutar el proyecto:
Requisitos
Android Studio reciente con JDK 21 (Settings → Build Tools → Gradle → Gradle JDK).
Gradle 8.11.1 (incluido en el wrapper) · AGP 8.9.1 · Kotlin 2.1.20.
Dispositivo o emulador con Android 8.0 (API 26) o superior y Google Play Services.
1. Firebase
   Crear un proyecto en Firebase Console.
   Agregar una app Android con el paquete `com.itvo.alertavecinal`.
   Descargar `google-services.json` y colocarlo en `app/`.
   Authentication → Método de acceso → habilitar Correo electrónico/contraseña.
   Firestore Database → crear base de datos (edición estándar, id `(default)`).
   Firestore → Reglas → pegar el contenido de `firestore.rules` → Publicar.
2. Supabase (fotos)
   Crear un proyecto gratuito en supabase.com.
   Storage → crear el bucket `incident-photos`: público, límite de 2 MB, tipo `image/jpeg`.
   Authentication → Third-Party Auth → agregar Firebase con el Project ID de Firebase.
   SQL Editor → ejecutar `supabase/storage_policies.sql`. Si el Project ID de Firebase es distinto, reemplazar `alertavecinal-530eb` en el archivo.
3. Claves locales
   Copiar las claves en `local.properties` (raíz del proyecto, ignorado por Git):
```properties
SUPABASE_URL=https://<tu-proyecto>.supabase.co
SUPABASE_KEY=<tu-publishable-key>
```
`SUPABASE_URL`: solo la dirección base, sin `/rest/v1` y sin `/` al final.
`SUPABASE_KEY`: la clave publishable (`sb_publishable_…`) o anon. Nunca la `secret` / `service_role`.
El archivo `local.defaults.properties` contiene valores de ejemplo para que el proyecto compile sin claves reales.
4. Ejecutar
   Sync Project with Gradle Files.
   Seleccionar la configuración `app` y ejecutar ▶.
---
Pruebas unitarias
Ejecutar desde Android Studio: clic derecho sobre `app/src/test/java/com.itvo.alertavecinal` → Run 'Tests in…', o por terminal:
```bash
./gradlew testDebugUnitTest
```
Clase	Qué verifica	Pruebas
`DomainPurityTest`	`domain` no importa Android, SDKs ni otras capas	3
`CreateReportUseCaseTest`	Validaciones del formulario, sesión requerida, textos limpios y autor correcto (MockK)	7
`GetNearbyIncidentsUseCaseTest`	Filtro por radio y categoría, orden por cercanía y recálculo al cambiar ajustes (fakes + Turbine)	3
`AuthViewModelTest`	Estados de la UI, mensajes de error y llamadas al repositorio	6
---
Notas importantes
Redes que bloquean Firebase: algunas redes Wi-Fi institucionales bloquean los servicios de Firebase. Si el registro o la sincronización se quedan cargando, usar datos móviles o un hotspot.
Supabase gratuito se pausa tras 7 días sin actividad. Reactivarlo desde el panel (Restore project) antes de usar la app.
Mosaicos del mapa: OpenStreetMap guarda en caché los mosaicos ya vistos, así que el mapa se muestra sin conexión en las zonas visitadas.
---
Autor: Rodrigo Roman Vazquez Perez — Ingeniería Informática, 7.º semestre, Grupo A · ITVO