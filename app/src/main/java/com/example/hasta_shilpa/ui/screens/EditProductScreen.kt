package com.example.hasta_shilpa.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.hasta_shilpa.model.Product
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.ui.MarketplaceViewModel
import java.util.Locale

private val PrimaryGold = Color(0xFFC9A227)
private val DeepBrown = Color(0xFF3E2723)
private val BeigeBg = Color(0xFFF5F5DC)
private val TextMuted = Color(0xFF7D6B68)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(
    productId: String,
    viewModel: MarketplaceViewModel,
    onProductUpdated: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val productsState by viewModel.products.collectAsState()
    val product = (productsState as? UiState.Success)?.data?.find { it.productId == productId }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var materialCost by remember { mutableStateOf("") }
    var laborCost by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val aiDescription by viewModel.aiDescription.collectAsState()

    LaunchedEffect(product) {
        product?.let {
            name = it.name
            description = it.description
            materialCost = it.materialCost.toString()
            laborCost = it.laborCost.toString()
            price = it.price.toString()
            imageUrl = it.imageUrl
        }
    }

    LaunchedEffect(aiDescription) {
        if (aiDescription.isNotEmpty()) {
            description = aiDescription
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            imageUrl = uri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Product", style = MaterialTheme.typography.titleLarge, color = DeepBrown) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DeepBrown)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBg)
            )
        },
        containerColor = BeigeBg
    ) { padding ->
        if (product == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Product not found", color = DeepBrown)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.height(24.dp))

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
                        CustomTextField(label = "Product name", value = name, onValueChange = { name = it })

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Description", fontWeight = FontWeight.Bold, color = DeepBrown)
                                TextButton(onClick = { if (name.isNotBlank()) viewModel.generateDescription(name) }) {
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
                                placeholder = { Text("Tell the story...", color = TextMuted.copy(alpha = 0.7f)) }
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
                                price = String.format(Locale.getDefault(), "%.2f", viewModel.calculatePrice(m, l))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BeigeBg, contentColor = DeepBrown)
                        ) {
                            Icon(Icons.Default.Calculate, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Suggest Pricing")
                        }

                        CustomTextField(label = "Final Price ₹", value = price, onValueChange = { price = it }, keyboardType = KeyboardType.Decimal)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Product Image", fontWeight = FontWeight.Bold, color = DeepBrown, fontSize = 14.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Card(
                                    modifier = Modifier.weight(1f).height(120.dp).clickable { imagePickerLauncher.launch("image/*") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = BeigeBg)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        if (selectedImageUri != null) {
                                            AsyncImage(model = selectedImageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        } else if (imageUrl.isNotEmpty()) {
                                            AsyncImage(model = imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        } else {
                                            Icon(Icons.Default.CloudUpload, null, tint = DeepBrown)
                                        }
                                    }
                                }
                                CustomTextField(
                                    label = "OR Image URL",
                                    value = if (selectedImageUri == null) imageUrl else "",
                                    onValueChange = { imageUrl = it },
                                    modifier = Modifier.weight(1.5f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        isSaving = true
                        val updatedProduct = product.copy(
                            name = name,
                            description = description,
                            price = price.toDoubleOrNull() ?: 0.0,
                            materialCost = materialCost.toDoubleOrNull() ?: 0.0,
                            laborCost = laborCost.toDoubleOrNull() ?: 0.0,
                            imageUrl = imageUrl
                        )
                        viewModel.updateProduct(updatedProduct, selectedImageUri) { result ->
                            isSaving = false
                            if (result.isSuccess) onProductUpdated()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = name.isNotBlank() && price.isNotBlank() && !isSaving,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBrown)
                ) {
                    if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Update Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = { 
                        viewModel.deleteProduct(productId)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) {
                    Text("Delete Product")
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontWeight = FontWeight.Bold, color = DeepBrown, fontSize = 14.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
    focusedTextColor = Color(0xFF1B110F),
    unfocusedTextColor = Color(0xFF1B110F),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
