package com.example.firestoreapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firestoreapp.ui.*
import com.example.firestoreapp.ui.theme.FirestoreAppTheme
import androidx.compose.foundation.layout.padding


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirestoreAppTheme {
                FirestoreApp()
            }
        }
    }
}

@Composable
fun FirestoreApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "categories",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("categories") {
                val viewModel: CategoriesViewModel = viewModel()
                val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
                val importSuccessMessage by viewModel.importSuccessMessage.collectAsStateWithLifecycle()
                val categories by viewModel.categories.collectAsStateWithLifecycle()
                
                LaunchedEffect(errorMessage) {
                    errorMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearError()
                    }
                }
                
                LaunchedEffect(importSuccessMessage) {
                    importSuccessMessage?.let {
                        snackbarHostState.showSnackbar("JSON import completed")
                        viewModel.clearImportSuccess()
                    }
                }
                
                CategoriesScreen(
                    onCategoryClick = { categoryId ->
                        val category = categories.find { it.id == categoryId }
                        val categoryName = category?.name ?: "Category"
                        navController.navigate("products/$categoryId/$categoryName")
                    },
                    onNavigateToCart = {
                        navController.navigate("cart")
                    },
                    viewModel = viewModel
                )
            }
            
            composable(
                route = "products/{categoryId}/{categoryName}",
                arguments = listOf(
                    navArgument("categoryId") { type = NavType.StringType },
                    navArgument("categoryName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                val categoryName = backStackEntry.arguments?.getString("categoryName") ?: "Category"
                val viewModel: ProductsViewModel = viewModel { ProductsViewModel(categoryId = categoryId) }
                val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
                
                LaunchedEffect(errorMessage) {
                    errorMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearError()
                    }
                }
                
                ProductsScreen(
                    categoryId = categoryId,
                    categoryName = categoryName,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCart = {
                        navController.navigate("cart")
                    },
                    viewModel = viewModel
                )
            }
            
            composable("cart") {
                val viewModel: CartViewModel = viewModel()
                val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
                
                LaunchedEffect(errorMessage) {
                    errorMessage?.let {
                        snackbarHostState.showSnackbar(it)
                        viewModel.clearError()
                    }
                }
                
                CartScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}
