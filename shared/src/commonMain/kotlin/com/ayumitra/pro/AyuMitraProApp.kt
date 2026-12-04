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
import androidx.compose.material3.ButtonDefaults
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

data class ProLabTestPrice(
    val testName: String,
    val price: Int,
    val reportTime: String
)

data class ProSubscribedHospital(
    val name: String,
    val city: String,
    val specialties: String,
    val phone: String,
    val opdTiming: String,
    val nextTokenAvailable: Int
)

data class ProSubscribedLab(
    val name: String,
    val city: String,
    val phone: String,
    val homeCollection: Boolean,
    val tests: List<ProLabTestPrice>
)

data class ProPatientEmrRecord(
    val id: String,
    val visitLabel: String,
    val patientName: String,
    val mobile: String,
    val ageSex: String,
    val bp: String,
    val sugar: String,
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

data class ProDoctorDirectoryItem(
    val id: String,
    val name: String,
    val qualification: String,
    val specialty: String,
    val city: String,
    val experienceYears: Int,
    val consultFee: Int,
    val rating: String,
    val reviewCount: Int,
    val slots: List<String>
)

data class ProBookedAppointment(
    val id: String,
    val doctorName: String,
    val specialty: String,
    val city: String,
    val slot: String,
    val patientName: String,
    val patientMobile: String,
    val fee: Int,
    val status: String
)

data class ProConsultChatMsg(
    val sender: String,
    val text: String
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
    onExportBackupJson: (String) -> Unit = {}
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
    var docSpecialty by remember { mutableStateOf("Allopathy") }
    var docQualification by remember { mutableStateOf("MBBS / MD / BAMS / BDS") }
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

    var sessionPatientName by remember { mutableStateOf("") }
    var sessionPatientMobile by remember { mutableStateOf("") }

    val consultMessages = remember {
        mutableStateListOf(
            ProConsultChatMsg("Doctor", "नमस्कार! कृपया तुमची लक्षणे आणि जुने रिपोर्ट्स इथे शेअर करा.")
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
            ProQueueToken(1, "Rahul Deshmukh", "9823001100", "32y / M", "New Visit", "In Cabin"),
            ProQueueToken(2, "Sneha Kulkarni", "9823002200", "28y / F", "Follow-up", "Waiting")
        )
    }

    val hospitalBeds = remember {
        mutableStateListOf(
            ProHospitalBed("GEN-01", "General Ward", 1200, "Suresh Patil", 2, true),
            ProHospitalBed("GEN-02", "General Ward", 1200, "", 1, false
