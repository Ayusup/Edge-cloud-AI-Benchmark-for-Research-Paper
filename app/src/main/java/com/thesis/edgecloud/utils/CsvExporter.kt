package com.thesis.edgecloud.utils

import android.content.Context
import android.os.Environment
import com.thesis.edgecloud.data.BenchmarkResult
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    /**
     * Writes all results to a CSV file in the app's external files directory.
     * Returns the file path on success, null on failure.
     */
    fun export(context: Context, results: List<BenchmarkResult>): String? {
        return try {
            val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
            val filename = "benchmark_${sdf.format(Date())}.csv"

            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: context.filesDir
            dir.mkdirs()

            val file = File(dir, filename)
            val sb = StringBuilder()
            sb.appendLine(BenchmarkResult.CSV_HEADER)
            results.forEach { sb.appendLine(it.toCsvRow()) }
            file.writeText(sb.toString())

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** Returns all previously exported CSV files. */
    fun listExports(context: Context): List<File> {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: context.filesDir
        return dir.listFiles { f -> f.name.endsWith(".csv") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }
}
