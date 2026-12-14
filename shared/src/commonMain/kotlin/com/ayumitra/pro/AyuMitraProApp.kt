package com.ayumitra.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ProMedicineItem(
    val name: String,
    val dose: String,
    val timing: String,
    val duration: String,
    val instruction: String
)

data class ProRxTemplate(
    val templateName: String,
    val defaultDiagnosis: String,
    val drugs: List<ProMedicineItem>
)

data class ProQueueToken(
    val tokenNo: Int,
    val patientName: String,
    val mobile: String,
    val ageSex: String,
    val visitType: String,
    val status: String,
    val bp: String = "120/80",
    val sugar: String = "98 mg/dL",
    val weight: String = "70 kg",
    val otherInfo: String = ""
)

data class ProHospitalBed(
    val bedId: String,
    val wardType: String,
    val dailyCharge: Int,
    val patientName: String,
    val daysAdmitted: Int,
    val isOccupied: Boolean
)

data class ProPharmacyStock(
    val drugName: String,
    val batchNo: String,
    val stockQty: Int,
    val mrp: Int
)

data class ProLabTestPrice(
    val testName: String,
    val price: Int,
    val reportTime: String
)

data class ProPatientEmrRecord(
    val id: String,
    val visitLabel: String,
    val patientName: String,
    val mobile: String,
    val ageSex: String,
    val bp: String,
    val sugar: String,
    val weight: String,
    val allergies: String,
    val specialtyNote: String,
    val chiefComplaints: String,
    val diagnosis: String,
    val advisedTests: String,
    val pathyaDiet: String,
    val medicines: List<ProMedicineItem>,
    val fee: Int,
    val followUpDays: String
)

data class ProConsultChatMsg(
    val sender: String,
    val text: String
)

data class ProBillingInvoice(
    val invoiceNo: String,
    val patientName: String,
    val mobile: String,
    val category: String,
    val amount: Int,
    val discount: Int,
    val splitInfo: String,
    val paymentMode: String,
    val isPaid: Boolean
)

data class ProBranchSchedule(
    val id: String,
    val branchName: String,
    val doctorName: String,
    val days: String,
    val timing: String,
    val avgMinsPerToken: Int,
    val active: Boolean
)

data class ProInsuranceClaim(
    val claimId: String,
    val patientName: String,
    val tpaProvider: String,
    val policyNo: String,
    val claimAmount: Int,
    val status: String
)

data class ProAuditShiftEntry(
    val id: String,
    val roleOrStaff: String,
    val actionOrShift: String,
    val timestampLabel: String
)

private fun t(lang: String, mr: String, hi: String, en: String): String = when (lang) {
    "mr" -> mr
    "hi" -> hi
    else -> en
}

private fun detectAllergyWarning(drugs: List<ProMedicineItem>, allergies: String): String {
    val names = drugs.map { it.name.lowercase() }
    val allg = allergies.lowercase()
    if (allg.contains("penicillin") && names.any { it.contains("amoxicillin") || it.contains("ampicillin") || it.contains("clavulanic") }) {
        return "ALLERGY ALERT: Patient has Penicillin Allergy! Avoid Amoxicillin/Clavulanic Acid."
    }
    if (allg.contains("nsaid") && names.any { it.contains("aceclofenac") || it.contains("ibuprofen") || it.contains("diclofenac") }) {
        return "ALLERGY ALERT: Patient has NSAID Allergy! Avoid Aceclofenac/Ibuprofen."
    }
    return ""
}

private fun suggestDiagnosisForComplaint(complaints: String): String {
    val c = complaints.lowercase()
    return when {
        c.contains("fever") || c.contains("cough") || c.contains("cold") || c.contains("ताप") || c.contains("खोकला") ->
            "[J06.9] Acute Viral Upper Respiratory Tract Infection"
        c.contains("acid") || c.contains("burn") || c.contains("gas") || c.contains("पित्त") || c.contains("जळजळ") ->
            "[K21.9] Urdhwaga Amlapitta / GERD"
        c.contains("joint") || c.contains("knee") || c.contains("pain") || c.contains("सांधे") ->
            "[M19.9] Sandhivata (Osteoarthritis)"
        c.contains("tooth") || c.contains("dental") || c.contains("दाता") ->
            "[K04.4] Acute Periapical Periodontitis"
        c.contains("sugar") || c.contains("thirst") || c.contains("मधुमेह") ->
            "[E11] Type 2 Diabetes Mellitus"
        c.contains("bp") || c.contains("hypertension") || c.contains("रक्तदाब") ->
            "[I10] Essential Hypertension"
        else -> ""
    }
}

private fun suggestTestsForComplaint(complaints: String): String {
    val c = complaints.lowercase()
    return when {
        c.contains("fever") || c.contains("cough") || c.contains("cold") || c.contains("ताप") || c.contains("खोकला") ->
            "CBC, CRP, Throat Swab"
        c.contains("acid") || c.contains("burn") || c.contains("gas") || c.contains("पित्त") || c.contains("जळजळ") ->
            "LFT, H. Pylori Test"
        c.contains("joint") || c.contains("knee") || c.contains("pain") || c.contains("सांधे") ->
            "Serum Uric Acid, Vitamin D3, X-Ray Joint"
        c.contains("tooth") || c.contains("dental") || c.contains("दाता") ->
            "IOPA Dental X-Ray / OPG"
        c.contains("sugar") || c.contains("thirst") || c.contains("मधुमेह") ->
            "Fasting/PP Blood Sugar, HbA1c, Urine Routine"
        c.contains("bp") || c.contains("hypertension") || c.contains("रक्तदाब") ->
            "ECG, Lipid Profile, KFT"
        else -> ""
    }
}

private fun suggestDietForComplaint(complaints: String): String {
    val c = complaints.lowercase()
    return when {
        c.contains("fever") || c.contains("cough") || c.contains("cold") || c.contains("ताप") || c.contains("खोकला") ->
            "कोमट पाणी पिणे, वाफ घेणे, थंड पदार्थ व आईस्क्रीम टाळणे."
        c.contains("acid") || c.contains("burn") || c.contains("gas") || c.contains("पित्त") || c.contains("जळजळ") ->
            "तिखट-तेलकट, आंबट पदार्थ व चहा-कॉफी टाळणे; वेळेवर सात्त्विक जेवण घेणे."
        c.contains("joint") || c.contains("knee") || c.contains("pain") || c.contains("सांधे") ->
            "गरम पाण्याने शेक घेणे, हलका व्यायाम करणे, वातूळ पदार्थ टाळणे."
        c.contains("tooth") || c.contains("dental") || c.contains("दाता") ->
            "कोमट मीठाच्या पाण्याने गुळण्या करणे, कडक व अतिथंड पदार्थ टाळणे."
        c.contains("sugar") || c.contains("thirst") || c.contains("मधुमेह") ->
            "साखर, गूळ, मैदा व गोड पदार्थ पूर्ण टाळणे; रोज ४० मिनिटे चालणे."
        c.contains("bp") || c.contains("hypertension") || c.contains("रक्तदाब") ->
            "आहारात मीठ कमी करणे, तळलेले पदार्थ टाळणे, नियमित प्राणायाम करणे."
        else -> ""
    }
}

@Composable
fun AyuMitraProApp(
    initialSavedState: String = "",
    onSavePersistentState: (String) -> Unit = {},
    onPrintLetterheadHtml: (String) -> Unit = {},
    onShareWhatsAppText: (String, String) -> Unit = { _, _ -> },
    onDialNumber: (String) -> Unit = {},
    onExportBackupJson: (String) -> Unit = {},
    onPullFromCloud: (String, String, (String?) -> Unit) -> Unit = { _, _, cb -> cb(null) },
    onPickLetterheadImage: ((String, String) -> Unit) -> Unit = { _ -> }
) {
    var lang by remember { mutableStateOf("mr") }
    var activePortal by remember { mutableStateOf("LOGIN") }
    var previousPortal by remember { mutableStateOf("LOGIN") }
    var isOwnerMode by remember { mutableStateOf(false) }
    var isFreeLaunchMode by remember { mutableStateOf(true) }
    var consentAccepted by remember { mutableStateOf(false) }
    var loginTab by remember { mutableStateOf(0) }

    var docRegistered by remember { mutableStateOf(false) }
    var savedDocId by remember { mutableStateOf("") }
    var savedDocPass by remember { mutableStateOf("") }

    var docName by remember { mutableStateOf("Dr. Vaibhav Halge") }
    var docSpecialty by remember { mutableStateOf("Ayurveda") }
    var docQualification by remember { mutableStateOf("BAMS / MD / MBBS") }
    var docRegNo by remember { mutableStateOf("REG-2026-IND") }
    var clinicName by remember { mutableStateOf("AyuMitra Advanced Multispeciality Clinic") }
    var clinicAddress by remember { mutableStateOf("Main Road, Nagpur, Maharashtra") }
    var clinicPhone by remember { mutableStateOf("9823000000") }
    var clinicTiming by remember { mutableStateOf("Morning: 10 AM - 2 PM | Evening: 6 PM - 9 PM") }
    var digitalSignatureText by remember { mutableStateOf("Dr. Vaibhav Halge (Digitally Signed)") }
    var upiPaymentId by remember { mutableStateOf("clinic@upi") }
    var teleConsultUrl by remember { mutableStateOf("https://meet.jit.si/AyuMitraClinicOPD") }
    var defaultConsultFee by remember { mutableStateOf("400") }
    var receptionPin by remember { mutableStateOf("1234") }

    var letterheadMode by remember { mutableStateOf("BUILTIN") }
    var customTopMarginMm by remember { mutableStateOf("65") }
    var customBottomMarginMm by remember { mutableStateOf("35") }
    var customClinicHeaderNote by remember { mutableStateOf("") }
    var galleryLetterheadLabel by remember { mutableStateOf("") }
    var galleryLetterheadDataUri by remember { mutableStateOf("") }

    var cloudEndpointUrl by remember { mutableStateOf("https://api.ayumitra.cloud/v1/sync") }
    var cloudOrgId by remember { mutableStateOf("ORG-NAGPUR-01") }
    var autoCloudSync by remember { mutableStateOf(true) }
    var lastCloudSyncLabel by remember { mutableStateOf("Not synced yet") }

    val branchSchedules = remember {
        mutableStateListOf(
            ProBranchSchedule("BR-1", "Nagpur Main Branch", "Dr. Vaibhav Halge", "Mon - Sat", "10 AM - 2 PM, 6 PM - 9 PM", 12, true),
            ProBranchSchedule("BR-2", "Pune Branch", "Dr. Ananya Deshpande", "Mon - Fri", "11 AM - 7 PM", 15, true)
        )
    }

    val insuranceClaims = remember {
        mutableStateListOf(
            ProInsuranceClaim("CLM-901", "Rahul Deshmukh", "Star Health TPA", "POL-778899", 15000, "Pre-Auth Approved")
        )
    }

    val auditShiftEntries = remember {
        mutableStateListOf(
            ProAuditShiftEntry("AUD-1", "Owner (976350)", "Clinic OS initialized", "Shift A"),
            ProAuditShiftEntry("AUD-2", "Reception Desk", "Morning Shift (09:00 AM - 02:00 PM)", "Active")
        )
    }

    val pendingSyncQueue = remember { mutableStateListOf<String>() }

    val consultMessages = remember {
        mutableStateListOf(
            ProConsultChatMsg("Doctor", "क्लिनिक / स्टाफ कन्सल्ट नोट्स व सूचना इथे नोंदवा.")
        )
    }

    val billingInvoices = remember {
        mutableStateListOf(
            ProBillingInvoice("INV-1001", "Rahul Deshmukh", "9823001100", "OPD Consult", 400, 0, "UPI Full", "UPI", true),
            ProBillingInvoice("INV-1002", "Sneha Kulkarni", "9823002200", "Lab / Diagnostics", 850, 50, "UPI 500 + Cash 300", "Split (UPI+Cash)", false)
        )
    }

    val templates = remember {
        mutableStateListOf(
            ProRxTemplate(
                templateName = "Viral Fever / URI",
                defaultDiagnosis = "[J06.9] Acute Viral Upper Respiratory Tract Infection",
                drugs = listOf(
                    ProMedicineItem("Tab. Paracetamol 650mg", "1 Tab", "1-1-1 (SOS)", "3 Days", "After Food"),
                    ProMedicineItem("Tab. Cetirizine 10mg", "1 Tab", "0-0-1", "5 Days", "At Bedtime"),
                    ProMedicineItem("Cap. Pantoprazole 40mg", "1 Cap", "1-0-0", "5 Days", "Empty Stomach")
                )
            ),
            ProRxTemplate(
                templateName = "Amlapitta / Acidity",
                defaultDiagnosis = "[K21.9] Urdhwaga Amlapitta / GERD",
                drugs = listOf(
                    ProMedicineItem("Avipattikar Churna", "1 Tsp (5g)", "1-0-1", "7 Days", "Before Food with Water"),
                    ProMedicineItem("Sutshekhar Ras", "1 Tab", "1-0-1", "7 Days", "After Food")
                )
            ),
            ProRxTemplate(
                templateName = "Dental Pain / Care",
                defaultDiagnosis = "[K04.4] Acute Periapical Periodontitis",
                drugs = listOf(
                    ProMedicineItem("Tab. Amoxicillin 500mg + Clavulanic Acid", "1 Tab", "1-0-1", "5 Days", "After Food"),
                    ProMedicineItem("Tab. Aceclofenac 100mg + Paracetamol", "1 Tab", "1-0-1", "3 Days", "After Food")
                )
            ),
            ProRxTemplate(
                templateName = "Allergic Rhinitis",
                defaultDiagnosis = "[J30.9] Allergic Rhinitis",
                drugs = listOf(
                    ProMedicineItem("Allium Cepa 30C", "4 Globules", "1-1-1", "7 Days", "15 min before food"),
                    ProMedicineItem("Arsenicum Album 200C", "4 Globules", "1-0-0", "5 Days", "Morning")
                )
            )
        )
    }

    val opdQueue = remember {
        mutableStateListOf(
            ProQueueToken(1, "Rahul Deshmukh", "9823001100", "32y / M", "New Visit", "In Cabin", "120/80", "98 mg/dL", "70 kg", "Fever 2 days"),
            ProQueueToken(2, "Sneha Kulkarni", "9823002200", "28y / F", "Follow-up", "Waiting", "118/76", "94 mg/dL", "58 kg", "Acidity")
        )
    }

    val hospitalBeds = remember {
        mutableStateListOf(
            ProHospitalBed("GEN-01", "General Ward", 1200, "Suresh Patil", 2, true),
            ProHospitalBed("GEN-02", "General Ward", 1200, "", 1, false),
            ProHospitalBed("DLX-01", "Deluxe Room", 2800, "", 1, false),
            ProHospitalBed("ICU-01", "ICU / Critical Care", 5500, "Anand Joshi", 3, true)
        )
    }

    val pharmacyStock = remember {
        mutableStateListOf(
            ProPharmacyStock("Tab. Paracetamol 650mg", "B-204", 140, 32),
            ProPharmacyStock("Tab. Amoxicillin 500mg + Clavulanic Acid", "B-118", 8, 185),
            ProPharmacyStock("Avipattikar Churna (100g)", "AY-09", 24, 110),
            ProPharmacyStock("Arsenicum Album 200C", "HM-44", 6, 95)
        )
    }

    val emrRecords = remember { mutableStateListOf<ProPatientEmrRecord>() }
    val ownerSavedRecords = remember { mutableStateListOf<ProPatientEmrRecord>() }

    var activeCheckedPatientName by remember { mutableStateOf("") }
    var activeCheckedTokenNo by remember { mutableStateOf(0) }
    var activeCheckedBp by remember { mutableStateOf("120/80") }
    var activeCheckedSugar by remember { mutableStateOf("98 mg/dL") }
    var activeCheckedWeight by remember { mutableStateOf("70 kg") }
    var activeCheckedMobile by remember { mutableStateOf("") }
    var activeCheckedAgeSex by remember { mutableStateOf("") }
    var activeCheckedOtherInfo by remember { mutableStateOf("") }
    var triggerLoadIntoDoctorRx by remember { mutableStateOf(0) }

    fun recordAudit(actor: String, summary: String) {
        auditShiftEntries.add(0, ProAuditShiftEntry("AUD-${auditShiftEntries.size + 1}", actor, summary, "Live"))
    }

    fun serializeBackup(): String {
        val header = listOf(
            lang,
            isFreeLaunchMode.toString(),
            consentAccepted.toString(),
            docRegistered.toString(),
            savedDocId,
            savedDocPass,
            docName,
            docSpecialty,
            docQualification,
            docRegNo,
            clinicName,
            clinicAddress,
            clinicPhone,
            clinicTiming,
            digitalSignatureText,
            upiPaymentId,
            defaultConsultFee,
            receptionPin,
            letterheadMode,
            customTopMarginMm,
            customBottomMarginMm,
            customClinicHeaderNote,
            teleConsultUrl,
            cloudEndpointUrl,
            cloudOrgId,
            autoCloudSync.toString(),
            lastCloudSyncLabel
        ).joinToString("||")
        val allSaved = (emrRecords + ownerSavedRecords).distinctBy { it.id }
        val rows = allSaved.joinToString(";;") { r ->
            val meds = r.medicines.joinToString("~") { m -> "${m.name}^${m.dose}^${m.timing}^${m.duration}^${m.instruction}" }
            listOf(
                r.id, r.visitLabel, r.patientName, r.mobile, r.ageSex, r.bp, r.sugar,
                r.weight, r.allergies, r.specialtyNote, r.chiefComplaints, r.diagnosis,
                r.advisedTests, r.pathyaDiet, meds, r.fee.toString(), r.followUpDays
            ).joinToString("|")
        }
        return "AYUPRO_CLOUD_V1##$header##$rows"
    }

    fun restoreFromBackup(raw: String): Boolean {
        val markerIdx = raw.indexOf("AYUPRO_")
        val cleanedRaw = if (markerIdx >= 0) {
            val sub = raw.substring(markerIdx)
            val quoteEnd = sub.indexOf('"')
            if (quoteEnd > 0) sub.substring(0, quoteEnd) else sub.trim()
        } else {
            raw.trim()
        }
        if (!cleanedRaw.startsWith("AYUPRO_CLOUD_V1##") && !cleanedRaw.startsWith("AYUPRO_EMR_V1##") && !cleanedRaw.startsWith("AYUPRO_PAT_V1##")) return false
        return try {
            val parts = cleanedRaw.split("##")
            val p = parts[1].split("||")
            if (p.size >= 22) {
                lang = p[0]
                isFreeLaunchMode = p[1].toBooleanStrictOrNull() ?: true
                consentAccepted = p[2].toBooleanStrictOrNull() ?: false
                docRegistered = p[3].toBooleanStrictOrNull() ?: false
                savedDocId = p[4]
                savedDocPass = p[5]
                docName = p[6]
                docSpecialty = p[7]
                docQualification = p[8]
                docRegNo = p[9]
                clinicName = p[10]
                clinicAddress = p[11]
                clinicPhone = p[12]
                clinicTiming = p[13]
                digitalSignatureText = p[14]
                upiPaymentId = p[15]
                defaultConsultFee = p[16]
                receptionPin = p[17]
                letterheadMode = p[18]
                customTopMarginMm = p[19]
                customBottomMarginMm = p[20]
                customClinicHeaderNote = p[21]
                if (p.size >= 23 && p[22].isNotBlank()) teleConsultUrl = p[22]
                if (p.size >= 27) {
                    if (p[23].isNotBlank()) cloudEndpointUrl = p[23]
                    if (p[24].isNotBlank()) cloudOrgId = p[24]
                    autoCloudSync = p[25].toBooleanStrictOrNull() ?: true
                    if (p[26].isNotBlank()) lastCloudSyncLabel = p[26]
                }
            }
            if (parts.size > 2 && parts[2].isNotBlank()) {
                emrRecords.clear()
                ownerSavedRecords.clear()
                parts[2].split(";;").forEach { row ->
                    val f = row.split("|")
                    if (f.size >= 16) {
                        val hasWtField = f.size >= 17
                        val wtVal = if (hasWtField) f[7] else "70 kg"
                        val allgIdx = if (hasWtField) 8 else 7
                        val medsIdx = if (hasWtField) 14 else 13
                        val feeIdx = if (hasWtField) 15 else 14
                        val fuIdx = if (hasWtField) 16 else 15
                        val meds = if (f[medsIdx].isBlank()) emptyList() else f[medsIdx].split("~").map { m ->
                            val mp = m.split("^")
                            ProMedicineItem(mp.getOrElse(0) { "" }, mp.getOrElse(1) { "" }, mp.getOrElse(2) { "" }, mp.getOrElse(3) { "" }, mp.getOrElse(4) { "" })
                        }
                        val rec = ProPatientEmrRecord(
                            id = f[0], visitLabel = f[1], patientName = f[2], mobile = f[3], ageSex = f[4],
                            bp = f[5], sugar = f[6], weight = wtVal, allergies = f.getOrElse(allgIdx) { "None" },
                            specialtyNote = f.getOrElse(allgIdx + 1) { "" }, chiefComplaints = f.getOrElse(allgIdx + 2) { "" },
                            diagnosis = f.getOrElse(allgIdx + 3) { "" }, advisedTests = f.getOrElse(allgIdx + 4) { "" },
                            pathyaDiet = f.getOrElse(allgIdx + 5) { "" }, medicines = meds,
                            fee = f.getOrElse(feeIdx) { "400" }.toIntOrNull() ?: 400, followUpDays = f.getOrElse(fuIdx) { "5 Days" }
                        )
                        emrRecords.add(rec)
                        ownerSavedRecords.add(rec)
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun saveState() {
        val snapshot = serializeBackup()
        onSavePersistentState(snapshot)
        if (autoCloudSync) {
            lastCloudSyncLabel = "Live Synced ($cloudOrgId • ${ownerSavedRecords.size} Saved)"
        } else {
            pendingSyncQueue.add(snapshot)
            lastCloudSyncLabel = "Pending Offline (${pendingSyncQueue.size})"
        }
    }

    LaunchedEffect(initialSavedState) {
        if (initialSavedState.isNotBlank()) {
            restoreFromBackup(initialSavedState)
        }
    }

    fun buildIpdDischargeHtml(bed: ProHospitalBed): String {
        val bedTotal = bed.dailyCharge * bed.daysAdmitted
        return """
            <html><body style='font-family:sans-serif;padding:28px;'>
            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;'>
              <h2 style='color:#0D5C46;margin:0;'>$clinicName - IPD DISCHARGE SUMMARY</h2>
              <p style='margin:2px 0;font-size:13px;'><b>Consultant:</b> $docName ($docQualification) | Reg: $docRegNo</p>
              <p style='margin:2px 0;font-size:12px;'>$clinicAddress | Ph: $clinicPhone</p>
            </div>
            <div style='background:#F1F8E9;padding:12px;margin:14px 0;border-radius:6px;font-size:13px;'>
              <b>Patient Name:</b> ${bed.patientName}<br/>
              <b>Ward / Bed ID:</b> ${bed.wardType} (${bed.bedId})<br/>
              <b>Duration of Stay:</b> ${bed.daysAdmitted} Days @ Rs. ${bed.dailyCharge}/day<br/>
              <b>Condition at Discharge:</b> Stable & Improved
            </div>
            <div style='border:1px solid #ccc;padding:12px;border-radius:6px;font-size:14px;'>
              <b>IPD Final Bill:</b> Rs. $bedTotal
            </div>
            <p style='margin-top:36px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b></p>
            </body></html>
        """.trimIndent()
    }

    fun buildCertificateHtml(certTitle: String, certBody: String): String {
        return """
            <html><body style='font-family:sans-serif;padding:30px;'>
            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;'>
              <h2 style='color:#0D5C46;margin:0;'>$docName ($docQualification)</h2>
              <p style='margin:2px 0;font-size:13px;'><b>Reg. No:</b> $docRegNo | <b>$clinicName</b>, $clinicAddress | Ph: $clinicPhone</p>
            </div>
            <h2 style='text-align:center;text-decoration:underline;margin-top:24px;color:#0D5C46;'>$certTitle</h2>
            <p style='font-size:15px;line-height:1.8;margin-top:20px;'>$certBody</p>
            <p style='margin-top:50px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b><br/>Reg. No: $docRegNo</p>
            </body></html>
        """.trimIndent()
    }

    fun buildInvoiceHtml(inv: ProBillingInvoice): String {
        val netPayable = (inv.amount - inv.discount).coerceAtLeast(0)
        return """
            <html><body style='font-family:sans-serif;padding:28px;'>
            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;'>
              <h2 style='color:#0D5C46;margin:0;'>$clinicName - TAX / SERVICE INVOICE</h2>
              <p style='margin:2px 0;font-size:12px;'><b>Doctor:</b> $docName ($docQualification) | Reg: $docRegNo | Ph: $clinicPhone</p>
              <p style='margin:2px 0;font-size:12px;'>$clinicAddress | UPI: $upiPaymentId</p>
            </div>
            <div style='background:#F1F8E9;padding:12px;margin:14px 0;border-radius:6px;font-size:13px;'>
              <b>Invoice No:</b> ${inv.invoiceNo}<br/>
              <b>Patient Name:</b> ${inv.patientName} | <b>Mobile:</b> ${inv.mobile}<br/>
              <b>Service Category:</b> ${inv.category}<br/>
              <b>Gross Amount:</b> Rs. ${inv.amount} | <b>Discount:</b> Rs. ${inv.discount}<br/>
              <b>Payment Mode:</b> ${inv.paymentMode} (${inv.splitInfo}) | <b>Status:</b> ${if (inv.isPaid) "PAID" else "PENDING"}
            </div>
            <div style='border:1px solid #0D5C46;padding:12px;border-radius:6px;font-size:16px;'>
              <b>Net Payable Amount:</b> Rs. $netPayable
            </div>
            <p style='margin-top:32px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b></p>
            </body></html>
        """.trimIndent()
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF0D5C46),
            secondary = Color(0xFF1565C0),
            background = Color(0xFFF6F9F8)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (activePortal) {
                "CLINIC_OPS_SUITE" -> {
                    var opsTab by remember { mutableStateOf(0) }
                    var brName by remember { mutableStateOf("") }
                    var brDoc by remember { mutableStateOf(docName) }
                    var brDays by remember { mutableStateOf("Mon - Sat") }
                    var brTiming by remember { mutableStateOf("10 AM - 6 PM") }
                    var brMins by remember { mutableStateOf("12") }
                    var opsBanner by remember { mutableStateOf("") }

                    var clmPatient by remember { mutableStateOf(activeCheckedPatientName.ifBlank { "Patient" }) }
                    var clmTpa by remember { mutableStateOf("Cashless TPA") }
                    var clmPolicy by remember { mutableStateOf("") }
                    var clmAmtText by remember { mutableStateOf("10000") }

                    var shiftActor by remember { mutableStateOf("Reception Desk") }
                    var shiftText by remember { mutableStateOf("Evening Shift (04:00 PM - 09:30 PM)") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Schedules, TPA & Audit", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                TextButton(onClick = { activePortal = previousPortal }) { Text("<- Back") }
                            }
                            ScrollableTabRow(selectedTabIndex = opsTab, edgePadding = 0.dp) {
                                Tab(selected = opsTab == 0, onClick = { opsTab = 0; opsBanner = "" }, text = { Text("Schedules", fontSize = 11.sp) })
                                Tab(selected = opsTab == 1, onClick = { opsTab = 1; opsBanner = "" }, text = { Text("TPA / Claims", fontSize = 11.sp) })
                                Tab(selected = opsTab == 2, onClick = { opsTab = 2; opsBanner = "" }, text = { Text("Audit & Shifts", fontSize = 11.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (opsBanner.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(opsBanner, modifier = Modifier.padding(12.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        when (opsTab) {
                            0 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Branch Schedule & Wait Time:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            OutlinedTextField(value = brName, onValueChange = { brName = it }, label = { Text("Branch Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = brDoc, onValueChange = { brDoc = it }, label = { Text("Doctor Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = brDays, onValueChange = { brDays = it }, label = { Text("Days") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = brMins, onValueChange = { brMins = it.filter { ch -> ch.isDigit() } }, label = { Text("Mins/Token") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            OutlinedTextField(value = brTiming, onValueChange = { brTiming = it }, label = { Text("Timing") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (brName.isNotBlank()) {
                                                        val m = (brMins.toIntOrNull() ?: 12).coerceAtLeast(1)
                                                        branchSchedules.add(0, ProBranchSchedule("BR-${branchSchedules.size + 1}", brName.trim(), brDoc.trim(), brDays.trim(), brTiming.trim(), m, true))
                                                        recordAudit(docName, "Added schedule for ${brName.trim()}")
                                                        saveState()
                                                        brName = ""
                                                        opsBanner = "Branch schedule added!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Branch Schedule") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                itemsIndexed(branchSchedules) { idx, sch ->
                                    val waitCount = opdQueue.count { it.status == "Waiting" }
                                    val estWait = waitCount * sch.avgMinsPerToken
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${sch.branchName} • ${sch.doctorName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("${sch.days} | ${sch.timing}", fontSize = 11.sp)
                                                Text("Est. Wait: ~$estWait mins ($waitCount waiting @ ${sch.avgMinsPerToken}m)", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                            }
                                            Switch(checked = sch.active, onCheckedChange = { branchSchedules[idx] = sch.copy(active = it); saveState() })
                                        }
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Insurance / TPA Claim Readiness:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            OutlinedTextField(value = clmPatient, onValueChange = { clmPatient = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = clmTpa, onValueChange = { clmTpa = it }, label = { Text("Insurer / TPA Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = clmPolicy, onValueChange = { clmPolicy = it }, label = { Text("Policy No.") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = clmAmtText, onValueChange = { clmAmtText = it.filter { ch -> ch.isDigit() } }, label = { Text("Est. Amt (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            Button(
                                                onClick = {
                                                    val amt = clmAmtText.toIntOrNull() ?: 0
                                                    if (clmPatient.isNotBlank() && amt > 0) {
                                                        insuranceClaims.add(0, ProInsuranceClaim("CLM-${insuranceClaims.size + 901}", clmPatient.trim(), clmTpa.trim(), clmPolicy.trim().ifBlank { "N/A" }, amt, "Submitted for Pre-Auth"))
                                                        recordAudit(docName, "Created TPA claim for ${clmPatient.trim()}")
                                                        saveState()
                                                        clmPolicy = ""
                                                        opsBanner = "Insurance / TPA claim entry created!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add TPA Claim") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                itemsIndexed(insuranceClaims) { idx, ic ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${ic.claimId} • ${ic.patientName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("${ic.tpaProvider} | Policy: ${ic.policyNo} | Rs. ${ic.claimAmount}", fontSize = 11.sp)
                                                Text("Status: ${ic.status}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                            }
                                            OutlinedButton(onClick = {
                                                insuranceClaims[idx] = ic.copy(status = "Approved / Settled")
                                                recordAudit(docName, "Approved claim ${ic.claimId}")
                                                saveState()
                                            }) { Text("Approve", fontSize = 10.sp) }
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Staff Shift & Audit Trail:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                            OutlinedTextField(value = shiftActor, onValueChange = { shiftActor = it }, label = { Text("Staff / Role") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = shiftText, onValueChange = { shiftText = it }, label = { Text("Shift or Audit Note") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (shiftText.isNotBlank()) {
                                                        recordAudit(shiftActor.trim().ifBlank { "Staff" }, shiftText.trim())
                                                        saveState()
                                                        opsBanner = "Shift / Audit entry logged!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Log Shift / Audit Entry") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(auditShiftEntries) { ae ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${ae.roleOrStaff} (${ae.timestampLabel})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                            Text(ae.actionOrShift, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "CLOUD_SYNC" -> {
                    var syncBanner by remember { mutableStateOf("") }
                    var remotePayloadInput by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Live Cloud Backend & Sync", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = previousPortal }) { Text("<- Back") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Cloud Status: $lastCloudSyncLabel", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                    Text("Org ID: $cloudOrgId | Doctor Rx: ${emrRecords.size} | Owner Saved: ${ownerSavedRecords.size}", fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Auto-Sync on Save", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Switch(checked = autoCloudSync, onCheckedChange = { autoCloudSync = it; saveState() })
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Cloud Endpoint Configuration:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                    OutlinedTextField(value = cloudEndpointUrl, onValueChange = { cloudEndpointUrl = it }, label = { Text("Cloud / API Endpoint URL") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    OutlinedTextField(value = cloudOrgId, onValueChange = { cloudOrgId = it }, label = { Text("Clinic / Hospital Org ID") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                                        Button(
                                            onClick = {
                                                val bundle = serializeBackup()
                                                onSavePersistentState(bundle)
                                                onExportBackupJson(bundle)
                                                pendingSyncQueue.clear()
                                                lastCloudSyncLabel = "Synced with $cloudOrgId"
                                                syncBanner = "Cloud sync package pushed!"
                                            },
                                            modifier = Modifier.weight(1f).height(46.dp)
                                        ) { Text("Sync Now", fontSize = 12.sp) }
                                        OutlinedButton(
                                            onClick = {
                                                onPullFromCloud(cloudEndpointUrl.trim(), cloudOrgId.trim()) { pulled ->
                                                    if (!pulled.isNullOrBlank() && restoreFromBackup(pulled.trim())) {
                                                        lastCloudSyncLabel = "Pulled from Cloud ($cloudOrgId)"
                                                        syncBanner = "Live cloud data pulled & applied!"
                                                    } else {
                                                        syncBanner = "No remote payload or pull not configured yet."
                                                    }
                                                }
                                            },
                                            modifier = Modifier.weight(1f).height(46.dp)
                                        ) { Text("Pull Cloud", fontSize = 12.sp) }
                                    }
                                    if (syncBanner.isNotEmpty()) {
                                        Text(syncBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Manual Snapshot Export / Restore:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                    OutlinedButton(
                                        onClick = {
                                            onExportBackupJson(serializeBackup())
                                            syncBanner = "Cloud snapshot exported!"
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    ) { Text("Export Snapshot") }
                                    OutlinedTextField(value = remotePayloadInput, onValueChange = { remotePayloadInput = it }, label = { Text("Paste Cloud / Backup Snapshot") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    OutlinedButton(
                                        onClick = {
                                            if (restoreFromBackup(remotePayloadInput.trim())) {
                                                remotePayloadInput = ""
                                                lastCloudSyncLabel = "Restored from Snapshot"
                                                syncBanner = "Snapshot applied successfully!"
                                            } else {
                                                syncBanner = "Invalid snapshot format."
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("Apply Snapshot") }
                                }
                            }
                        }
                    }
                }

                "BILLING_ANALYTICS" -> {
                    var billPatName by remember { mutableStateOf("") }
                    var billMobile by remember { mutableStateOf("") }
                    var billCategory by remember { mutableStateOf("OPD Consult") }
                    var billAmountText by remember { mutableStateOf(defaultConsultFee) }
                    var billDiscountText by remember { mutableStateOf("0") }
                    var billSplitText by remember { mutableStateOf("") }
                    var billMode by remember { mutableStateOf("UPI") }
                    var billBanner by remember { mutableStateOf("") }

                    val paidTotal = billingInvoices.filter { it.isPaid }.sumOf { (it.amount - it.discount).coerceAtLeast(0) }
                    val pendingTotal = billingInvoices.filter { !it.isPaid }.sumOf { (it.amount - it.discount).coerceAtLeast(0) }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Billing & Revenue Analytics", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = previousPortal }) { Text("<- Back") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("COLLECTED (PAID)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                        Text("Rs. $paidTotal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                    }
                                }
                                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("PENDING DUES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF6C00))
                                        Text("Rs. $pendingTotal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF6C00))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Generate New Invoice (UPI ID: $upiPaymentId):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                    OutlinedTextField(value = billPatName, onValueChange = { billPatName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(value = billMobile, onValueChange = { billMobile = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = billAmountText, onValueChange = { billAmountText = it.filter { ch -> ch.isDigit() } }, label = { Text("Gross (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(value = billDiscountText, onValueChange = { billDiscountText = it.filter { ch -> ch.isDigit() } }, label = { Text("Discount (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = billSplitText, onValueChange = { billSplitText = it }, label = { Text("Split Note") }, modifier = Modifier.weight(2f), singleLine = true)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        listOf("OPD Consult", "IPD Ward", "Lab / Rx").forEach { cat ->
                                            FilterChip(selected = billCategory == cat, onClick = { billCategory = cat }, label = { Text(cat, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        listOf("UPI", "Cash", "Split (UPI+Cash)").forEach { mode ->
                                            FilterChip(selected = billMode == mode, onClick = { billMode = mode }, label = { Text(mode, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            val amt = billAmountText.toIntOrNull() ?: 0
                                            val disc = (billDiscountText.toIntOrNull() ?: 0).coerceAtMost(amt)
                                            if (billPatName.isNotBlank() && amt > 0) {
                                                val inv = ProBillingInvoice(
                                                    invoiceNo = "INV-${billingInvoices.size + 1001}",
                                                    patientName = billPatName.trim(),
                                                    mobile = billMobile.trim(),
                                                    category = billCategory,
                                                    amount = amt,
                                                    discount = disc,
                                                    splitInfo = billSplitText.trim().ifBlank { "$billMode Settlement" },
                                                    paymentMode = billMode,
                                                    isPaid = true
                                                )
                                                billingInvoices.add(0, inv)
                                                saveState()
                                                billPatName = ""; billMobile = ""; billDiscountText = "0"; billSplitText = ""
                                                val net = (amt - disc).coerceAtLeast(0)
                                                billBanner = "Created ${inv.invoiceNo}: Net Rs. $net"
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("+ Create Invoice") }
                                    if (billBanner.isNotEmpty()) {
                                        Text(billBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Invoices (${billingInvoices.size}):", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        itemsIndexed(billingInvoices) { idx, inv ->
                            val net = (inv.amount - inv.discount).coerceAtLeast(0)
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${inv.invoiceNo} • ${inv.patientName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                        Text("Net Rs. $net", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("${inv.category} | Gross Rs. ${inv.amount} (Disc Rs. ${inv.discount}) | ${inv.splitInfo}", fontSize = 11.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        if (!inv.isPaid) {
                                            Button(onClick = { billingInvoices[idx] = inv.copy(isPaid = true); saveState() }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                                Text("Mark Paid", fontSize = 11.sp)
                                            }
                                        }
                                        OutlinedButton(onClick = { onPrintLetterheadHtml(buildInvoiceHtml(inv)) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                            Text("Print Bill", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onShareWhatsAppText(inv.mobile, "Invoice ${inv.invoiceNo} from $clinicName: ${inv.patientName}, Net Rs. $net (${inv.splitInfo}). UPI: $upiPaymentId")
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) { Text("WhatsApp", fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }

                "TELECONSULT" -> {
                    var callActive by remember { mutableStateOf(true) }
                    var micOn by remember { mutableStateOf(true) }
                    var camOn by remember { mutableStateOf(true) }
                    var chatInput by remember { mutableStateOf("") }
                    var consultNotes by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Doctor Teleconsult & Staff Chat", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = previousPortal }) { Text("<- Back") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = if (callActive) Color(0xFF0D5C46) else Color(0xFF37474F)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(if (callActive) "LIVE TELECONSULT ACTIVE" else "CALL PAUSED", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("$docName • ${activeCheckedPatientName.ifBlank { "OPD Room" }}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
                                    Text("Mic: ${if (micOn) "ON" else "MUTED"} | Camera: ${if (camOn) "ON" else "OFF"}", color = Color(0xFFE0F2F1), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 10.dp)) {
                                        OutlinedButton(onClick = { micOn = !micOn }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                                            Text(if (micOn) "Mute" else "Unmute", fontSize = 11.sp, color = Color.White)
                                        }
                                        OutlinedButton(onClick = { camOn = !camOn }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                                            Text(if (camOn) "Cam Off" else "Cam On", fontSize = 11.sp, color = Color.White)
                                        }
                                        Button(onClick = { callActive = !callActive }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                                            Text(if (callActive) "End" else "Rejoin", fontSize = 11.sp)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onShareWhatsAppText(activeCheckedMobile.ifBlank { clinicPhone }, "Video Consultation Link from $clinicName ($docName): $teleConsultUrl") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("Share Video Link on WhatsApp", fontSize = 11.sp, color = Color.White) }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(value = consultNotes, onValueChange = { consultNotes = it }, label = { Text("Consultation Notes / Vitals Summary") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                OutlinedTextField(value = chatInput, onValueChange = { chatInput = it }, label = { Text("Type note/message...") }, modifier = Modifier.weight(1f), singleLine = true)
                                Button(
                                    onClick = {
                                        if (chatInput.isNotBlank()) {
                                            consultMessages.add(ProConsultChatMsg("Doctor", chatInput.trim()))
                                            chatInput = ""
                                        }
                                    },
                                    modifier = Modifier.height(54.dp)
                                ) { Text("Send", fontSize = 12.sp) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        items(consultMessages) { m ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(m.sender, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(m.text, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                "PHARMACY_IPD" -> {
                    var newDrugName by remember { mutableStateOf("") }
                    var newDrugQty by remember { mutableStateOf("") }
                    var newDrugMrp by remember { mutableStateOf("") }
                    var admitName by remember { mutableStateOf("") }
                    var admitDays by remember { mutableStateOf("2") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Pharmacy & IPD Ward", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "DOCTOR" }) { Text("<- Back") }
                            }
                            Text("Pharmacy Stock & Low-Stock Alert:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = newDrugName, onValueChange = { newDrugName = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = newDrugQty, onValueChange = { newDrugQty = it.filter { c -> c.isDigit() } }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = newDrugMrp, onValueChange = { newDrugMrp = it.filter { c -> c.isDigit() } }, label = { Text("MRP (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Button(
                                onClick = {
                                    val q = newDrugQty.toIntOrNull() ?: 0
                                    val m = newDrugMrp.toIntOrNull() ?: 0
                                    if (newDrugName.isNotBlank() && q > 0) {
                                        pharmacyStock.add(0, ProPharmacyStock(newDrugName.trim(), "NEW-26", q, m))
                                        saveState()
                                        newDrugName = ""; newDrugQty = ""; newDrugMrp = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) { Text("+ Add Medicine to Stock") }
                        }

                        itemsIndexed(pharmacyStock) { idx, item ->
                            val low = item.stockQty <= 10
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                colors = CardDefaults.cardColors(containerColor = if (low) Color(0xFFFFEBEE) else Color.White)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.drugName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            "Stock: ${item.stockQty} | MRP: Rs. ${item.mrp} ${if (low) "LOW STOCK!" else ""}",
                                            fontSize = 11.sp,
                                            color = if (low) MaterialTheme.colorScheme.error else Color.DarkGray,
                                            fontWeight = if (low) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    OutlinedButton(onClick = { pharmacyStock[idx] = item.copy(stockQty = item.stockQty + 20); saveState() }) {
                                        Text("+20", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("IPD Ward Beds & Discharge:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                OutlinedTextField(value = admitName, onValueChange = { admitName = it }, label = { Text("Patient Name") }, modifier = Modifier.weight(2f), singleLine = true)
                                OutlinedTextField(value = admitDays, onValueChange = { admitDays = it.filter { c -> c.isDigit() } }, label = { Text("Days") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        itemsIndexed(hospitalBeds) { idx, bed ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                colors = CardDefaults.cardColors(containerColor = if (bed.isOccupied) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${bed.bedId} - ${bed.wardType} (Rs. ${bed.dailyCharge}/d)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(
                                            if (bed.isOccupied) "Patient: ${bed.patientName} (${bed.daysAdmitted}d = Rs. ${bed.dailyCharge * bed.daysAdmitted})"
                                            else "AVAILABLE",
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (bed.isOccupied) {
                                        OutlinedButton(onClick = {
                                            onPrintLetterheadHtml(buildIpdDischargeHtml(bed))
                                            recordAudit(docName, "Discharged IPD ${bed.patientName} (${bed.bedId})")
                                            hospitalBeds[idx] = bed.copy(patientName = "", daysAdmitted = 1, isOccupied = false)
                                            saveState()
                                        }) { Text("Discharge", fontSize = 10.sp) }
                                    } else {
                                        Button(onClick = {
                                            val pt = admitName.ifBlank { "Admitted Patient" }
                                            val d = admitDays.toIntOrNull() ?: 1
                                            hospitalBeds[idx] = bed.copy(patientName = pt, daysAdmitted = d, isOccupied = true)
                                            recordAudit("Reception", "Admitted $pt to ${bed.bedId}")
                                            admitName = ""
                                            saveState()
                                        }) { Text("Admit", fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }

                "TV_DISPLAY" -> {
                    val totalCount = opdQueue.size
                    val doneCount = opdQueue.count { it.status == "Done" }
                    val currentToken = opdQueue.firstOrNull { it.status == "In Cabin" } ?: opdQueue.firstOrNull { it.status == "Waiting" }
                    val waitingList = opdQueue.filter { it.status == "Waiting" && it != currentToken }
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("SMART WAITING ROOM TV", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = "RECEPTION" }) { Text("<- Desk") }
                            }
                            Text(clinicName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Doctor: $docName • Total: $totalCount | Done: $doneCount | Waiting: ${waitingList.size}", fontSize = 13.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46)), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NOW SERVING", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        if (currentToken != null) "TOKEN #${currentToken.tokenNo}" else "NO TOKEN",
                                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 34.sp
                                    )
                                    if (currentToken != null) {
                                        Text("${currentToken.patientName} (${currentToken.visitType})", color = Color.White, fontSize = 16.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("WAITING QUEUE (${waitingList.size}):", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(waitingList) { q ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Token #${q.tokenNo} - ${q.patientName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(q.visitType, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                "RECEPTION" -> {
                    var pName by remember { mutableStateOf("") }
                    var pMob by remember { mutableStateOf("") }
                    var pAge by remember { mutableStateOf("") }
                    var pBp by remember { mutableStateOf("120/80") }
                    var pSugar by remember { mutableStateOf("98 mg/dL") }
                    var pWeight by remember { mutableStateOf("70 kg") }
                    var pOtherInfo by remember { mutableStateOf("") }
                    var vType by remember { mutableStateOf("New Visit") }
                    var deskBanner by remember { mutableStateOf("") }

                    val totalCount = opdQueue.size
                    val doneCount = opdQueue.count { it.status == "Done" }
                    val waitingCount = opdQueue.count { it.status == "Waiting" }
                    val activeTokenObj = opdQueue.firstOrNull { it.status == "In Cabin" }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Reception & Vitals Desk", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = { activePortal = "DOCTOR" }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text("Doctor ($totalCount/$doneCount)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { previousPortal = "RECEPTION"; activePortal = "BILLING_ANALYTICS" }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("Bills", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { activePortal = "TV_DISPLAY" }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("TV", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Exit") }
                            }

                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Total: $totalCount | Done: $doneCount | Waiting: $waitingCount", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0D5C46))
                                        Text("Active Now: ${activeTokenObj?.let { "#${it.tokenNo} ${it.patientName}" } ?: "None"}", fontSize = 11.sp)
                                    }
                                    Button(onClick = { activePortal = "DOCTOR" }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)) {
                                        Text("Doctor Screen", fontSize = 10.sp)
                                    }
                                }
                            }

                            if (deskBanner.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                    Text(deskBanner, modifier = Modifier.padding(10.dp), color = Color(0xFF1565C0), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Patient Full Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = pMob, onValueChange = { pMob = it }, label = { Text("WhatsApp Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = pAge, onValueChange = { pAge = it }, label = { Text("Age/Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("BP, Sugar, Weight & Other Information (Live -> Doctor):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                OutlinedTextField(value = pBp, onValueChange = { pBp = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = pSugar, onValueChange = { pSugar = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = pWeight, onValueChange = { pWeight = it }, label = { Text("Weight") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = pOtherInfo, onValueChange = { pOtherInfo = it }, label = { Text("Other Info (Complaints, Allergy, Temp, History)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = vType == "New Visit", onClick = { vType = "New Visit" }, label = { Text("New Visit") })
                                FilterChip(selected = vType == "Follow-up", onClick = { vType = "Follow-up" }, label = { Text("Follow-up") })
                                FilterChip(selected = vType == "Video", onClick = { vType = "Video" }, label = { Text("Video") })
                            }
                            Button(
                                onClick = {
                                    if (pName.isNotBlank()) {
                                        val tNo = opdQueue.size + 1
                                        val cleanName = pName.trim()
                                        val cleanMob = pMob.trim()
                                        val cleanAge = pAge.trim().ifBlank { "OPD" }
                                        val cleanBp = pBp.trim().ifBlank { "120/80" }
                                        val cleanSugar = pSugar.trim().ifBlank { "98 mg/dL" }
                                        val cleanWt = pWeight.trim().ifBlank { "70 kg" }
                                        val cleanInfo = pOtherInfo.trim()
                                        opdQueue.add(
                                            ProQueueToken(
                                                tokenNo = tNo,
                                                patientName = cleanName,
                                                mobile = cleanMob,
                                                ageSex = cleanAge,
                                                visitType = vType,
                                                status = "Waiting",
                                                bp = cleanBp,
                                                sugar = cleanSugar,
                                                weight = cleanWt,
                                                otherInfo = cleanInfo
                                            )
                                        )
                                        recordAudit("Reception", "Added #$tNo $cleanName (BP:$cleanBp, Sugar:$cleanSugar, Wt:$cleanWt)")
                                        saveState()
                                        deskBanner = "Token #$tNo ($cleanName) sent to Doctor screen!"
                                        pName = ""; pMob = ""; pAge = ""; pOtherInfo = ""
                                    } else {
                                        deskBanner = "Please enter Patient Full Name."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) { Text("+ Add Patient & Send Info to Doctor (#${opdQueue.size + 1})") }
                            Text("Queue List (Total: $totalCount | Done: $doneCount):", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        itemsIndexed(opdQueue) { idx, token ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (token.status) {
                                        "In Cabin" -> Color(0xFFE8F5E9)
                                        "Done" -> Color(0xFFF1F3F4)
                                        else -> Color.White
                                    }
                                )
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Token #${token.tokenNo} - ${token.patientName} (${token.ageSex})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("BP: ${token.bp} | Sugar: ${token.sugar} | Wt: ${token.weight}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        if (token.otherInfo.isNotBlank()) Text("Other Info: ${token.otherInfo}", fontSize = 11.sp)
                                        Text("${token.visitType} | Status: ${token.status}", fontSize = 11.sp)
                                    }
                                    OutlinedButton(onClick = {
                                        for (k in opdQueue.indices) {
                                            if (opdQueue[k].status == "In Cabin") opdQueue[k] = opdQueue[k].copy(status = "Done")
                                        }
                                        opdQueue[idx] = token.copy(status = "In Cabin")
                                        activeCheckedTokenNo = token.tokenNo
                                        activeCheckedPatientName = token.patientName
                                        activeCheckedMobile = token.mobile
                                        activeCheckedAgeSex = token.ageSex
                                        activeCheckedBp = token.bp
                                        activeCheckedSugar = token.sugar
                                        activeCheckedWeight = token.weight
                                        activeCheckedOtherInfo = token.otherInfo
                                        saveState()
                                    }) {
                                        Text(if (token.status == "Done") "Done" else if (token.status == "In Cabin") "Active" else "Call In", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "DOCTOR" -> {
                    var docTab by remember { mutableStateOf(0) }
                    var patName by remember { mutableStateOf("") }
                    var patMobile by remember { mutableStateOf("") }
                    var patAgeSex by remember { mutableStateOf("") }
                    var bpVal by remember { mutableStateOf("120/80") }
                    var sugarVal by remember { mutableStateOf("98 mg/dL") }
                    var weightVal by remember { mutableStateOf("70 kg") }
                    var allergies by remember { mutableStateOf("None") }
                    var specialtyNote by remember { mutableStateOf("") }
                    var chiefComplaints by remember { mutableStateOf("") }
                    var diagnosis by remember { mutableStateOf("") }
                    var advisedTests by remember { mutableStateOf("") }
                    var pathyaDiet by remember { mutableStateOf("कोमट पाणी पिणे, हलका सात्त्विक आहार घेणे.") }
                    var followUpDays by remember { mutableStateOf("5 Days") }
                    val rxDrugs = remember { mutableStateListOf<ProMedicineItem>() }
                    var medName by remember { mutableStateOf("") }
                    var medDose by remember { mutableStateOf("1 Tab") }
                    var medTiming by remember { mutableStateOf("1-0-1") }
                    var medDays by remember { mutableStateOf("5 Days") }
                    var medNote by remember { mutableStateOf("After Food") }
                    var newTrName by remember { mutableStateOf("") }
                    var newTrFee by remember { mutableStateOf("") }
                    var newTrDur by remember { mutableStateOf("30 mins") }
                    var statusBanner by remember { mutableStateOf("") }
                    var emrSearch by remember { mutableStateOf("") }
                    var restorePaste by remember { mutableStateOf("") }

                    LaunchedEffect(triggerLoadIntoDoctorRx) {
                        if (triggerLoadIntoDoctorRx > 0 && activeCheckedPatientName.isNotBlank()) {
                            patName = activeCheckedPatientName
                            patMobile = activeCheckedMobile
                            patAgeSex = activeCheckedAgeSex
                            bpVal = activeCheckedBp
                            sugarVal = activeCheckedSugar
                            weightVal = activeCheckedWeight
                            if (activeCheckedOtherInfo.isNotBlank()) {
                                chiefComplaints = activeCheckedOtherInfo
                            }
                            docTab = 0
                            statusBanner = "Loaded Token #$activeCheckedTokenNo ($activeCheckedPatientName) with BP/Sugar/Weight & Info!"
                        }
                    }

                    val totalPatientsCount = opdQueue.size
                    val donePatientsCount = opdQueue.count { it.status == "Done" } +
                        emrRecords.count { rec -> opdQueue.none { q -> q.patientName.equals(rec.patientName, true) && q.status == "Done" } }
                    val waitingCount = opdQueue.count { it.status == "Waiting" }
                    val currentServingToken = opdQueue.firstOrNull { it.status == "In Cabin" }
                        ?: opdQueue.firstOrNull { it.patientName == activeCheckedPatientName }

                    val consultVal = defaultConsultFee.toIntOrNull() ?: 400
                    val topMm = customTopMarginMm.toIntOrNull() ?: 65
                    val bottomMm = customBottomMarginMm.toIntOrNull() ?: 35
                    val allergyAlert = detectAllergyWarning(rxDrugs, allergies)
                    val aiDiag = suggestDiagnosisForComplaint(chiefComplaints)
                    val aiTests = suggestTestsForComplaint(chiefComplaints)
                    val aiDiet = suggestDietForComplaint(chiefComplaints)

                    fun buildHtmlForSelectedLetterhead(): String {
                        val medRows = rxDrugs.mapIndexed { index, item ->
                            "<tr><td>${index + 1}</td><td><b>${item.name}</b></td><td>${item.dose}</td><td>${item.timing}</td><td>${item.duration}</td><td>${item.instruction}</td></tr>"
                        }.joinToString("")
                        val rxBody = """
                            <div style='background:#F1F8E9;padding:10px;margin:10px 0;border-radius:6px;font-size:13px;'>
                              <b>Patient:</b> ${patName.ifBlank { "Patient" }} (${patAgeSex.ifBlank { "-" }}) | <b>Mobile:</b> $patMobile<br/>
                              <b>Vitals:</b> BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | <b>Allergy:</b> <span style='color:red;'>$allergies</span><br/>
                              ${if (chiefComplaints.isNotBlank()) "<b>Info / C/O:</b> $chiefComplaints<br/>" else ""}
                              ${if (specialtyNote.isNotBlank()) "<b>Specialty Note:</b> $specialtyNote<br/>" else ""}
                              <b>Diagnosis:</b> $diagnosis
                            </div>
                            <h3>Rx Prescription</h3>
                            <table border='1' cellpadding='6' cellspacing='0' style='width:100%;border-collapse:collapse;font-size:13px;'>
                              <tr style='background:#E8F5E9;'><th>#</th><th>Medicine</th><th>Dose</th><th>Timing</th><th>Days</th><th>Notes</th></tr>
                              $medRows
                            </table>
                            ${if (advisedTests.isNotBlank()) "<p style='font-size:12px;'><b>Advised Tests:</b> $advisedTests</p>" else ""}
                            ${if (pathyaDiet.isNotBlank()) "<p style='font-size:12px;'><b>Diet / Care:</b> $pathyaDiet</p>" else ""}
                            <p style='font-size:12px;'><b>Fee:</b> Rs. $consultVal | <b>Follow-up:</b> $followUpDays</p>
                        """.trimIndent()
                        return when {
                            letterheadMode == "GALLERY_IMAGE" && galleryLetterheadDataUri.isNotBlank() ->
                                "<html><body style='font-family:sans-serif;padding:24px;'><div style='text-align:center;margin-bottom:10px;'><img src='$galleryLetterheadDataUri' style='max-width:100%;max-height:160px;'/></div>$rxBody<p style='margin-top:24px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b></p></body></html>"
                            letterheadMode == "CUSTOM_PREPRINTED" ->
                                "<html><body style='font-family:sans-serif;padding-left:24px;padding-right:24px;padding-top:${topMm}mm;padding-bottom:${bottomMm}mm;'>$rxBody</body></html>"
                            else ->
                                "<html><body style='font-family:sans-serif;padding:24px;'><h2 style='color:#0D5C46;margin:0;'>$docName ($docQualification)</h2><p style='font-size:12px;'>Reg: $docRegNo | $clinicName - $clinicAddress | Ph: $clinicPhone</p>$rxBody<p style='margin-top:24px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b></p></body></html>"
                        }
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(docName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = { activePortal = "RECEPTION" }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text("Reception", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Exit") }
                            }

                            // Total / Done / Waiting काउंट्स आणि रुग्ण क्लिक करून Rx मध्ये लोड करणे
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(color = Color(0xFF1B7A5E), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("TOTAL", color = Color(0xFFE0F2F1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text("$totalPatientsCount", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Surface(color = Color(0xFFFFD54F), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("DONE", color = Color(0xFF0D5C46), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text("$donePatientsCount", color = Color(0xFF0D5C46), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Surface(color = Color(0xFF144D3B), shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("WAITING", color = Color(0xFFFFD54F), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text("$waitingCount", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Text(
                                        currentServingToken?.let {
                                            "Active: #${it.tokenNo} ${it.patientName} (${it.ageSex}) • BP:${it.bp} | Sug:${it.sugar} | Wt:${it.weight}"
                                        } ?: "Active: ${activeCheckedPatientName.ifBlank { "Tap patient below to start" }}",
                                        color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)
                                    )

                                    if (opdQueue.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Tap Patient Name to Open Details & Rx:", color = Color(0xFFFFD54F), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        opdQueue.forEachIndexed { qIdx, qItem ->
                                            Surface(
                                                onClick = {
                                                    for (k in opdQueue.indices) {
                                                        if (opdQueue[k].status == "In Cabin") opdQueue[k] = opdQueue[k].copy(status = "Done")
                                                    }
                                                    opdQueue[qIdx] = qItem.copy(status = "In Cabin")
                                                    activeCheckedTokenNo = qItem.tokenNo
                                                    activeCheckedPatientName = qItem.patientName
                                                    activeCheckedMobile = qItem.mobile
                                                    activeCheckedAgeSex = qItem.ageSex
                                                    activeCheckedBp = qItem.bp
                                                    activeCheckedSugar = qItem.sugar
                                                    activeCheckedWeight = qItem.weight
                                                    activeCheckedOtherInfo = qItem.otherInfo
                                                    triggerLoadIntoDoctorRx++
                                                    saveState()
                                                },
                                                color = when (qItem.status) {
                                                    "In Cabin" -> Color(0xFF1B7A5E)
                                                    "Done" -> Color(0xFF264E42)
                                                    else -> Color(0xFF144D3B)
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("#${qItem.tokenNo} ${qItem.patientName} (${qItem.ageSex}) [${qItem.status}]", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text("BP:${qItem.bp} | Sug:${qItem.sugar} | Wt:${qItem.weight}${if (qItem.otherInfo.isNotBlank()) " | ${qItem.otherInfo}" else ""}", color = Color(0xFFE0F2F1), fontSize = 10.sp)
                                                    }
                                                    Text("Open ->", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                OutlinedButton(onClick = { previousPortal = "DOCTOR"; activePortal = "CLINIC_OPS_SUITE" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                                    Text("Ops/TPA", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { previousPortal = "DOCTOR"; activePortal = "CLOUD_SYNC" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                                    Text("Cloud", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { previousPortal = "DOCTOR"; activePortal = "BILLING_ANALYTICS" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                                    Text("Bills", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { previousPortal = "DOCTOR"; activePortal = "TELECONSULT" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                                    Text("Call/Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            ScrollableTabRow(selectedTabIndex = docTab, edgePadding = 0.dp) {
                                Tab(selected = docTab == 0, onClick = { docTab = 0 }, text = { Text("Rx + AI", fontSize = 12.sp) })
                                Tab(selected = docTab == 1, onClick = { docTab = 1 }, text = { Text("Letterhead & Fee", fontSize = 12.sp) })
                                Tab(selected = docTab == 2, onClick = { docTab = 2 }, text = { Text("Saved EMR (${emrRecords.size})", fontSize = 12.sp) })
                                Tab(selected = docTab == 3, onClick = { docTab = 3 }, text = { Text("Ward/Stock", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        when (docTab) {
                            0 -> {
                                item {
                                    if (allergyAlert.isNotEmpty()) {
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                        ) {
                                            Text(allergyAlert, modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color(0xFFFFFDF8),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(2.dp, Color(0xFF0D5C46))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    when (letterheadMode) {
                                                        "GALLERY_IMAGE" -> "GALLERY LETTERHEAD IMAGE"
                                                        "CUSTOM_PREPRINTED" -> "OWN LETTERHEAD (${topMm}mm TOP)"
                                                        else -> "APP DUMMY LETTERHEAD"
                                                    },
                                                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46)
                                                )
                                                Button(
                                                    onClick = { onPrintLetterheadHtml(buildHtmlForSelectedLetterhead()) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) { Text("Print / PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                            }
                                            Divider(thickness = 1.5.dp, color = Color(0xFF0D5C46), modifier = Modifier.padding(vertical = 6.dp))
                                            when (letterheadMode) {
                                                "GALLERY_IMAGE" -> {
                                                    Text(
                                                        if (galleryLetterheadLabel.isNotBlank()) "Attached Header: $galleryLetterheadLabel"
                                                        else "Go to Letterhead & Fee tab -> Pick Image from Gallery",
                                                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0)
                                                    )
                                                }
                                                "CUSTOM_PREPRINTED" -> {
                                                    Text("[Top ${topMm}mm reserved for pre-printed letterhead]", fontSize = 11.sp, color = Color.Gray)
                                                    if (customClinicHeaderNote.isNotBlank()) Text(customClinicHeaderNote, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                                else -> {
                                                    Text("$docName ($docQualification)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                                    Text("$docSpecialty | Reg: $docRegNo", fontSize = 11.sp)
                                                    Text("$clinicName - $clinicAddress | Ph: $clinicPhone", fontSize = 11.sp)
                                                    Text(clinicTiming, fontSize = 10.sp, color = Color.DarkGray)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                Column(modifier = Modifier.padding(8.dp)) {
                                                    Text("Patient: ${patName.ifBlank { "____________" }} | Age/Sex: ${patAgeSex.ifBlank { "-" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    Text("BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | Allergy: $allergies", fontSize = 11.sp)
                                                    if (chiefComplaints.isNotBlank()) Text("Info / C/O: $chiefComplaints", fontSize = 11.sp)
                                                    if (specialtyNote.isNotBlank()) Text("Specialty Note: $specialtyNote", fontSize = 11.sp, color = Color(0xFF1565C0))
                                                    if (diagnosis.isNotBlank()) Text("Diagnosis: $diagnosis", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Rx", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                            rxDrugs.forEachIndexed { idx, drug ->
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("${idx + 1}. ${drug.name} - ${drug.dose} | ${drug.timing} | ${drug.duration}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                                    TextButton(onClick = { rxDrugs.removeAt(idx) }, contentPadding = PaddingValues(0.dp)) {
                                                        Text("X", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                            if (rxDrugs.isEmpty()) Text("Tap a Template below or add medicine...", fontSize = 11.sp, color = Color.Gray)
                                            if (advisedTests.isNotBlank()) {
                                                Text("Tests: $advisedTests", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0), modifier = Modifier.padding(top = 4.dp))
                                            }
                                            Divider(thickness = 1.dp, modifier = Modifier.padding(vertical = 6.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Fee: Rs. $consultVal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                                                Text(if (letterheadMode == "CUSTOM_PREPRINTED") "[Bottom ${bottomMm}mm reserved]" else digitalSignatureText, fontSize = 10.sp, color = Color(0xFF0D5C46))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("1-Tap Medical Certificates:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                                onPrintLetterheadHtml(buildCertificateHtml("MEDICAL FITNESS CERTIFICATE", "This is to certify that <b>$pt</b> (${patAgeSex.ifBlank { "Adult" }}) has been examined and found <b>MEDICALLY FIT</b>."))
                                            },
                                            modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                        ) { Text("Fitness", fontSize = 10.sp) }
                                        OutlinedButton(
                                            onClick = {
                                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                                val dg = diagnosis.ifBlank { "Acute Illness" }
                                                onPrintLetterheadHtml(buildCertificateHtml("SICK LEAVE CERTIFICATE", "This is to certify that <b>$pt</b> is under treatment for <b>$dg</b> and advised rest for <b>$followUpDays</b>."))
                                            },
                                            modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                        ) { Text("Sick Leave", fontSize = 10.sp) }
                                        OutlinedButton(
                                            onClick = {
                                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                                val dg = diagnosis.ifBlank { "Specialist Opinion" }
                                                onPrintLetterheadHtml(buildCertificateHtml("SPECIALIST REFERRAL", "Kindly evaluate <b>$pt</b> referred for <b>$dg</b>. BP: $bpVal, Sugar: $sugarVal, Wt: $weightVal."))
                                            },
                                            modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                        ) { Text("Referral", fontSize = 10.sp) }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("1-Tap Templates:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                    templates.chunked(2).forEach { pair ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            pair.forEach { tpl ->
                                                AssistChip(
                                                    onClick = {
                                                        diagnosis = tpl.defaultDiagnosis
                                                        rxDrugs.clear()
                                                        rxDrugs.addAll(tpl.drugs)
                                                        statusBanner = "Applied: ${tpl.templateName}"
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    label = { Text(tpl.templateName, fontSize = 11.sp, maxLines = 1) }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(value = patName, onValueChange = { patName = it }, label = { Text("Patient Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = patMobile, onValueChange = { patMobile = it }, label = { Text("WhatsApp Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = patAgeSex, onValueChange = { patAgeSex = it }, label = { Text("Age / Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(value = bpVal, onValueChange = { bpVal = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = sugarVal, onValueChange = { sugarVal = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = weightVal, onValueChange = { weightVal = it }, label = { Text("Weight") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(value = chiefComplaints, onValueChange = { chiefComplaints = it }, label = { Text("Other Info / Chief Complaints...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                                    if (aiDiag.isNotEmpty() && diagnosis != aiDiag) {
                                        Card(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                                            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("AI Co-Pilot Suggestion:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1565C0))
                                                    Text(aiDiag, fontSize = 11.sp)
                                                }
                                                Button(
                                                    onClick = {
                                                        diagnosis = aiDiag
                                                        if (advisedTests.isBlank()) advisedTests = aiTests
                                                        if (aiDiet.isNotBlank()) pathyaDiet = aiDiet
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)
                                                ) { Text("Apply All", fontSize = 10.sp) }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis (ICD-10)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(value = advisedTests, onValueChange = { advisedTests = it }, label = { Text("Advised Tests") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(value = pathyaDiet, onValueChange = { pathyaDiet = it }, label = { Text("Diet / Pathya") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(value = followUpDays, onValueChange = { followUpDays = it }, label = { Text("Follow-up / Rest Days") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("1 Tab", "2 Tab", "10 ml", "4 Globules").forEach { dOpt ->
                                            FilterChip(selected = medDose == dOpt, onClick = { medDose = dOpt }, label = { Text(dOpt, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("1-0-1", "1-1-1", "0-0-1", "1-0-0").forEach { tOpt ->
                                            FilterChip(selected = medTiming == tOpt, onClick = { medTiming = tOpt }, label = { Text(tOpt, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    OutlinedTextField(value = medName, onValueChange = { medName = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(value = medDays, onValueChange = { medDays = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = medNote, onValueChange = { medNote = it }, label = { Text("Instruction") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Button(
                                        onClick = {
                                            if (medName.isNotBlank()) {
                                                rxDrugs.add(ProMedicineItem(medName.trim(), medDose, medTiming, medDays, medNote))
                                                medName = ""
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    ) { Text("+ Add Medicine") }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                                        Button(
                                            onClick = {
                                                if (patName.isNotBlank()) {
                                                    val cleanPat = patName.trim()
                                                    val cleanMob = patMobile.trim()
                                                    val newRec = ProPatientEmrRecord(
                                                        id = "EMR-${emrRecords.size + ownerSavedRecords.size + 101}",
                                                        visitLabel = "Visit #${emrRecords.size + 1}",
                                                        patientName = cleanPat,
                                                        mobile = cleanMob,
                                                        ageSex = patAgeSex.trim(),
                                                        bp = bpVal.trim(),
                                                        sugar = sugarVal.trim(),
                                                        weight = weightVal.trim(),
                                                        allergies = allergies.trim(),
                                                        specialtyNote = specialtyNote.trim(),
                                                        chiefComplaints = chiefComplaints.trim(),
                                                        diagnosis = diagnosis.trim(),
                                                        advisedTests = advisedTests.trim(),
                                                        pathyaDiet = pathyaDiet.trim(),
                                                        medicines = rxDrugs.toList(),
                                                        fee = consultVal,
                                                        followUpDays = followUpDays.trim()
                                                    )
                                                    emrRecords.add(0, newRec)
                                                    ownerSavedRecords.add(0, newRec)
                                                    billingInvoices.add(
                                                        0,
                                                        ProBillingInvoice(
                                                            invoiceNo = "INV-${billingInvoices.size + 1001}",
                                                            patientName = cleanPat,
                                                            mobile = cleanMob,
                                                            category = "OPD Consult",
                                                            amount = consultVal,
                                                            discount = 0,
                                                            splitInfo = "UPI Full",
                                                            paymentMode = "UPI",
                                                            isPaid = true
                                                        )
                                                    )
                                                    val qIdx = opdQueue.indexOfFirst {
                                                        it.status == "In Cabin" || it.patientName.equals(cleanPat, true)
                                                    }
                                                    if (qIdx >= 0) {
                                                        opdQueue[qIdx] = opdQueue[qIdx].copy(status = "Done")
                                                    }
                                                    recordAudit(docName, "Saved Rx (Doctor+Owner) & Sent WA for $cleanPat")
                                                    saveState()
                                                    onPrintLetterheadHtml(buildHtmlForSelectedLetterhead())
                                                    val waMsg = "*$docName ($clinicName)*\nPatient: $cleanPat\nBP: $bpVal | Sugar: $sugarVal | Wt: $weightVal\nDiagnosis: $diagnosis\nRx: ${rxDrugs.joinToString { "${it.name} (${it.dose} ${it.timing})" }}\nDiet: $pathyaDiet\nFee: Rs. $consultVal"
                                                    onShareWhatsAppText(cleanMob, waMsg)
                                                    statusBanner = "Saved to Doctor & Owner + Print & WhatsApp sent!"
                                                } else statusBanner = "Enter Patient Name first."
                                            },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("Save, Print & WA", fontSize = 11.sp) }
                                        OutlinedButton(
                                            onClick = { onPrintLetterheadHtml(buildHtmlForSelectedLetterhead()) },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("Print / PDF", fontSize = 12.sp) }
                                    }
                                    if (statusBanner.isNotEmpty()) {
                                        Text(statusBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Text("Letterhead & Consultation Fee:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = defaultConsultFee,
                                        onValueChange = { defaultConsultFee = it.filter { ch -> ch.isDigit() }; saveState() },
                                        label = { Text("Consultation Fee (₹)") },
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), singleLine = true
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        FilterChip(selected = letterheadMode == "BUILTIN", onClick = { letterheadMode = "BUILTIN"; saveState() }, label = { Text("1. Built-in", fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        FilterChip(selected = letterheadMode == "GALLERY_IMAGE", onClick = { letterheadMode = "GALLERY_IMAGE"; saveState() }, label = { Text("2. Gallery Image", fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        FilterChip(selected = letterheadMode == "CUSTOM_PREPRINTED", onClick = { letterheadMode = "CUSTOM_PREPRINTED"; saveState() }, label = { Text("3. Pre-Printed", fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    when (letterheadMode) {
                                        "GALLERY_IMAGE" -> {
                                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text("Upload Letterpad Image from Gallery:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                                    Text(if (galleryLetterheadLabel.isNotBlank()) "Selected: $galleryLetterheadLabel" else "No image selected yet.", fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                                                    Button(
                                                        onClick = {
                                                            onPickLetterheadImage { fileName, dataUri ->
                                                                galleryLetterheadLabel = fileName
                                                                galleryLetterheadDataUri = dataUri
                                                                statusBanner = "Gallery letterpad image attached!"
                                                            }
                                                        },
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) { Text("Pick Letterpad from Gallery") }
                                                }
                                            }
                                        }
                                        "CUSTOM_PREPRINTED" -> {
                                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedTextField(value = customTopMarginMm, onValueChange = { customTopMarginMm = it.filter { ch -> ch.isDigit() }; saveState() }, label = { Text("Top Blank (mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                                                        OutlinedTextField(value = customBottomMarginMm, onValueChange = { customBottomMarginMm = it.filter { ch -> ch.isDigit() }; saveState() }, label = { Text("Bottom Blank (mm)") }, modifier = Modifier.weight(1f), singleLine = true)
                                                    }
                                                    OutlinedTextField(value = customClinicHeaderNote, onValueChange = { customClinicHeaderNote = it; saveState() }, label = { Text("Branch / Sub-Header Note") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                }
                                            }
                                        }
                                        else -> {
                                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    OutlinedTextField(value = docName, onValueChange = { docName = it; saveState() }, label = { Text("Doctor Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docQualification, onValueChange = { docQualification = it; saveState() }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docSpecialty, onValueChange = { docSpecialty = it; saveState() }, label = { Text("Specialty") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it; saveState() }, label = { Text("Council Reg. No.") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicName, onValueChange = { clinicName = it; saveState() }, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicAddress, onValueChange = { clinicAddress = it; saveState() }, label = { Text("Clinic Address") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicPhone, onValueChange = { clinicPhone = it; saveState() }, label = { Text("Clinic Phone") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = digitalSignatureText, onValueChange = { digitalSignatureText = it; saveState() }, label = { Text("Digital Signature") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = upiPaymentId, onValueChange = { upiPaymentId = it; saveState() }, label = { Text("UPI ID") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                item {
                                    OutlinedTextField(value = emrSearch, onValueChange = { emrSearch = it }, label = { Text("Search Saved EMR...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Button(
                                        onClick = { onExportBackupJson(serializeBackup()); statusBanner = "Backup Exported!" },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("Export Backup") }
                                    OutlinedTextField(value = restorePaste, onValueChange = { restorePaste = it }, label = { Text("Paste Backup to Restore...") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    OutlinedButton(
                                        onClick = {
                                            if (restoreFromBackup(restorePaste.trim())) {
                                                restorePaste = ""; saveState(); statusBanner = "Restored!"
                                            } else statusBanner = "Invalid backup."
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    ) { Text("Restore Backup") }
                                    if (statusBanner.isNotEmpty()) Text(statusBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                                val filtered = emrRecords.filter {
                                    emrSearch.isBlank() || it.patientName.contains(emrSearch, true) || it.diagnosis.contains(emrSearch, true)
                                }
                                items(filtered) { rec ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("${rec.patientName} (${rec.visitLabel}) - Rs. ${rec.fee}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("BP: ${rec.bp} | Sugar: ${rec.sugar} | Wt: ${rec.weight}", fontSize = 11.sp)
                                            Text("Diagnosis: ${rec.diagnosis} | Rx: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            else -> {
                                items(pharmacyStock) { st ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(st.drugName, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                            Text("Qty: ${st.stockQty} | ₹${st.mrp}", fontSize = 12.sp)
                                        }
                                    }
                                }
                                items(hospitalBeds) { bed ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Text("${bed.bedId} (${bed.wardType}) • ${if (bed.isOccupied) bed.patientName else "Available"}", modifier = Modifier.padding(10.dp), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "OWNER" -> {
                    var ownerTab by remember { mutableStateOf(0) }
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Text("Owner Master Control", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Code 976350 • Saved Rx (${ownerSavedRecords.size}) • Total Queue: ${opdQueue.size} • Done: ${opdQueue.count { it.status == "Done" }}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            ScrollableTabRow(selectedTabIndex = ownerTab, edgePadding = 0.dp) {
                                Tab(selected = ownerTab == 0, onClick = { ownerTab = 0 }, text = { Text("Saved Rx (${ownerSavedRecords.size})", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 1, onClick = { ownerTab = 1 }, text = { Text("Doctor / Reception", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 2, onClick = { ownerTab = 2 }, text = { Text("Bills & Cloud", fontSize = 11.sp) })
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        when (ownerTab) {
                            0 -> {
                                if (ownerSavedRecords.isEmpty()) {
                                    item {
                                        Card(modifier = Modifier.fillMaxWidth()) {
                                            Text("डॉक्टरने Rx सेव्ह केल्यावर त्याची प्रत इथे Owner कडे सेव्ह दिसेल.", modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                                        }
                                    }
                                } else {
                                    items(ownerSavedRecords) { rec ->
                                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text("${rec.patientName} (${rec.visitLabel}) • ₹${rec.fee}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text("BP: ${rec.bp} | Sugar: ${rec.sugar} | Wt: ${rec.weight}", fontSize = 11.sp)
                                                Text("Diagnosis: ${rec.diagnosis}", fontSize = 12.sp)
                                                Text("Rx: ${rec.medicines.joinToString { "${it.name} (${it.timing})" }}", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> item {
                                Button(onClick = { activePortal = "DOCTOR" }, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Doctor Cabin") }
                                OutlinedButton(onClick = { activePortal = "RECEPTION" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp)) { Text("Reception & Vitals Desk") }
                                OutlinedButton(onClick = { activePortal = "TV_DISPLAY" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp)) { Text("Waiting Room TV") }
                                OutlinedButton(onClick = { activePortal = "PHARMACY_IPD" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp)) { Text("Pharmacy & IPD Ward") }
                            }

                            else -> item {
                                OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "BILLING_ANALYTICS" }, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Billing & Revenue") }
                                OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "CLINIC_OPS_SUITE" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp)) { Text("Schedules, TPA & Audit") }
                                OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "CLOUD_SYNC" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(46.dp)) { Text("Live Cloud Backend & Sync") }
                            }
                        }

                        item {
                            TextButton(onClick = { isOwnerMode = false; activePortal = "LOGIN" }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("Logout") }
                        }
                    }
                }

                else -> {
                    var isNewDoc by remember { mutableStateOf(!docRegistered) }
                    var docIdInput by remember { mutableStateOf(savedDocId) }
                    var docPassInput by remember { mutableStateOf("") }
                    var recPinInput by remember { mutableStateOf("") }
                    var showOwnerBox by remember { mutableStateOf(false) }
                    var ownerPinInput by remember { mutableStateOf("") }
                    var wrongPinCount by remember { mutableStateOf(0) }
                    var errText by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("AyuMitra Pro", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(t(lang, "डॉक्टर केबिन • रिसेप्शन व्हिटल्स • क्लिनिक OS", "डॉक्टर केबिन • रिसेप्शन वाइटल्स • क्लिनिक OS", "Doctor Cabin • Reception Vitals • Clinic OS"), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), shape = RoundedCornerShape(12.dp)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = consentAccepted, onCheckedChange = { consentAccepted = it; errText = ""; saveState() })
                                    Text(
                                        t(lang, "मी क्लिनिक गोपनीयता धोरण व अटी स्वीकारतो.", "मैं क्लिनिक गोपनीयता नीति और शर्तें स्वीकार करता हूँ।", "I accept Clinic Privacy Policy & Terms."),
                                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D5C46)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            TabRow(selectedTabIndex = loginTab) {
                                Tab(selected = loginTab == 0, onClick = { loginTab = 0; errText = "" }, text = { Text("Doctor", fontSize = 12.sp) })
                                Tab(selected = loginTab == 1, onClick = { loginTab = 1; errText = "" }, text = { Text("Reception", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            if (loginTab == 0) {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(selected = !isNewDoc, onClick = { isNewDoc = false; errText = "" }, label = { Text("Login (ID/Pass)", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                                            FilterChip(selected = isNewDoc, onClick = { isNewDoc = true; errText = "" }, label = { Text("1st Time Reg.", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (isNewDoc) {
                                            OutlinedTextField(value = docName, onValueChange = { docName = it }, label = { Text("Doctor Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it }, label = { Text("Council Reg. No. *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docSpecialty, onValueChange = { docSpecialty = it }, label = { Text("Specialty") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docQualification, onValueChange = { docQualification = it }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = clinicName, onValueChange = { clinicName = it }, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docIdInput, onValueChange = { docIdInput = it }, label = { Text("Create Mobile / Email ID *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Create Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Terms."
                                                    else if (docName.isBlank() || docRegNo.isBlank() || docIdInput.isBlank() || docPassInput.isBlank()) errText = "Please fill all * fields."
                                                    else {
                                                        docRegistered = true; savedDocId = docIdInput.trim(); savedDocPass = docPassInput
                                                        isNewDoc = false; saveState(); isOwnerMode = false; activePortal = "DOCTOR"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) { Text("Register & Open Cabin") }
                                        } else {
                                            OutlinedTextField(value = docIdInput, onValueChange = { docIdInput = it }, label = { Text("Mobile Number or Email ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Terms."
                                                    else if (!docRegistered) { errText = "Complete 1st Time Registration first."; isNewDoc = true }
                                                    else if (docIdInput.trim().equals(savedDocId, true) && docPassInput == savedDocPass) { isOwnerMode = false; activePortal = "DOCTOR" }
                                                    else errText = "Invalid Mobile/Email ID or Password!"
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) { Text("Fast Login") }
                                        }
                                    }
                                }
                            } else {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        OutlinedTextField(
                                            value = recPinInput, onValueChange = { if (it.length <= 4) recPinInput = it },
                                            label = { Text("Reception PIN (1234)") }, visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier.fillMaxWidth(), singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) errText = "Please accept Privacy Policy & Terms."
                                                else if (recPinInput == receptionPin) { isOwnerMode = false; activePortal = "RECEPTION" }
                                                else errText = "Invalid Reception PIN!"
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text("Open Reception Desk") }
                                    }
                                }
                            }

                            if (errText.isNotEmpty()) Text(errText, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            TextButton(onClick = { showOwnerBox = !showOwnerBox }, modifier = Modifier.padding(top = 10.dp)) { Text("Owner Access") }
                            if (showOwnerBox) {
                                OutlinedTextField(
                                    value = ownerPinInput, onValueChange = { if (it.length <= 6) ownerPinInput = it },
                                    label = { Text("6-Digit Owner Code") }, visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    enabled = wrongPinCount < 3, modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (wrongPinCount >= 3) errText = "Locked! Restart app."
                                        else if (ownerPinInput == "976350") { wrongPinCount = 0; ownerPinInput = ""; isOwnerMode = true; activePortal = "OWNER" }
                                        else { wrongPinCount++; ownerPinInput = ""; errText = "Invalid Code! (${3 - wrongPinCount} left)" }
                                    },
                                    enabled = wrongPinCount < 3, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                ) { Text("Unlock") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LangBar(lang: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("mr" to "मराठी", "hi" to "हिन्दी", "en" to "English").forEach { (code, label) ->
            if (lang == code) {
                Button(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) {
                    Text(label, fontSize = 11.sp)
                }
            }
        }
    }
}
