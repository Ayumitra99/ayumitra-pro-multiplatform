package com.ayumitra.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

data class ProProcedureCharge(
    val title: String,
    val fee: Int
)

data class ProRxTemplate(
    val templateName: String,
    val specialty: String,
    val defaultDiagnosis: String,
    val drugs: List<ProMedicineItem>
)

private fun t(lang: String, mr: String, hi: String, en: String): String = when (lang) {
    "mr" -> mr
    "hi" -> hi
    else -> en
}

private fun detectDrugInteractionWarning(drugs: List<ProMedicineItem>, allergies: String): String {
    val names = drugs.map { it.name.lowercase() }
    val allg = allergies.lowercase()
    if (allg.contains("penicillin") && names.any { it.contains("amoxicillin") || it.contains("ampicillin") || it.contains("clavulanic") }) {
        return "ALLERGY ALERT: Patient has Penicillin Allergy! Avoid Amoxicillin/Clavulanic Acid."
    }
    if (allg.contains("nsaid") && names.any { it.contains("aceclofenac") || it.contains("ibuprofen") || it.contains("diclofenac") }) {
        return "ALLERGY ALERT: Patient has NSAID Allergy! Avoid Aceclofenac/Ibuprofen."
    }
    val nsaidCount = names.count { it.contains("aceclofenac") || it.contains("ibuprofen") || it.contains("diclofenac") || it.contains("aspirin") }
    if (nsaidCount >= 2) {
        return "INTERACTION WARNING: Multiple NSAIDs prescribed together."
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
    onExportBackupJson: (String) -> Unit = {}
) {
    var lang by remember { mutableStateOf("mr") }
    var activePortal by remember { mutableStateOf("LOGIN") }
    var isOwnerMode by remember { mutableStateOf(false) }
    var isFreeLaunchMode by remember { mutableStateOf(true) }
    var consentAccepted by remember { mutableStateOf(false) }
    var loginTab by remember { mutableStateOf(0) }

    var docRegistered by remember { mutableStateOf(false) }
    var savedDocId by remember { mutableStateOf("") }
    var savedDocPass by remember { mutableStateOf("") }

    var docName by remember { mutableStateOf("Dr. Vaibhav Halge") }
    var docSpecialty by remember { mutableStateOf("Allopathy") }
    var docQualification by remember { mutableStateOf("MBBS / MD / BAMS / BDS") }
    var docRegNo by remember { mutableStateOf("REG-2026-IND") }
    var clinicName by remember { mutableStateOf("AyuMitra Advanced Multispeciality Clinic") }
    var clinicBranch by remember { mutableStateOf("Main Branch - Nagpur") }
    var clinicAddress by remember { mutableStateOf("Main Road, Nagpur, Maharashtra") }
    var clinicPhone by remember { mutableStateOf("9823000000") }
    var clinicTiming by remember { mutableStateOf("Morning: 10 AM - 2 PM | Evening: 6 PM - 9 PM") }
    var clinicLogoBadge by remember { mutableStateOf("Rx") }
    var digitalSignatureText by remember { mutableStateOf("Dr. Vaibhav Halge (Digitally Signed)") }
    var upiPaymentId by remember { mutableStateOf("clinic@upi") }
    var teleConsultUrl by remember { mutableStateOf("https://meet.jit.si/AyuMitraClinicOPD") }
    var defaultConsultFee by remember { mutableStateOf("400") }
    var receptionPin by remember { mutableStateOf("1234") }

    val procedureCatalog = remember {
        mutableStateListOf(
            ProProcedureCharge("ECG / Vitals Check", 250),
            ProProcedureCharge("Nebulization", 150),
            ProProcedureCharge("Dressing / Minor Surgery", 300),
            ProProcedureCharge("Dental Scaling / RCT Sitting", 800),
            ProProcedureCharge("Panchakarma Abhyanga-Swedan", 700)
        )
    }

    val templates = remember {
        mutableStateListOf(
            ProRxTemplate(
                templateName = "Viral Fever / URI",
                specialty = "Allopathy",
                defaultDiagnosis = "[J06.9] Acute Viral Upper Respiratory Tract Infection",
                drugs = listOf(
                    ProMedicineItem("Tab. Paracetamol 650mg", "1 Tab", "1-1-1 (SOS)", "3 Days", "After Food"),
                    ProMedicineItem("Tab. Cetirizine 10mg", "1 Tab", "0-0-1", "5 Days", "At Bedtime"),
                    ProMedicineItem("Cap. Pantoprazole 40mg", "1 Cap", "1-0-0", "5 Days", "Empty Stomach")
                )
            ),
            ProRxTemplate(
                templateName = "Dental RCT / Pain",
                specialty = "Dental",
                defaultDiagnosis = "[K04.4] Acute Periapical Periodontitis",
                drugs = listOf(
                    ProMedicineItem("Tab. Amoxicillin 500mg + Clavulanic Acid", "1 Tab", "1-0-1", "5 Days", "After Food"),
                    ProMedicineItem("Tab. Aceclofenac 100mg + Paracetamol", "1 Tab", "1-0-1", "3 Days", "After Food"),
                    ProMedicineItem("Chlorhexidine Mouthwash", "10 ml", "1-0-1", "7 Days", "Warm Salt Rinse")
                )
            ),
            ProRxTemplate(
                templateName = "Amlapitta / Acidity",
                specialty = "Ayurveda",
                defaultDiagnosis = "[K21.9] Urdhwaga Amlapitta (Pitta Vriddhi)",
                drugs = listOf(
                    ProMedicineItem("Avipattikar Churna", "1 Tsp (5g)", "1-0-1", "7 Days", "Before Food with Water"),
                    ProMedicineItem("Sutshekhar Ras", "1 Tab", "1-0-1", "7 Days", "After Food"),
                    ProMedicineItem("Amalaki Rasayan", "1 Tsp", "1-0-0", "15 Days", "Morning")
                )
            ),
            ProRxTemplate(
                templateName = "Allergic Rhinitis",
                specialty = "Homeopathy",
                defaultDiagnosis = "[J30.9] Allergic Rhinitis / Sinus Sensitivity",
                drugs = listOf(
                    ProMedicineItem("Allium Cepa 30C", "4 Globules", "1-1-1", "7 Days", "15 min before food"),
                    ProMedicineItem("Arsenicum Album 200C", "4 Globules", "1-0-0", "5 Days", "Morning Empty Stomach")
                )
            )
        )
    }

    fun saveState() {
        val header = listOf(
            lang, isFreeLaunchMode.toString(), consentAccepted.toString(),
            docRegistered.toString(), savedDocId, savedDocPass,
            docName, docSpecialty, docQualification, docRegNo,
            clinicName, clinicBranch, clinicAddress, clinicPhone, clinicTiming,
            clinicLogoBadge, digitalSignatureText, upiPaymentId, teleConsultUrl,
            defaultConsultFee, receptionPin
        ).joinToString("||")
        onSavePersistentState("AYUPRO_S2##$header")
    }

    LaunchedEffect(initialSavedState) {
        if (initialSavedState.startsWith("AYUPRO_S2##")) {
            val p = initialSavedState.removePrefix("AYUPRO_S2##").split("||")
            if (p.size >= 21) {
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
                clinicBranch = p[11]
                clinicAddress = p[12]
                clinicPhone = p[13]
                clinicTiming = p[14]
                clinicLogoBadge = p[15]
                digitalSignatureText = p[16]
                upiPaymentId = p[17]
                teleConsultUrl = p[18]
                defaultConsultFee = p[19]
                receptionPin = p[20]
            }
        } else if (initialSavedState.startsWith("AYUPRO_S1##")) {
            val p = initialSavedState.removePrefix("AYUPRO_S1##").split("||")
            if (p.size >= 12) {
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
                receptionPin = p[11]
            }
        }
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
                "DOCTOR" -> {
                    var docTab by remember { mutableStateOf(0) }

                    var patName by remember { mutableStateOf("") }
                    var abhaId by remember { mutableStateOf("") }
                    var patMobile by remember { mutableStateOf("") }
                    var patAgeSex by remember { mutableStateOf("") }
                    var bpVal by remember { mutableStateOf("120/80") }
                    var sugarVal by remember { mutableStateOf("98 mg/dL") }
                    var weightVal by remember { mutableStateOf("65 kg") }
                    var allergies by remember { mutableStateOf("None") }
                    var specialtyNote by remember { mutableStateOf("") }
                    var chiefComplaints by remember { mutableStateOf("") }
                    var diagnosis by remember { mutableStateOf("") }
                    var advisedTests by remember { mutableStateOf("") }
                    var labReportsNote by remember { mutableStateOf("") }
                    var pathyaDiet by remember { mutableStateOf("गरम पाणी पिणे, हलका सात्त्विक आहार, तिखट-तेलकट टाळणे.") }
                    var followUpDays by remember { mutableStateOf("After 5 Days") }
                    var payStatus by remember { mutableStateOf("Paid") }

                    val rxDrugs = remember { mutableStateListOf<ProMedicineItem>() }
                    val selectedProcedures = remember { mutableStateListOf<ProProcedureCharge>() }
                    var consultFeeInput by remember { mutableStateOf(defaultConsultFee) }

                    var medName by remember { mutableStateOf("") }
                    var medDose by remember { mutableStateOf("1 Tab") }
                    var medTiming by remember { mutableStateOf("1-0-1") }
                    var medDays by remember { mutableStateOf("5 Days") }
                    var medNote by remember { mutableStateOf("After Food") }

                    val smartMedicineDict = remember {
                        listOf(
                            "Tab. Paracetamol 650mg", "Tab. Amoxicillin 500mg + Clavulanic Acid", "Cap. Pantoprazole 40mg",
                            "Tab. Azithromycin 500mg", "Tab. Cetirizine 10mg", "Tab. Telmisartan 40mg", "Tab. Metformin 500mg",
                            "Tab. Aceclofenac 100mg + Paracetamol", "Avipattikar Churna", "Sutshekhar Ras",
                            "Triphala Churna", "Ashwagandha Churna", "Arsenicum Album 200C", "Allium Cepa 30C"
                        )
                    }
                    val smartDiagnosisDict = remember {
                        listOf(
                            "[J06.9] Acute Viral Upper Respiratory Tract Infection", "[I10] Essential Hypertension",
                            "[E11] Type 2 Diabetes Mellitus", "[K21.9] Urdhwaga Amlapitta / GERD",
                            "[M19.9] Sandhivata (Osteoarthritis)", "[K04.4] Acute Periapical Periodontitis"
                        )
                    }

                    var banner by remember { mutableStateOf("") }
                    val procSum = selectedProcedures.sumOf { it.fee }
                    val consultVal = consultFeeInput.toIntOrNull() ?: 0
                    val grandTotalBill = consultVal + procSum
                    val interactionWarning = detectDrugInteractionWarning(rxDrugs, allergies)
                    val aiSuggestedDiag = suggestDiagnosisForComplaint(chiefComplaints)
                    val aiSuggestedTests = suggestTestsForComplaint(chiefComplaints)
                    val aiSuggestedDiet = suggestDietForComplaint(chiefComplaints)

                    fun buildLetterheadHtml(): String {
                        val medRows = rxDrugs.mapIndexed { i, d ->
                            "<tr><td>${i + 1}</td><td><b>${d.name}</b></td><td>${d.dose}</td><td>${d.timing}</td><td>${d.duration}</td><td>${d.instruction}</td></tr>"
                        }.joinToString("")
                        val procRows = selectedProcedures.joinToString("") { "<li>${it.title}: Rs. ${it.fee}</li>" }
                        return """
                            <html><body style='font-family:sans-serif;padding:24px;'>
                            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;display:flex;justify-content:space-between;'>
                              <div>
                                <h2 style='color:#0D5C46;margin:0;'>[$clinicLogoBadge] $docName ($docQualification)</h2>
                                <p style='margin:2px 0;font-size:13px;'><b>Specialty:</b> $docSpecialty | <b>Reg. No:</b> $docRegNo</p>
                                <p style='margin:2px 0;font-size:13px;'><b>$clinicName ($clinicBranch)</b> - $clinicAddress | Ph: $clinicPhone</p>
                                <p style='margin:2px 0;font-size:11px;color:#333;'><b>OPD Timing:</b> $clinicTiming</p>
                              </div>
                              <div style='border:1px solid #0D5C46;padding:6px;border-radius:6px;text-align:center;font-size:10px;'>
                                <b>UPI Pay</b><br/>$upiPaymentId
                              </div>
                            </div>
                            <div style='background:#F1F8E9;padding:10px;margin:12px 0;border-radius:6px;font-size:13px;'>
                              <b>Patient:</b> ${patName.ifBlank { "Patient" }} (${patAgeSex.ifBlank { "-" }}) | <b>Mobile:</b> $patMobile ${if (abhaId.isNotBlank()) "| <b>ABHA:</b> $abhaId" else ""}<br/>
                              <b>Vitals:</b> BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | <b>Allergy:</b> <span style='color:red;'>$allergies</span><br/>
                              ${if (chiefComplaints.isNotBlank()) "<b>Chief Complaints:</b> $chiefComplaints<br/>" else ""}
                              ${if (specialtyNote.isNotBlank()) "<b>Specialty Note:</b> $specialtyNote<br/>" else ""}
                              <b>Diagnosis:</b> $diagnosis
                              ${if (labReportsNote.isNotBlank()) "<br/><b>Lab Reports:</b> $labReportsNote" else ""}
                            </div>
                            <h3>Rx Prescription</h3>
                            <table border='1' cellpadding='6' cellspacing='0' style='width:100%;border-collapse:collapse;font-size:13px;'>
                              <tr style='background:#E8F5E9;'><th>#</th><th>Medicine</th><th>Dose</th><th>Timing</th><th>Days</th><th>Notes</th></tr>
                              $medRows
                            </table>
                            ${if (advisedTests.isNotBlank()) "<div style='margin-top:10px;background:#E3F2FD;padding:8px;border-left:4px solid #1565C0;font-size:12px;'><b>Advised Tests:</b> $advisedTests</div>" else ""}
                            ${if (pathyaDiet.isNotBlank()) "<div style='margin-top:10px;background:#FFFDE7;padding:8px;border-left:4px solid #FBC02D;font-size:12px;'><b>Diet / Pathya:</b> $pathyaDiet</div>" else ""}
                            <div style='margin-top:12px;border:1px solid #ccc;padding:10px;border-radius:6px;font-size:13px;'>
                              <b>Billing ($payStatus):</b> Consult Rs. $consultVal + Procedures Rs. $procSum = <b>Total Rs. $grandTotalBill</b>
                              ${if (procRows.isNotEmpty()) "<ul>$procRows</ul>" else ""}
                            </div>
                            <p style='margin-top:10px;font-size:13px;color:#0D5C46;'><b>Follow-up:</b> $followUpDays</p>
                            <p style='margin-top:26px;text-align:right;font-style:italic;color:#0D5C46;'><b>$digitalSignatureText</b></p>
                            </body></html>
                        """.trimIndent()
                    }

                    fun buildCertificateHtml(title: String, body: String): String {
                        return """
                            <html><body style='font-family:sans-serif;padding:30px;'>
                            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;'>
                              <h2 style='color:#0D5C46;margin:0;'>[$clinicLogoBadge] $docName ($docQualification)</h2>
                              <p style='margin:2px 0;font-size:13px;'><b>Reg. No:</b> $docRegNo | <b>$clinicName ($clinicBranch)</b>, $clinicAddress | Ph: $clinicPhone</p>
                            </div>
                            <h2 style='text-align:center;text-decoration:underline;margin-top:24px;color:#0D5C46;'>$title</h2>
                            <p style='font-size:15px;line-height:1.8;margin-top:20px;'>$body</p>
                            <p style='margin-top:50px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b><br/>Reg. No: $docRegNo</p>
                            </body></html>
                        """.trimIndent()
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[$clinicLogoBadge] $docName", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                                    Text("$clinicBranch • $docSpecialty", fontSize = 11.sp, color = Color.DarkGray)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Exit") }
                            }
                            TabRow(selectedTabIndex = docTab) {
                                Tab(selected = docTab == 0, onClick = { docTab = 0 }, text = { Text("Rx + Letterhead", fontSize = 12.sp) })
                                Tab(selected = docTab == 1, onClick = { docTab = 1 }, text = { Text("Letterhead & Templates", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (docTab == 0) {
                            item {
                                if (interactionWarning.isNotEmpty()) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                                    ) {
                                        Text(interactionWarning, modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color(0xFFFFFDF8),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(2.dp, Color(0xFF0D5C46)),
                                    shadowElevation = 4.dp
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("LETTERHEAD • UPI: $upiPaymentId", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                            Button(
                                                onClick = { onPrintLetterheadHtml(buildLetterheadHtml()) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(30.dp)
                                            ) { Text("Print / PDF", fontSize = 11.sp) }
                                        }
                                        Divider(thickness = 2.dp, color = Color(0xFF0D5C46), modifier = Modifier.padding(vertical = 6.dp))
                                        Text("[$clinicLogoBadge] $docName ($docQualification)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                        Text("$docSpecialty | Reg: $docRegNo", fontSize = 11.sp)
                                        Text("$clinicName ($clinicBranch) - $clinicAddress | Ph: $clinicPhone", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Text(clinicTiming, fontSize = 10.sp, color = Color.DarkGray)

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text("Patient: ${patName.ifBlank { "____________" }} | Age/Sex: ${patAgeSex.ifBlank { "-" }} ${if (abhaId.isNotBlank()) "| ABHA: $abhaId" else ""}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | Allergy: $allergies", fontSize = 11.sp)
                                                if (chiefComplaints.isNotBlank()) Text("C/O: $chiefComplaints", fontSize = 11.sp)
                                                if (specialtyNote.isNotBlank()) Text("Specialty: $specialtyNote", fontSize = 11.sp, color = Color(0xFF1565C0))
                                                if (diagnosis.isNotBlank()) Text("Diagnosis: $diagnosis", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Rx", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                        rxDrugs.forEachIndexed { idx, drug ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("${idx + 1}. ${drug.name} - ${drug.dose} | ${drug.timing} | ${drug.duration}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                                TextButton(onClick = { rxDrugs.removeAt(idx) }, contentPadding = PaddingValues(0.dp)) {
                                                    Text("X", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                        if (rxDrugs.isEmpty()) {
                                            Text("Tap a Template below or add medicine...", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        if (advisedTests.isNotBlank()) {
                                            Text("Tests: $advisedTests", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0), modifier = Modifier.padding(top = 4.dp))
                                        }
                                        Divider(thickness = 1.dp, modifier = Modifier.padding(vertical = 6.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Bill ($payStatus): Rs. $grandTotalBill", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                                            Text(digitalSignatureText, fontSize = 10.sp, color = Color(0xFF0D5C46))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Certificates & Teleconsult:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                            onPrintLetterheadHtml(buildCertificateHtml("MEDICAL FITNESS CERTIFICATE", "This is to certify that <b>$pt</b> (${patAgeSex.ifBlank { "Adult" }}) has been examined on this date and found <b>MEDICALLY FIT</b>."))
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
                                            onPrintLetterheadHtml(buildCertificateHtml("SPECIALIST REFERRAL", "Kindly evaluate <b>$pt</b> referred for <b>$dg</b>. BP: $bpVal, Sugar: $sugarVal."))
                                        },
                                        modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                    ) { Text("Referral", fontSize = 10.sp) }
                                    OutlinedButton(
                                        onClick = {
                                            val pt = patName.ifBlank { "Patient" }
                                            onShareWhatsAppText(patMobile, "Namaste $pt, Video Consult with *$docName*: $teleConsultUrl")
                                            banner = "Video Consult link shared!"
                                        },
                                        modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                    ) { Text("Video", fontSize = 10.sp) }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                when {
                                    docSpecialty.equals("Dental", ignoreCase = true) -> {
                                        Text("FDI 32-Teeth Dental Chart:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            listOf("18", "16", "14", "11", "21", "24", "26", "28").forEach { tNo ->
                                                AssistChip(onClick = { specialtyNote = "Upper Tooth #$tNo (FDI)" }, label = { Text(tNo, fontSize = 9.sp) }, modifier = Modifier.weight(1f))
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            listOf("48", "46", "44", "41", "31", "34", "36", "38").forEach { tNo ->
                                                AssistChip(onClick = { specialtyNote = "Lower Tooth #$tNo (FDI)" }, label = { Text(tNo, fontSize = 9.sp) }, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    docSpecialty.equals("Ayurveda", ignoreCase = true) -> {
                                        Text("प्रकृती व पंचकर्म (Ayurveda):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("वात-पित्त", "पित्त-कफ", "वात-कफ", "पंचकर्म").forEach { pk ->
                                                AssistChip(onClick = { specialtyNote = pk }, label = { Text(pk, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    docSpecialty.equals("Homeopathy", ignoreCase = true) -> {
                                        Text("Homeopathy Potency:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("30C", "200C", "1M", "Q").forEach { pot ->
                                                AssistChip(onClick = { specialtyNote = "Potency $pot" }, label = { Text(pot, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    else -> {
                                        Text("Quick Allergy Tag:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("None", "Penicillin", "Sulfa", "NSAID").forEach { al ->
                                                AssistChip(onClick = { allergies = al }, label = { Text(al, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text("1-Tap Rx Templates:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                templates.chunked(2).forEach { pair ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        pair.forEach { tpl ->
                                            AssistChip(
                                                onClick = {
                                                    diagnosis = tpl.defaultDiagnosis
                                                    rxDrugs.clear()
                                                    rxDrugs.addAll(tpl.drugs)
                                                    banner = "Applied: ${tpl.templateName}"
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
                                OutlinedTextField(value = abhaId, onValueChange = { abhaId = it }, label = { Text("ABHA Health ID (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = bpVal, onValueChange = { bpVal = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = sugarVal, onValueChange = { sugarVal = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = weightVal, onValueChange = { weightVal = it }, label = { Text("Wt (kg)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = chiefComplaints, onValueChange = { chiefComplaints = it }, label = { Text("Chief Complaints (Fever, Acidity, Sugar, BP, Joint Pain...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                                if (aiSuggestedDiag.isNotEmpty() && diagnosis != aiSuggestedDiag) {
                                    Card(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                                        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("AI Co-Pilot Suggestion:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1565C0))
                                                Text(aiSuggestedDiag, fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    diagnosis = aiSuggestedDiag
                                                    if (advisedTests.isBlank()) advisedTests = aiSuggestedTests
                                                    if (aiSuggestedDiet.isNotBlank()) pathyaDiet = aiSuggestedDiet
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp), modifier = Modifier.height(30.dp)
                                            ) { Text("Apply All", fontSize = 10.sp) }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis (ICD-10)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                val sugDiag = if (diagnosis.length >= 2) smartDiagnosisDict.filter { it.contains(diagnosis, true) }.take(2) else emptyList()
                                if (sugDiag.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        sugDiag.forEach { sd -> AssistChip(onClick = { diagnosis = sd }, label = { Text(sd, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f)) }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = advisedTests, onValueChange = { advisedTests = it }, label = { Text("Advised Lab / Scan Tests") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = labReportsNote, onValueChange = { labReportsNote = it }, label = { Text("Previous Reports Note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = pathyaDiet, onValueChange = { pathyaDiet = it }, label = { Text("पथ्य-अपथ्य / Diet Plan") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Add Medicine:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("1 Tab", "2 Tab", "10 ml", "4 Globules").forEach { d ->
                                        FilterChip(selected = medDose == d, onClick = { medDose = d }, label = { Text(d, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("1-0-1", "1-1-1", "0-0-1", "1-0-0").forEach { tm ->
                                        FilterChip(selected = medTiming == tm, onClick = { medTiming = tm }, label = { Text(tm, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                    }
                                }
                                OutlinedTextField(value = medName, onValueChange = { medName = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                val sugMed = if (medName.length >= 2) smartMedicineDict.filter { it.contains(medName, true) }.take(2) else emptyList()
                                if (sugMed.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        sugMed.forEach { sm -> AssistChip(onClick = { medName = sm }, label = { Text(sm, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f)) }
                                    }
                                }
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
                                ) { Text("+ Add Medicine to Letterhead") }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Billing & Procedures:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(value = consultFeeInput, onValueChange = { consultFeeInput = it.filter { c -> c.isDigit() } }, label = { Text("Consult Fee (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                                    FilterChip(selected = payStatus == "Paid", onClick = { payStatus = "Paid" }, label = { Text("Paid") })
                                    FilterChip(selected = payStatus == "Pending", onClick = { payStatus = "Pending" }, label = { Text("Pending") })
                                }
                                procedureCatalog.forEach { proc ->
                                    val checked = selectedProcedures.contains(proc)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = checked, onCheckedChange = { if (it) selectedProcedures.add(proc) else selectedProcedures.remove(proc) })
                                        Text("${proc.title} - Rs. ${proc.fee}", fontSize = 13.sp)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Button(
                                        onClick = {
                                            if (patName.isNotBlank()) {
                                                val waMsg = "*$docName ($clinicName)*\nPatient: $patName\nDiagnosis: $diagnosis\nRx: ${rxDrugs.joinToString { "${it.name} (${it.dose} ${it.timing})" }}\nDiet: $pathyaDiet\nBill ($payStatus): Rs. $grandTotalBill"
                                                onShareWhatsAppText(patMobile, waMsg)
                                                banner = "Prescription shared on WhatsApp! Total: Rs. $grandTotalBill"
                                            } else banner = "Please enter Patient Name first."
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Share WhatsApp", fontSize = 12.sp) }
                                    OutlinedButton(
                                        onClick = { onPrintLetterheadHtml(buildLetterheadHtml()) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Print Letterhead", fontSize = 12.sp) }
                                }
                                if (banner.isNotEmpty()) {
                                    Text(banner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        } else {
                            var newTplName by remember { mutableStateOf("") }
                            var newTplDiag by remember { mutableStateOf("") }

                            item {
                                Text("Customize Letterhead & Doctor Profile:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Rx", "MD", "AY", "DN", "HM").forEach { badge ->
                                        FilterChip(selected = clinicLogoBadge == badge, onClick = { clinicLogoBadge = badge; saveState() }, label = { Text(badge, fontSize = 12.sp) })
                                    }
                                }
                                OutlinedTextField(value = docName, onValueChange = { docName = it; saveState() }, label = { Text("Doctor Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = docQualification, onValueChange = { docQualification = it; saveState() }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = docSpecialty, onValueChange = { docSpecialty = it; saveState() }, label = { Text("Specialty") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it; saveState() }, label = { Text("Council Reg. No.") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = clinicName, onValueChange = { clinicName = it; saveState() }, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = clinicBranch, onValueChange = { clinicBranch = it; saveState() }, label = { Text("Branch") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = clinicAddress, onValueChange = { clinicAddress = it; saveState() }, label = { Text("Clinic Address") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = clinicPhone, onValueChange = { clinicPhone = it; saveState() }, label = { Text("Clinic Phone") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = clinicTiming, onValueChange = { clinicTiming = it; saveState() }, label = { Text("OPD Timing") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = teleConsultUrl, onValueChange = { teleConsultUrl = it; saveState() }, label = { Text("Video Teleconsult URL") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = digitalSignatureText, onValueChange = { digitalSignatureText = it; saveState() }, label = { Text("Digital Signature") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = upiPaymentId, onValueChange = { upiPaymentId = it; saveState() }, label = { Text("UPI ID") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = defaultConsultFee, onValueChange = { defaultConsultFee = it; consultFeeInput = it; saveState() }, label = { Text("Default Consult Fee (Rs.)") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)

                                Divider(thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                                Text("Save Current Rx as Custom Template:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                OutlinedTextField(value = newTplName, onValueChange = { newTplName = it }, label = { Text("Template Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = newTplDiag, onValueChange = { newTplDiag = it }, label = { Text("Diagnosis") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                Button(
                                    onClick = {
                                        if (newTplName.isNotBlank() && rxDrugs.isNotEmpty()) {
                                            templates.add(0, ProRxTemplate(newTplName.trim(), docSpecialty, newTplDiag.ifBlank { diagnosis }, rxDrugs.toList()))
                                            newTplName = ""; newTplDiag = ""
                                            banner = "Custom Template Saved!"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                ) { Text("Save Custom Template") }
                                if (banner.isNotEmpty()) Text(banner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }

                "OWNER" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Text("Owner Master Control", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Code 976350 Verified • Step 2", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (isFreeLaunchMode) "100% FREE LAUNCH" else "PAID MODE", fontWeight = FontWeight.Bold)
                                    Switch(checked = isFreeLaunchMode, onCheckedChange = { isFreeLaunchMode = it; saveState() })
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { activePortal = "DOCTOR" }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Doctor Pro Cabin (Letterhead & Rx)") }
                            TextButton(onClick = { isOwnerMode = false; activePortal = "LOGIN" }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("Logout") }
                        }
                    }
                }

                else -> {
                    var patName by remember { mutableStateOf("") }
                    var patContact by remember { mutableStateOf("") }
                    var patCity by remember { mutableStateOf("Nagpur") }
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
                            Text(t(lang, "सर्व पॅथी डॉक्टर्स • हॉस्पिटल्स • लॅब्स", "सभी पैथी डॉक्टर्स • हॉस्पिटल • लैब", "Healthcare & Hospital OS"), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), shape = RoundedCornerShape(12.dp)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = consentAccepted, onCheckedChange = { consentAccepted = it; errText = ""; saveState() })
                                    Text(
                                        t(lang, "मी Privacy Policy, अटी व Location Access स्वीकारतो.", "मैं Privacy Policy और Location Access स्वीकार करता हूँ।", "I accept Privacy Policy, Terms & Location Access."),
                                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D5C46)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            TabRow(selectedTabIndex = loginTab) {
                                Tab(selected = loginTab == 0, onClick = { loginTab = 0; errText = "" }, text = { Text("Patient", fontSize = 12.sp) })
                                Tab(selected = loginTab == 1, onClick = { loginTab = 1; errText = "" }, text = { Text("Doctor", fontSize = 12.sp) })
                                Tab(selected = loginTab == 2, onClick = { loginTab = 2; errText = "" }, text = { Text("Reception", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            if (loginTab == 0) {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(t(lang, "रुग्ण लॉगिन (Mobile / Email)", "मरीज़ लॉगिन (Mobile / Email)", "Patient Login (Mobile / Email)"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(value = patName, onValueChange = { patName = it }, label = { Text(t(lang, "पूर्ण नाव", "पूरा नाम", "Full Name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(value = patContact, onValueChange = { patContact = it }, label = { Text("Mobile Number / Email ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(value = patCity, onValueChange = { patCity = it }, label = { Text(t(lang, "शहर / लोकेशन", "शहर / लोकेशन", "City / Location")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) errText = t(lang, "कृपया Privacy Policy व Location स्वीकार करा.", "कृपया Privacy Policy और Location स्वीकार करें।", "Please accept Privacy Policy & Location.")
                                                else if (patContact.isBlank()) errText = t(lang, "मोबाईल नंबर किंवा ईमेल टाका.", "मोबाइल नंबर या ईमेल दर्ज करें।", "Enter Mobile Number or Email.")
                                                else { isOwnerMode = false; activePortal = "DOCTOR" }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text(t(lang, "प्रवेश करा", "प्रवेश करें", "Continue")) }
                                    }
                                }
                            } else if (loginTab == 1) {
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
                                            OutlinedTextField(value = docSpecialty, onValueChange = { docSpecialty = it }, label = { Text("Specialty (Allopathy/Ayurveda/Dental/Homeo)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                    else if (docName.isBlank() || docRegNo.isBlank() || docIdInput.isBlank() || docPassInput.isBlank()) errText = "Please fill all * fields."
                                                    else {
                                                        docRegistered = true
                                                        savedDocId = docIdInput.trim()
                                                        savedDocPass = docPassInput
                                                        isNewDoc = false
                                                        saveState()
                                                        isOwnerMode = false
                                                        activePortal = "DOCTOR"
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
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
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
                                                if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                else if (recPinInput == receptionPin) { isOwnerMode = false; activePortal = "DOCTOR" }
                                                else errText = "Invalid Reception PIN!"
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text("Open Cabin") }
                                    }
                                }
                            }

                            if (errText.isNotEmpty()) Text(errText, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            TextButton(onClick = { showOwnerBox = !showOwnerBox }, modifier = Modifier.padding(top = 8.dp)) { Text("Owner Access") }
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
