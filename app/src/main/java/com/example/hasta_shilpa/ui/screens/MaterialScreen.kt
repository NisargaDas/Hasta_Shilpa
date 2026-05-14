package com.example.hasta_shilpa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hasta_shilpa.model.Material
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.ui.MarketplaceViewModel
import androidx.compose.foundation.text.KeyboardOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialScreen(
    viewModel: MarketplaceViewModel,
    onNavigateBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var materialToEdit by remember { mutableStateOf<Material?>(null) }
    
    val materialsState by viewModel.materials.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Inventory", 
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF3E2723))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5DC))
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF3E2723),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, "Add") },
                text = { Text("New Item") }
            )
        },
        containerColor = Color(0xFFF5F5DC)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
        ) {
            
            val materialsList = if (materialsState is UiState.Success<List<Material>>) {
                (materialsState as UiState.Success<List<Material>>).data
            } else emptyList()
            
            val totalInvestment = materialsList.sumOf { it.cost * it.quantity }
            
            InventorySummaryCard(totalInvestment, materialsList.size)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tracked Items",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                
                Surface(
                    color = Color(0xFFC9A227).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${materialsList.size} items",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFC9A227),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                when (materialsState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = Color(0xFF5D4037)
                        )
                    }
                    is UiState.Empty -> {
                        EmptyInventoryView()
                    }
                    is UiState.Success<List<Material>> -> {
                        val materials = (materialsState as UiState.Success<List<Material>>).data
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(materials) { material ->
                                MaterialItemCard(
                                    material = material,
                                    onEditClick = { materialToEdit = material },
                                    onDeleteClick = { viewModel.deleteMaterial(material.materialId) }
                                )
                            }
                        }
                    }
                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Something went wrong", color = Color.Red)
                            TextButton(onClick = { viewModel.fetchMaterials() }) {
                                Text("Retry")
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        if (showAddDialog) {
            AddMaterialDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, cost, qty ->
                    viewModel.addMaterial(name, cost, qty)
                    showAddDialog = false
                }
            )
        }

        if (materialToEdit != null) {
            EditMaterialDialog(
                material = materialToEdit!!,
                onDismiss = { materialToEdit = null },
                onUpdate = { updatedMaterial ->
                    viewModel.updateMaterial(updatedMaterial)
                    materialToEdit = null
                }
            )
        }
    }
}

@Composable
fun InventorySummaryCard(totalCost: Double, count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3E2723))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Estimated Value", 
                        color = Color.White.copy(alpha = 0.6f), 
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "₹${String.format("%,.0f", totalCost)}", 
                        color = Color.White, 
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }
                Surface(
                    color = Color(0xFFC9A227),
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Inventory2, null, tint = Color(0xFF3E2723))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { 0.7f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Color(0xFFC9A227),
                trackColor = Color.White.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun MaterialItemCard(
    material: Material,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (material.quantity < 5) Color(0xFFFFEBEE) else Color(0xFFF1F8E9),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (material.quantity < 5) Icons.Default.WarningAmber else Icons.Default.Category,
                        contentDescription = null,
                        tint = if (material.quantity < 5) Color(0xFFD32F2F) else Color(0xFF388E3C)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = material.name, 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Stock: ", 
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF7D6B68)
                    )
                    Text(
                        text = "${material.quantity.toInt()} units", 
                        style = MaterialTheme.typography.bodySmall,
                        color = if (material.quantity < 5) Color(0xFFD32F2F) else Color(0xFF3E2723),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₹${material.cost.toInt()}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFC9A227)
                )
                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF5D4037), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyInventoryView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Handyman,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = Color(0xFF3E2723).copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "Inventory is empty",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF3E2723),
            fontWeight = FontWeight.Bold
        )
        Text(
            "Keep track of your bamboo, cane, and tools.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF7D6B68),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun AddMaterialDialog(onDismiss: () -> Unit, onAdd: (String, Double, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Material", fontWeight = FontWeight.Bold, color = Color(0xFF3E2723)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = qty, onValueChange = { qty = it },
                        label = { Text("Quantity") }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = cost, onValueChange = { cost = it },
                        label = { Text("Cost ₹") }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = cost.toDoubleOrNull() ?: 0.0
                    val q = qty.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank()) onAdd(name, c, q)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723))
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EditMaterialDialog(material: Material, onDismiss: () -> Unit, onUpdate: (Material) -> Unit) {
    var name by remember { mutableStateOf(material.name) }
    var cost by remember { mutableStateOf(material.cost.toString()) }
    var qty by remember { mutableStateOf(material.quantity.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Material", fontWeight = FontWeight.Bold, color = Color(0xFF3E2723)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = qty, onValueChange = { qty = it },
                        label = { Text("Quantity") }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = cost, onValueChange = { cost = it },
                        label = { Text("Cost ₹") }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = cost.toDoubleOrNull() ?: 0.0
                    val q = qty.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank()) onUpdate(material.copy(name = name, cost = c, quantity = q))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723))
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
