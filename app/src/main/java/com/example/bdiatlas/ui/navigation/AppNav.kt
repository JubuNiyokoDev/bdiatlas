package com.example.bdiatlas.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bdiatlas.R
import com.example.bdiatlas.ui.components.BottomBar
import com.example.bdiatlas.ui.screens.CommunesScreen
import com.example.bdiatlas.ui.screens.InsertApiScreen
import com.example.bdiatlas.ui.screens.LocalCrudScreen
import com.example.bdiatlas.ui.screens.ProvincesScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav(
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BDI Atlas") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(Icons.Default.Brightness4, contentDescription = "Thème")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (current?.startsWith("communes/") != true) {
                BottomBar(
                    currentRoute = when {
                        current == null -> "provinces"
                        current.startsWith("provinces") -> "provinces"
                        current.startsWith("insert_api") -> "insert_api"
                        current.startsWith("local_crud") -> "local_crud"
                        else -> "provinces"
                    },
                    onNavigate = { route ->
                        if (route != current) nav.navigate(route) {
                            launchSingleTop = true
                            popUpTo("provinces")
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "provinces",
            modifier = androidx.compose.ui.Modifier.padding(padding)
        ) {
            composable("provinces") {
                ProvincesScreen(
                    onOpenCommunes = { id, name ->
                        nav.navigate("communes/$id/$name")
                    }
                )
            }
            composable(
                route = "communes/{provinceId}/{provinceName}",
                arguments = listOf(
                    navArgument("provinceId") { type = NavType.IntType },
                    navArgument("provinceName") { type = NavType.StringType }
                )
            ) { back ->
                val pid = back.arguments?.getInt("provinceId") ?: 0
                val pname = back.arguments?.getString("provinceName") ?: ""
                CommunesScreen(provinceId = pid, provinceName = pname)
            }
            composable("insert_api") { InsertApiScreen() }
            composable("local_crud") { LocalCrudScreen() }
        }
    }
}
