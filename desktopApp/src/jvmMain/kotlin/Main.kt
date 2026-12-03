import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.ayumitra.pro.AyuMitraProApp
import java.awt.Desktop
import java.io.File
import java.net.URI
import java.net.URLEncoder

fun main() = application {
    val storageDir = File(System.getProperty("user.home"), ".ayumitra_pro")
    if (!storageDir.exists()) storageDir.mkdirs()
    val vaultFile = File(storageDir, "clinical_vault.dat")
    val initialVault = if (vaultFile.exists()) vaultFile.readText() else ""

    Window(onCloseRequest = ::exitApplication, title = "AyuMitra Pro — Clinical & Hospital OS") {
        AyuMitraProApp(
            initialSavedState = initialVault,
            onSavePersistentState = { newData ->
                try {
                    vaultFile.writeText(newData)
                } catch (_: Exception) {}
            },
            onPrintLetterheadHtml = { html ->
                try {
                    val tempFile = File.createTempFile("AyuMitra_Letterhead_", ".html")
                    tempFile.writeText(html)
                    Desktop.getDesktop().browse(tempFile.toURI())
                } catch (_: Exception) {}
            },
            onShareWhatsAppText = { mobile, message ->
                try {
                    val digits = mobile.filter { it.isDigit() }
                    val phone = if (digits.length == 10) "91$digits" else digits
                    val url = "https://api.whatsapp.com/send?phone=$phone&text=${URLEncoder.encode(message, "UTF-8")}"
                    Desktop.getDesktop().browse(URI(url))
                } catch (_: Exception) {}
            },
            onExportBackupJson = { backupData ->
                try {
                    val desktopDir = File(System.getProperty("user.home"), "Desktop")
                    val backupFile = File(desktopDir, "AyuMitraPro_Encrypted_Backup.txt")
                    backupFile.writeText(backupData)
                } catch (_: Exception) {}
            }
        )
    }
}
