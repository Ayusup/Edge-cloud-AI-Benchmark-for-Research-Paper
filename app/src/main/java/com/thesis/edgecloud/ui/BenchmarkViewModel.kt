package com.thesis.edgecloud.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.thesis.edgecloud.benchmark.BenchmarkOrchestrator
import com.thesis.edgecloud.benchmark.BenchmarkState
import com.thesis.edgecloud.data.*
import com.thesis.edgecloud.utils.CsvExporter
import com.thesis.edgecloud.utils.StatsCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BenchmarkViewModel(application: Application) : AndroidViewModel(application) {

    private val orchestrator = BenchmarkOrchestrator(application)

    val state: StateFlow<BenchmarkState> = orchestrator.state
    val results: StateFlow<List<BenchmarkResult>> = orchestrator.results
    val pairs: StateFlow<List<PairedComparison>> = orchestrator.pairs

    // Settings
    private val _apiToken = MutableStateFlow("")
//    val apiToken: StateFlow<String> = _apiToken


    val apiToken: StateFlow<String> = _apiToken.asStateFlow()

    private val _networkCondition = MutableStateFlow(NetworkCondition.WIFI)
    val networkCondition: StateFlow<NetworkCondition> = _networkCondition

    private val _edgeOnly = MutableStateFlow(false)
    val edgeOnly: StateFlow<Boolean> = _edgeOnly

    private val _runsPerInput = MutableStateFlow(5)
    val runsPerInput: StateFlow<Int> = _runsPerInput

    // Export status
    private val _exportPath = MutableStateFlow<String?>(null)
    val exportPath: StateFlow<String?> = _exportPath

    // ── Live stats derived from results ──────────────────────────────────────

    val edgeTextStats: StateFlow<BenchmarkStats?> = results.map { r ->
        val edgeLatencies = r.filter { it.inferenceMode == InferenceMode.EDGE }.map { it.totalLatencyMs }
        val cloudLatencies = r.filter { it.inferenceMode == InferenceMode.CLOUD }.map { it.totalLatencyMs }
        val agreementRate = pairs.value.let { p ->
            if (p.isEmpty()) 0.0
            else p.count { it.labelsAgree }.toDouble() / p.size * 100.0
        }
        StatsCalculator.compute(r, InferenceMode.EDGE, InputType.TEXT, agreementRate)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    val cloudTextStats: StateFlow<BenchmarkStats?> = combine(results, pairs) { r, p ->
        val agreementRate = if (p.isEmpty()) 0.0
        else p.count { it.labelsAgree }.toDouble() / p.size * 100.0
        StatsCalculator.compute(r, InferenceMode.CLOUD, InputType.TEXT, agreementRate)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    // ── Actions ───────────────────────────────────────────────────────────────

    fun setApiToken(token: String) {
        _apiToken.value = token
        orchestrator.setApiToken(token)
    }

    fun setNetworkCondition(nc: NetworkCondition) { _networkCondition.value = nc }
    fun setEdgeOnly(v: Boolean) { _edgeOnly.value = v }
    fun setRunsPerInput(n: Int) { _runsPerInput.value = n.coerceIn(1, 10) }

    fun startBenchmark() {
        viewModelScope.launch {
            orchestrator.runFullBenchmark(
                networkCondition = _networkCondition.value,
                runsPerInput = _runsPerInput.value,
                edgeOnly = _edgeOnly.value || _apiToken.value.isBlank()
            )
        }
    }

    fun reset() {
        orchestrator.reset()
        _exportPath.value = null
    }

    fun exportCsv() {
        val r = results.value
        if (r.isEmpty()) return
        viewModelScope.launch {
            val path = CsvExporter.export(getApplication(), r)
            _exportPath.value = path
        }
    }

    fun hasToken(): Boolean = orchestrator.hasToken()
}
