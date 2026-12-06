package com.ternakku.app.ui.katalog

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ternakku.app.ui.common.UiState
import com.ternakku.app.ui.common.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogDetailScreen(
    katalogId: Int,
    viewModel: KatalogViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onUnauthorized: () -> Unit
) {
    val detailState by viewModel.detailState.collectAsState()

    LaunchedEffect(katalogId) {
        viewModel.loadDetail(katalogId)
    }

    LaunchedEffect(detailState) {
        if ((detailState as? UiState.Error)?.isUnauthorized == true) {
            onUnauthorized()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Ternak") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (detailState is UiState.Success) {
                        IconButton(onClick = { onEdit(katalogId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when (val state = detailState) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                is UiState.Success -> {
                    val item = state.data
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = item.nama,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.jenis,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            DetailRow("Harga", formatRupiah(item.harga))
                            DetailRow("Tanggal Lahir", item.tanggalLahir)
                            DetailRow("Status", item.status.replaceFirstChar { it.uppercase() })
                        }
                    }
                }
                UiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}