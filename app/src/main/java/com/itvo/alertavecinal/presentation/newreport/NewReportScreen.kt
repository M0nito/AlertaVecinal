package com.itvo.alertavecinal.presentation.newreport

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.usecase.incident.CreateReportUseCase
import com.itvo.alertavecinal.presentation.util.LOCATION_PERMISSIONS
import com.itvo.alertavecinal.presentation.util.hasLocationPermission
import com.itvo.alertavecinal.presentation.util.hasPermission
import com.itvo.alertavecinal.presentation.util.label
import java.io.File
import java.util.Locale

@Composable
fun NewReportScreen(
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: NewReportViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // --- Permiso y ubicación ---
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onEvent(NewReportUiEvent.LocationPermissionResult(results.values.any { it }))
    }

    LaunchedEffect(Unit) {
        if (context.hasLocationPermission()) {
            viewModel.onEvent(NewReportUiEvent.LocationPermissionResult(true))
        } else {
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    // --- Cámara ---
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) pendingCameraUri?.let { viewModel.onEvent(NewReportUiEvent.PhotoSelected(it)) }
    }

    val launchCamera: () -> Unit = {
        val uri = context.createCameraImageUri()
        pendingCameraUri = uri.toString()
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera() else viewModel.onEvent(NewReportUiEvent.CameraPermissionDenied)
    }

    // --- Galería (no requiere permiso) ---
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.onEvent(NewReportUiEvent.PhotoSelected(it.toString())) }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onCreated()
    }

    NewReportContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onTakePhoto = {
            if (context.hasPermission(Manifest.permission.CAMERA)) launchCamera()
            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        },
        onPickFromGallery = {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onRequestLocationPermission = { locationPermissionLauncher.launch(LOCATION_PERMISSIONS) }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewReportContent(
    state: NewReportUiState,
    onEvent: (NewReportUiEvent) -> Unit,
    onBack: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onRequestLocationPermission: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(NewReportUiEvent.ErrorShown)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo reporte") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Foto ---
            PhotoSection(
                photoUri = state.photoUri,
                onTakePhoto = onTakePhoto,
                onPickFromGallery = onPickFromGallery,
                onRemove = { onEvent(NewReportUiEvent.RemovePhoto) }
            )

            // --- Título ---
            OutlinedTextField(
                value = state.title,
                onValueChange = { onEvent(NewReportUiEvent.TitleChanged(it)) },
                label = { Text("Título") },
                placeholder = { Text("Ej. Bache profundo en Av. Universidad") },
                singleLine = true,
                supportingText = { Text("${state.title.length} / ${CreateReportUseCase.MAX_TITLE_LENGTH}") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            // --- Descripción ---
            OutlinedTextField(
                value = state.description,
                onValueChange = { onEvent(NewReportUiEvent.DescriptionChanged(it)) },
                label = { Text("Descripción") },
                placeholder = { Text("Describe el problema y alguna referencia del lugar") },
                minLines = 3,
                maxLines = 6,
                supportingText = { Text("${state.description.length} / ${CreateReportUseCase.MAX_DESCRIPTION_LENGTH}") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            // --- Categoría ---
            Text("Categoría", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IncidentCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.category == category,
                        onClick = { onEvent(NewReportUiEvent.CategorySelected(category)) },
                        label = { Text(category.label) }
                    )
                }
            }

            // --- Ubicación ---
            LocationSection(
                state = state,
                onRefresh = { onEvent(NewReportUiEvent.RefreshLocation) },
                onRequestPermission = onRequestLocationPermission
            )

            // --- Enviar ---
            Button(
                onClick = { onEvent(NewReportUiEvent.Submit) },
                enabled = !state.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Enviar reporte")
                }
            }
        }
    }
}

@Composable
private fun PhotoSection(
    photoUri: String?,
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        if (photoUri != null) {
            Box {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Foto de evidencia",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                FilledTonalIconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Quitar foto")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Agrega una foto como evidencia",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onTakePhoto) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Cámara")
                    }
                    OutlinedButton(onClick = onPickFromGallery) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Galería")
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationSection(
    state: NewReportUiState,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Ubicación", style = MaterialTheme.typography.titleSmall)
                val text = when {
                    !state.hasLocationPermission -> "Sin permiso de ubicación"
                    state.isLocating -> "Obteniendo ubicación…"
                    state.location != null -> String.format(
                        Locale.US, "%.5f, %.5f",
                        state.location.latitude, state.location.longitude
                    )
                    else -> "No disponible"
                }
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (state.isLocating) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else if (!state.hasLocationPermission) {
                TextButton(onClick = onRequestPermission) { Text("Permitir") }
            } else {
                TextButton(onClick = onRefresh) { Text("Actualizar") }
            }
        }
    }
}

/** Crea un archivo temporal para que la app de cámara guarde ahí la foto. */
private fun Context.createCameraImageUri(): Uri {
    val directory = File(cacheDir, "camera").apply { mkdirs() }
    val file = File(directory, "photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
}