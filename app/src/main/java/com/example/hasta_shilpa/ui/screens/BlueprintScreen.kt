package com.example.hasta_shilpa.ui.screens

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hasta_shilpa.model.Blueprint
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.ui.BlueprintViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlueprintScreen(viewModel: BlueprintViewModel = viewModel()) {
    val context = LocalContext.current
    val blueprintsState by viewModel.blueprints.collectAsState()
    val saveStatus by viewModel.saveStatus.collectAsState()
    val aiSuggestionState by viewModel.aiSuggestion.collectAsState()

    var productName by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var depth by remember { mutableStateOf("") }
    var materialQuantity by remember { mutableStateOf("") }
    var workHours by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showAiDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(saveStatus) {
        if (saveStatus is UiState.Success) {
            Toast.makeText(context, "Blueprint saved successfully!", Toast.LENGTH_SHORT).show()
            productName = ""
            height = ""
            width = ""
            depth = ""
            materialQuantity = ""
            workHours = ""
            notes = ""
            selectedImageUri = null
            viewModel.resetSaveStatus()
            viewModel.fetchBlueprints()
        } else if (saveStatus is UiState.Error) {
            Toast.makeText(context, (saveStatus as UiState.Error).message, Toast.LENGTH_SHORT).show()
            viewModel.resetSaveStatus()
        }
    }

    if (showAiDialog) {
        AlertDialog(
            onDismissRequest = { 
                showAiDialog = false
                viewModel.resetAiSuggestion()
            },
            title = { Text("AI Suggestion by Sutra") },
            text = {
                when (aiSuggestionState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFFC9A227))
                        }
                    }
                    is UiState.Success -> {
                        val suggestion = (aiSuggestionState as UiState.Success<Blueprint>).data
                        Column {
                            Text("Sutra suggests the following for '$productName':", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Dimensions: ${suggestion.height} x ${suggestion.width} x ${suggestion.depth} cm")
                            Text("Materials: ${suggestion.materialQuantity}")
                            Text("Work Hours: ${suggestion.workHours}")
                            if (suggestion.notes.isNotEmpty()) {
                                Text("Notes: ${suggestion.notes}")
                            }
                        }
                    }
                    is UiState.Error -> {
                        Text("Error: ${(aiSuggestionState as UiState.Error).message}", color = Color.Red)
                    }
                    else -> { Text("No suggestion found.") }
                }
            },
            confirmButton = {
                if (aiSuggestionState is UiState.Success) {
                    Button(
                        onClick = {
                            val suggestion = (aiSuggestionState as UiState.Success<Blueprint>).data
                            height = suggestion.height.toString()
                            width = suggestion.width.toString()
                            depth = suggestion.depth.toString()
                            materialQuantity = suggestion.materialQuantity
                            workHours = suggestion.workHours.toString()
                            if (suggestion.notes.isNotEmpty()) notes = suggestion.notes
                            
                            showAiDialog = false
                            viewModel.resetAiSuggestion()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723))
                    ) {
                        Text("Apply Suggestion")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showAiDialog = false
                    viewModel.resetAiSuggestion()
                }) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Blueprint & Measurement", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5DC),
                    titleContentColor = Color(0xFF3E2723)
                )
            )
        },
        containerColor = Color(0xFFF5F5DC)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Create New Blueprint",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = productName,
                            onValueChange = { productName = it },
                            label = { Text("Product Name") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = {
                                    if (productName.isNotBlank()) {
                                        viewModel.getAiSuggestion(productName)
                                        showAiDialog = true
                                    } else {
                                        Toast.makeText(context, "Enter a product name first", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Suggest", tint = Color(0xFFC9A227))
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFC9A227),
                                focusedLabelColor = Color(0xFFC9A227)
                            )
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = height,
                                onValueChange = { height = it },
                                label = { Text("Height (cm)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = width,
                                onValueChange = { width = it },
                                label = { Text("Width (cm)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = depth,
                                onValueChange = { depth = it },
                                label = { Text("Depth (cm)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                        }

                        OutlinedTextField(
                            value = materialQuantity,
                            onValueChange = { materialQuantity = it },
                            label = { Text("Material Quantity Required") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = workHours,
                            onValueChange = { workHours = it },
                            label = { Text("Estimated Work Hours") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes / Instructions") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7D6B68))
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (selectedImageUri == null) "Add Design Image (Optional)" else "Image Selected")
                        }

                        Button(
                            onClick = {
                                if (productName.isBlank() || height.isBlank() || width.isBlank() || depth.isBlank() || materialQuantity.isBlank() || workHours.isBlank()) {
                                    Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                } else {
                                    val blueprint = Blueprint(
                                        productName = productName,
                                        height = height.toDoubleOrNull() ?: 0.0,
                                        width = width.toDoubleOrNull() ?: 0.0,
                                        depth = depth.toDoubleOrNull() ?: 0.0,
                                        materialQuantity = materialQuantity,
                                        workHours = workHours.toDoubleOrNull() ?: 0.0,
                                        notes = notes
                                    )
                                    viewModel.addBlueprint(blueprint, selectedImageUri)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723)),
                            enabled = saveStatus !is UiState.Loading
                        ) {
                            if (saveStatus is UiState.Loading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Generate Blueprint")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Saved Blueprints",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            when (blueprintsState) {
                is UiState.Loading -> {
                    item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFFC9A227)) } }
                }
                is UiState.Success -> {
                    val list = (blueprintsState as UiState.Success<List<Blueprint>>).data
                    items(list) { blueprint ->
                        BlueprintCard(blueprint, context)
                    }
                }
                is UiState.Empty -> {
                    item { Text("No blueprints found.", color = Color.Gray) }
                }
                is UiState.Error -> {
                    item { Text("Error: ${(blueprintsState as UiState.Error).message}", color = Color.Red) }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun BlueprintCard(blueprint: Blueprint, context: Context) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = blueprint.productName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                IconButton(onClick = { generatePdf(blueprint, context) }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Download PDF", tint = Color(0xFFC9A227))
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Dimensions: ${blueprint.height} x ${blueprint.width} x ${blueprint.depth} cm")
            Text("Materials: ${blueprint.materialQuantity}")
            Text("Estimated Labor: ${blueprint.workHours} hours")
            if (blueprint.notes.isNotEmpty()) {
                Text("Notes: ${blueprint.notes}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

fun generatePdf(blueprint: Blueprint, context: Context) {
    val pdfDocument = PdfDocument()
    Paint()
    val titlePaint = Paint().apply {
        textSize = 24f
        isFakeBoldText = true
    }
    val contentPaint = Paint().apply {
        textSize = 16f
    }

    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas: Canvas = page.canvas

    canvas.drawText("Hasta Shilpa - Product Blueprint", 150f, 50f, titlePaint)
    canvas.drawText("Product: ${blueprint.productName}", 50f, 100f, contentPaint)
    canvas.drawText("Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}", 50f, 130f, contentPaint)
    
    canvas.drawText("Measurements:", 50f, 180f, titlePaint)
    canvas.drawText("- Height: ${blueprint.height} cm", 70f, 210f, contentPaint)
    canvas.drawText("- Width: ${blueprint.width} cm", 70f, 240f, contentPaint)
    canvas.drawText("- Depth: ${blueprint.depth} cm", 70f, 270f, contentPaint)
    
    canvas.drawText("Material Estimate:", 50f, 320f, titlePaint)
    canvas.drawText(blueprint.materialQuantity, 70f, 350f, contentPaint)
    
    canvas.drawText("Work Hours:", 50f, 400f, titlePaint)
    canvas.drawText("${blueprint.workHours} hours", 70f, 430f, contentPaint)
    
    if (blueprint.notes.isNotEmpty()) {
        canvas.drawText("Notes / Instructions:", 50f, 480f, titlePaint)
        canvas.drawText(blueprint.notes, 70f, 510f, contentPaint)
    }

    pdfDocument.finishPage(page)

    val fileName = "Blueprint_${blueprint.productName.replace(" ", "_")}.pdf"
    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

    try {
        pdfDocument.writeTo(FileOutputStream(file))
        Toast.makeText(context, "PDF saved to Documents folder", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Error generating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
    } finally {
        pdfDocument.close()
    }
}
