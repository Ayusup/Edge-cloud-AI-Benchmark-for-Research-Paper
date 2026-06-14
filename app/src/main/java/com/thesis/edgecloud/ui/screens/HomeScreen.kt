package com.thesis.edgecloud.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesis.edgecloud.data.InferenceMode
import com.thesis.edgecloud.data.InputType
import com.thesis.edgecloud.ui.BenchmarkViewModel
import com.thesis.edgecloud.ui.components.SectionHeader
import com.thesis.edgecloud.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BenchmarkViewModel,
    onStartBenchmark: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onViewResults: () -> Unit
) {
    val results by viewModel.results.collectAsState()
    val edgeOnly by viewModel.edgeOnly.collectAsState()
    val hasToken = viewModel.hasToken()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Edge vs Cloud AI",
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent
                        )
                        Text(
                            "Benchmark Suite • Chapter III",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecond
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onAbout) {
                        Icon(Icons.Default.Info, "About", tint = TextSecond)
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, "Settings", tint = CyanAccent)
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

            // ── Status card ───────────────────────────────────────────────
            StatusCard(hasToken = hasToken, edgeOnly = edgeOnly, onSettings = onSettings)

            // ── Test summary ──────────────────────────────────────────────
            TestSummaryCard()

            // ── Start button ──────────────────────────────────────────────
            Button(
                onClick = onStartBenchmark,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, null, tint = NavyDeep)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Start Benchmark",
                    color = NavyDeep,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // ── Previous results ──────────────────────────────────────────
            if (results.isNotEmpty()) {
                OutlinedButton(
                    onClick = onViewResults,
                    modifier = Modifier.fillMaxWidth(),
                    border = ButtonDefaults.outlinedButtonBorder.copy(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.BarChart, null, tint = CyanAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "View Last Results (${results.size} runs)",
                        color = CyanAccent
                    )
                }
            }

            // ── Pipeline overview ─────────────────────────────────────────
            PipelineOverviewCard()

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusCard(hasToken: Boolean, edgeOnly: Boolean, onSettings: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("System Status")

            StatusRow(
                icon = Icons.Default.Memory,
                label = "Edge Pipeline",
                status = "TFLite ready (NNAPI/CPU)",
                ok = true
            )
            StatusRow(
                icon = Icons.Default.Cloud,
                label = "Cloud API Token",
                status = if (hasToken) "Configured ✓" else "Not set — tap Settings",
                ok = hasToken
            )
            StatusRow(
                icon = Icons.Default.Science,
                label = "Mode",
                status = if (edgeOnly || !hasToken) "Edge-only (no token)" else "Edge + Cloud",
                ok = true
            )

            if (!hasToken) {
                TextButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, null, tint = AmberCloud, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Hugging Face token for cloud inference", color = AmberCloud, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    status: String,
    ok: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (ok) GreenEdge else AmberCloud, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecond)
            Text(status, style = MaterialTheme.typography.bodyMedium,
                color = if (ok) TextPrimary else AmberCloud, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TestSummaryCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader("Test Suite (Chapter III §3.4)")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill("20", "Text samples", GreenEdge, Modifier.weight(1f))
                StatPill("5", "Runs / input", CyanAccent, Modifier.weight(1f))
                StatPill("2", "AI models", AmberCloud, Modifier.weight(1f))
            }

            Divider(color = NavyBorder, thickness = 1.dp)

            Text(
                "20 sentiment samples across POSITIVE, NEGATIVE and AMBIGUOUS categories. " +
                        "Each processed 5 times per paradigm with paired comparison.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecond,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun StatPill(value: String, label: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecond, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PipelineOverviewCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader("Inference Pipelines")

            PipelineRow(
                color = GreenEdge,
                label = "EDGE",
                model = "Lexicon / TFLite BERT-Tiny",
                detail = "On-device • NNAPI/GPU/CPU • No network"
            )
            PipelineRow(
                color = AmberCloud,
                label = "CLOUD",
                model = "distilbert-base-uncased-sst2",
                detail = "Hugging Face API • 66M params • GPU server"
            )
        }
    }
}

@Composable
private fun PipelineRow(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    model: String,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.07f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(label.take(1), color = color, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(model, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = TextSecond)
        }
    }
}
