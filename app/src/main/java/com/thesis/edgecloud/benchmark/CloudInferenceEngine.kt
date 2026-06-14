package com.thesis.edgecloud.benchmark

import android.content.Context
import android.os.BatteryManager
import com.thesis.edgecloud.data.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Cloud Inference Engine — Hugging Face Inference API (free tier)
 *
 * Implements the cloud pipeline described in Chapter III (Section 3.4):
 * - Text sentiment: distilbert-base-uncased-finetuned-sst-2-english
 *   (86M-parameter DistilBERT, runs on Hugging Face GPU servers)
 * - Authentication: personal HF API token (set via setApiToken)
 * - Network: HTTPS via OkHttp, timestamps around full round-trip
 *
 * The free Hugging Face Inference API is used as specified in the thesis:
 * "genuine cloud inference behavior — including real network round-trips
 * and server-side computation on remote hardware — without cost barriers"
 *
 * HOW TO GET A FREE TOKEN:
 * 1. Go to https://huggingface.co  →  Sign Up (free)
 * 2. Profile → Settings → Access Tokens → New token (read)
 * 3. Paste the token in the app settings screen
 */
class CloudInferenceEngine(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()


    private fun getBatteryPercentCLOUD(): Float {
        val intent = context.registerReceiver(
            null,
            android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
        ) ?: return 0f
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        return if (scale > 0) level.toFloat() / scale * 100f else 0f
    }

//    private val batteryManager by lazy {
//        context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
//    }

    private var apiToken: String = ""

    fun setApiToken(token: String) {
        apiToken = token.trim()
    }

    fun hasToken(): Boolean = apiToken.isNotBlank()

    // ── Text Sentiment ────────────────────────────────────────────────────────

    /**
     * Calls distilbert-base-uncased-finetuned-sst-2-english on HF servers.
     * Model: https://huggingface.co/distilbert-base-uncased-finetuned-sst-2-english
     */
    fun runTextInference(sample: TextSample): BenchmarkResult {
        val batteryBefore = getBatteryPercentCLOUD()
        val startTotal = System.currentTimeMillis()

        return try {
            val (label, confidence, networkMs) = callHuggingFaceText(sample.text)
            val totalMs = System.currentTimeMillis() - startTotal

            BenchmarkResult(
                inputType = InputType.TEXT,
                inferenceMode = InferenceMode.CLOUD,
                totalLatencyMs = totalMs,
                inferenceOnlyMs = 0L, // server-side, not measurable from client
                networkLatencyMs = networkMs,
                confidenceScore = confidence,
                topLabel = label,
                batteryDeltaPercent = batteryBefore - getBatteryPercentCLOUD(),
                inputSizeBytes = sample.text.length,
                acceleratorUsed = "cloud-gpu"
            )
        } catch (e: Exception) {
            val totalMs = System.currentTimeMillis() - startTotal
            BenchmarkResult(
                inputType = InputType.TEXT,
                inferenceMode = InferenceMode.CLOUD,
                totalLatencyMs = totalMs,
                inferenceOnlyMs = 0L,
                networkLatencyMs = totalMs,
                confidenceScore = 0f,
                topLabel = "ERROR",
                batteryDeltaPercent = 0f,
                inputSizeBytes = sample.text.length,
                acceleratorUsed = "cloud-gpu",
                errorMessage = e.message?.take(120)
            )
        }
    }

    // ── Hugging Face API call ─────────────────────────────────────────────────

    private data class HFResult(
        val label: String,
        val confidence: Float,
        val networkMs: Long
    )

    private fun callHuggingFaceText(text: String): HFResult {
        val modelId = "distilbert-base-uncased-finetuned-sst-2-english"
        val url = "https://api-inference.huggingface.co/models/$modelId"

        val body = JSONObject().apply {
            put("inputs", text)
        }.toString()

        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $apiToken")
            .addHeader("Content-Type", "application/json")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        val t0 = System.currentTimeMillis()
        val response = client.newCall(request).execute()
        val networkMs = System.currentTimeMillis() - t0

        val responseBody = response.body?.string()
            ?: throw Exception("Empty response from Hugging Face API")

        if (!response.isSuccessful) {
            // Handle model loading (503 = model warming up)
            if (response.code == 503) {
                throw Exception("Model loading on HF servers (cold start). Retry in ~20s. HTTP 503")
            }
            throw Exception("API error ${response.code}: ${responseBody.take(100)}")
        }

        // Response format: [[{"label":"POSITIVE","score":0.9998},...], ...]
        // or [{"label":"POSITIVE","score":0.9998},...]
        return parseHFTextResponse(responseBody, networkMs)
    }

    private fun parseHFTextResponse(json: String, networkMs: Long): HFResult {
        return try {
            // Unwrap outer array if needed
            val arr: JSONArray = when {
                json.trimStart().startsWith("[[") -> JSONArray(json).getJSONArray(0)
                json.trimStart().startsWith("[{") -> JSONArray(json)
                else -> throw Exception("Unexpected response format")
            }

            // Find highest score
            var bestLabel = "UNKNOWN"
            var bestScore = 0f
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val score = obj.getDouble("score").toFloat()
                if (score > bestScore) {
                    bestScore = score
                    bestLabel = obj.getString("label")
                }
            }
            HFResult(bestLabel, bestScore, networkMs)
        } catch (e: Exception) {
            throw Exception("Parse error: ${e.message} | raw: ${json.take(80)}")
        }
    }

//    private fun getBatteryPercent(): Float =
//        batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toFloat()
}
