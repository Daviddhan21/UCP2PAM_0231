package com.ternakku.app.ui.katalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ternakku.app.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormScreen(
    editId: Int?,
    viewModel: KatalogViewModel,
    onBack: () -> Unit,
    onUnauthorized: () -> Unit
) {
    val detailState by viewModel.detailState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var prefilled by remember { mutableStateOf(false) }

    LaunchedEffect(editId) {
        if (editId != null) {
            viewModel.loadDetail(editId)
        }
    }

    LaunchedEffect(detailState, editId) {
        if (editId != null && !prefilled && detailState is UiState.Success) {
            val item = (detailState as UiState.Success).data
            nama = item.nama
            jenis = item.jenis
            tanggalLahir = item.tanggalLahir
            harga = item.harga.toString()
            status = item.status
            prefilled = true
        }
    }

    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is UiState.Success -> {
                viewModel.resetActionState()
                onBack()
            }
            is UiState.Error -> {
                if (state.isUnauthorized) {
                    viewModel.resetActionState()
                    onUnauthorized()
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editId == null) "Tambah Ternak" else "Edit Ternak") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetActionState()
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text("Jenis (mis. Sapi, Kambing, Domba)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD, mis. 2023-05-20)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status (tersedia / terjual)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (actionState is UiState.Error) {
                Text(
                    text = (actionState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    viewModel.saveKatalog(
                        editId = editId,
                        nama = nama,
                        jenis = jenis,
                        tanggalLahir = tanggalLahir,
                        hargaStr = harga,
                        status = status
                    )
                },
                enabled = actionState !is UiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (actionState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (editId == null) "Simpan" else "Perbarui")
                }
            }
        }
    }
}