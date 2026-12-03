package com.ayumitra.pro.android

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ayumitra.pro.AyuMitraProApp
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private var printWebView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("ayumitra_pro_vault", Context.MODE_PRIVATE)
        val savedVault = prefs.getString("vault_data", "") ?: ""

        setContent {
            AyuMitraProApp(
                initialSavedState = savedVault,
                onSavePersistentState = { newData ->
                    prefs.edit().putString("vault_data", newData).apply()
                },
                onPrintLetterheadHtml = { html ->
                    val webView = WebView(this)
                    printWebView = webView
                    webView.webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            val pm = getSystemService(Context.PRINT_SERVICE) as? PrintManager
                            if (pm != null && view != null) {
                                pm.print("AyuMitra_Pro_Letterhead", view.createPrintDocumentAdapter("AyuMitra_Rx"), PrintAttributes.Builder().build())
                            }
                        }
                    }
                    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
                },
                onShareWhatsAppText = { mobile, message ->
                    val digits = mobile.filter { it.isDigit() }
                    val phone = if (digits.length == 10) "91$digits" else digits
                    try {
                        if (phone.length >= 10) {
                            val url = "https://api.whatsapp.com/send?phone=$phone&text=${URLEncoder.encode(message, "UTF-8")}"
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } else {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, message)
                            }
                            startActivity(Intent.createChooser(intent, "Share Prescription"))
                        }
                    } catch (_: Exception) {}
                },
                onDialNumber = { phone ->
                    try {
                        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                    } catch (_: Exception) {}
                },
                onExportBackupJson = { backupData ->
                    try {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "AyuMitra Pro Encrypted Clinical Backup")
                            putExtra(Intent.EXTRA_TEXT, backupData)
                        }
                        startActivity(Intent.createChooser(intent, "Save Backup to Gmail / Google Drive"))
                    } catch (_: Exception) {}
                }
            )
        }
    }
}
