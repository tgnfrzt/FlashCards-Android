package com.example.flashcards.ui.screens.importflow

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.flashcards.ui.components.*

@Composable
fun ImportScreen(
    onBack: () -> Unit,
    onNavigateToReview: (String) -> Unit,
    viewModel: ImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val fileName = getFileName(context, uri) ?: "document"
            selectedFileName = fileName
            selectedUri = uri
        }
    }

    LaunchedEffect(uiState.navigateToReview) {
        if (uiState.navigateToReview) {
            onNavigateToReview(selectedFileName?.substringBeforeLast('.') ?: "Grup nou")
            viewModel.navigationHandled()
        }
    }

    uiState.error?.let { err ->
        ErrorDialog(
            title = "Eroare la import",
            message = err,
            onDismiss = { viewModel.errorShown() }
        )
    }

    if (uiState.isLoading) {
        LoadingDialog(uiState.loadingMessage)
    }

    Scaffold(
        topBar = { AppTopBar(title = "Importă document", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Instructions card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Cum funcționează", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "1. Selectează un fișier .docx sau .pdf cu materialul de studiu.\n" +
                        "2. AI-ul extrage întrebările și răspunsurile.\n" +
                        "3. Revizuiești și editezi cardurile generate.\n" +
                        "4. Salvezi grupul de flashcarduri.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // File picker area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 2.dp,
                        color = if (selectedUri != null) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (selectedUri != null) Icons.Default.CheckCircle else Icons.Default.UploadFile,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = if (selectedUri != null) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedFileName ?: "Niciun fișier selectat",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = if (selectedUri != null) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { filePicker.launch(arrayOf(
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                            "application/pdf"
                        )) }
                    ) {
                        Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Selectează fișier (.docx / .pdf)")
                    }
                }
            }

            // Process button
            Button(
                onClick = {
                    val uri = selectedUri ?: return@Button
                    val name = selectedFileName ?: "document"
                    viewModel.importDocument(uri, name)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedUri != null && !uiState.isLoading
            ) {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generează flashcarduri cu AI")
            }

            // Info about supported formats
            Text(
                text = "Formate suportate: .docx (Word), .pdf (cu text selectabil)\n" +
                       "PDF-urile scanate nu sunt suportate.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun getFileName(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val idx = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) result = it.getString(idx)
            }
        }
    }
    return result ?: uri.lastPathSegment
}
