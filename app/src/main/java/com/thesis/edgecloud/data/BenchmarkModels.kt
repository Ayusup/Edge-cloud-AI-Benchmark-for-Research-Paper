package com.thesis.edgecloud.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Represents all measured variables for a single inference run.
 * Mirrors Table 4 from the thesis (Chapter III).
 */
data class BenchmarkResult(
    val runId: String = java.util.UUID.randomUUID().toString().take(8),
    val timestamp: Long = System.currentTimeMillis(),

    // Inference identity
    val inputType: InputType,           // IMAGE or TEXT
    val inferenceMode: InferenceMode,   // EDGE or CLOUD
    val deviceTier: String = "unknown", // populated at runtime

    // Table 4 metrics
    val totalLatencyMs: Long,           // Wall-clock: input ready → result available
    val inferenceOnlyMs: Long,          // Pure model execution time
    val networkLatencyMs: Long,         // Cloud round-trip only (0 for edge)
    val confidenceScore: Float,         // 0.0–1.0
    val topLabel: String,               // Predicted class
    val batteryDeltaPercent: Float,     // BatteryManager before/after
    val inputSizeBytes: Int,            // Bitmap bytes or text char count
    val acceleratorUsed: String,        // NPU/GPU/CPU (edge) or "cloud-gpu"

    // Network condition tag
    val networkCondition: NetworkCondition = NetworkCondition.WIFI,

    // Success/failure
    val errorMessage: String? = null
) {
    val isSuccess: Boolean get() = errorMessage == null

    /** Formats a single CSV row matching the thesis log format. */
    fun toCsvRow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val ts = sdf.format(Date(timestamp))
        return "$runId,$ts,$inputType,$inferenceMode,$deviceTier,$networkCondition," +
                "$totalLatencyMs,$inferenceOnlyMs,$networkLatencyMs," +
                "${"%.4f".format(confidenceScore)},$topLabel," +
                "${"%.2f".format(batteryDeltaPercent)},$inputSizeBytes,$acceleratorUsed," +
                "${errorMessage ?: ""}"
    }

    companion object {
        const val CSV_HEADER = "runId,timestamp,inputType,inferenceMode,deviceTier,networkCondition," +
                "totalLatencyMs,inferenceOnlyMs,networkLatencyMs," +
                "confidenceScore,topLabel,batteryDeltaPercent,inputSizeBytes,acceleratorUsed,error"
    }
}

enum class InputType { IMAGE, TEXT }
enum class InferenceMode { EDGE, CLOUD }
enum class NetworkCondition { WIFI, LTE_NORMAL, LTE_CONGESTED }

/**
 * Aggregated statistics for a set of benchmark results.
 * Used for the Chapter IV display tables.
 */
data class BenchmarkStats(
    val inferenceMode: InferenceMode,
    val inputType: InputType,
    val sampleCount: Int,

    // Latency stats
    val meanLatencyMs: Double,
    val stdDevLatencyMs: Double,
    val minLatencyMs: Long,
    val maxLatencyMs: Long,
    val cvPercent: Double,              // Coefficient of variation (CV)

    // Accuracy / confidence
    val meanConfidence: Double,
    val labelAgreementPercent: Double,  // vs paired other-mode result

    // Energy
    val meanBatteryDeltaPercent: Double,

    // Accelerator
    val acceleratorSummary: String
)

/**
 * A paired comparison: same input processed by both edge and cloud.
 */
data class PairedComparison(
    val inputLabel: String,
    val edgeResult: BenchmarkResult,
    val cloudResult: BenchmarkResult,
    val latencyDiffMs: Long = cloudResult.totalLatencyMs - edgeResult.totalLatencyMs,
    val labelsAgree: Boolean = edgeResult.topLabel.trim().lowercase()
            .contains(cloudResult.topLabel.trim().lowercase()) ||
            cloudResult.topLabel.trim().lowercase()
                    .contains(edgeResult.topLabel.trim().lowercase())
)

// ── Test inputs ──────────────────────────────────────────────────────────────

/**
 * The 20 text samples described in Section 3.4 of the thesis.
 * Covers clearly positive, clearly negative, and ambiguous sentiments.
 */
object TestInputs {
    val textSamples = listOf(
        TextSample("T01", "This application works perfectly and is incredibly fast!", SentimentCategory.POSITIVE),
        TextSample("T02", "I absolutely love how easy this interface is to use.", SentimentCategory.POSITIVE),
        TextSample("T03", "The performance is outstanding and exceeds all expectations.", SentimentCategory.POSITIVE),
        TextSample("T04", "Great experience, everything loaded without any issues.", SentimentCategory.POSITIVE),
        TextSample("T05", "Highly recommend this to anyone looking for a reliable solution.", SentimentCategory.POSITIVE),
        TextSample("T06", "This is terrible and extremely slow, completely unusable.", SentimentCategory.NEGATIVE),
        TextSample("T07", "Worst experience I have ever had with any software application.", SentimentCategory.NEGATIVE),
        TextSample("T08", "The app crashed repeatedly and lost all of my important data.", SentimentCategory.NEGATIVE),
        TextSample("T09", "Completely broken, nothing works as advertised, waste of time.", SentimentCategory.NEGATIVE),
        TextSample("T10", "I am very disappointed and frustrated with the poor quality.", SentimentCategory.NEGATIVE),
        TextSample("T11", "It works, but there are some minor issues that need fixing.", SentimentCategory.AMBIGUOUS),
        TextSample("T12", "The speed is acceptable though I expected better accuracy.", SentimentCategory.AMBIGUOUS),
        TextSample("T13", "Some features are good, others leave much to be desired.", SentimentCategory.AMBIGUOUS),
        TextSample("T14", "Not bad for a free tool, but premium alternatives do more.", SentimentCategory.AMBIGUOUS),
        TextSample("T15", "The results are inconsistent — sometimes excellent, sometimes poor.", SentimentCategory.AMBIGUOUS),
        TextSample("T16", "A neutral and unremarkable experience with average performance.", SentimentCategory.AMBIGUOUS),
        TextSample("T17", "This might be useful for basic tasks but fails on complex ones.", SentimentCategory.AMBIGUOUS),
        TextSample("T18", "I cannot decide whether I like it; the pros and cons are equal.", SentimentCategory.AMBIGUOUS),
        TextSample("T19", "Decent enough for everyday use but frustrating in edge cases.", SentimentCategory.AMBIGUOUS),
        TextSample("T20", "The interface is polished but the underlying logic is flawed.", SentimentCategory.AMBIGUOUS)
    )
}

data class TextSample(
    val id: String,
    val text: String,
    val category: SentimentCategory
)

enum class SentimentCategory { POSITIVE, NEGATIVE, AMBIGUOUS }
