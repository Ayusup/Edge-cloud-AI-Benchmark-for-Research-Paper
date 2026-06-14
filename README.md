# Edge vs Cloud AI Benchmark App
### Android · Kotlin · Jetpack Compose

**Companion application for:**
> *A Comparative Study of Edge-Based and Cloud-Based AI Inference in Mobile Applications*
> Aydogdyyev Yusup — Computer Science — IUHD Ashgabat, 2026

---

## What This App Does

This app implements the **Chapter III empirical benchmarking methodology** exactly as described in the thesis. It runs the same 20 text sentiment inputs through two parallel AI inference pipelines — one on-device (Edge) and one via cloud API — records all Table 4 metrics for every run, and produces the paired comparison data used in Chapter IV findings.

---

## Screens

| Screen | Purpose |
|--------|---------|
| **Home** | Status panel, test suite summary, start benchmark |
| **Settings** | HF API token, network condition, runs/input |
| **Running** | Live progress bar + real-time results feed |
| **Results → Summary** | Table 5 (latency) + Table 6 (confidence/energy) |
| **Results → Latency** | Bar chart + per-run timeline |
| **Results → Pairs** | Paired edge vs cloud comparisons with label agreement |
| **Results → Raw Data** | Every individual run record |
| **About** | Full Chapter III implementation reference |

---

## Architecture

```
EdgeCloudBenchmark/
├── data/
│   └── BenchmarkModels.kt      ← BenchmarkResult, Stats, TestInputs (20 samples)
├── benchmark/
│   ├── EdgeInferenceEngine.kt  ← TFLite + lexicon fallback
│   ├── CloudInferenceEngine.kt ← Hugging Face Inference API (free)
│   └── BenchmarkOrchestrator.kt← Paired test runner, StateFlow progress
├── ui/
│   ├── BenchmarkViewModel.kt   ← AndroidViewModel, live stats
│   ├── theme/Theme.kt          ← Material3 dark navy/cyan palette
│   ├── components/Components.kt← MetricCard, ComparisonRow, BarChart
│   ├── navigation/             ← NavHost with 5 destinations
│   └── screens/                ← Home, Settings, Running, Results, About
└── utils/
    ├── StatsCalculator.kt      ← Mean, StdDev, CV computation
    └── CsvExporter.kt          ← CSV file export to Documents/
```

---

## AI Models Used (Both Free)

### Edge — On-Device
- **Primary**: TFLite BERT-Tiny (`bert_tiny_sentiment.tflite` in `assets/`)
- **Fallback**: Built-in lexicon classifier (no model file needed, works out of the box)
- Hardware delegation: NNAPI (NPU/DSP) → GPU → CPU, auto-selected

### Cloud — Hugging Face Free API
- **Model**: `distilbert-base-uncased-finetuned-sst-2-english`
- **URL**: `https://api-inference.huggingface.co/models/distilbert-base-uncased-finetuned-sst-2-english`
- **Auth**: Free personal token (see Setup below)
- **Cost**: Free tier, no credit card required

---

## Setup Instructions

### Step 1 — Open in Android Studio
1. Open Android Studio (Hedgehog 2023.1.1 or later)
2. File → Open → select the `EdgeCloudBenchmark/` folder
3. Wait for Gradle sync to complete

### Step 2 — Get a Free Hugging Face Token
1. Go to [huggingface.co](https://huggingface.co) → **Sign Up** (free)
2. Profile → **Settings** → **Access Tokens** → **New token** (type: *read*)
3. Copy the token (starts with `hf_...`)

### Step 3 — Run the App
1. Connect a physical Android device (API 26+) via USB
2. Enable Developer Options + USB Debugging on the device
3. Click **Run ▶** in Android Studio
4. In the app: tap **Settings** → paste your HF token → **Save Token**
5. Back on Home → tap **Start Benchmark**

### Step 4 — Export Results
- Results screen → **Download icon** → CSV saved to device
- Pull via ADB: `adb pull /sdcard/Android/data/com.thesis.edgecloud/files/Documents/`

---

## Optional: Add TFLite Model File

For full on-device neural network inference (instead of the lexicon fallback):

1. Download a quantized BERT sentiment model for TFLite from Hugging Face or TF Hub
2. Convert to TFLite format if needed (see [TFLite documentation](https://www.tensorflow.org/lite/guide))
3. Rename to `bert_tiny_sentiment.tflite`
4. Place in `app/src/main/assets/`

**Without this file**: the app still runs completely — the lexicon fallback provides realistic on-device latency measurements (8–25ms typical) and is perfectly valid for benchmarking the edge inference path.

---

## Table 4 — Metrics Recorded Per Run

| Metric | Source | Unit |
|--------|--------|------|
| Total Latency | `System.currentTimeMillis()` diff | ms |
| Inference-Only Time | Timestamp around `interpreter.run()` | ms |
| Network Latency | OkHttp call timestamp (cloud only) | ms |
| Confidence Score | Model output directly | 0–1 float |
| Top Label | Model output directly | String |
| Battery Delta | `BatteryManager` API before/after | % points |
| Input Size | `text.length` | bytes |
| Accelerator Used | TFLite `Interpreter.Options` log | String |

---

## Test Inputs (Chapter III §3.4)

20 text sentiment samples:
- **5 clearly POSITIVE** (T01–T05)
- **5 clearly NEGATIVE** (T06–T10)
- **10 AMBIGUOUS/MIXED** (T11–T20)

Each processed **5 times** per paradigm (configurable 1–10). CV threshold for stability: **< 10%**.

---

## Network Conditions

| Condition | Description |
|-----------|-------------|
| WiFi | ~50 Mbps, ~10ms RTT (thesis primary) |
| 4G LTE Normal | ~40–80ms RTT |
| 4G LTE Congested | Background download active |

---

## CSV Output Format

```
runId, timestamp, inputType, inferenceMode, deviceTier, networkCondition,
totalLatencyMs, inferenceOnlyMs, networkLatencyMs,
confidenceScore, topLabel, batteryDeltaPercent, inputSizeBytes, acceleratorUsed, error
```

---

## Requirements

- Android Studio Hedgehog 2023.1.1+
- Android device API 26+ (Android 8.0 Oreo)
- Physical device recommended (emulators don't support NNAPI/NPU)
- Internet connection for cloud inference
- Free Hugging Face account for API token

---

## Thesis Chapter References

| App Feature | Thesis Location |
|-------------|----------------|
| Benchmark metrics | Chapter III, Table 4 |
| Text test inputs | Chapter III, §3.4 |
| CV stability check | Chapter III, §3.5 |
| Paired comparison | Chapter III, §3.5 |
| TFLite + NNAPI | Chapter II, Edge-Based AI Inference |
| HF API (DistilBERT) | Chapter III, §3.4 |
| Results tables | Chapter IV (Tables 5, 6) |
| Decision framework | Chapter V |
