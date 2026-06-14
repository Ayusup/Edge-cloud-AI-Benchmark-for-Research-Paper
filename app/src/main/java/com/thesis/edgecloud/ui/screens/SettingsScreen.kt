package com.thesis.edgecloud.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesis.edgecloud.data.NetworkCondition
import com.thesis.edgecloud.ui.BenchmarkViewModel
import com.thesis.edgecloud.ui.components.SectionHeader
import com.thesis.edgecloud.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: BenchmarkViewModel,
    onBack: () -> Unit
) {
    val apiToken by viewModel.apiToken.collectAsState()
    val networkCondition by viewModel.networkCondition.collectAsState()
    val edgeOnly by viewModel.edgeOnly.collectAsState()
    val runsPerInput by viewModel.runsPerInput.collectAsState()

    var tokenInput by remember { mutableStateOf(apiToken) }
    var showToken by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = CyanAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavySurface)
            )
        },
        containerColor = NavyDeep
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── API Token ─────────────────────────────────────────────────
            SettingsSection(title = "Cloud API (Hugging Face — Free)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "The free Hugging Face Inference API is used as documented in Chapter III (§3.4). " +
                                "Create a free account at huggingface.co → Settings → Access Tokens.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecond,
                        lineHeight = 18.sp
                    )

                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("HF API Token (hf_...)", color = TextSecond) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showToken) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showToken = !showToken }) {
                                Icon(
                                    if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null, tint = TextSecond
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = NavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CyanAccent
                        )
                    )

                    Button(
                        onClick = { viewModel.setApiToken(tokenInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Save, null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Token", color = NavyDeep, fontWeight = FontWeight.Bold)
                    }

                    if (viewModel.hasToken()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = GreenEdge, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Token configured — cloud inference enabled", color = GreenEdge, fontSize = 13.sp)
                        }
                    }
                }
            }

            // ── Network condition ─────────────────────────────────────────
            SettingsSection(title = "Network Condition") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Mirrors the three conditions in Chapter III §3.5",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecond
                    )
                    NetworkCondition.values().forEach { nc ->
                        RadioOptionRow(
                            selected = networkCondition == nc,
                            onClick = { viewModel.setNetworkCondition(nc) },
                            label = nc.displayName,
                            description = nc.description
                        )
                    }
                }
            }

            // ── Edge-only mode ────────────────────────────────────────────
            SettingsSection(title = "Inference Mode") {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Edge-only mode", color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Skip cloud API calls (useful without internet)", color = TextSecond, fontSize = 12.sp)
                    }
                    Switch(
                        checked = edgeOnly,
                        onCheckedChange = { viewModel.setEdgeOnly(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent, checkedTrackColor = CyanAccent.copy(alpha = 0.4f))
                    )
                }
            }

            // ── Runs per input ────────────────────────────────────────────
            SettingsSection(title = "Runs Per Input (Thesis default: 5)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Each input is processed N times. Higher = more stable CV. " +
                                "Thesis uses 5 runs (CV threshold < 10%).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecond
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.setRunsPerInput(runsPerInput - 1) },
                            enabled = runsPerInput > 1
                        ) {
                            Icon(Icons.Default.Remove, null, tint = CyanAccent)
                        }
                        Text(
                            "$runsPerInput",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        IconButton(
                            onClick = { viewModel.setRunsPerInput(runsPerInput + 1) },
                            enabled = runsPerInput < 10
                        ) {
                            Icon(Icons.Default.Add, null, tint = CyanAccent)
                        }
                        Text(
                            "runs × 20 inputs = ${runsPerInput * 20} total",
                            color = TextSecond,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader(title)
            content()
        }
    }
}

@Composable
private fun RadioOptionRow(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) CyanAccent.copy(alpha = 0.08f) else NavySurface)
            .border(1.dp, if (selected) CyanAccent.copy(0.4f) else NavyBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = CyanAccent)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, color = if (selected) CyanAccent else TextPrimary, fontWeight = FontWeight.Medium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecond)
        }
    }
}

private val NetworkCondition.displayName: String
    get() = when (this) {
        NetworkCondition.WIFI -> "WiFi (High bandwidth)"
        NetworkCondition.LTE_NORMAL -> "4G LTE — Normal"
        NetworkCondition.LTE_CONGESTED -> "4G LTE — Congested"
    }

private val NetworkCondition.description: String
    get() = when (this) {
        NetworkCondition.WIFI -> "~50 Mbps downstream, ~10ms RTT"
        NetworkCondition.LTE_NORMAL -> "~40–80ms RTT, typical conditions"
        NetworkCondition.LTE_CONGESTED -> "Background download active during test"
    }
