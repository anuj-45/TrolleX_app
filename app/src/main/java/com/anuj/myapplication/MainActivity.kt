package com.anuj.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anuj.myapplication.ui.navigation.Screen
import com.anuj.myapplication.ui.screens.*
import com.anuj.myapplication.ui.theme.MyApplicationTheme
import com.anuj.myapplication.viewmodel.ShoppingViewModel

/**
 * Main Activity - TrolleX Smart Trolley App
 * Native Android port of the Python Flask application
 */
class MainActivity : ComponentActivity() {
    
    private val viewModel: ShoppingViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TrollexApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun TrollexApp(viewModel: ShoppingViewModel) {
    val navController = rememberNavController()
    var paymentInfo by remember { mutableStateOf(viewModel.finishShopping()) }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Shopping.route
    ) {
        // Shopping Screen (main screen)
        composable(Screen.Shopping.route) {
            ShoppingScreen(
                viewModel = viewModel,
                onNavigateToPayment = {
                    paymentInfo = viewModel.finishShopping()
                    if (paymentInfo != null) {
                        navController.navigate(Screen.Payment.route)
                    }
                },
                onNavigateToSecurity = {
                    navController.navigate(Screen.Security.route)
                },
                onOpenScanner = {
                    navController.navigate(Screen.Scanner.route)
                }
            )
        }
        
        // Payment Screen
        composable(Screen.Payment.route) {
            PaymentScreen(
                paymentInfo = paymentInfo,
                onBack = {
                    navController.popBackStack()
                },
                onPaymentDone = {
                    navController.navigate(Screen.Security.route)
                }
            )
        }
        
        // Security Screen
        composable(Screen.Security.route) {
            SecurityScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onVerificationSuccess = {
                    // Navigate back to shopping screen after successful verification
                    navController.popBackStack(Screen.Shopping.route, inclusive = false)
                }
            )
        }
        
        // Barcode Scanner Screen
        composable(Screen.Scanner.route) {
            BarcodeScannerScreen(
                onBarcodeScanned = { barcode ->
                    viewModel.scanBarcode(barcode)
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}