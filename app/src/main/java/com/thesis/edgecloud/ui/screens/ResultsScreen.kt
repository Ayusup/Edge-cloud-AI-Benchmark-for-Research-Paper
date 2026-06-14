package com.thesis.edgecloud.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.thesis.edgecloud.data.*
import com.thesis.edgecloud.ui.BenchmarkViewModel
import com.thesis.edgecloud.ui.components.*
import com.thesis.edgecloud.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    viewModel: BenchmarkViewModel,
    onBack: () -> Unit,
    onNewBenchmark: () -> Unit
) {
    val results by viewModel.results.collectAsState()
    val pairs by viewModel.pairs.collectAsState()
    val edgeStats by viewModel.edgeTextStats.collectAsState()
    val cloudStats by viewModel.cloudTextStats.collectAsState()
    val exportPath by viewModel.exportPath.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Summary", "Latency", "Pairs", "Raw Data")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = CyanAccent)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.exportCsv() }) {
                        Icon(Icons.Default.Download, "Export CSV", tint = CyanAccent)
                    }
                    IconButton(onClick = onNewBenchmark) {
                        Icon(Icons.Default.Refresh, "New benchmark", tint = AmberCloud)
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
        ) {

            // ── Tab row ───────────────────────────────────────────────────
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NavySurface,
                contentColor = CyanAccent,

            ) {
                tabs.forEachIndexed { i, t ->
                    Tab(
                        selected = selectedTab == i,
                        onClick = { selectedTab = i },
                        text = {
                            Text(
                                t,
                                color = if (selectedTab == i) CyanAccent else TextSecond,
                                fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Export path snackbar
            exportPath?.let { path ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(GreenEdge.copy(0.15f))
                        .padding(12.dp)
                ) {
                    Text(
                        "CSV exported: …${path.takeLast(40)}",
                        color = GreenEdge,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // ── Tab content ───────────────────────────────────────────────
            when (selectedTab) {
                0 -> SummaryTab(results, edgeStats, cloudStats)
                1 -> LatencyTab(edgeStats, cloudStats, results)
                2 -> PairsTab(pairs)
                3 -> RawDataTab(results)
            }
        }
    }
}

// ── Tab 0: Summary ────────────────────────────────────────────────────────────

@Composable
private fun SummaryTab(
    results: List<BenchmarkResult>,
    edgeStats: com.thesis.edgecloud.data.BenchmarkStats?,
    cloudStats: com.thesis.edgecloud.data.BenchmarkStats?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Total counts
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    "Total Runs", "${results.size}", "",
                    CyanAccent, Modifier.weight(1f)
                )
                MetricCard(
                    "Edge Runs",
                    "${results.count { it.inferenceMode == InferenceMode.EDGE }}",
                    "", GreenEdge, Modifier.weight(1f)
                )
                MetricCard(
                    "Cloud Runs",
                    "${results.count { it.inferenceMode == InferenceMode.CLOUD }}",
                    "", AmberCloud, Modifier.weight(1f)
                )
            }
        }

        item { SectionHeader("Table 5 — Latency Results (ms)") }

        item {
            // Table 5 replica
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyCard)
                    .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Header
                Row(Modifier.fillMaxWidth()) {
                    Text("Metric", Modifier.weight(2f), color = TextSecond, fontSize = 12.sp)
                    Text("Edge", Modifier.weight(1f), color = GreenEdge, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Cloud", Modifier.weight(1f), color = AmberCloud, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Divider(color = NavyBorder)

                TableRow("Mean Latency",
                    edgeStats?.meanLatencyMs?.let { "${"%.1f".format(it)} ms" } ?: "—",
                    cloudStats?.meanLatencyMs?.let { "${"%.1f".format(it)} ms" } ?: "—"
                )
                TableRow("Std Dev",
                    edgeStats?.stdDevLatencyMs?.let { "±${"%.1f".format(it)}" } ?: "—",
                    cloudStats?.stdDevLatencyMs?.let { "±${"%.1f".format(it)}" } ?: "—"
                )
                TableRow("Min",
                    edgeStats?.minLatencyMs?.let { "$it ms" } ?: "—",
                    cloudStats?.minLatencyMs?.let { "$it ms" } ?: "—"
                )
                TableRow("Max",
                    edgeStats?.maxLatencyMs?.let { "$it ms" } ?: "—",
                    cloudStats?.maxLatencyMs?.let { "$it ms" } ?: "—"
                )
                TableRow("CV%",
                    edgeStats?.cvPercent?.let { "${"%.1f".format(it)}%" } ?: "—",
                    cloudStats?.cvPercent?.let { "${"%.1f".format(it)}%" } ?: "—",
                    highlight = true
                )
            }
        }

        item { SectionHeader("Table 6 — Confidence & Energy") }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyCard)
                    .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Text("Metric", Modifier.weight(2f), color = TextSecond, fontSize = 12.sp)
                    Text("Edge", Modifier.weight(1f), color = GreenEdge, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Cloud", Modifier.weight(1f), color = AmberCloud, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Divider(color = NavyBorder)

                TableRow("Mean Confidence",
                    edgeStats?.meanConfidence?.let { "${"%.1f".format(it * 100)}%" } ?: "—",
                    cloudStats?.meanConfidence?.let { "${"%.1f".format(it * 100)}%" } ?: "—"
                )
                TableRow("Label Agreement",
                    edgeStats?.labelAgreementPercent?.let { "${"%.0f".format(it)}%" } ?: "—",
                    "—"
                )
                TableRow("Mean Batt. Δ",
                    edgeStats?.meanBatteryDeltaPercent?.let { "${"%.2f".format(it)}%" } ?: "—",
                    cloudStats?.meanBatteryDeltaPercent?.let { "${"%.2f".format(it)}%" } ?: "—"
                )
                TableRow("Accelerator",
                    edgeStats?.acceleratorSummary ?: "—",
                    cloudStats?.acceleratorSummary ?: "—"
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun TableRow(label: String, edge: String, cloud: String, highlight: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (highlight) CyanAccent.copy(0.05f) else androidx.compose.ui.graphics.Color.Transparent)
            .padding(vertical = 4.dp)
    ) {
        Text(label, Modifier.weight(2f), color = TextSecond, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Text(edge, Modifier.weight(1f), color = if (highlight) CyanAccent else TextPrimary,
            fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
        Text(cloud, Modifier.weight(1f), color = if (highlight) CyanAccent else TextPrimary,
            fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
    }
}

// ── Tab 1: Latency chart ──────────────────────────────────────────────────────

@Composable
private fun LatencyTab(
    edgeStats: com.thesis.edgecloud.data.BenchmarkStats?,
    cloudStats: com.thesis.edgecloud.data.BenchmarkStats?,
    results: List<BenchmarkResult>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (edgeStats != null && cloudStats != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyCard)
                        .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    LatencyBarChart(
                        edgeMs = edgeStats.meanLatencyMs,
                        cloudMs = cloudStats.meanLatencyMs
                    )
                }
            } else if (edgeStats != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyCard)
                        .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        SectionHeader("Edge-only mode — no cloud data")
                        Spacer(Modifier.height(8.dp))
                        MetricCard("Mean Edge Latency",
                            "${"%.0f".format(edgeStats.meanLatencyMs)}",
                            "ms", GreenEdge)
                    }
                }
            }
        }

        item { SectionHeader("Figure 6 — Per-Run Latency Timeline") }

        // Simple per-run list as timeline
        items(results.filter { it.inferenceMode == InferenceMode.EDGE }.take(20)) { r ->
            LatencyTimelineRow(r)
        }
    }
}

@Composable
private fun LatencyTimelineRow(result: BenchmarkResult) {
    val isEdge = result.inferenceMode == InferenceMode.EDGE
    val accent = if (isEdge) GreenEdge else AmberCloud
    val barFraction = (result.totalLatencyMs.toFloat() / 3000f).coerceIn(0f, 1f)

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModeChip(isEdge = isEdge, Modifier.width(52.dp))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(NavyBorder)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(barFraction)
                    .background(accent.copy(alpha = 0.75f))
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "${result.totalLatencyMs}ms",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = accent,
            modifier = Modifier.width(52.dp)
        )
    }
}

// ── Tab 2: Paired comparisons ─────────────────────────────────────────────────

@Composable
private fun PairsTab(pairs: List<PairedComparison>) {
    if (pairs.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CompareArrows, null, tint = TextSecond, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text("No paired comparisons yet.", color = TextSecond)
                Text("Run with cloud enabled (HF token required)", color = TextSecond, fontSize = 12.sp)
            }
        }
        return
    }

    val agreementCount = pairs.count { it.labelsAgree }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Pairs", "${pairs.size}", "", CyanAccent, Modifier.weight(1f))
                MetricCard("Agree", "$agreementCount", "", GreenEdge, Modifier.weight(1f))
                MetricCard("Disagree", "${pairs.size - agreementCount}", "", RedError, Modifier.weight(1f))
            }
        }

        item {
            // Header row
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NavyCard)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Input", Modifier.weight(2f), color = TextSecond, fontSize = 11.sp)
                Text("Edge", Modifier.weight(1f), color = GreenEdge, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Cloud", Modifier.weight(1f), color = AmberCloud, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Agree", Modifier.width(48.dp), color = TextSecond, fontSize = 11.sp)
            }
        }

        items(pairs) { pair ->
            PairedComparisonRow(pair)
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PairedComparisonRow(pair: PairedComparison) {
    val borderColor = if (pair.labelsAgree) GreenEdge.copy(0.3f) else RedError.copy(0.3f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NavyCard)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(2f)) {
            Text(
                pair.inputLabel.take(35),
                color = TextSecond,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Column(Modifier.weight(1f)) {
            Text(pair.edgeResult.topLabel.take(10), color = GreenEdge, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("${pair.edgeResult.totalLatencyMs}ms", color = TextSecond, fontSize = 10.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                if (pair.cloudResult.isSuccess) pair.cloudResult.topLabel.take(10) else "ERR",
                color = if (pair.cloudResult.isSuccess) AmberCloud else RedError,
                fontSize = 12.sp, fontWeight = FontWeight.Medium
            )
            Text("${pair.cloudResult.totalLatencyMs}ms", color = TextSecond, fontSize = 10.sp)
        }
        Icon(
            if (pair.labelsAgree) Icons.Default.CheckCircle else Icons.Default.Cancel,
            null,
            tint = if (pair.labelsAgree) GreenEdge else RedError,
            modifier = Modifier.size(18.dp).width(48.dp)
        )
    }
}

// ── Tab 3: Raw data ───────────────────────────────────────────────────────────

@Composable
private fun RawDataTab(results: List<BenchmarkResult>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text(
                "CSV columns: runId, timestamp, inputType, mode, latency, confidence, label, battery, accelerator",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecond,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )
            Spacer(Modifier.height(8.dp))
        }

        items(results) { r ->
            RawRow(r)
        }
    }
}

@Composable
private fun RawRow(r: BenchmarkResult) {
    val isEdge = r.inferenceMode == InferenceMode.EDGE
    val accent = if (isEdge) GreenEdge else AmberCloud

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(NavyCard)
            .border(1.dp, accent.copy(0.15f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModeChip(isEdge = isEdge)
                Text(r.runId, color = TextSecond, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DataLine("latency", "${r.totalLatencyMs}ms", accent)
                DataLine("conf", "${"%.2f".format(r.confidenceScore * 100)}%", accent)
            }
            DataLine("label", r.topLabel, TextPrimary)
            DataLine("accel", r.acceleratorUsed, TextSecond)
            if (!r.isSuccess) {
                DataLine("error", r.errorMessage ?: "unknown", RedError)
            }
        }
    }
}
