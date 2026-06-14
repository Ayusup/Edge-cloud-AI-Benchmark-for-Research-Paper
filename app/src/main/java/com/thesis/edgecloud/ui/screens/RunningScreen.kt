package com.thesis.edgecloud.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesis.edgecloud.benchmark.BenchmarkState
import com.thesis.edgecloud.data.BenchmarkResult
import com.thesis.edgecloud.data.InferenceMode
import com.thesis.edgecloud.ui.BenchmarkViewModel
import com.thesis.edgecloud.ui.components.ModeChip
import com.thesis.edgecloud.ui.components.SectionHeader
import com.thesis.edgecloud.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunningScreen(
    viewModel: BenchmarkViewModel,
    onComplete: () -> Unit,
    onCancel: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val results by viewModel.results.collectAsState()
    val listState = rememberLazyListState()

    // Auto-navigate when complete
    LaunchedEffect(state) {
        if (state is BenchmarkState.Complete) {
            onComplete()
        }
    }

    // Auto-scroll to latest result
    LaunchedEffect(results.size) {
        if (results.isNotEmpty()) {
            listState.animateScrollToItem(results.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Running Benchmark", color = TextPrimary, fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = RedError)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Progress card ─────────────────────────────────────────────
            when (val s = state) {
                is BenchmarkState.Running -> ProgressCard(s)
                is BenchmarkState.Complete -> CompletedCard()
                else -> {}
            }

            // ── Live results feed ─────────────────────────────────────────
            SectionHeader("Live Results Feed")

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyCard)
                    .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(results) { result ->
                    LiveResultRow(result)
                }
                if (results.isEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CyanAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(state: BenchmarkState.Running) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, CyanAccent.copy(0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(state.phase, color = CyanAccent, fontWeight = FontWeight.SemiBold)
                Text(
                    "${state.currentSample}/${state.totalSamples}",
                    color = TextSecond,
                    fontFamily = FontFamily.Monospace
                )
            }

            LinearProgressIndicator(
                progress = state.progressFraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CyanAccent,
                trackColor = NavyBorder
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Label, null, tint = TextSecond, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Input: ${state.currentLabel}",
                    color = TextSecond,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun CompletedCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GreenEdge.copy(alpha = 0.1f))
            .border(1.dp, GreenEdge.copy(0.4f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, null, tint = GreenEdge)
            Spacer(Modifier.width(8.dp))
            Text("Benchmark complete — loading results…", color = GreenEdge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiveResultRow(result: BenchmarkResult) {
    val isEdge = result.inferenceMode == InferenceMode.EDGE
    val accent = if (isEdge) GreenEdge else AmberCloud

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(accent.copy(alpha = 0.05f))
            .border(1.dp, accent.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModeChip(isEdge = isEdge)

        Spacer(Modifier.width(8.dp))

        // Input snippet
        Text(
            text = result.inputSizeBytes.toString() + "B",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = TextSecond,
            modifier = Modifier.width(42.dp)
        )

        // Label
        Text(
            text = result.topLabel.take(10),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        // Confidence
        Text(
            text = "${"%.2f".format(result.confidenceScore * 100)}%",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = accent,
            modifier = Modifier.width(52.dp)
        )

        // Latency
        Text(
            text = "${result.totalLatencyMs}ms",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(56.dp)
        )

        // Error indicator
        if (!result.isSuccess) {
            Icon(Icons.Default.Error, null, tint = RedError, modifier = Modifier.size(14.dp))
        }
    }
}
