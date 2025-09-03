package com.example.bdiatlas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.bdiatlas.data.Repository
import com.example.bdiatlas.data.local.entity.CommuneEntity
import com.example.bdiatlas.data.local.entity.ProvinceEntity
import com.example.bdiatlas.ui.theme.burundiGradient
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalCrudScreen() {
    val ctx = LocalContext.current
    val repo = remember { Repository(ctx) }
    val scope = rememberCoroutineScope()

    // Onglet sélectionné
    var selectedTab by remember { mutableStateOf(0) }

    // Champs
    var newProvince by remember { mutableStateOf("") }
    var newCommune by remember { mutableStateOf("") }
    var selectedProvinceId by remember { mutableStateOf<Int?>(null) }

    // Données locales
    val provinces by repo.observeProvinces().collectAsState(initial = emptyList())
    val communes by repo.observeCommunes(selectedProvinceId ?: -1).collectAsState(initial = emptyList())

    // Refresh uniquement local
    var refreshing by remember { mutableStateOf(false) }

    // Gradient global
    val gradientBrush = burundiGradient

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Gestion locale (SQLite)", color = Color.White) },
                colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(gradientBrush)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.Transparent, modifier = Modifier.background(gradientBrush)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Place, null) },
                    label = { Text("Provinces") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Apartment, null) },
                    label = { Text("Communes") }
                )
            }
        }
    ) { innerPadding ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = refreshing),
            onRefresh = {
                scope.launch {
                    refreshing = true
                    // 🚨 Correction : on recharge uniquement depuis SQLite
                    refreshing = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradientBrush)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    // 🔹 Provinces
                    0 -> {
                        OutlinedTextField(
                            value = newProvince,
                            onValueChange = { newProvince = it },
                            label = { Text("Nouvelle province") },
                            leadingIcon = { Icon(Icons.Rounded.Add, null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    repo.addProvinceLocal(newProvince.trim())
                                    newProvince = ""
                                }
                            },
                            enabled = newProvince.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ajouter Province")
                        }

                        Spacer(Modifier.height(12.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(provinces) { p ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Place,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(end = 8.dp)
                                        )
                                        Text(
                                            text = p.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = {
                                            scope.launch { repo.deleteProvinceLocal(p) }
                                        }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Supprimer")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 🔹 Communes
                    1 -> {
                        if (provinces.isEmpty()) {
                            Text("⚠️ Ajoutez d'abord une province.", color = Color.White)
                        } else {
                            OutlinedTextField(
                                value = newCommune,
                                onValueChange = { newCommune = it },
                                label = { Text("Nouvelle commune") },
                                leadingIcon = { Icon(Icons.Rounded.AddBusiness, null) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            // Dropdown pour choisir province
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = provinces.firstOrNull { it.id == selectedProvinceId }?.name ?: "",
                                    onValueChange = {},
                                    label = { Text("Province associée") },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    provinces.forEach { prov ->
                                        DropdownMenuItem(
                                            text = { Text(prov.name) },
                                            onClick = {
                                                selectedProvinceId = prov.id
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        if (selectedProvinceId != null) {
                                            repo.addCommuneLocal(newCommune.trim(), selectedProvinceId!!)
                                            newCommune = ""
                                        }
                                    }
                                },
                                enabled = newCommune.isNotBlank() && selectedProvinceId != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Ajouter Commune")
                            }

                            Spacer(Modifier.height(12.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(communes) { c ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = CardDefaults.cardElevation(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Apartment,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                            Text(
                                                text = c.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = {
                                                scope.launch { repo.deleteCommuneLocal(c) }
                                            }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Supprimer")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
