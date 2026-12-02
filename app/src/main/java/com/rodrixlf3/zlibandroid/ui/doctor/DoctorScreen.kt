package com.rodrixlf3.zlibandroid.ui.doctor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rodrixlf3.zlibandroid.AppContainer
import com.rodrixlf3.zlibandroid.data.remote.DomainProbe

@Composable
fun DoctorScreen(
    container: AppContainer,
    onLogout: () -> Unit,
) {
    val viewModel: DoctorViewModel = viewModel { DoctorViewModel(container) }
    val probes by viewModel.probes.collectAsState()
    val busy by viewModel.busy.collectAsState()
    val customDomain by viewModel.customDomain.collectAsState()
    val currentDomain = container.eapiClient.domain

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text("Domain doctor", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Active domain: $currentDomain",
            modifier = Modifier.padding(top = 8.dp),
        )
        OutlinedTextField(
            value = customDomain,
            onValueChange = { viewModel.customDomain.value = it },
            label = { Text("Custom domain (https://...)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )
        Button(
            onClick = { viewModel.probeAll() },
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text(if (busy) "Probing..." else "Probe domains")
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(probes, key = { it.domain }) { probe ->
                DomainCard(
                    probe = probe,
                    isActive = probe.domain == currentDomain,
                    onUse = { viewModel.useDomain(probe) },
                )
            }
        }
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text("Log out")
        }
    }
}

@Composable
private fun DomainCard(
    probe: DomainProbe,
    isActive: Boolean,
    onUse: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(probe.domain, style = MaterialTheme.typography.bodyLarge)
                val status = if (probe.reachable) {
                    "HTTP ${probe.statusCode} in ${probe.latencyMs} ms"
                } else {
                    "unreachable: ${probe.error}"
                }
                Text(
                    text = status + if (isActive) " (active)" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (probe.reachable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
            }
            if (probe.reachable && !isActive) {
                Button(onClick = onUse) { Text("Use") }
            }
        }
    }
}
