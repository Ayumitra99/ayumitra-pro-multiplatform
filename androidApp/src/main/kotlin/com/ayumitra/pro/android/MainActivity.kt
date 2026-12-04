package com.ayumitra.pro

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    private var activeWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("ayumitra_pro_secure_store", Context.MODE_PRIVATE)
        val initialData = prefs.getString("saved_state_snapshot", "") ?: ""

        setContent {
            var currentSnapshot by remember { mutableStateOf(initialData) }

            AyuMitraProApp(
                initialSavedState = currentSnapshot,
                onSavePersistentState = { payload ->
                    currentSnapshot = payload
                    prefs.edit().putString("saved_state_snapshot", payload).apply()
                    pushToCloudServer(payload)
                },
                onPrintLetterheadHtml = { htmlContent ->
                    printHtmlDocument(htmlContent)
                },
                onShareWhatsAppText = { mobile, message ->
                    shareViaWhatsApp(mobile, message)
                },
                onDialNumber = { phoneNumber ->
                    dialPhoneNumber(phoneNumber)
                },
                onExportBackupJson = { backupPayload ->
                    shareBackupText(backupPayload)
                }
            )
        }
    }

    private fun printHtmlDocument(htmlContent: String) {
        runOnUiThread {
            val webView = WebView(this)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val printManager = getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager != null) {
                        val jobName = "AyuMitra_Document_${System.currentTimeMillis()}"
                        val printAdapter = view.createPrintDocumentAdapter(jobName)
                        printManager.print(
                            jobName,
                            printAdapter,
                            PrintAttributes.Builder().build()
                        )
                    }
                    activeWebView = null
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/HTML", "UTF-8", null)
            activeWebView = webView
        }
    }

    private fun shareViaWhatsApp(mobile: String, message: String) {
        val cleanDigits = mobile.filter { it.isDigit() }
        val formattedPhone = when {
            cleanDigits.length == 10 -> "91$cleanDigits"
            cleanDigits.length > 10 -> cleanDigits
            else -> ""
        }
        val encodedText = URLEncoder.encode(message, "UTF-8")

        try {
            val waUri = if (formattedPhone.isNotEmpty()) {
                Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedText")
            } else {
                Uri.parse("https://api.whatsapp.com/send?text=$encodedText")
            }
            val intent = Intent(Intent.ACTION_VIEW, waUri)
            startActivity(intent)
        } catch (_: Exception) {
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(fallbackIntent, "Share Prescription / Bill"))
        }
    }

    private fun dialPhoneNumber(phoneNumber: String) {
        val cleanNumber = phoneNumber.trim()
        if (cleanNumber.isNotEmpty()) {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
            startActivity(dialIntent)
        }
    }

    private fun shareBackupText(backupPayload: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "AyuMitra Pro Cloud Backup")
            putExtra(Intent.EXTRA_TEXT, backupPayload)
        }
        startActivity(Intent.createChooser(sendIntent, "Export Backup Snapshot"))
    }

    private fun pushToCloudServer(payload: String) {
        val parts = payload.split("##")
        val headerFields = if (parts.size > 1) parts[1].split("||") else emptyList()
        val endpoint = headerFields.getOrNull(23)?.trim().orEmpty()
        val orgId = headerFields.getOrNull(24)?.trim().orEmpty()

        if (!endpoint.startsWith("http")) return

        thread {
            try {
                val url = URL(endpoint)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 8000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("X-Org-Id", orgId)
                }

                val escapedPayload = payload.replace("\\", "\\\\").replace("\"", "\\\"")
                val jsonBody = """{"orgId":"$orgId","snapshot":"$escapedPayload"}"""

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(jsonBody)
                    writer.flush()
                }

                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..299) {
                    runOnUiThread {
                        Toast.makeText(this, "Cloud Synced ($orgId)", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                // ऑफलाइन असताना डेटा आधीच SharedPreferences मध्ये सुरक्षित आहे
            }
        }
    }
}

