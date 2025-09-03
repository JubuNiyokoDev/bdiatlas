package com.example.bdiatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bdiatlas.data.Repository
import com.example.bdiatlas.ui.theme.burundiGradient
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertApiScreen() {
    val ctx = LocalContext.current
    val repo = remember { Repository(ctx) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var provName by remember { mutableStateOf("") }
    var commName by remember { mutableStateOf("") }
    var selectedProvinceId by remember { mutableStateOf<Int?>(null) }

    val provinces by repo.observeProvinces().collectAsState(initial = emptyList())

    var loadingProvince by remember { mutableStateOf(false) }
    var loadingCommune by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }

    val gradientBrush = burundiGradient

    LaunchedEffect(Unit) {
        refreshing = true
        repo.refreshProvincesSafe()
        refreshing = false
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("POST API", color = Color.White) },
                colors = TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.background(gradientBrush)
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { inner ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = refreshing),
            onRefresh = {
                scope.launch {
                    refreshing = true
                    repo.refreshProvincesSafe()
                    refreshing = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradientBrush)
                .padding(inner)
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // --- Province ---
                OutlinedTextField(
                    value = provName,
                    onValueChange = { provName = it },
                    label = { Text("Nom province") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = {
                        scope.launch {
                            loadingProvince = true
                            val ok = repo.createProvinceApi(provName.trim())
                            if (ok) {
                                provName = ""
                                snackbar.showSnackbar("Province créée")
                            } else {
                                snackbar.showSnackbar("Échec de création province")
                            }
                            loadingProvince = false
                        }
                    },
                    enabled = provName.isNotBlank() && !loadingProvince,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (loadingProvince) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Créer province")
                    }
                }

                Divider()

                // --- Commune ---
                OutlinedTextField(
                    value = commName,
                    onValueChange = { commName = it },
                    label = { Text("Nom commune") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedProvinceId?.let { id ->
                            provinces.firstOrNull { it.id == id }?.name
                        } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Province associée") },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        provinces.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.name) },
                                onClick = {
                                    selectedProvinceId = p.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        scope.launch {
                            val pid = selectedProvinceId ?: return@launch
                            loadingCommune = true
                            val ok = repo.createCommuneApi(commName.trim(), pid)
                            if (ok) {
                                commName = ""
                                snackbar.showSnackbar("Commune créée")
                            } else {
                                snackbar.showSnackbar("Échec de création commune")
                            }
                            loadingCommune = false
                        }
                    },
                    enabled = commName.isNotBlank() && selectedProvinceId != null && !loadingCommune,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (loadingCommune) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Créer commune")
                    }
                }
            }
        }
    }
}
