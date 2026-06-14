package com.thesis.edgecloud.benchmark

import android.content.Context
import com.thesis.edgecloud.data.*
import com.thesis.edgecloud.utils.StatsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Orchestrates the full benchmark session as described in Chapter III.
 *
 * For each text sample:
 * 1. Run EDGE inference (TFLite / lexicon fallback)
 * 2. Run CLOUD inference (Hugging Face API)
 * 3. Record paired result
 * 4. Repeat RUNS_PER_INPUT times (default 5, as per thesis)
 *
 * Emits progress via StateFlow for real-time UI updates.
 */
class BenchmarkOrchestrator(private val context: Context) {

    private val edgeEngine = EdgeInferenceEngine(context)
    private val cloudEngine = CloudInferenceEngine(context)

    // Live progress state
    private val _state = MutableStateFlow<BenchmarkState>(BenchmarkState.Idle)
    val state: StateFlow<BenchmarkState> = _state

    private val _results = MutableStateFlow<List<BenchmarkResult>>(emptyList())
    val results: StateFlow<List<BenchmarkResult>> = _results

    private val _pairs = MutableStateFlow<List<PairedComparison>>(emptyList())
    val pairs: StateFlow<List<PairedComparison>> = _pairs

    companion object {
        const val RUNS_PER_INPUT = 5  // thesis specifies ≥5 per input per mode
    }

    fun setApiToken(token: String) = cloudEngine.setApiToken(token)
    fun hasToken(): Boolean = cloudEngine.hasToken()

    /**
     * Run the full benchmark suite.
     * Call from a coroutine (suspend function).
     */
    suspend fun runFullBenchmark(
        networkCondition: NetworkCondition = NetworkCondition.WIFI,
        runsPerInput: Int = RUNS_PER_INPUT,
        edgeOnly: Boolean = false
    ) = withContext(Dispatchers.IO) {

        val allResults = mutableListOf<BenchmarkResult>()
        val allPairs = mutableListOf<PairedComparison>()
        val samples = TestInputs.textSamples
        val total = samples.size * runsPerInput

        _state.value = BenchmarkState.Running(
            currentSample = 0,
            totalSamples = total,
            currentLabel = "Initializing…",
            phase = "Starting benchmark"
        )
        _results.value = emptyList()
        _pairs.value = emptyList()

        var completed = 0

        samples.forEach { sample ->
            val runEdgeResults = mutableListOf<BenchmarkResult>()
            val runCloudResults = mutableListOf<BenchmarkResult>()

            repeat(runsPerInput) { runIdx ->
                // ── EDGE ─────────────────────────────────────────────────────
                _state.value = BenchmarkState.Running(
                    currentSample = completed,
                    totalSamples = total,
                    currentLabel = sample.id,
                    phase = "Edge inference [run ${runIdx + 1}/$runsPerInput]"
                )

                val edgeResult = edgeEngine.runTextInference(sample)
                    .copy(networkCondition = networkCondition)
                runEdgeResults.add(edgeResult)
                allResults.add(edgeResult)
                _results.value = allResults.toList()

                completed++

                // Brief pause between runs (matches thesis protocol)
                delay(200)

                // ── CLOUD ────────────────────────────────────────────────────
                if (!edgeOnly && cloudEngine.hasToken()) {
                    _state.value = BenchmarkState.Running(
                        currentSample = completed,
                        totalSamples = total,
                        currentLabel = sample.id,
                        phase = "Cloud inference [run ${runIdx + 1}/$runsPerInput]"
                    )

                    val cloudResult = cloudEngine.runTextInference(sample)
                        .copy(networkCondition = networkCondition)
                    runCloudResults.add(cloudResult)
                    allResults.add(cloudResult)
                    _results.value = allResults.toList()

                    // Rate-limit: avoid hitting HF free-tier too aggressively
                    delay(500)
                }
            }

            // Build paired comparisons (best run of each mode per sample)
            if (runEdgeResults.isNotEmpty() && runCloudResults.isNotEmpty()) {
                val bestEdge = runEdgeResults.minByOrNull { it.totalLatencyMs }!!
                val bestCloud = runCloudResults.minByOrNull { it.totalLatencyMs }!!
                allPairs.add(
                    PairedComparison(
                        inputLabel = "${sample.id}: ${sample.text.take(40)}…",
                        edgeResult = bestEdge,
                        cloudResult = bestCloud
                    )
                )
                _pairs.value = allPairs.toList()
            }
        }

        // ── CV check: warn if any metric is unstable ──────────────────────────
        val edgeLatencies = allResults
            .filter { it.inferenceMode == InferenceMode.EDGE && it.isSuccess }
            .map { it.totalLatencyMs }
        val cvStable = StatsCalculator.isStable(edgeLatencies)

        _state.value = BenchmarkState.Complete(
            results = allResults.toList(),
            pairs = allPairs.toList(),
            cvStable = cvStable
        )
    }

    fun reset() {
        _state.value = BenchmarkState.Idle
        _results.value = emptyList()
        _pairs.value = emptyList()
    }
}

// ── State sealed class ────────────────────────────────────────────────────────

sealed class BenchmarkState {
    object Idle : BenchmarkState()

    data class Running(
        val currentSample: Int,
        val totalSamples: Int,
        val currentLabel: String,
        val phase: String
    ) : BenchmarkState() {
        val progressFraction: Float
            get() = if (totalSamples > 0) currentSample.toFloat() / totalSamples else 0f
    }

    data class Complete(
        val results: List<BenchmarkResult>,
        val pairs: List<PairedComparison>,
        val cvStable: Boolean
    ) : BenchmarkState()

    data class Error(val message: String) : BenchmarkState()
}
