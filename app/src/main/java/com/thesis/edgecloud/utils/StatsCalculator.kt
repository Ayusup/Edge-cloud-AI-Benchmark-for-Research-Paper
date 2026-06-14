package com.thesis.edgecloud.utils

import com.thesis.edgecloud.data.BenchmarkResult
import com.thesis.edgecloud.data.BenchmarkStats
import com.thesis.edgecloud.data.InferenceMode
import com.thesis.edgecloud.data.InputType
import kotlin.math.sqrt

object StatsCalculator {

    fun compute(
        results: List<BenchmarkResult>,
        mode: InferenceMode,
        type: InputType,
        pairedAgreementRate: Double = 0.0
    ): BenchmarkStats? {
        val filtered = results.filter {
            it.inferenceMode == mode && it.inputType == type && it.isSuccess
        }
        if (filtered.isEmpty()) return null

        val latencies = filtered.map { it.totalLatencyMs }
        val mean = latencies.average()
        val variance = latencies.map { (it - mean) * (it - mean) }.average()
        val std = sqrt(variance)
        val cv = if (mean > 0) (std / mean) * 100.0 else 0.0

        val accelerators = filtered.map { it.acceleratorUsed }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .joinToString(", ") { "${it.key}(${it.value})" }

        return BenchmarkStats(
            inferenceMode = mode,
            inputType = type,
            sampleCount = filtered.size,
            meanLatencyMs = mean,
            stdDevLatencyMs = std,
            minLatencyMs = latencies.min(),
            maxLatencyMs = latencies.max(),
            cvPercent = cv,
            meanConfidence = filtered.map { it.confidenceScore.toDouble() }.average(),
            labelAgreementPercent = pairedAgreementRate,
            meanBatteryDeltaPercent = filtered.map { it.batteryDeltaPercent.toDouble() }.average(),
            acceleratorSummary = accelerators
        )
    }

    /**
     * Computes CV for a set of latency measurements.
     * CV < 10% → stable measurement (thesis threshold).
     */
    fun coefficientOfVariation(values: List<Long>): Double {
        if (values.isEmpty()) return 0.0
        val mean = values.average()
        val variance = values.map { (it - mean) * (it - mean) }.average()
        val std = sqrt(variance)
        return if (mean > 0) (std / mean) * 100.0 else 0.0
    }

    fun isStable(values: List<Long>): Boolean = coefficientOfVariation(values) < 10.0
}
