package com.ayumitra.pro

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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

data class ProQueueToken(
    val tokenNo: Int,
    val patientName: String,
    val mobile: String,
    val ageSex: String,
    val visitType: String,
    val status: String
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

data class ProPatientRecord(
    val id: String,
    val date: String,
    val patientName: String,
    val abhaId: String,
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
    val labReportsNote: String,
    val pathyaDiet: String,
    val medicines: List<ProMedicineItem>,
    val procedures: List<ProProcedureCharge>,
    val consultationFee: Int,
    val totalBill: Int,
    val paymentStatus: String,
    val followUpDays: String
)

data class SubscribedHospital(
    val name: String,
    val city: String,
    val specialties: String,
    val phone: String,
    val opdTiming: String,
    val nextTokenAvailable: Int
)

data class LabTestPrice(
    val testName: String,
    val price: Int,
    val reportTime: String
)

data class SubscribedPathologyLab(
    val name: String,
    val city: String,
    val phone: String,
    val homeCollection: Boolean,
    val tests: List<LabTestPrice>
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
    var privacyAndLocationAccepted by remember { mutableStateOf(false) }
    var loginTab by remember { mutableStateOf(0) }

    val hospitals = remember {
        mutableStateListOf(
            SubscribedHospital("AyuMitra Multi-Specialty Hospital", "Nagpur", "Allopathy, Ayurveda, Panchakarma, ICU", "9823001122", "9 AM - 9 PM", 14),
            SubscribedHospital("Shree Dhanwantari Multispeciality", "Pune", "Medicine, Ortho, Dental, Ayurveda", "9822003344", "10 AM - 8 PM", 8),
            SubscribedHospital("City Care General & Dental Hospital", "Mumbai", "General Physician, Dental, Pediatrics", "9820005566", "24x7 OPD", 21)
        )
    }

    val pathologyLabs = remember {
        mutableStateListOf(
            SubscribedPathologyLab(
                name = "Metro Care Pathology & Diagnostics",
                city = "Nagpur",
                phone = "9823112233",
                homeCollection = true,
                tests = listOf(
                    LabTestPrice("Complete Blood Count (CBC)", 300, "4 Hours"),
                    LabTestPrice("Thyroid Profile (T3, T4, TSH)", 550, "6 Hours"),
                    LabTestPrice("Lipid Profile", 650, "6 Hours"),
                    LabTestPrice("HbA1c (Diabetes)", 450, "4 Hours")
                )
            ),
            SubscribedPathologyLab(
                name = "Accurate Bio-Clinical Lab",
                city = "Pune",
                phone = "9822445566",
                homeCollection = true,
                tests = listOf(
                    LabTestPrice("CBC + ESR", 350, "3 Hours"),
                    LabTestPrice("Liver Function Test (LFT)", 600, "6 Hours"),
                    LabTestPrice("Kidney Function Test (KFT)", 600, "6 Hours"),
                    LabTestPrice("Vitamin D3 & B12 Combo", 1200, "12 Hours")
                )
            )
        )
    }

    var docRegistered by remember { mutableStateOf(false) }
    var savedDocLoginId by remember { mutableStateOf("") }
    var savedDocPassword by remember { mutableStateOf("") }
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
                templateName = "Viral Fever / URI (Allopathy)",
                specialty = "Allopathy",
                defaultDiagnosis = "[J06.9] Acute Viral Upper Respiratory Tract Infection",
                drugs = listOf(
                    ProMedicineItem("Tab. Paracetamol 650mg", "1 Tab", "1-1-1 (SOS)", "3 Days", "After Food"),
                    ProMedicineItem("Tab. Cetirizine 10mg", "1 Tab", "0-0-1", "5 Days", "At Bedtime"),
                    ProMedicineItem("Cap. Pantoprazole 40mg", "1 Cap", "1-0-0", "5 Days", "Empty Stomach")
                )
            ),
            ProRxTemplate(
                templateName = "Dental RCT / Extraction Care",
                specialty = "Dental",
                defaultDiagnosis = "[K04.4] Acute Periapical Periodontitis",
                drugs = listOf(
                    ProMedicineItem("Tab. Amoxicillin 500mg + Clavulanic Acid", "1 Tab", "1-0-1", "5 Days", "After Food"),
                    ProMedicineItem("Tab. Aceclofenac 100mg + Paracetamol", "1 Tab", "1-0-1", "3 Days", "After Food"),
                    ProMedicineItem("Chlorhexidine Mouthwash", "10 ml", "1-0-1", "7 Days", "Warm Salt Rinse")
                )
            ),
            ProRxTemplate(
                templateName = "Amlapitta / Acidity (Ayurveda)",
                specialty = "Ayurveda",
                defaultDiagnosis = "[K21.9] Urdhwaga Amlapitta (Pitta Vriddhi)",
                drugs = listOf(
                    ProMedicineItem("Avipattikar Churna", "1 Tsp (5g)", "1-0-1", "7 Days", "Before Food with Water"),
                    ProMedicineItem("Sutshekhar Ras", "1 Tab", "1-0-1", "7 Days", "After Food"),
                    ProMedicineItem("Amalaki Rasayan", "1 Tsp", "1-0-0", "15 Days", "Morning")
                )
            ),
            ProRxTemplate(
                templateName = "Allergic Rhinitis (Homeopathy)",
                specialty = "Homeopathy",
                defaultDiagnosis = "[J30.9] Allergic Rhinitis / Sinus Sensitivity",
                drugs = listOf(
                    ProMedicineItem("Allium Cepa 30C", "4 Globules", "1-1-1", "7 Days", "15 min before food"),
                    ProMedicineItem("Arsenicum Album 200C", "4 Globules", "1-0-0", "5 Days", "Morning Empty Stomach")
                )
            )
        )
    }

    val opdQueue = remember {
        mutableStateListOf(
            ProQueueToken(1, "Rahul Deshmukh", "9823001100", "32y / M", "New Visit", "In Cabin"),
            ProQueueToken(2, "Sneha Kulkarni", "9823002200", "28y / F", "Follow-up", "Waiting")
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

    val patientRecords = remember { mutableStateListOf<ProPatientRecord>() }

    fun serializeFullVault(): String {
        val header = listOf(
            docName, docSpecialty, docQualification, docRegNo, clinicName, clinicBranch,
            clinicAddress, clinicPhone, clinicTiming, clinicLogoBadge, digitalSignatureText,
            upiPaymentId, teleConsultUrl, defaultConsultFee, receptionPin,
            isFreeLaunchMode.toString(), docRegistered.toString(), savedDocLoginId, savedDocPassword,
            privacyAndLocationAccepted.toString()
        ).joinToString("||")
        val recs = patientRecords.joinToString(";;") { r ->
            val medsStr = r.medicines.joinToString("~") { m -> "${m.name}^${m.dose}^${m.timing}^${m.duration}^${m.instruction}" }
            listOf(
                r.id, r.date, r.patientName, r.abhaId, r.mobile, r.ageSex, r.bp, r.sugar,
                r.weight, r.allergies, r.specialtyNote, r.chiefComplaints, r.diagnosis,
                r.advisedTests, r.labReportsNote, r.pathyaDiet, medsStr,
                r.consultationFee.toString(), r.totalBill.toString(), r.paymentStatus, r.followUpDays
            ).joinToString("|")
        }
        return "AYUPRO_GLOBAL_V1##$header##$recs"
    }

    fun restoreFromVault(raw: String): Boolean {
        if (!raw.startsWith("AYUPRO_GLOBAL_V1##") && !raw.startsWith("AYUPRO_FULL_V1##")) return false
        return try {
            val parts = raw.split("##")
            val h = parts[1].split("||")
            if (h.size >= 20) {
                docName = h[0]; docSpecialty = h[1]; docQualification = h[2]; docRegNo = h[3]
                clinicName = h[4]; clinicBranch = h[5]; clinicAddress = h[6]; clinicPhone = h[7]
                clinicTiming = h[8]; clinicLogoBadge = h[9]; digitalSignatureText = h[10]
                upiPaymentId = h[11]; teleConsultUrl = h[12]; defaultConsultFee = h[13]; receptionPin = h[14]
                isFreeLaunchMode = h[15].toBooleanStrictOrNull() ?: true
                docRegistered = h[16].toBooleanStrictOrNull() ?: false
                savedDocLoginId = h[17]
                savedDocPassword = h[18]
                privacyAndLocationAccepted = h[19].toBooleanStrictOrNull() ?: false
            }
            if (parts.size > 2 && parts[2].isNotBlank()) {
                patientRecords.clear()
                parts[2].split(";;").forEach { row ->
                    val f = row.split("|")
                    if (f.size >= 21) {
                        val meds = if (f[16].isBlank()) emptyList() else f[16].split("~").map { m ->
                            val mp = m.split("^")
                            ProMedicineItem(mp.getOrElse(0) { "" }, mp.getOrElse(1) { "" }, mp.getOrElse(2) { "" }, mp.getOrElse(3) { "" }, mp.getOrElse(4) { "" })
                        }
                        patientRecords.add(
                            ProPatientRecord(
                                id = f[0], date = f[1], patientName = f[2], abhaId = f[3], mobile = f[4], ageSex = f[5],
                                bp = f[6], sugar = f[7], weight = f[8], allergies = f[9], specialtyNote = f[10],
                                chiefComplaints = f[11], diagnosis = f[12], advisedTests = f[13], labReportsNote = f[14],
                                pathyaDiet = f[15], medicines = meds, procedures = emptyList(),
                                consultationFee = f[17].toIntOrNull() ?: 0, totalBill = f[18].toIntOrNull() ?: 0,
                                paymentStatus = f[19], followUpDays = f[20]
                            )
                        )
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    LaunchedEffect(initialSavedState) {
        if (initialSavedState.isNotBlank()) {
            restoreFromVault(initialSavedState)
        }
    }

    fun syncSave() {
        onSavePersistentState(serializeFullVault())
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
                "PATIENT" -> {
                    PatientHubScreen(
                        lang = lang,
                        onLangChange = { lang = it },
                        hospitals = hospitals,
                        labs = pathologyLabs,
                        patientRecords = patientRecords,
                        teleConsultUrl = teleConsultUrl,
                        onDial = onDialNumber,
                        onBack = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }
                    )
                }

                "RECEPTION" -> {
                    ReceptionDeskScreen(
                        lang = lang,
                        onLangChange = { lang = it },
                        clinicName = clinicName,
                        docName = docName,
                        docQualification = docQualification,
                        docRegNo = docRegNo,
                        clinicAddress = clinicAddress,
                        clinicPhone = clinicPhone,
                        digitalSignatureText = digitalSignatureText,
                        defaultFee = defaultConsultFee.toIntOrNull() ?: 400,
                        opdQueue = opdQueue,
                        hospitalBeds = hospitalBeds,
                        patientRecords = patientRecords,
                        onUpdateRecordStatus = { idx, newStatus ->
                            val old = patientRecords[idx]
                            patientRecords[idx] = old.copy(paymentStatus = newStatus)
                            syncSave()
                        },
                        onPrintDischargeHtml = onPrintLetterheadHtml,
                        onOpenTvDisplay = { activePortal = "TV_DISPLAY" },
                        onBack = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }
                    )
                }

                "TV_DISPLAY" -> {
                    SmartWaitingRoomTvScreen(
                        clinicName = clinicName,
                        docName = docName,
                        opdQueue = opdQueue,
                        onBack = { activePortal = "RECEPTION" }
                    )
                }

                "DOCTOR" -> {
                    DoctorProWorkspace(
                        lang = lang,
                        onLangChange = { lang = it },
                        isOwnerMode = isOwnerMode,
                        docName = docName,
                        onDocNameChange = { docName = it; syncSave() },
                        docSpecialty = docSpecialty,
                        onDocSpecialtyChange = { docSpecialty = it; syncSave() },
                        docQualification = docQualification,
                        onDocQualificationChange = { docQualification = it; syncSave() },
                        docRegNo = docRegNo,
                        onDocRegNoChange = { docRegNo = it; syncSave() },
                        clinicName = clinicName,
                        onClinicNameChange = { clinicName = it; syncSave() },
                        clinicBranch = clinicBranch,
                        onClinicBranchChange = { clinicBranch = it; syncSave() },
                        clinicAddress = clinicAddress,
                        onClinicAddressChange = { clinicAddress = it; syncSave() },
                        clinicPhone = clinicPhone,
                        onClinicPhoneChange = { clinicPhone = it; syncSave() },
                        clinicTiming = clinicTiming,
                        onClinicTimingChange = { clinicTiming = it; syncSave() },
                        clinicLogoBadge = clinicLogoBadge,
                        onClinicLogoBadgeChange = { clinicLogoBadge = it; syncSave() },
                        digitalSignatureText = digitalSignatureText,
                        onDigitalSignatureChange = { digitalSignatureText = it; syncSave() },
                        upiPaymentId = upiPaymentId,
                        onUpiPaymentIdChange = { upiPaymentId = it; syncSave() },
                        teleConsultUrl = teleConsultUrl,
                        onTeleConsultUrlChange = { teleConsultUrl = it; syncSave() },
                        defaultConsultFee = defaultConsultFee,
                        onConsultFeeChange = { defaultConsultFee = it; syncSave() },
                        receptionPin = receptionPin,
                        onReceptionPinChange = { receptionPin = it; syncSave() },
                        procedureCatalog = procedureCatalog,
                        templates = templates,
                        opdQueue = opdQueue,
                        hospitalBeds = hospitalBeds,
                        pharmacyStock = pharmacyStock,
                        patientRecords = patientRecords,
                        onRecordSaved = { syncSave() },
                        onRestoreBackupString = { raw ->
                            val ok = restoreFromVault(raw)
                            if (ok) syncSave()
                            ok
                        },
                        getBackupString = { serializeFullVault() },
                        onPrintHtml = onPrintLetterheadHtml,
                        onShareWhatsApp = onShareWhatsAppText,
                        onExportBackup = onExportBackupJson,
                        onBack = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }
                    )
                }

                "HOSPITAL_LAB" -> {
                    HospitalAndLabOnboardingScreen(
                        lang = lang,
                        onLangChange = { lang = it },
                        isFreeLaunchMode = isFreeLaunchMode,
                        hospitals = hospitals,
                        labs = pathologyLabs,
                        onBack = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }
                    )
                }

                "OWNER" -> {
                    OwnerMasterScreen(
                        lang = lang,
                        onLangChange = { lang = it },
                        isFreeLaunchMode = isFreeLaunchMode,
                        onToggleFreeMode = {
                            isFreeLaunchMode = it
                            syncSave()
                        },
                        docCount = if (docRegistered) 1 else 0,
                        hospitalCount = hospitals.size,
                        labCount = pathologyLabs.size,
                        occupiedBeds = hospitalBeds.count { it.isOccupied },
                        totalBeds = hospitalBeds.size,
                        rxCount = patientRecords.size,
                        totalRevenue = patientRecords.sumOf { it.totalBill },
                        onOpenDoctor = { activePortal = "DOCTOR" },
                        onOpenReception = { activePortal = "RECEPTION" },
                        onOpenTvDisplay = { activePortal = "TV_DISPLAY" },
                        onOpenPatient = { activePortal = "PATIENT" },
                        onOpenHospitalLab = { activePortal = "HOSPITAL_LAB" },
                        onLogout = {
                            isOwnerMode = false
                            activePortal = "LOGIN"
                        }
                    )
                }

                else -> {
                    var patName by remember { mutableStateOf("") }
                    var patContact by remember { mutableStateOf("") }
                    var patCity by remember { mutableStateOf("Nagpur") }

                    var isNewDoctorRegistration by remember { mutableStateOf(!docRegistered) }
                    var docLoginInput by remember { mutableStateOf(savedDocLoginId) }
                    var docPassInput by remember { mutableStateOf("") }

                    var recPinInput by remember { mutableStateOf("") }
                    var showOwnerPin by remember { mutableStateOf(false) }
                    var ownerPin by remember { mutableStateOf("") }
                    var failedAttempts by remember { mutableStateOf(0) }
                    var errorMsg by remember { mutableStateOf("") }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            LanguageSwitcherBar(lang = lang, onSelect = { lang = it })
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("AyuMitra Pro", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                t(
                                    lang,
                                    "सर्व पॅथी डॉक्टर्स • IPD हॉस्पिटल्स • पॅथॉलॉजी लॅब्स • आरोग्य सेवा",
                                    "सभी पैथी डॉक्टर्स • IPD हॉस्पिटल • पैथोलॉजी लैब • स्वास्थ्य सेवा",
                                    "Fast Clinical & Hospital OS • AI Co-Pilot • ABHA • IPD"
                                ),
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = privacyAndLocationAccepted,
                                        onCheckedChange = {
                                            privacyAndLocationAccepted = it
                                            errorMsg = ""
                                            syncSave()
                                        }
                                    )
                                    Text(
                                        t(
                                            lang,
                                            "मी Privacy Policy, अटी व जवळचे हॉस्पिटल/लॅब शोधण्यासाठी Location Access स्वीकारतो.",
                                            "मैं Privacy Policy, नियम और नजदीकी हॉस्पिटल/लैब खोजने हेतु Location Access स्वीकार करता हूँ।",
                                            "I accept the Privacy Policy, Terms & Location Access for nearby hospitals/labs."
                                        ),
                                        fontSize = 11.sp,
                                        color = Color(0xFF0D5C46),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            TabRow(selectedTabIndex = loginTab) {
                                Tab(selected = loginTab == 0, onClick = { loginTab = 0; errorMsg = "" }, text = { Text("Patient", fontSize = 12.sp) })
                                Tab(selected = loginTab == 1, onClick = { loginTab = 1; errorMsg = "" }, text = { Text("Doctor Pro", fontSize = 12.sp) })
                                Tab(selected = loginTab == 2, onClick = { loginTab = 2; errorMsg = "" }, text = { Text("Reception", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        item {
                            when (loginTab) {
                                0 -> {
                                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text(t(lang, "रुग्ण लॉगिन (Mobile / Email)", "मरीज़ लॉगिन (Mobile / Email)", "Patient Login (Mobile / Email)"), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            OutlinedTextField(value = patName, onValueChange = { patName = it }, label = { Text(t(lang, "तुमचे पूर्ण नाव", "आपका पूरा नाम", "Your Full Name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedTextField(value = patContact, onValueChange = { patContact = it }, label = { Text(t(lang, "मोबाईल नंबर किंवा Email ID", "मोबाइल नंबर या Email ID", "Mobile Number or Email ID")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedTextField(value = patCity, onValueChange = { patCity = it }, label = { Text(t(lang, "तुमचे शहर / लोकेशन (Auto-Detect)", "आपका शहर / लोकेशन", "Your City / Location")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Button(
                                                onClick = {
                                                    if (!privacyAndLocationAccepted) {
                                                        errorMsg = t(lang, "कृपया वर Privacy Policy व Location Access बॉक्सवर टिक करा.", "कृपया ऊपर Privacy Policy और Location Access स्वीकार करें।", "Please accept Privacy Policy & Location Access above.")
                                                    } else if (patContact.isBlank()) {
                                                        errorMsg = t(lang, "कृपया मोबाईल नंबर किंवा ईमेल टाका.", "कृपया मोबाइल नंबर या ईमेल दर्ज करें।", "Please enter Mobile Number or Email.")
                                                    } else {
                                                        isOwnerMode = false
                                                        activePortal = "PATIENT"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(50.dp)
                                            ) {
                                                Text(t(lang, "पुढे जा (हॉस्पिटल, लॅब व आरोग्य)", "आगे बढ़ें", "Continue to Patient Portal"))
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                FilterChip(
                                                    selected = !isNewDoctorRegistration,
                                                    onClick = { isNewDoctorRegistration = false; errorMsg = "" },
                                                    label = { Text("Quick Login (ID/Pass)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                FilterChip(
                                                    selected = isNewDoctorRegistration,
                                                    onClick = { isNewDoctorRegistration = true; errorMsg = "" },
                                                    label = { Text("1st Time Registration", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                if (isFreeLaunchMode) "100% Free Launch Offer • Zero-Lag Clinical OS"
                                                else "Doctor Pro Subscription • Rs. 499/Month",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))

                                            if (isNewDoctorRegistration) {
                                                OutlinedTextField(value = docName, onValueChange = { docName = it }, label = { Text("Doctor Full Name (Dr. ...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Select Specialty:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf("Allopathy", "Ayurveda", "Dental", "Homeopathy").forEach { sp ->
                                                        FilterChip(
                                                            selected = docSpecialty.equals(sp, ignoreCase = true),
                                                            onClick = { docSpecialty = sp },
                                                            label = { Text(sp, fontSize = 10.sp) },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it }, label = { Text("Medical / Dental / Council Reg. No. *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = docQualification, onValueChange = { docQualification = it }, label = { Text("Degree / Qualification (MBBS, BAMS, BDS...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = clinicName, onValueChange = { clinicName = it }, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = docLoginInput, onValueChange = { docLoginInput = it }, label = { Text("Create Login ID (Mobile / Email) *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Create Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Button(
                                                    onClick = {
                                                        if (!privacyAndLocationAccepted) {
                                                            errorMsg = "Please accept Privacy Policy & Location Access above."
                                                        } else if (docName.isBlank() || docRegNo.isBlank() || docLoginInput.isBlank() || docPassInput.isBlank()) {
                                                            errorMsg = "Please fill Name, Reg. No., Mobile/Email ID and Password."
                                                        } else {
                                                            docRegistered = true
                                                            savedDocLoginId = docLoginInput.trim()
                                                            savedDocPassword = docPassInput
                                                            isNewDoctorRegistration = false
                                                            syncSave()
                                                            isOwnerMode = false
                                                            activePortal = "DOCTOR"
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                                ) {
                                                    Text("Complete Registration & Open Cabin")
                                                }
                                            } else {
                                                OutlinedTextField(value = docLoginInput, onValueChange = { docLoginInput = it }, label = { Text("Mobile Number or Email ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Button(
                                                    onClick = {
                                                        if (!privacyAndLocationAccepted) {
                                                            errorMsg = "Please accept Privacy Policy & Location Access above."
                                                        } else if (!docRegistered) {
                                                            errorMsg = "No account found. Please complete 1st Time Registration first."
                                                            isNewDoctorRegistration = true
                                                        } else if (docLoginInput.trim().equals(savedDocLoginId, ignoreCase = true) && docPassInput == savedDocPassword) {
                                                            isOwnerMode = false
                                                            activePortal = "DOCTOR"
                                                        } else {
                                                            errorMsg = "Invalid Mobile/Email ID or Password!"
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                                ) {
                                                    Text("Fast Login to Doctor Cabin")
                                                }
                                            }
                                        }
                                    }
                                }
                                2 -> {
                                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                        Column(modifier = Modifier.padding(18.dp)) {
                                            Text("Clinic & Hospital Reception Desk", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                            Text("OPD Queue, Smart TV Display, IPD Discharge & Billing (PIN: 1234)", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            OutlinedTextField(
                                                value = recPinInput,
                                                onValueChange = { if (it.length <= 4) recPinInput = it },
                                                label = { Text("Reception Staff PIN") },
                                                visualTransformation = PasswordVisualTransformation(),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    if (!privacyAndLocationAccepted) {
                                                        errorMsg = "Please accept Privacy Policy & Location Access above."
                                                    } else if (recPinInput == receptionPin) {
                                                        isOwnerMode = false
                                                        activePortal = "RECEPTION"
                                                    } else {
                                                        errorMsg = "Invalid Reception PIN!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Text("Open Reception Desk")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            if (errorMsg.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    if (!privacyAndLocationAccepted) {
                                        errorMsg = "Please accept Privacy Policy & Location Access above."
                                    } else {
                                        isOwnerMode = false
                                        activePortal = "HOSPITAL_LAB"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (isFreeLaunchMode) "Hospital & Pathology Lab Free Registration" else "Hospital / Pathology Lab Subscription Portal")
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = { showOwnerPin = !showOwnerPin }) {
                                Text("Owner Admin Access (Master Control)", fontWeight = FontWeight.Bold)
                            }
                            if (showOwnerPin) {
                                OutlinedTextField(
                                    value = ownerPin,
                                    onValueChange = { if (it.length <= 6) ownerPin = it },
                                    label = { Text("Secret 6-Digit Owner Code") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = failedAttempts < 3
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (failedAttempts >= 3) {
                                            errorMsg = "Security Lockout! Restart app to try again."
                                        } else if (ownerPin == "976350") {
                                            failedAttempts = 0
                                            ownerPin = ""
                                            isOwnerMode = true
                                            activePortal = "OWNER"
                                        } else {
                                            failedAttempts++
                                            ownerPin = ""
                                            errorMsg = if (failedAttempts >= 3) "Locked after 3 wrong attempts!" else "Invalid Owner Code! (${3 - failedAttempts} attempts left)"
                                        }
                                    },
                                    enabled = failedAttempts < 3,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Unlock Owner Control")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSwitcherBar(lang: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("mr" to "मराठी", "hi" to "हिन्दी", "en" to "English").forEach { (code, label) ->
            if (lang == code) {
                Button(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(38.dp), contentPadding = PaddingValues(0.dp)) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(38.dp), contentPadding = PaddingValues(0.dp)) {
                    Text(label, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun SmartWaitingRoomTvScreen(
    clinicName: String,
    docName: String,
    opdQueue: List<ProQueueToken>,
    onBack: () -> Unit
) {
    val activeToken = opdQueue.firstOrNull { it.status == "In Cabin" } ?: opdQueue.firstOrNull()
    val waitingList = opdQueue.filter { it != activeToken }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("LIVE OPD TOKEN BOARD", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = onBack) { Text("<- Close TV") }
            }
            Text(clinicName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Consulting Doctor: $docName", fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NOW SERVING IN CABIN", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        if (activeToken != null) "TOKEN #${activeToken.tokenNo}" else "NO ACTIVE TOKEN",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp
                    )
                    if (activeToken != null) {
                        Text("${activeToken.patientName} (${activeToken.visitType})", color = Color.White, fontSize = 18.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("NEXT IN QUEUE (${waitingList.size} Waiting):", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
        }
        items(waitingList) { q ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Token #${q.tokenNo} - ${q.patientName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(q.visitType, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ReceptionDeskScreen(
    lang: String,
    onLangChange: (String) -> Unit,
    clinicName: String,
    docName: String,
    docQualification: String,
    docRegNo: String,
    clinicAddress: String,
    clinicPhone: String,
    digitalSignatureText: String,
    defaultFee: Int,
    opdQueue: MutableList<ProQueueToken>,
    hospitalBeds: MutableList<ProHospitalBed>,
    patientRecords: MutableList<ProPatientRecord>,
    onUpdateRecordStatus: (Int, String) -> Unit,
    onPrintDischargeHtml: (String) -> Unit,
    onOpenTvDisplay: () -> Unit,
    onBack: () -> Unit
) {
    var pName by remember { mutableStateOf("") }
    var pMob by remember { mutableStateOf("") }
    var pAge by remember { mutableStateOf("") }
    var vType by remember { mutableStateOf("New Visit") }
    var admitPatientInput by remember { mutableStateOf("") }
    var admitDaysInput by remember { mutableStateOf("2") }

    val totalCollected = patientRecords.filter { it.paymentStatus == "Paid" }.sumOf { it.totalBill }
    val totalPending = patientRecords.filter { it.paymentStatus != "Paid" }.sumOf { it.totalBill }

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
              <b>Condition at Discharge:</b> Hemodynamically Stable & Improved
            </div>
            <div style='border:1px solid #ccc;padding:12px;border-radius:6px;font-size:14px;'>
              <b>IPD Final Hospitalization Bill:</b> Rs. $bedTotal (Paid & Settled)
            </div>
            <p style='margin-top:36px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b></p>
            </body></html>
        """.trimIndent()
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            LanguageSwitcherBar(lang = lang, onSelect = onLangChange)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Reception & IPD Desk - $clinicName", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                TextButton(onClick = onBack) { Text("<- Exit") }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Doctor: $docName | Fee: Rs. $defaultFee", fontSize = 12.sp)
                OutlinedButton(onClick = onOpenTvDisplay, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Text("Smart TV Queue", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Paid Collection", fontSize = 11.sp)
                        Text("Rs. $totalCollected", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20))
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Pending Dues", fontSize = 11.sp)
                        Text("Rs. $totalPending", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Issue New OPD Token:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Patient Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = pMob, onValueChange = { pMob = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = pAge, onValueChange = { pAge = it }, label = { Text("Age/Sex") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vType == "New Visit", onClick = { vType = "New Visit" }, label = { Text("New Visit") })
                FilterChip(selected = vType == "Follow-up", onClick = { vType = "Follow-up" }, label = { Text("Follow-up") })
                FilterChip(selected = vType == "Video Consult", onClick = { vType = "Video Consult" }, label = { Text("Video") })
            }
            Button(
                onClick = {
                    if (pName.isNotBlank()) {
                        opdQueue.add(ProQueueToken(opdQueue.size + 1, pName, pMob, pAge, vType, "Waiting"))
                        pName = ""; pMob = ""; pAge = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Generate Token #${opdQueue.size + 1}")
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text("IPD Ward, Bed Allotment & Discharge Summary (${hospitalBeds.count { !it.isOccupied }} Available):", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = admitPatientInput, onValueChange = { admitPatientInput = it }, label = { Text("Patient Name") }, modifier = Modifier.weight(2f), singleLine = true)
                OutlinedTextField(value = admitDaysInput, onValueChange = { admitDaysInput = it.filter { c -> c.isDigit() } }, label = { Text("Days") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        itemsIndexed(hospitalBeds) { idx, bed ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = if (bed.isOccupied) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
            ) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${bed.bedId} - ${bed.wardType} (Rs. ${bed.dailyCharge}/day)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(if (bed.isOccupied) "Patient: ${bed.patientName} (${bed.daysAdmitted}d = Rs. ${bed.dailyCharge * bed.daysAdmitted})" else "Status: AVAILABLE", fontSize = 12.sp)
                    }
                    if (bed.isOccupied) {
                        OutlinedButton(onClick = {
                            onPrintDischargeHtml(buildIpdDischargeHtml(bed))
                            hospitalBeds[idx] = bed.copy(patientName = "", daysAdmitted = 1, isOccupied = false)
                        }) {
                            Text("Discharge & Print", fontSize = 10.sp)
                        }
                    } else {
                        Button(onClick = {
                            val pt = admitPatientInput.ifBlank { "Admitted Patient" }
                            val d = admitDaysInput.toIntOrNull() ?: 1
                            hospitalBeds[idx] = bed.copy(patientName = pt, daysAdmitted = d, isOccupied = true)
                            admitPatientInput = ""
                        }) {
                            Text("Admit", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text("Active OPD Queue (${opdQueue.size}):", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        itemsIndexed(opdQueue) { qIdx, q ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Token #${q.tokenNo} - ${q.patientName} (${q.ageSex})", fontWeight = FontWeight.Bold)
                        Text("Type: ${q.visitType} | Status: ${q.status}", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = { opdQueue[qIdx] = q.copy(status = "In Cabin") }) {
                        Text("Send In", fontSize = 11.sp)
                    }
                }
            }
        }

        if (patientRecords.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Text("Billing Counter (Mark Pending Bills as Paid):", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            itemsIndexed(patientRecords) { idx, rec ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rec.patientName} - Rs. ${rec.totalBill}", fontWeight = FontWeight.Bold)
                            Text("Status: ${rec.paymentStatus}", fontSize = 12.sp, color = if (rec.paymentStatus == "Paid") Color(0xFF1B5E20) else MaterialTheme.colorScheme.error)
                        }
                        if (rec.paymentStatus != "Paid") {
                            Button(onClick = { onUpdateRecordStatus(idx, "Paid") }) {
                                Text("Mark Paid", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PatientHubScreen(
    lang: String,
    onLangChange: (String) -> Unit,
    hospitals: List<SubscribedHospital>,
    labs: List<SubscribedPathologyLab>,
    patientRecords: List<ProPatientRecord>,
    teleConsultUrl: String,
    onDial: (String) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    var cityFilter by remember { mutableStateOf("") }
    var selectedLab by remember { mutableStateOf<SubscribedPathologyLab?>(null) }
    var bookedAlert by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            LanguageSwitcherBar(lang = lang, onSelect = onLangChange)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(t(lang, "रुग्ण आरोग्य व ABHA लॉकर", "मरीज़ स्वास्थ्य और ABHA लॉकर", "Patient Care & ABHA Locker"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = onBack) { Text("<- Back") }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Emergency Ambulance / SOS (108 / 112)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = { onDial("108") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Call 108", fontSize = 11.sp)
                    }
                }
            }

            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Hospitals", fontSize = 12.sp) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Labs", fontSize = 12.sp) })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Health Locker", fontSize = 12.sp) })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Lifestyle", fontSize = 12.sp) })
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (tab == 0 || tab == 1) {
                OutlinedTextField(
                    value = cityFilter,
                    onValueChange = { cityFilter = it },
                    label = { Text(t(lang, "तुमचे शहर / लोकेशन शोधा (Nagpur, Pune)", "अपना शहर / लोकेशन खोजें", "Filter by City / Location")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (bookedAlert.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth()) {
                    Text(bookedAlert, modifier = Modifier.padding(12.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        when (tab) {
            0 -> {
                val filteredHosp = hospitals.filter { cityFilter.isBlank() || it.city.contains(cityFilter, ignoreCase = true) || it.name.contains(cityFilter, ignoreCase = true) }
                items(filteredHosp) { hosp ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(hosp.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Text(hosp.city, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            Text("Departments: ${hosp.specialties}", fontSize = 12.sp)
                            Text("OPD: ${hosp.opdTiming} | Phone: ${hosp.phone}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { bookedAlert = "${hosp.name} येथे तुमचा OPD नंबर #${hosp.nextTokenAvailable} लागला आहे!" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("OPD #${hosp.nextTokenAvailable}", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { bookedAlert = "Video Consult Link: $teleConsultUrl" },
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("Video", fontSize = 11.sp)
                                }
                                OutlinedButton(onClick = { onDial(hosp.phone) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                    Text("Call", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val filteredLabs = labs.filter { cityFilter.isBlank() || it.city.contains(cityFilter, ignoreCase = true) || it.name.contains(cityFilter, ignoreCase = true) }
                items(filteredLabs) { lab ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(lab.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Text(lab.city, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                            }
                            Text("Phone: ${lab.phone} | ${if (lab.homeCollection) "Home Collection" else "Walk-in"}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { selectedLab = if (selectedLab == lab) null else lab },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (selectedLab == lab) "Hide Test Charges" else "View Lab Test Charges (${lab.tests.size} Tests)", fontSize = 12.sp)
                            }
                            if (selectedLab == lab) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(thickness = 1.dp)
                                lab.tests.forEach { test ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(test.testName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text("Report: ${test.reportTime}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Text("Rs. ${test.price}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Divider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                                }
                                OutlinedButton(onClick = { onDial(lab.phone) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                    Text("Call Lab for Test Booking")
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Text("ABHA Digital Health Locker & Vaccination Schedule:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (patientRecords.isEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text("तुमची सर्व डिजिटल प्रिस्क्रिप्शन आणि लॅब रिपोर्ट्स इथे सुरक्षित राहतील.", modifier = Modifier.padding(14.dp), fontSize = 13.sp)
                        }
                    }
                }
                items(patientRecords) { rec ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${rec.patientName} (${rec.date}) ${if (rec.abhaId.isNotBlank()) "• ABHA: ${rec.abhaId}" else ""}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Diagnosis: ${rec.diagnosis} | Vitals: BP ${rec.bp}, Sugar ${rec.sugar}", fontSize = 12.sp)
                            Text("Medicines: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp, color = Color(0xFF0D5C46))
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Adult & Child Vaccination Reminder:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1565C0))
                            Text("- Tetanus / Td Booster: Every 10 Years\n- Annual Influenza (Flu) Vaccine: Recommended\n- Hepatitis B & Pneumococcal: Check with Doctor", fontSize = 12.sp)
                        }
                    }
                }
            }

            3 -> {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("आयुर्वेदिक निरोगी जीवनशैली मार्गदर्शक", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("- दिनचर्या: सूर्योदयापूर्वी उठणे, कोमट पाणी पिणे व १५ मिनिटे प्राणायाम करणे.\n- ऋतुचर्या व सात्त्विक आहार: ऋतूनुसार ताजे अन्न घेणे आणि जंक फूड टाळणे.\n- योग्य निद्रा: रात्री वेळेवर झोपणे.\n\nटीप: हा विभाग फक्त निरोगी जीवनशैलीसाठी आहे; उपचारांसाठी डॉक्टरांचा सल्ला घ्या.", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorProWorkspace(
    lang: String,
    onLangChange: (String) -> Unit,
    isOwnerMode: Boolean,
    docName: String,
    onDocNameChange: (String) -> Unit,
    docSpecialty: String,
    onDocSpecialtyChange: (String) -> Unit,
    docQualification: String,
    onDocQualificationChange: (String) -> Unit,
    docRegNo: String,
    onDocRegNoChange: (String) -> Unit,
    clinicName: String,
    onClinicNameChange: (String) -> Unit,
    clinicBranch: String,
    onClinicBranchChange: (String) -> Unit,
    clinicAddress: String,
    onClinicAddressChange: (String) -> Unit,
    clinicPhone: String,
    onClinicPhoneChange: (String) -> Unit,
    clinicTiming: String,
    onClinicTimingChange: (String) -> Unit,
    clinicLogoBadge: String,
    onClinicLogoBadgeChange: (String) -> Unit,
    digitalSignatureText: String,
    onDigitalSignatureChange: (String) -> Unit,
    upiPaymentId: String,
    onUpiPaymentIdChange: (String) -> Unit,
    teleConsultUrl: String,
    onTeleConsultUrlChange: (String) -> Unit,
    defaultConsultFee: String,
    onConsultFeeChange: (String) -> Unit,
    receptionPin: String,
    onReceptionPinChange: (String) -> Unit,
    procedureCatalog: MutableList<ProProcedureCharge>,
    templates: MutableList<ProRxTemplate>,
    opdQueue: MutableList<ProQueueToken>,
    hospitalBeds: MutableList<ProHospitalBed>,
    pharmacyStock: MutableList<ProPharmacyStock>,
    patientRecords: MutableList<ProPatientRecord>,
    onRecordSaved: () -> Unit,
    onRestoreBackupString: (String) -> Boolean,
    getBackupString: () -> String,
    onPrintHtml: (String) -> Unit,
    onShareWhatsApp: (String, String) -> Unit,
    onExportBackup: (String) -> Unit,
    onBack: () -> Unit
) {
    var workspaceTab by remember { mutableStateOf(0) }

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
            "Tab. Aceclofenac 100mg + Paracetamol", "Tab. Metronidazole 400mg", "Chlorhexidine Mouthwash",
            "Avipattikar Churna", "Sutshekhar Ras", "Triphala Churna", "Ashwagandha Churna",
            "Chandraprabha Vati", "Arogyavardhini Vati", "Punarnavadi Mandoor", "Sitopaladi Churna",
            "Arsenicum Album 200C", "Allium Cepa 30C", "Nux Vomica 30C", "Belladonna 30C", "Rhus Tox 200C"
        )
    }
    val smartDiagnosisDict = remember {
        listOf(
            "[J06.9] Acute Viral Upper Respiratory Tract Infection", "[I10] Essential Hypertension (Stage 1)",
            "[E11] Type 2 Diabetes Mellitus", "[K29.7] Acute Gastritis / GERD", "[K21.9] Urdhwaga Amlapitta (Pitta Vriddhi)",
            "[M19.9] Sandhivata (Osteoarthritis)", "[K04.4] Acute Periapical Periodontitis", "[J30.9] Allergic Rhinitis"
        )
    }

    var banner by remember { mutableStateOf("") }
    var restorePasteBox by remember { mutableStateOf("") }
    var emrSearchQuery by remember { mutableStateOf("") }

    val procSum = selectedProcedures.sumOf { it.fee }
    val consultVal = consultFeeInput.toIntOrNull() ?: 0
    val grandTotalBill = consultVal + procSum
    val interactionWarning = detectDrugInteractionWarning(rxDrugs, allergies)
    val aiSuggestedDiag = suggestDiagnosisForComplaint(chiefComplaints)
    val aiSuggestedTests = suggestTestsForComplaint(chiefComplaints)
    val aiSuggestedDiet = suggestDietForComplaint(chiefComplaints)

    val totalRevenue = patientRecords.sumOf { it.totalBill }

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
                <b>Scan / UPI Pay</b><br/>$upiPaymentId
              </div>
            </div>
            <div style='background:#F1F8E9;padding:10px;margin:12px 0;border-radius:6px;font-size:13px;'>
              <b>Patient:</b> ${patName.ifBlank { "Patient" }} (${patAgeSex.ifBlank { "-" }}) | <b>Mobile:</b> $patMobile ${if (abhaId.isNotBlank()) "| <b>ABHA ID:</b> $abhaId" else ""}<br/>
              <b>Vitals:</b> BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | <b>Allergies:</b> <span style='color:red;'>$allergies</span><br/>
              ${if (chiefComplaints.isNotBlank()) "<b>Chief Complaints:</b> $chiefComplaints<br/>" else ""}
              ${if (specialtyNote.isNotBlank()) "<b>Clinical Specialty Note:</b> $specialtyNote<br/>" else ""}
              <b>Diagnosis (ICD-10):</b> $diagnosis
              ${if (labReportsNote.isNotBlank()) "<br/><b>Lab / Scan Reports:</b> $labReportsNote" else ""}
            </div>
            <h3>Rx Prescription</h3>
            <table border='1' cellpadding='6' cellspacing='0' style='width:100%;border-collapse:collapse;font-size:13px;'>
              <tr style='background:#E8F5E9;'><th>#</th><th>Medicine</th><th>Dose</th><th>Timing</th><th>Days</th><th>Notes</th></tr>
              $medRows
            </table>
            ${if (advisedTests.isNotBlank()) "<div style='margin-top:10px;background:#E3F2FD;padding:8px;border-left:4px solid #1565C0;font-size:12px;'><b>Advised Lab / Radiology Tests:</b> $advisedTests</div>" else ""}
            ${if (pathyaDiet.isNotBlank()) "<div style='margin-top:10px;background:#FFFDE7;padding:8px;border-left:4px solid #FBC02D;font-size:12px;'><b>पथ्य-अपथ्य / Diet & Care Instructions:</b> $pathyaDiet</div>" else ""}
            <div style='margin-top:12px;border:1px solid #ccc;padding:10px;border-radius:6px;font-size:13px;'>
              <b>Billing Receipt ($payStatus):</b> Consultation Rs. $consultVal + Procedures Rs. $procSum = <b>Total Rs. $grandTotalBill</b>
              ${if (procRows.isNotEmpty()) "<ul>$procRows</ul>" else ""}
            </div>
            <p style='margin-top:10px;font-size:13px;color:#0D5C46;'><b>Follow-up:</b> $followUpDays</p>
            <p style='margin-top:26px;text-align:right;font-style:italic;color:#0D5C46;'><b>$digitalSignatureText</b></p>
            </body></html>
        """.trimIndent()
    }

    fun buildMedicalCertificateHtml(certTitle: String, certBody: String): String {
        return """
            <html><body style='font-family:sans-serif;padding:30px;'>
            <div style='border-bottom:3px solid #0D5C46;padding-bottom:10px;'>
              <h2 style='color:#0D5C46;margin:0;'>[$clinicLogoBadge] $docName ($docQualification)</h2>
              <p style='margin:2px 0;font-size:13px;'><b>Reg. No:</b> $docRegNo | <b>$clinicName ($clinicBranch)</b>, $clinicAddress | Ph: $clinicPhone</p>
            </div>
            <h2 style='text-align:center;text-decoration:underline;margin-top:24px;color:#0D5C46;'>$certTitle</h2>
            <p style='font-size:15px;line-height:1.8;margin-top:20px;'>$certBody</p>
            <p style='margin-top:50px;text-align:right;color:#0D5C46;'><b>$digitalSignatureText</b><br/>Reg. No: $docRegNo</p>
            </body></html>
        """.trimIndent()
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            LanguageSwitcherBar(lang = lang, onSelect = onLangChange)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("[$clinicLogoBadge] $docName", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Text(clinicBranch, fontSize = 11.sp, color = Color.DarkGray)
                }
                TextButton(onClick = onBack) { Text(if (isOwnerMode) "<- Owner" else "<- Logout") }
            }

            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Patients: ${patientRecords.size}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0D5C46))
                    Text("IPD Beds: ${hospitalBeds.count { it.isOccupied }}/${hospitalBeds.size}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1565C0))
                    Text("Billing: Rs. $totalRevenue", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1B5E20))
                }
            }

            ScrollableTabRow(selectedTabIndex = workspaceTab, edgePadding = 0.dp) {
                Tab(selected = workspaceTab == 0, onClick = { workspaceTab = 0 }, text = { Text("Rx + AI Co-Pilot", fontSize = 12.sp) })
                Tab(selected = workspaceTab == 1, onClick = { workspaceTab = 1 }, text = { Text("Queue (${opdQueue.size})", fontSize = 12.sp) })
                Tab(selected = workspaceTab == 2, onClick = { workspaceTab = 2 }, text = { Text("Pharmacy & IPD", fontSize = 12.sp) })
                Tab(selected = workspaceTab == 3, onClick = { workspaceTab = 3 }, text = { Text("Branch & Templates", fontSize = 12.sp) })
                Tab(selected = workspaceTab == 4, onClick = { workspaceTab = 4 }, text = { Text("EMR & Audit", fontSize = 12.sp) })
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (workspaceTab) {
            0 -> {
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
                                Text("CUSTOM LETTERHEAD • UPI: $upiPaymentId", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                Button(
                                    onClick = { onPrintHtml(buildLetterheadHtml()) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Print / PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Divider(thickness = 2.dp, color = Color(0xFF0D5C46), modifier = Modifier.padding(vertical = 6.dp))
                            Text("[$clinicLogoBadge] $docName ($docQualification)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                            Text("$docSpecialty | Reg: $docRegNo", fontSize = 11.sp)
                            Text("$clinicName ($clinicBranch) - $clinicAddress | Ph: $clinicPhone", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(clinicTiming, fontSize = 10.sp, color = Color.DarkGray)

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("Patient: ${patName.ifBlank { "____________" }} | Age/Sex: ${patAgeSex.ifBlank { "-" }} ${if (abhaId.isNotBlank()) "| ABHA: $abhaId" else ""}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("BP: $bpVal | Sugar: $sugarVal | Wt: $weightVal | Allergy: $allergies", fontSize = 11.sp)
                                    if (chiefComplaints.isNotBlank()) Text("C/O: $chiefComplaints", fontSize = 11.sp)
                                    if (specialtyNote.isNotBlank()) Text("Specialty Note: $specialtyNote", fontSize = 11.sp, color = Color(0xFF1565C0))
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
                                Text("Select a 1-Tap Template or add medicine below...", fontSize = 11.sp, color = Color.Gray)
                            }
                            if (advisedTests.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Advised Tests: $advisedTests", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(thickness = 1.dp)
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Bill ($payStatus): Rs. $grandTotalBill", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                                Text(digitalSignatureText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D5C46))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1-Tap Official Medical Certificates & Teleconsult:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = {
                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                onPrintHtml(buildMedicalCertificateHtml("MEDICAL FITNESS CERTIFICATE", "This is to certify that <b>$pt</b> (${patAgeSex.ifBlank { "Adult" }}) has been examined by me on this date. Clinically, he/she is found <b>MEDICALLY FIT</b> to resume normal duties/studies."))
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text("Fitness", fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                val dg = diagnosis.ifBlank { "Acute Medical Illness" }
                                onPrintHtml(buildMedicalCertificateHtml("MEDICAL REST / SICK LEAVE CERTIFICATE", "This is to certify that <b>$pt</b> (${patAgeSex.ifBlank { "Adult" }}) is under my treatment for <b>$dg</b> and is advised complete medical rest for <b>$followUpDays</b> for recovery."))
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text("Sick Leave", fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pt = patName.ifBlank { "Mr./Ms. Patient" }
                                val dg = diagnosis.ifBlank { "Further Specialist Evaluation" }
                                onPrintHtml(buildMedicalCertificateHtml("SPECIALIST REFERRAL NOTE", "Respected Sir/Madam,<br/>Kindly evaluate and manage <b>$pt</b> (${patAgeSex.ifBlank { "Adult" }}) referred from our clinic for <b>$dg</b>. Vitals: BP $bpVal, Sugar $sugarVal."))
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text("Referral", fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pt = patName.ifBlank { "Patient" }
                                val linkMsg = "Namaste $pt, join your Video Consultation with *$docName ($clinicName)* here: $teleConsultUrl"
                                onShareWhatsApp(patMobile, linkMsg)
                                banner = "Video Consult Link sent on WhatsApp!"
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp)
                        ) {
                            Text("Video", fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    when {
                        docSpecialty.equals("Dental", ignoreCase = true) -> {
                            Text("Interactive FDI 32-Teeth Dental Chart:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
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
                            Text("प्रकृती, अग्नि व पंचकर्म परीक्षक (Ayurveda):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("वात-पित्त प्रकृती", "पित्त-कफ प्रकृती", "वात-कफ प्रकृती", "पंचकर्म: बस्ती/विरेचन").forEach { pk ->
                                    AssistChip(onClick = { specialtyNote = pk }, label = { Text(pk.take(10), fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        docSpecialty.equals("Homeopathy", ignoreCase = true) -> {
                            Text("Homeopathy Potency Quick-Select:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("Potency 30C", "Potency 200C", "Potency 1M", "Mother Tincture Q").forEach { pot ->
                                    AssistChip(onClick = { specialtyNote = pot }, label = { Text(pot, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        else -> {
                            Text("Quick Drug Allergy Alert Tag:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("No Known Allergy", "Penicillin Allergy", "Sulfa Allergy", "NSAID Allergy").forEach { al ->
                                    AssistChip(onClick = { allergies = al }, label = { Text(al.take(11), fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1-Tap Clinical Templates:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    templates.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { tpl ->
                                AssistChip(
                                    onClick = {
                                        diagnosis = tpl.defaultDiagnosis
                                        rxDrugs.clear()
                                        rxDrugs.addAll(tpl.drugs)
                                        banner = "Applied Template: ${tpl.templateName}"
                                    },
                                    modifier = Modifier.weight(1f),
                                    label = { Text(tpl.templateName.take(18), fontSize = 11.sp, maxLines = 1) }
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
                    OutlinedTextField(value = abhaId, onValueChange = { abhaId = it }, label = { Text("14-Digit ABHA Health ID (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = bpVal, onValueChange = { bpVal = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = sugarVal, onValueChange = { sugarVal = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = weightVal, onValueChange = { weightVal = it }, label = { Text("Wt (kg)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = chiefComplaints, onValueChange = { chiefComplaints = it }, label = { Text("Chief Complaints (Fever, Acidity, Sugar, BP, Joint Pain...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    if (aiSuggestedDiag.isNotEmpty() && diagnosis != aiSuggestedDiag) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                        ) {
                            Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("AI Co-Pilot (Diagnosis + Diet + Lab):", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1565C0))
                                    Text(aiSuggestedDiag, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = {
                                        diagnosis = aiSuggestedDiag
                                        if (advisedTests.isBlank()) advisedTests = aiSuggestedTests
                                        if (aiSuggestedDiet.isNotBlank()) pathyaDiet = aiSuggestedDiet
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Apply All", fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Clinical Diagnosis & ICD-10 (निदान)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val matchedDiag = if (diagnosis.length >= 2) smartDiagnosisDict.filter { it.contains(diagnosis, ignoreCase = true) && !it.equals(diagnosis, ignoreCase = true) }.take(2) else emptyList()
                    if (matchedDiag.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            matchedDiag.forEach { dSug ->
                                AssistChip(onClick = { diagnosis = dSug }, label = { Text(dSug, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Quick Lab / Scan Order (1-Tap Add):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("CBC", "Thyroid", "HbA1c", "Lipid", "X-Ray").forEach { tst ->
                            AssistChip(
                                onClick = { advisedTests = if (advisedTests.isBlank()) tst else "$advisedTests, $tst" },
                                label = { Text("+$tst", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(value = advisedTests, onValueChange = { advisedTests = it }, label = { Text("Advised Lab / Radiology Tests") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = labReportsNote, onValueChange = { labReportsNote = it }, label = { Text("Previous Lab Reports / Scan Findings") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = pathyaDiet, onValueChange = { pathyaDiet = it }, label = { Text("पथ्य-अपथ्य / Diet & Care Instructions") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Add Medicine & 1-Tap Dose:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("1 Tab", "2 Tab", "10 ml", "4 Globules").forEach { d ->
                            FilterChip(selected = medDose == d, onClick = { medDose = d }, label = { Text(d, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("1-0-1", "1-1-1", "0-0-1", "1-0-0").forEach { tm ->
                            FilterChip(selected = medTiming == tm, onClick = { medTiming = tm }, label = { Text(tm, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                        }
                    }
                    OutlinedTextField(value = medName, onValueChange = { medName = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val matchedMeds = if (medName.length >= 2) smartMedicineDict.filter { it.contains(medName, ignoreCase = true) && !it.equals(medName, ignoreCase = true) }.take(2) else emptyList()
                    if (matchedMeds.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            matchedMeds.forEach { mSug ->
                                AssistChip(onClick = { medName = mSug }, label = { Text(mSug, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = medDays, onValueChange = { medDays = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = medNote, onValueChange = { medNote = it }, label = { Text("Instruction") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (medName.isNotBlank()) {
                                rxDrugs.add(ProMedicineItem(medName.trim(), medDose, medTiming, medDays, medNote))
                                medName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add Medicine to Letterhead")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Fee & Procedures Billing:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                if (patName.isNotBlank()) {
                                    val rec = ProPatientRecord(
                                        id = "EMR-${(1000..9999).random()}",
                                        date = "Visit #${patientRecords.size + 1}",
                                        patientName = patName,
                                        abhaId = abhaId,
                                        mobile = patMobile,
                                        ageSex = patAgeSex,
                                        bp = bpVal,
                                        sugar = sugarVal,
                                        weight = weightVal,
                                        allergies = allergies,
                                        specialtyNote = specialtyNote,
                                        chiefComplaints = chiefComplaints,
                                        diagnosis = diagnosis,
                                        advisedTests = advisedTests,
                                        labReportsNote = labReportsNote,
                                        pathyaDiet = pathyaDiet,
                                        medicines = rxDrugs.toList(),
                                        procedures = selectedProcedures.toList(),
                                        consultationFee = consultVal,
                                        totalBill = grandTotalBill,
                                        paymentStatus = payStatus,
                                        followUpDays = followUpDays
                                    )
                                    patientRecords.add(0, rec)
                                    onRecordSaved()
                                    val testLine = if (advisedTests.isNotBlank()) "\nTests: $advisedTests" else ""
                                    val waMsg = "*$docName ($clinicName)*\nPatient: $patName\nDiagnosis: $diagnosis$testLine\nRx: ${rxDrugs.joinToString { "${it.name} (${it.dose} ${it.timing})" }}\nDiet: $pathyaDiet\nBill ($payStatus): Rs. $grandTotalBill"
                                    onShareWhatsApp(patMobile, waMsg)
                                    banner = "EMR Saved & Shared! Total Bill: Rs. $grandTotalBill"
                                } else {
                                    banner = "Please enter Patient Name first."
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Save & WhatsApp", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onPrintHtml(buildLetterheadHtml()) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Print Letterhead", fontSize = 12.sp)
                        }
                    }
                    if (banner.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(banner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            1 -> {
                var qName by remember { mutableStateOf("") }
                var qMob by remember { mutableStateOf("") }
                var qAge by remember { mutableStateOf("") }

                item {
                    Text("Live OPD Queue (Synced with Reception & TV):", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = qName, onValueChange = { qName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = qMob, onValueChange = { qMob = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = qAge, onValueChange = { qAge = it }, label = { Text("Age/Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (qName.isNotBlank()) {
                                opdQueue.add(ProQueueToken(opdQueue.size + 1, qName, qMob, qAge, "Walk-in", "Waiting"))
                                qName = ""; qMob = ""; qAge = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add to Queue")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                itemsIndexed(opdQueue) { qIdx, token ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Token #${token.tokenNo} - ${token.patientName} (${token.ageSex})", fontWeight = FontWeight.Bold)
                                Text("Mobile: ${token.mobile} | ${token.visitType}", fontSize = 12.sp)
                            }
                            Button(onClick = {
                                opdQueue[qIdx] = token.copy(status = "In Cabin")
                                patName = token.patientName
                                patMobile = token.mobile
                                patAgeSex = token.ageSex
                                workspaceTab = 0
                            }) {
                                Text("Consult ->", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            2 -> {
                var newDrugName by remember { mutableStateOf("") }
                var newDrugQty by remember { mutableStateOf("") }
                var newDrugMrp by remember { mutableStateOf("") }

                item {
                    Text("Clinic Pharmacy Stock & Low-Stock Alerts:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = newDrugName, onValueChange = { newDrugName = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newDrugQty, onValueChange = { newDrugQty = it.filter { c -> c.isDigit() } }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = newDrugMrp, onValueChange = { newDrugMrp = it.filter { c -> c.isDigit() } }, label = { Text("MRP (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val q = newDrugQty.toIntOrNull() ?: 0
                            val m = newDrugMrp.toIntOrNull() ?: 0
                            if (newDrugName.isNotBlank() && q > 0) {
                                pharmacyStock.add(0, ProPharmacyStock(newDrugName.trim(), "NEW-26", q, m))
                                newDrugName = ""; newDrugQty = ""; newDrugMrp = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add Medicine to Pharmacy Stock")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                itemsIndexed(pharmacyStock) { idx, item ->
                    val isLow = item.stockQty <= 10
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isLow) Color(0xFFFFEBEE) else Color.White)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.drugName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    "Stock: ${item.stockQty} units | MRP: Rs. ${item.mrp} ${if (isLow) "LOW STOCK!" else ""}",
                                    fontSize = 11.sp,
                                    color = if (isLow) MaterialTheme.colorScheme.error else Color.DarkGray,
                                    fontWeight = if (isLow) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            OutlinedButton(onClick = { pharmacyStock[idx] = item.copy(stockQty = item.stockQty + 20) }) {
                                Text("+20 Refill", fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("IPD Hospital Ward Status:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)
                }
                items(hospitalBeds) { bed ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${bed.bedId} (${bed.wardType}) - Rs. ${bed.dailyCharge}/day", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (bed.isOccupied) "Patient: ${bed.patientName} (${bed.daysAdmitted} Days)" else "Available for Admission", fontSize = 12.sp, color = if (bed.isOccupied) Color(0xFFE65100) else Color(0xFF1B5E20))
                        }
                    }
                }
            }

            3 -> {
                var newProcName by remember { mutableStateOf("") }
                var newProcFee by remember { mutableStateOf("") }
                var newTplName by remember { mutableStateOf("") }
                var newTplDiag by remember { mutableStateOf("") }

                item {
                    Text("1. Multi-Branch Switcher, Logo Emblem & Signature:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Main Branch - Nagpur", "Branch 2 - Pune", "Branch 3 - Mumbai").forEach { br ->
                            FilterChip(
                                selected = clinicBranch == br,
                                onClick = { onClinicBranchChange(br) },
                                label = { Text(br.substringAfter("- "), fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Rx", "MD", "AY", "DN", "HM").forEach { badge ->
                            FilterChip(selected = clinicLogoBadge == badge, onClick = { onClinicLogoBadgeChange(badge) }, label = { Text(badge, fontSize = 12.sp) })
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = docName, onValueChange = onDocNameChange, label = { Text("Doctor Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = docQualification, onValueChange = onDocQualificationChange, label = { Text("Qualification (MBBS, MD, BAMS, BDS, BHMS)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = docSpecialty, onValueChange = onDocSpecialtyChange, label = { Text("Specialty (Allopathy / Ayurveda / Dental / Homeopathy)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = docRegNo, onValueChange = onDocRegNoChange, label = { Text("Council Reg. No.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = clinicName, onValueChange = onClinicNameChange, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = clinicAddress, onValueChange = onClinicAddressChange, label = { Text("Clinic Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = clinicPhone, onValueChange = onClinicPhoneChange, label = { Text("Clinic Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = clinicTiming, onValueChange = onClinicTimingChange, label = { Text("OPD Timing") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = teleConsultUrl, onValueChange = onTeleConsultUrlChange, label = { Text("Video Teleconsultation Room Link") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = digitalSignatureText, onValueChange = onDigitalSignatureChange, label = { Text("Digital Signature Text on Letterhead") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = upiPaymentId, onValueChange = onUpiPaymentIdChange, label = { Text("Clinic UPI ID for Receipt QR") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = receptionPin, onValueChange = { if (it.length <= 4) onReceptionPinChange(it) }, label = { Text("Receptionist Login PIN") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("2. Custom Consultation Fee & Procedures:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedTextField(value = defaultConsultFee, onValueChange = { onConsultFeeChange(it); consultFeeInput = it }, label = { Text("Default Consultation Fee (Rs.)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newProcName, onValueChange = { newProcName = it }, label = { Text("Procedure Name") }, modifier = Modifier.weight(2f), singleLine = true)
                        OutlinedTextField(value = newProcFee, onValueChange = { newProcFee = it.filter { c -> c.isDigit() } }, label = { Text("Fee (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val f = newProcFee.toIntOrNull() ?: 0
                            if (newProcName.isNotBlank() && f > 0) {
                                procedureCatalog.add(ProProcedureCharge(newProcName.trim(), f))
                                newProcName = ""; newProcFee = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add Procedure Charge")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("3. Save Current Rx as Custom Template:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedTextField(value = newTplName, onValueChange = { newTplName = it }, label = { Text("Custom Template Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = newTplDiag, onValueChange = { newTplDiag = it }, label = { Text("Default Diagnosis") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            if (newTplName.isNotBlank() && rxDrugs.isNotEmpty()) {
                                templates.add(0, ProRxTemplate(newTplName.trim(), docSpecialty, newTplDiag.ifBlank { diagnosis }, rxDrugs.toList()))
                                newTplName = ""; newTplDiag = ""
                                banner = "Custom Template Saved!"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Reusable Custom Template")
                    }
                }
            }

            4 -> {
                item {
                    val paidSum = patientRecords.filter { it.paymentStatus == "Paid" }.sumOf { it.totalBill }
                    val pendingSum = patientRecords.filter { it.paymentStatus != "Paid" }.sumOf { it.totalBill }

                    Text("Daily Financial Audit & Patient EMR History:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Financial Summary ($clinicBranch):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1565C0))
                            Text("- Total Consultations: ${patientRecords.size} | Paid Collection: Rs. $paidSum | Pending Dues: Rs. $pendingSum", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = emrSearchQuery,
                        onValueChange = { emrSearchQuery = it },
                        label = { Text("Instant Search Patient by Name / Mobile / ABHA...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val payload = getBackupString()
                            onExportBackup(payload)
                            banner = "Full Encrypted Backup Exported for Gmail / Apple / Laptop!"
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("Export Full Backup (Gmail / Apple / Laptop)")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = restorePasteBox,
                        onValueChange = { restorePasteBox = it },
                        label = { Text("Paste Backup Text Here to Restore Data...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            if (onRestoreBackupString(restorePasteBox.trim())) {
                                restorePasteBox = ""
                                banner = "All Clinic Data & Patient Records Restored Successfully!"
                            } else {
                                banner = "Invalid backup code format."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restore Data from Backup")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
                val filteredRecords = patientRecords.filter {
                    emrSearchQuery.isBlank() ||
                        it.patientName.contains(emrSearchQuery, ignoreCase = true) ||
                        it.mobile.contains(emrSearchQuery) ||
                        it.abhaId.contains(emrSearchQuery) ||
                        it.diagnosis.contains(emrSearchQuery, ignoreCase = true)
                }
                items(filteredRecords) { rec ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${rec.patientName} (${rec.date}) - Bill: Rs. ${rec.totalBill} [${rec.paymentStatus}]", fontWeight = FontWeight.Bold)
                            Text("Vitals Trend: BP ${rec.bp} | Sugar ${rec.sugar} | Wt ${rec.weight}", fontSize = 12.sp, color = Color(0xFF1565C0), fontWeight = FontWeight.SemiBold)
                            Text("Diagnosis: ${rec.diagnosis}", fontSize = 12.sp)
                            if (rec.advisedTests.isNotBlank()) {
                                Text("Advised Tests: ${rec.advisedTests}", fontSize = 12.sp, color = Color(0xFF1565C0))
                            }
                            if (rec.labReportsNote.isNotBlank()) {
                                Text("Reports: ${rec.labReportsNote}", fontSize = 12.sp, color = Color(0xFF0D5C46))
                            }
                            Text("Rx: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        patName = rec.patientName
                                        abhaId = rec.abhaId
                                        patMobile = rec.mobile
                                        patAgeSex = rec.ageSex
                                        bpVal = rec.bp
                                        sugarVal = rec.sugar
                                        weightVal = rec.weight
                                        allergies = rec.allergies
                                        chiefComplaints = rec.chiefComplaints
                                        diagnosis = rec.diagnosis
                                        rxDrugs.clear()
                                        rxDrugs.addAll(rec.medicines)
                                        workspaceTab = 0
                                        banner = "Repeated Rx & Vitals loaded on Letterhead!"
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Repeat Rx", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val remMsg = "Namaste ${rec.patientName}, reminder from *$clinicName* ($docName) for your follow-up checkup (${rec.followUpDays}). Call: $clinicPhone"
                                        onShareWhatsApp(rec.mobile, remMsg)
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Follow-up Reminder", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HospitalAndLabOnboardingScreen(
    lang: String,
    onLangChange: (String) -> Unit,
    isFreeLaunchMode: Boolean,
    hospitals: MutableList<SubscribedHospital>,
    labs: MutableList<SubscribedPathologyLab>,
    onBack: () -> Unit
) {
    var tab by remember { mutableStateOf(0) }
    var hName by remember { mutableStateOf("") }
    var hCity by remember { mutableStateOf("") }
    var hSpec by remember { mutableStateOf("") }
    var hPhone by remember { mutableStateOf("") }

    var lName by remember { mutableStateOf("") }
    var lCity by remember { mutableStateOf("") }
    var lPhone by remember { mutableStateOf("") }
    var tName by remember { mutableStateOf("") }
    var tPrice by remember { mutableStateOf("") }
    val draftTests = remember { mutableStateListOf<LabTestPrice>() }
    var msg by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            LanguageSwitcherBar(lang = lang, onSelect = onLangChange)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Hospital & Pathology Lab Portal", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = onBack) { Text("<- Back") }
            }
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0; msg = "" }, text = { Text("Hospital Listing") })
                Tab(selected = tab == 1, onClick = { tab = 1; msg = "" }, text = { Text("Pathology Lab") })
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (tab == 0) {
                Text(
                    if (isFreeLaunchMode) "Hospital Free Listing & OPD Token Portal (Rs. 0 - Free Launch):"
                    else "Hospital Subscription (Rs. 1,999/Month):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = hName, onValueChange = { hName = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = hCity, onValueChange = { hCity = it }, label = { Text("City / Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = hSpec, onValueChange = { hSpec = it }, label = { Text("Departments") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = hPhone, onValueChange = { hPhone = it }, label = { Text("Booking Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (hName.isNotBlank() && hCity.isNotBlank()) {
                            hospitals.add(0, SubscribedHospital(hName, hCity, hSpec, hPhone, "9 AM - 9 PM", 1))
                            hName = ""; hCity = ""; hSpec = ""; hPhone = ""
                            msg = "Hospital Listed Live for Patients (Free Launch)!"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Register Hospital Free")
                }
            } else {
                Text(
                    if (isFreeLaunchMode) "Pathology Lab Free Listing & Rate Card (Rs. 0 - Free Launch):"
                    else "Pathology Lab Subscription (Rs. 999/Month):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = lName, onValueChange = { lName = it }, label = { Text("Pathology Lab Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = lCity, onValueChange = { lCity = it }, label = { Text("City / Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = lPhone, onValueChange = { lPhone = it }, label = { Text("Lab Contact Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tName, onValueChange = { tName = it }, label = { Text("Test Name") }, modifier = Modifier.weight(2f), singleLine = true)
                    OutlinedTextField(value = tPrice, onValueChange = { tPrice = it.filter { c -> c.isDigit() } }, label = { Text("Rate (Rs.)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        val p = tPrice.toIntOrNull() ?: 0
                        if (tName.isNotBlank() && p > 0) {
                            draftTests.add(LabTestPrice(tName, p, "6 Hours"))
                            tName = ""; tPrice = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Test Rate (${draftTests.size} added)")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (lName.isNotBlank() && lCity.isNotBlank()) {
                            val finalTests = if (draftTests.isEmpty()) listOf(LabTestPrice("Complete Blood Count (CBC)", 300, "4 Hours")) else draftTests.toList()
                            labs.add(0, SubscribedPathologyLab(lName, lCity, lPhone, true, finalTests))
                            draftTests.clear()
                            lName = ""; lCity = ""; lPhone = ""
                            msg = "Pathology Lab & Price List Live (Free Launch)!"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Register Pathology Lab Free")
                }
            }
            if (msg.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(msg, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OwnerMasterScreen(
    lang: String,
    onLangChange: (String) -> Unit,
    isFreeLaunchMode: Boolean,
    onToggleFreeMode: (Boolean) -> Unit,
    docCount: Int,
    hospitalCount: Int,
    labCount: Int,
    occupiedBeds: Int,
    totalBeds: Int,
    rxCount: Int,
    totalRevenue: Int,
    onOpenDoctor: () -> Unit,
    onOpenReception: () -> Unit,
    onOpenTvDisplay: () -> Unit,
    onOpenPatient: () -> Unit,
    onOpenHospitalLab: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        item {
            LanguageSwitcherBar(lang = lang, onSelect = onLangChange)
            Spacer(modifier = Modifier.height(12.dp))
            Text("AyuMitra Pro - Owner Master Control", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Secret Code 976350 Verified • Global Pro Edition", fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isFreeLaunchMode) Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isFreeLaunchMode) "App Status: 100% FREE LAUNCH" else "App Status: PAID SUBSCRIPTION",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0D5C46)
                        )
                        Text("Switch anytime when crowd grows", fontSize = 11.sp)
                    }
                    Switch(checked = isFreeLaunchMode, onCheckedChange = onToggleFreeMode)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onOpenDoctor, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Doctor Pro Cabin Workspace (AI Co-Pilot)")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenReception, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Reception & IPD Discharge Desk")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenTvDisplay, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Waiting Room Smart TV Display")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenPatient, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Patient Portal (Hospitals, Labs & ABHA)")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenHospitalLab, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Manage Listed Hospitals & Labs")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Live Platform Analytics:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("- Listed Hospitals: $hospitalCount (${if (isFreeLaunchMode) "Free" else "Rs. 1,999/mo"})")
                    Text("- IPD Beds Occupied: $occupiedBeds / $totalBeds")
                    Text("- Listed Pathology Labs: $labCount (${if (isFreeLaunchMode) "Free" else "Rs. 999/mo"})")
                    Text("- Active Doctor Workspaces: $docCount (${if (isFreeLaunchMode) "Free" else "Rs. 499/mo"})")
                    Text("- Saved Patient EMRs: $rxCount (Clinic Billing: Rs. $totalRevenue)")
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Logout") }
        }
    }
}
