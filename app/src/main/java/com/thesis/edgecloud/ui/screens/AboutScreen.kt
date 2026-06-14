package com.thesis.edgecloud.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesis.edgecloud.ui.components.SectionHeader
import com.thesis.edgecloud.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            // Title card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyCard)
                    .border(1.dp, CyanAccent.copy(0.3f), RoundedCornerShape(12.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Edge vs Cloud AI Benchmark",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = CyanAccent
                    )
                    Text(
                        "A Comparative Study of Edge-Based and Cloud-Based AI Inference in Mobile Applications",
                        color = TextSecond,
                        lineHeight = 20.sp
                    )
                    Divider(color = NavyBorder)
                    Text("Aydogdyyev Yusup", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Computer Science Department", color = TextSecond)
                    Text("International University for the Humanities and Development", color = TextSecond)
                    Text("Ashgabat, Turkmenistan · 2026", color = TextSecond, fontSize = 12.sp)
                }
            }

            // Chapter III reference
            AboutSection("Chapter III Implementation") {
                RefRow("Research Design", "Mixed-methods: SLR + empirical benchmarking")
                RefRow("Edge Pipeline", "TFLite 2.14 · MobileNetV1 / BERT-Tiny · NNAPI/GPU/CPU")
                RefRow("Cloud Pipeline", "Hugging Face Inference API (free tier)")
                RefRow("Cloud Model", "distilbert-base-uncased-finetuned-sst-2-english")
                RefRow("Auth", "Personal HF API token (Bearer)")
                RefRow("Use Cases", "Text Sentiment (20 samples)")
                RefRow("Runs/Input", "5 (CV threshold: <10%)")
                RefRow("Network Conditions", "WiFi · 4G LTE · 4G LTE Congested")
            }

            // Table 4 metrics
            AboutSection("Table 4 — Measured Variables") {
                RefRow("Total Latency", "Wall-clock: input ready → result available (ms)")
                RefRow("Inference-Only", "Pure model execution, no pre/post-processing (ms)")
                RefRow("Network Latency", "HTTP round-trip time — cloud only (ms)")
                RefRow("Confidence Score", "Model probability for top predicted class (0–1)")
                RefRow("Top Label", "Highest-ranked predicted class (string)")
                RefRow("Battery Delta", "BatteryManager API before/after session (%)")
                RefRow("Input Size", "Bitmap bytes or text length (bytes)")
                RefRow("Accelerator Used", "NNAPI/NPU · GPU · CPU (edge) or cloud-gpu")
            }

            // Free APIs used
            AboutSection("Free AI Services Used") {
                Text(
                    "This app uses only free, open-access AI services — no paid API keys required " +
                            "for core functionality.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecond,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(4.dp))
                RefRow("Edge model", "On-device lexicon / TFLite (no API)")
                RefRow("Cloud model", "Hugging Face Inference API (free tier)")
                RefRow("HF model URL", "huggingface.co/distilbert-base-uncased-finetuned-sst-2-english")
                Text(
                    "Get a free HF token: huggingface.co → Sign Up → Settings → Access Tokens",
                    fontSize = 11.sp,
                    color = AmberCloud,
                    fontFamily = FontFamily.Monospace
                )
            }

            // CSV export
            AboutSection("Data Output") {
                RefRow("Format", "CSV (comma-separated values)")
                RefRow("Location", "Android/data/com.thesis.edgecloud/files/Documents/")
                RefRow("Columns", BenchmarkResult_CSV_HEADER_SHORT)
                Text(
                    "Export via: Results screen → Download icon · or pull via ADB:\n" +
                            "adb pull /sdcard/Android/data/com.thesis.edgecloud/files/Documents/",
                    fontSize = 11.sp,
                    color = TextSecond,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AboutSection(title: String, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(title)
            content()
        }
    }
}

@Composable
private fun RefRow(key: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            key,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = TextSecond,
            modifier = Modifier.width(130.dp)
        )
        Text(
            value,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

private const val BenchmarkResult_CSV_HEADER_SHORT =
    "runId · timestamp · mode · latency · conf · label · battery · accel"
