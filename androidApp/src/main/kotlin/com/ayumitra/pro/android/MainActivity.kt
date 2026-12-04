package com.ayumitra.pro.android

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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ayumitra.pro.AyuMitraProApp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {

    private var activeWebView: WebView? = null
    private var pendingGalleryCallback: ((String) -> Unit)? = null

    private val galleryImagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        val cb = pendingGalleryCallback
        pendingGalleryCallback = null
        if (uri != null && cb != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            cb(uri.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("ayumitra_pro_secure_store", Context.MODE_PRIVATE)

        try {
            setContent {
                var letterheadUri by remember { mutableStateOf("") }

                AyuMitraProApp(
                    initialSavedState = "",
                    onSavePersistentState = { payload ->
                        try {
                            prefs.edit().putString("saved_state_snapshot", payload).apply()
                            pushToCloudServer(payload)
                        } catch (_: Exception) {
                        }
                    },
                    onPrintLetterheadHtml = { htmlContent ->
                        printHtmlDocument(htmlContent, letterheadUri)
                    },
                    onShareWhatsAppText = { mobile, message ->
                        shareViaWhatsApp(mobile, message)
                    },
                    onDialNumber = { phoneNumber ->
                        dialPhoneNumber(phoneNumber)
                    },
                    onExportBackupJson = { backupPayload ->
                        shareBackupText(backupPayload)
                    },
                    onPullFromCloud = { endpointUrl, orgId, onResult ->
                        pullFromCloudServer(endpointUrl, orgId) { pulledPayload ->
                            if (!pulledPayload.isNullOrBlank()) {
                                try {
                                    prefs.edit().putString("saved_state_snapshot", pulledPayload).apply()
                                } catch (_: Exception) {
                                }
                            }
                            onResult(pulledPayload)
                        }
                    },
                    selectedLetterheadUri = letterheadUri,
                    onPickLetterheadImage = { onPicked ->
                        pendingGalleryCallback = { pickedUri ->
                            letterheadUri = pickedUri
                            onPicked(pickedUri)
                        }
                        try {
                            galleryImagePicker.launch("image/*")
                        } catch (_: Exception) {
                            Toast.makeText(this, "Could not open gallery", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        } catch (_: Exception) {
            Toast.makeText(this, "App startup error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun printHtmlDocument(htmlContent: String, letterheadUri: String) {
        runOnUiThread {
            try {
                val finalHtml = if (letterheadUri.isNotBlank()) {
                    val imgTag = "<div style='text-align:center;margin-bottom:10px;'><img src='$letterheadUri' style='max-width:100%;max-height:130px;object-fit:contain;'/></div>"
                    htmlContent.replaceFirst("<body>", "<body>$imgTag")
                } else {
                    htmlContent
                }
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
                webView.loadDataWithBaseURL(null, finalHtml, "text/HTML", "UTF-8", null)
                activeWebView = webView
            } catch (_: Exception) {
            }
        }
    }

    private fun shareViaWhatsApp(mobile: String, message: String) {
        try {
            val cleanDigits = mobile.filter { it.isDigit() }
            val formattedPhone = when {
                cleanDigits.length == 10 -> "91$cleanDigits"
                cleanDigits.length > 10 -> cleanDigits
                else -> ""
            }
            val encodedText = URLEncoder.encode(message, "UTF-8")

            val waUri = if (formattedPhone.isNotEmpty()) {
                Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=$encodedText")
            } else {
                Uri.parse("https://api.whatsapp.com/send?text=$encodedText")
            }
            startActivity(Intent(Intent.ACTION_VIEW, waUri))
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                startActivity(Intent.createChooser(fallbackIntent, "Share Prescription / Bill"))
            } catch (_: Exception) {
            }
        }
    }

    private fun dialPhoneNumber(phoneNumber: String) {
        try {
            val cleanNumber = phoneNumber.trim()
            if (cleanNumber.isNotEmpty()) {
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
                startActivity(dialIntent)
            }
        } catch (_: Exception) {
        }
    }

    private fun shareBackupText(backupPayload: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "AyuMitra Pro Cloud Backup")
                putExtra(Intent.EXTRA_TEXT, backupPayload)
            }
            startActivity(Intent.createChooser(sendIntent, "Export Backup Snapshot"))
        } catch (_: Exception) {
        }
    }

    private fun pushToCloudServer(payload: String) {
        try {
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
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun pullFromCloudServer(endpointUrl: String, orgId: String, onComplete: (String?) -> Unit) {
        if (!endpointUrl.startsWith("http")) {
            runOnUiThread { onComplete(null) }
            return
        }
        thread {
            try {
                val sep = if (endpointUrl.contains("?")) "&" else "?"
                val encodedOrg = URLEncoder.encode(orgId, "UTF-8")
                val url = URL("$endpointUrl${sep}orgId=$encodedOrg")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("X-Org-Id", orgId)
                }
                val code = conn.responseCode
                val body = if (code in 200..299) {
                    BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                } else {
                    null
                }
                conn.disconnect()
                val extractedSnapshot = body?.let { raw ->
                    val idx = raw.indexOf("AYUPRO_")
                    if (idx >= 0) raw.substring(idx).trim().trim('"') else raw.trim().trim('"')
                }
                runOnUiThread { onComplete(extractedSnapshot) }
            } catch (_: Exception) {
                runOnUiThread { onComplete(null) }
            }
        }
    }
}

