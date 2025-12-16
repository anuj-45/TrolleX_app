package com.anuj.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.anuj.myapplication.viewmodel.ShoppingViewModel

/**
 * Security verification screen - matches security.html template
 * Allows security personnel to verify payment and clear cart
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityScreen(
    viewModel: ShoppingViewModel,
    onBack: () -> Unit,
    onVerificationSuccess: () -> Unit
) {
    var passkey by remember { mutableStateOf("") }
    var passkeyVisible by remember { mutableStateOf(false) }
    var confirmPayment by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Security Verification",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Security Verification",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        "Enter security passkey to verify payment and clear cart",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    HorizontalDivider()

                    // Passkey input
                    OutlinedTextField(
                        value = passkey,
                        onValueChange = { passkey = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Passkey") },
                        placeholder = { Text("Enter security passkey") },
                        singleLine = true,
                        visualTransformation = if (passkeyVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { passkeyVisible = !passkeyVisible }) {
                                Icon(
                                    if (passkeyVisible) Icons.Default.LockOpen else Icons.Default.Lock,
                                    "Toggle passkey visibility"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (passkey.isNotBlank() && confirmPayment) {
                                    val success = viewModel.securityCheck(passkey)
                                    if (success) {
                                        statusMessage = "Payment verified. Cart cleared!"
                                        statusIsError = false
                                        onVerificationSuccess()
                                    } else {
                                        statusMessage = "Invalid passkey"
                                        statusIsError = true
                                    }
                                }
                            }
                        )
                    )
                    
                    // Confirm payment checkbox
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = confirmPayment,
                            onCheckedChange = { confirmPayment = it }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Payment verified by customer",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    // Verify button
                    Button(
                        onClick = {
                            if (passkey.isNotBlank() && confirmPayment) {
                                val success = viewModel.securityCheck(passkey)
                                if (success) {
                                    statusMessage = "Payment verified. Cart cleared!"
                                    statusIsError = false
                                    // Clear form
                                    passkey = ""
                                    confirmPayment = false
                                    // Navigate back after short delay
                                    onVerificationSuccess()
                                } else {
                                    statusMessage = "Invalid passkey"
                                    statusIsError = true
                                }
                            } else if (passkey.isBlank()) {
                                statusMessage = "Please enter passkey"
                                statusIsError = true
                            } else if (!confirmPayment) {
                                statusMessage = "Please confirm payment verification"
                                statusIsError = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = passkey.isNotBlank() && confirmPayment,
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            "Verify",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    // Status message
                    if (statusMessage.isNotEmpty()) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (statusIsError) {
                                Color(0xFFE74C3C)
                            } else {
                                Color(0xFF27AE60)
                            }
                        )
                    }
                }
            }
            
            // Information card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "ℹ️ Information",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        "• This screen is for security personnel only",
                        style = MaterialTheme.typography.bodySmall
                    )
                    
                    Text(
                        "• Verify that customer has completed UPI payment",
                        style = MaterialTheme.typography.bodySmall
                    )
                    
                    Text(
                        "• Enter security passkey to clear cart",
                        style = MaterialTheme.typography.bodySmall
                    )
                    
                    Text(
                        "• Default passkey: 1234",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
