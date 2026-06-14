package com.thesis.edgecloud.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thesis.edgecloud.ui.theme.*

// ── Metric card ───────────────────────────────────────────────────────────────

@Composable
fun MetricCard(
    title: String,
    value: String,
    unit: String = "",
    accent: Color = CyanAccent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NavyCard)
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecond,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecond
                    )
                }
            }
        }
    }
}

// ── Section header ────────────────────────────────────────────────────────────

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = CyanAccent,
        letterSpacing = 2.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

// ── Comparison row ────────────────────────────────────────────────────────────

@Composable
fun ComparisonRow(
    label: String,
    edgeValue: String,
    cloudValue: String,
    edgeBetter: Boolean? = null,   // null = neutral
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NavySurface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecond,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        // Edge value
        Text(
            text = edgeValue,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (edgeBetter == true) GreenEdge else TextPrimary,
            modifier = Modifier.width(90.dp)
        )
        // Cloud value
        Text(
            text = cloudValue,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (edgeBetter == false) AmberCloud else TextPrimary,
            modifier = Modifier.width(90.dp)
        )
    }
}

// ── Mode label chip ───────────────────────────────────────────────────────────

@Composable
fun ModeChip(isEdge: Boolean, modifier: Modifier = Modifier) {
    val (bg, fg, label) = if (isEdge)
        Triple(GreenEdge.copy(alpha = 0.15f), GreenEdge, "EDGE")
    else
        Triple(AmberCloud.copy(alpha = 0.15f), AmberCloud, "CLOUD")

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

// ── Monospace data line ───────────────────────────────────────────────────────

@Composable
fun DataLine(key: String, value: String, accent: Color = TextPrimary) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Text(
            text = key,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecond,
            modifier = Modifier.width(160.dp)
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = accent,
            fontWeight = FontWeight.Medium
        )
    }
}

// ── Bar chart (canvas-based, no extra dependency) ─────────────────────────────

@Composable
fun LatencyBarChart(
    edgeMs: Double,
    cloudMs: Double,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(edgeMs, cloudMs, 1.0)

    Column(modifier = modifier) {
        SectionHeader("Latency Comparison")
        Spacer(Modifier.height(8.dp))

        BarRow("Edge", edgeMs, maxVal, GreenEdge)
        Spacer(Modifier.height(6.dp))
        BarRow("Cloud", cloudMs, maxVal, AmberCloud)
    }
}

@Composable
private fun BarRow(label: String, value: Double, maxVal: Double, color: Color) {
    val fraction = (value / maxVal).coerceIn(0.0, 1.0).toFloat()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecond,
            modifier = Modifier.width(48.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(NavyBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.9f), color.copy(alpha = 0.5f))
                        )
                    )
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${"%.0f".format(value)} ms",
            style = MaterialTheme.typography.bodySmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(64.dp)
        )
    }
}
