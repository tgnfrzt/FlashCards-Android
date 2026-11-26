package com.example.flashcards.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.flashcards.data.tools.DocumentMerger
import com.example.flashcards.data.tools.PdfToDocxConverter
import com.example.flashcards.data.tools.SelectedMergeItem
import com.example.flashcards.ui.components.AppTopBar
import com.example.flashcards.ui.components.LoadingDialog
import kotlinx.coroutines.launch

@Composable
fun ToolsScreen(
    converter: PdfToDocxConverter,
    merger: DocumentMerger
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isProcessing by remember { mutableStateOf(false) }
    var processingMessage by remember { mutableStateOf("") }

    // PDF to DOCX pickers
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedPdfUri = uri
        }
    }

    val createDocxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
    ) { destUri ->
        if (destUri != null && selectedPdfUri != null) {
            scope.launch {
                isProcessing = true
                processingMessage = "Se convertește PDF în DOCX..."
                try {
                    val outputStream = context.contentResolver.openOutputStream(destUri)
                    if (outputStream != null) {
                        val result = converter.convertPdfToDocx(selectedPdfUri!!, outputStream)
                        if (result.isSuccess) {
                            snackbarHostState.showSnackbar("Fișierul DOCX a fost salvat cu succes!")
                        } else {
                            snackbarHostState.showSnackbar("Eroare la conversie.")
                        }
                    }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Eroare: ${e.message}")
                } finally {
                    isProcessing = false
                    selectedPdfUri = null
                }
            }
        }
    }

    // Merger pickers
    val selectedMergeItems = remember { mutableStateListOf<SelectedMergeItem>() }
    val multiFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        for (uri in uris) {
            val mime = context.contentResolver.getType(uri) ?: "*/*"
            val name = uri.lastPathSegment ?: "fișier"
            selectedMergeItems.add(SelectedMergeItem(uri, name, mime))
        }
    }

    val createMergedPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        if (destUri != null && selectedMergeItems.isNotEmpty()) {
            scope.launch {
                isProcessing = true
                processingMessage = "Se unesc fișierele într-un PDF mare..."
                try {
                    val outputStream = context.contentResolver.openOutputStream(destUri)
                    if (outputStream != null) {
                        val result = merger.mergeToPdf(selectedMergeItems.toList(), outputStream)
                        if (result.isSuccess) {
                            snackbarHostState.showSnackbar("PDF-ul mare a fost creat și salvat cu succes!")
                            selectedMergeItems.clear()
                        } else {
                            snackbarHostState.showSnackbar("Eroare la unirea fișierelor.")
                        }
                    }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Eroare: ${e.message}")
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    if (isProcessing) {
        LoadingDialog(processingMessage)
    }

    Scaffold(
        topBar = { AppTopBar(title = "Instrumente & Utilitare") },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Tool 1: Conversie PDF ➔ DOCX ────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Transform, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Conversie PDF ➔ DOCX", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Transformă fișiere PDF mari în documente Word (.docx) editabile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (selectedPdfUri != null) "PDF Selectat! Apasă pentru a schimba" else "Selectează Fișierul PDF")
                    }

                    if (selectedPdfUri != null) {
                        Button(
                            onClick = {
                                createDocxLauncher.launch("document_convertit.docx")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Salvează ca DOCX")
                        }
                    }
                }
            }

            // ── Tool 2: Combinare Fișiere ➔ PDF Mare ────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MergeType, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Unificare Fișiere ➔ PDF Mare", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Combină imagini (JPG, PNG), fișiere PDF și DOCX într-un singur fișier PDF mare.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            multiFilePickerLauncher.launch(arrayOf("image/*", "application/pdf", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Selectează Fișiere / Poze (${selectedMergeItems.size} selectate)")
                    }

                    if (selectedMergeItems.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            selectedMergeItems.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}. ${item.fileName}", style = MaterialTheme.typography.bodySmall)
                                    IconButton(
                                        onClick = { selectedMergeItems.removeAt(idx) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                createMergedPdfLauncher.launch("document_unificat.pdf")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Unește într-un PDF Mare")
                        }
                    }
                }
            }
        }
    }
}
