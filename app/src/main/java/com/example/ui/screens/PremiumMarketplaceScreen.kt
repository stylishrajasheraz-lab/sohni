package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PremiumId
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumMarketplaceScreen(
    premiumIds: List<PremiumId>,
    onBuy: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedItemForBuy by remember { mutableStateOf<PremiumId?>(null) }

    val categories = listOf("All", "Diamond", "Gold", "Limited", "Special")

    val filteredList = remember(premiumIds, selectedCategory) {
        if (selectedCategory == "All") premiumIds
        else premiumIds.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Hero Header
        Surface(
            color = SohniTeal,
            contentColor = PureWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "💎", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Premium Sohni IDs",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Certain memorable 14-digit IDs are reserved for exclusivity (e.g. 11111111111111, 78678678678678). Obtain yours today.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CloudWhite.copy(alpha = 0.9f)
                )
            }
        }

        // Category Filter Chips
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 16.dp,
            divider = {}
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = {
                        Text(
                            text = cat,
                            fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedCategory == cat) SohniTeal else MutedSlate
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredList, key = { it.sohniId }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.sohniId,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp,
                                        fontSize = 17.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (item.category) {
                                                "Diamond" -> SohniTeal.copy(alpha = 0.2f)
                                                "Gold" -> SunburstOrange.copy(alpha = 0.2f)
                                                else -> SkyCyan.copy(alpha = 0.2f)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = when (item.category) {
                                            "Diamond" -> SohniTeal
                                            "Gold" -> SunburstOrange
                                            else -> SkyCyan
                                        }
                                    )
                                }

                                Text(
                                    text = item.pricePKR,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (item.isAvailable) {
                            Button(
                                onClick = { selectedItemForBuy = item },
                                colors = ButtonDefaults.buttonColors(containerColor = SunburstOrange),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reserve ID")
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Owned",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedItemForBuy != null) {
        val item = selectedItemForBuy!!
        AlertDialog(
            onDismissRequest = { selectedItemForBuy = null },
            title = { Text("Reserve Premium Sohni ID") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Selected ID: ${item.sohniId}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = SohniTeal))
                    Text("Category: ${item.category}", style = MaterialTheme.typography.bodyMedium)
                    Text("Price: ${item.pricePKR}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Once acquired, this permanent 14-digit Sohni ID will be linked exclusively to your account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBuy(item.sohniId)
                        selectedItemForBuy = null
                        Toast.makeText(context, "Premium ID ${item.sohniId} acquired!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunburstOrange)
                ) {
                    Text("Confirm Purchase")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForBuy = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
