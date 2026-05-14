package com.example.hasta_shilpa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hasta_shilpa.ui.AuthViewModel
import com.example.hasta_shilpa.ui.MarketplaceViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    marketplaceViewModel: MarketplaceViewModel,
    onNavigateToMaterials: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToMarketplace: () -> Unit,
    onNavigateToAddProduct: () -> Unit = {},
    onNavigateToBlueprint: () -> Unit = {}
) {
    val userProfile by authViewModel.userProfile.collectAsState()
    val name = userProfile?.name ?: "User"
    
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 0..11 -> "Good morning,"
        in 12..16 -> "Good afternoon,"
        else -> "Good evening,"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5DC)) // BackgroundBeige
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = greeting,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF7D6B68) // TextLight
        )
        Text(
            text = name,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 36.sp
            ),
            color = Color(0xFF3E2723), // BrownDark
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Let's craft something beautiful today.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF7D6B68)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Trending Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF5D4037), Color(0xFF3E2723))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFFC9A227),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TRENDING",
                        color = Color(0xFFC9A227),
                        style = MaterialTheme.typography.labelLarge,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Bamboo Lamps & Woven Trays",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp
                    ),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Earthy textures and natural curves are in demand this season.",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Quick actions",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
            color = Color(0xFF3E2723),
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickActionCard(
                    title = "AI Design",
                    icon = Icons.Default.AutoAwesome,
                    iconColor = Color(0xFFC9A227),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToAI
                )
                QuickActionCard(
                    title = "Blueprint",
                    icon = Icons.Default.Architecture,
                    iconColor = Color(0xFF3E2723),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToBlueprint
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickActionCard(
                    title = "Marketplace",
                    icon = Icons.Default.Storefront,
                    iconColor = Color(0xFF3E2723),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToMarketplace
                )
                QuickActionCard(
                    title = "Materials",
                    icon = Icons.Default.Handyman,
                    iconColor = Color(0xFFC9A227),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToMaterials
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent products",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View all",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC9A227),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToMarketplace() }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .border(
                    width = 1.dp,
                    color = Color(0xFF7D6B68).copy(alpha = 0.3f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row {
                Text(
                    text = "No products yet. ",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF7D6B68)
                )
                Text(
                    text = "Add your first",
                    style = MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.Underline),
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToAddProduct() }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.1f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
