package dev.hy300.revival.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.hy300.revival.diagnostics.DeviceDiagnostics
import dev.hy300.revival.diagnostics.ReportFormatter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

class DiagnosticsActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var reportView: TextView
    private lateinit var progress: ProgressBar
    private lateinit var exportButton: Button
    private var reportText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildUi())
        collect()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun buildUi(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor("#080D18"))
        setPadding(dp(24), dp(16), dp(24), dp(16))

        addView(LinearLayout(this@DiagnosticsActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@DiagnosticsActivity).apply {
                text = "Diagnóstico local"
                textSize = 24f
                setTextColor(Color.WHITE)
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            progress = ProgressBar(this@DiagnosticsActivity).apply { isIndeterminate = true }
            addView(progress, LinearLayout.LayoutParams(dp(36), dp(36)))
            exportButton = Button(this@DiagnosticsActivity).apply {
                text = "Salvar relatório"
                isAllCaps = false
                isEnabled = false
                setOnClickListener { saveReport() }
            }
            addView(exportButton)
            addView(Button(this@DiagnosticsActivity).apply {
                text = "Voltar"
                isAllCaps = false
                setOnClickListener { finish() }
            })
        })

        reportView = TextView(this@DiagnosticsActivity).apply {
            text = "Coletando informações sem identificadores sensíveis…"
            textSize = 14f
            setTextColor(Color.parseColor("#D8E2F0"))
            setTextIsSelectable(true)
            setPadding(0, dp(12), 0, dp(12))
        }
        addView(ScrollView(this@DiagnosticsActivity).apply { addView(reportView) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    private fun collect() {
        executor.execute {
            val result = runCatching { ReportFormatter.asText(DeviceDiagnostics(applicationContext).collect()) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                progress.visibility = View.GONE
                result.onSuccess {
                    reportText = it
                    reportView.text = it
                    exportButton.isEnabled = true
                    exportButton.requestFocus()
                }.onFailure {
                    reportView.text = "Falha ao coletar diagnóstico: ${it.javaClass.simpleName}"
                }
            }
        }
    }

    private fun saveReport() {
        val content = reportText ?: return
        val base = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: filesDir
        val reports = File(base, "hy300-revival").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val file = File(reports, "diagnostico-$stamp.txt")
        runCatching { file.writeText(content, Charsets.UTF_8) }
            .onSuccess { Toast.makeText(this, "Salvo em ${file.absolutePath}", Toast.LENGTH_LONG).show() }
            .onFailure { Toast.makeText(this, "Não foi possível salvar o relatório", Toast.LENGTH_SHORT).show() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
