package com.example.hasta_shilpa.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.hasta_shilpa.model.Product
import com.example.hasta_shilpa.ui.MarketplaceViewModel

// Theme Colors
private val PrimaryGold = Color(0xFFC9A227)
private val DeepBrown = Color(0xFF3E2723)
private val BeigeBg = Color(0xFFF5F5DC)
private val TextMuted = Color(0xFF7D6B68)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    viewModel: MarketplaceViewModel,
    onProductAdded: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var materialCost by remember { mutableStateOf("") }
    var laborCost by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var isSaving by remember { mutableStateOf(false) }

    val aiDescription by viewModel.aiDescription.collectAsState(initial = "")
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            imageUrl = uri.toString()
        }
    }

    LaunchedEffect(aiDescription) {
        if (aiDescription.isNotEmpty()) {
            description = aiDescription
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Studio", style = MaterialTheme.typography.titleLarge, color = DeepBrown) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DeepBrown)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBg)
            )
        },
        containerColor = BeigeBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    CustomTextField(
                        label = "Product name",
                        value = name,
                        onValueChange = { name = it }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Description", fontWeight = FontWeight.Bold, color = DeepBrown)
                            TextButton(
                                onClick = { if (name.isNotBlank()) viewModel.generateDescription(name) },
                                enabled = name.isNotBlank()
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = PrimaryGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AI Write", color = PrimaryGold, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors(),
                            placeholder = { Text("Tell the story of this creation...", color = TextMuted.copy(alpha = 0.7f)) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CustomTextField(
                            label = "Material ₹",
                            value = materialCost,
                            onValueChange = { materialCost = it },
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Decimal
                        )
                        CustomTextField(
                            label = "Labor ₹",
                            value = laborCost,
                            onValueChange = { laborCost = it },
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Decimal
                        )
                    }

                    Button(
                        onClick = {
                            val m = materialCost.toDoubleOrNull() ?: 0.0
                            val l = laborCost.toDoubleOrNull() ?: 0.0
                            price = String.format("%.2f", viewModel.calculatePrice(m, l))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BeigeBg,
                            contentColor = DeepBrown
                        )
                    ) {
                        Icon(Icons.Default.Calculate, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Suggest Pricing")
                    }

                    CustomTextField(
                        label = "Final Price ₹",
                        value = price,
                        onValueChange = { price = it },
                        keyboardType = KeyboardType.Decimal
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Product Image", fontWeight = FontWeight.Bold, color = DeepBrown, fontSize = 14.sp)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(120.dp)
                                    .clickable { imagePickerLauncher.launch("image/*") },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = BeigeBg),
                                border = if (selectedImageUri != null) null else CardDefaults.outlinedCardBorder()
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    if (selectedImageUri != null) {
                                        AsyncImage(
                                            model = selectedImageUri,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.CloudUpload, null, tint = DeepBrown)
                                            Text("Upload from device", fontSize = 10.sp, color = DeepBrown, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                        }
                                    }
                                }
                            }

                            CustomTextField(
                                label = "OR Image URL",
                                value = if (selectedImageUri == null) imageUrl else "",
                                onValueChange = { 
                                    imageUrl = it 
                                    if (it.startsWith("http")) selectedImageUri = null
                                },
                                modifier = Modifier.weight(1.5f),
                                placeholder = "https://..."
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    isSaving = true
                    val product = Product(
                        name = name,
                        description = description,
                        price = price.toDoubleOrNull() ?: 0.0,
                        materialCost = materialCost.toDoubleOrNull() ?: 0.0,
                        laborCost = laborCost.toDoubleOrNull() ?: 0.0,
                        imageUrl = imageUrl
                    )
                    viewModel.addProduct(product, selectedImageUri) { result ->
                        isSaving = false
                        if (result.isSuccess) onProductAdded()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = name.isNotBlank() && price.isNotBlank() && !isSaving,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepBrown)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("List Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(modifier = Modifier.padding(vertical = 24.dp)) {
        Text(
            text = "New Product",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            ),
            color = DeepBrown
        )
        Text(
            text = "Add a creation to your studio",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted
        )
    }
}

@Composable
private fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontWeight = FontWeight.Bold, color = DeepBrown, fontSize = 14.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            placeholder = placeholder?.let { { Text(it, color = TextMuted.copy(alpha = 0.7f)) } },
            colors = textFieldColors(),
            singleLine = true
        )
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryGold,
    unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
    cursorColor = PrimaryGold,
    focusedTextColor = Color(0xFF1B110F), // Darker Brown
    unfocusedTextColor = Color(0xFF1B110F), // Darker Brown
    focusedLabelColor = DeepBrown,
    unfocusedLabelColor = TextMuted,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
