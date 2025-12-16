package com.anuj.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.anuj.myapplication.data.CartItem
import com.anuj.myapplication.data.SecurityAlert
import com.anuj.myapplication.viewmodel.ShoppingViewModel
import com.anuj.myapplication.viewmodel.StatusType

/**
 * Main shopping screen - matches index.html template
 * Shows barcode input, cart table, and total
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    viewModel: ShoppingViewModel,
    onNavigateToPayment: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onOpenScanner: () -> Unit
) {
    val cart by viewModel.cart.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val statusType by viewModel.statusType.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState()
    val securityAlert by viewModel.securityAlert.collectAsState()

    var barcodeInput by remember { mutableStateOf("") }
    var showRemoveDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    
    // Security alert dialog
    LaunchedEffect(securityAlert) {
        if (securityAlert !is SecurityAlert.None) {
            // Alert will be shown automatically
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "TrolleX – Smart Trolley",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                actions = {
                    IconButton(onClick = onNavigateToSecurity) {
                        Icon(Icons.Default.Lock, "Security")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Scan Section (matches HTML scan-section)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Scan / Enter Barcode",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = barcodeInput,
                            onValueChange = { barcodeInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Scan or type barcode") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (barcodeInput.isNotBlank()) {
                                        viewModel.scanBarcode(barcodeInput.trim())
                                        barcodeInput = ""
                                    }
                                }
                            )
                        )
                        
                        Button(
                            onClick = {
                                if (barcodeInput.isNotBlank()) {
                                    viewModel.scanBarcode(barcodeInput.trim())
                                    barcodeInput = ""
                                }
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Icon(Icons.Default.Add, "Add Item", Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                        
                        IconButton(
                            onClick = onOpenScanner
                        ) {
                            Icon(Icons.Default.CameraAlt, "Scan with camera")
                        }
                    }
                    
                    // Status message (matches HTML status-text)
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (statusType) {
                            StatusType.OK -> Color(0xFF27AE60)
                            StatusType.ERROR -> Color(0xFFE74C3C)
                            StatusType.WARNING -> Color(0xFFE67E22)
                            StatusType.PROCESSING -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
            
            // Cart Section (matches HTML cart-section)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Current Cart",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (cart.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Cart is empty",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        CartTable(
                            items = cart.values.toList(),
                            onRemoveOne = { barcode, name ->
                                showRemoveDialog = Pair(barcode, name)
                            }
                        )
                    }
                    
                    Divider()
                    
                    // Total row (matches HTML total-row)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Total:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "₹$cartTotal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    // Finish shopping button
                    Button(
                        onClick = onNavigateToPayment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = cart.isNotEmpty(),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.ShoppingCart, "Finish", Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Finish Shopping",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
    
    // Remove confirmation dialog
    showRemoveDialog?.let { (barcode, name) ->
        AlertDialog(
            onDismissRequest = { showRemoveDialog = null },
            title = { Text("Remove Item") },
            text = { Text("Do you want to remove 1 x $name?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeOneItem(barcode, name)
                        showRemoveDialog = null
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Security alert dialog
    if (securityAlert !is SecurityAlert.None) {
        AlertDialog(
            onDismissRequest = { viewModel.clearSecurityAlert() },
            icon = { Icon(Icons.Default.Warning, "Warning", tint = Color(0xFFE67E22)) },
            title = { Text("Security Alert") },
            text = {
                Text(
                    when (securityAlert) {
                        is SecurityAlert.ExtraItemAdded -> (securityAlert as SecurityAlert.ExtraItemAdded).message
                        is SecurityAlert.ItemRemoved -> (securityAlert as SecurityAlert.ItemRemoved).message
                        else -> ""
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearSecurityAlert() }) {
                    Text("OK")
                }
            }
        )
    }
}


@Composable
fun CartTable(
    items: List<CartItem>,
    onRemoveOne: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Product", Modifier.weight(2f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text("Price", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text("Qty", Modifier.weight(0.7f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text("Total", Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.weight(0.8f))
            }
            Divider(modifier = Modifier.padding(vertical = 4.dp))
        }
        
        // Items
        items(items) { item ->
            CartItemRow(
                item = item,
                onRemoveOne = { onRemoveOne(item.barcode, item.name) }
            )
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onRemoveOne: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                item.name, 
                Modifier.weight(2f), 
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                "₹${item.price}", 
                Modifier.weight(1f), 
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "${item.quantity}", 
                Modifier.weight(0.7f), 
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "₹${item.lineTotal}", 
                Modifier.weight(1f), 
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            OutlinedButton(
                onClick = onRemoveOne,
                modifier = Modifier.weight(0.8f),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFE74C3C)
                ),
                contentPadding = PaddingValues(4.dp)
            ) {
                Text(
                    "Remove",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}


