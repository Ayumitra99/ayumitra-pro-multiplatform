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
    val status: String,
    val bp: String = "120/80",
    val sugar: String = "98 mg/dL",
    val weight: String = "70 kg",
    val nurseNote: String = ""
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
    val followUpDays: String,
    val weight: String = ""
)

data class ProTreatmentFeeItem(
    val treatmentName: String,
    val feeInr: Int,
    val durationNote: String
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
    val slots: List<String>,
    val treatments: List<ProTreatmentFeeItem> = emptyList()
)

data class ProYogaClassItem(
    val id: String,
    val instructorName: String,
    val shalaOrCity: String,
    val certification: String,
    val styleTag: String,
    val languages: String,
    val monthlyFeeInr: Int,
    val monthlyFeeUsd: Int,
    val rating: String,
    val reviewCount: Int,
    val morningBatch: String,
    val morningSeats: Int,
    val eveningBatch: String,
    val eveningSeats: Int,
    val summary: String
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

data class ProMedicineOrder(
    val orderId: String,
    val patientName: String,
    val medicineName: String,
    val qty: Int,
    val address: String,
    val status: String
)

data class ProLabHomeBooking(
    val bookingId: String,
    val labName: String,
    val testName: String,
    val slot: String,
    val address: String,
    val price: Int
)

data class ProMedReminder(
    val id: String,
    val medicineName: String,
    val timeSlot: String,
    val note: String,
    val enabled: Boolean
)

data class ProFamilyMember(
    val id: String,
    val memberName: String,
    val relation: String,
    val ageSex: String,
    val bloodGroup: String,
    val healthNote: String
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

data class ProHealthLogEntry(
    val id: String,
    val entryType: String,
    val title: String,
    val detail: String,
    val dateTag: String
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

data class ProAyuStoreProduct(
    val id: String,
    val productName: String,
    val category: String,
    val benefit: String,
    val price: Int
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

    var sessionPatientName by remember { mutableStateOf("") }
    var sessionPatientMobile by remember { mutableStateOf("") }
    var sessionCity by remember { mutableStateOf("Pune / Western Maharashtra") }

    var userPrakritiResult by remember { mutableStateOf("Not Tested Yet") }
    var activeRitu by remember { mutableStateOf("Hemanta Ritu (हेमंत ऋतू)") }
    var activeDoshaWindow by remember { mutableStateOf("Kapha (06:00 PM - 10:00 PM)") }
    var hydrationGlasses by remember { mutableStateOf(4) }
    var agniScore by remember { mutableStateOf(60) }
    var ojaScore by remember { mutableStateOf(60) }
    var sleepQualityNote by remember { mutableStateOf("Restorative 7-8 hrs") }

    val ayuStoreProducts = remember {
        mutableStateListOf(
            ProAyuStoreProduct("PRD-1", "Dabur Chyawanprash Awaleha (900g)", "Immunity & Rasayana", "Traditional Amla & ghee wellness formulation", 395),
            ProAyuStoreProduct("PRD-2", "KeshVardhini Classical Hair Oil (100ml)", "Hair & Scalp", "Bhringraj, Amla & Yashtimadhu classical oil", 280),
            ProAyuStoreProduct("PRD-3", "Avipattikar Churna (100g)", "Digestive Care", "Natural relief in Amlapitta & Acidity", 120),
            ProAyuStoreProduct("PRD-4", "Ashwagandha & Shatavari Rasayana", "Immunity & Strength", "Daily vitality & stress balance", 340),
            ProAyuStoreProduct("PRD-5", "Triphala Guggulu Tablets (60 Tabs)", "Detox & Joints", "Supports digestion & joint comfort", 190)
        )
    }

    val yogaClassesList = remember {
        mutableStateListOf(
            ProYogaClassItem(
                id = "YG-101",
                instructorName = "Acharya Vivek Deshmukh",
                shalaOrCity = "PranaShakti Yoga Shala • Pune, Maharashtra",
                certification = "Certified Yoga Alliance E-RYT 500 • AYUSH Level-3 Instructor",
                styleTag = "Anulom-Vilom & Breathwork",
                languages = "Marathi • Hindi • English",
                monthlyFeeInr = 999,
                monthlyFeeUsd = 18,
                rating = "4.9",
                reviewCount = 412,
                morningBatch = "Mon - Sat (60 min) • 6:30 AM IST",
                morningSeats = 6,
                eveningBatch = "Mon - Fri (50 min) • 7:00 PM IST",
                eveningSeats = 9,
                summary = "Calm, structured morning & evening live sessions combining traditional breath awareness with safe beginner-friendly postures."
            ),
            ProYogaClassItem(
                id = "YG-102",
                instructorName = "Meera Kulkarni",
                shalaOrCity = "Swasthya Yog Kendra • Nagpur, Maharashtra",
                certification = "Certified Yoga Therapist • Senior & Back-Care Specialist",
                styleTag = "Surya Namaskar & Spine Care",
                languages = "Marathi • Hindi • English",
                monthlyFeeInr = 1299,
                monthlyFeeUsd = 22,
                rating = "4.8",
                reviewCount = 276,
                morningBatch = "Mon - Sat (60 min) • 7:15 AM IST",
                morningSeats = 5,
                eveningBatch = "Mon - Fri (50 min) • 6:15 PM IST",
                eveningSeats = 7,
                summary = "Gentle joint mobility, posture correction, pranayama and guided relaxation for daily wellness."
            )
        )
    }

    val branchSchedules = remember {
        mutableStateListOf(
            ProBranchSchedule("BR-1", "Nagpur Main Branch", "Dr. Vaibhav Halge", "Mon - Sat", "10 AM - 2 PM, 6 PM - 9 PM", 12, true),
            ProBranchSchedule("BR-2", "Pune Branch", "Dr. Ananya Deshpande", "Mon - Fri", "11 AM - 7 PM", 15, true)
        )
    }

    val healthLogs = remember {
        mutableStateListOf(
            ProHealthLogEntry("HL-1", "Vitals", "BP 120/80 | Fasting Sugar 96 mg/dL", "Wt: 70 kg | Temp: 98.4 F", "Today"),
            ProHealthLogEntry("HL-2", "Lab Report", "CBC & HbA1c Report Uploaded", "All parameters within reference range", "Recent"),
            ProHealthLogEntry("HL-3", "Vaccination", "Tetanus / Influenza Booster", "Dose Completed & Verified", "2026")
        )
    }

    val insuranceClaims = remember {
        mutableStateListOf(
            ProInsuranceClaim("CLM-901", "Rahul Deshmukh", "Star Health TPA", "POL-778899", 15000, "Pre-Auth Approved")
        )
    }

    val auditShiftEntries = remember {
        mutableStateListOf(
            ProAuditShiftEntry("AUD-1", "Owner (976350)", "System initialized & modules active", "Shift A"),
            ProAuditShiftEntry("AUD-2", "Reception Desk", "Morning Shift (09:00 AM - 02:00 PM)", "Active")
        )
    }

    val familyMembers = remember {
        mutableStateListOf(
            ProFamilyMember("FM-1", "Self (Member)", "Self", "24y / M", "B+", "Routine Checkup"),
            ProFamilyMember("FM-2", "Mother", "Mother", "52y / F", "O+", "BP / Sugar Monitoring")
        )
    }

    val pendingSyncQueue = remember { mutableStateListOf<String>() }

    val consultMessages = remember {
        mutableStateListOf(
            ProConsultChatMsg("Doctor", "नमस्कार! कृपया तुमची लक्षणे आणि जुने रिपोर्ट्स इथे शेअर करा.")
        )
    }

    val billingInvoices = remember {
        mutableStateListOf(
            ProBillingInvoice("INV-1001", "Rahul Deshmukh", "9823001100", "OPD Consult", 400, 0, "UPI Full", "UPI", true),
            ProBillingInvoice("INV-1002", "Sneha Kulkarni", "9823002200", "Lab / Diagnostics", 850, 50, "UPI 500 + Cash 300", "Split (UPI+Cash)", false)
        )
    }

    val medicineOrders = remember {
        mutableStateListOf(
            ProMedicineOrder("ORD-701", "Rahul Deshmukh", "Tab. Paracetamol 650mg", 10, "Nagpur", "Confirmed")
        )
    }

    val labHomeBookings = remember {
        mutableStateListOf(
            ProLabHomeBooking("LAB-801", "Metro Care Pathology & Diagnostics", "Complete Blood Count (CBC)", "08:00 AM", "Nagpur", 300)
        )
    }

    val medReminders = remember {
        mutableStateListOf(
            ProMedReminder("REM-1", "Tab. Paracetamol 650mg", "09:00 AM", "After Breakfast", true),
            ProMedReminder("REM-2", "Avipattikar Churna", "07:30 PM", "Before Dinner with Warm Water", true)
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
            ProQueueToken(1, "Rahul Deshmukh", "9823001100", "32y / M", "New Visit", "In Cabin", "120/80", "98 mg/dL", "70 kg", "Nurse checked vitals"),
            ProQueueToken(2, "Sneha Kulkarni", "9823002200", "28y / F", "Follow-up", "Waiting", "118/76", "94 mg/dL", "58 kg", "Ready for checkup")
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

    val hospitals = remember {
        mutableStateListOf(
            ProSubscribedHospital("AyuMitra Multi-Specialty Hospital", "Nagpur", "Allopathy, Ayurveda, Panchakarma, ICU", "9823001122", "9 AM - 9 PM", 14),
            ProSubscribedHospital("Shree Dhanwantari Multispeciality", "Pune", "Medicine, Ortho, Dental, Ayurveda", "9822003344", "10 AM - 8 PM", 8),
            ProSubscribedHospital("City Care General & Dental Hospital", "Mumbai", "General Physician, Dental, Pediatrics", "9820005566", "24x7 OPD", 21)
        )
    }

    val pathologyLabs = remember {
        mutableStateListOf(
            ProSubscribedLab(
                name = "Metro Care Pathology & Diagnostics",
                city = "Nagpur",
                phone = "9823112233",
                homeCollection = true,
                tests = listOf(
                    ProLabTestPrice("Complete Blood Count (CBC)", 300, "4 Hours"),
                    ProLabTestPrice("Thyroid Profile (T3, T4, TSH)", 550, "6 Hours"),
                    ProLabTestPrice("Lipid Profile", 650, "6 Hours"),
                    ProLabTestPrice("HbA1c (Diabetes)", 450, "4 Hours")
                )
            ),
            ProSubscribedLab(
                name = "Accurate Bio-Clinical Lab",
                city = "Pune",
                phone = "9822445566",
                homeCollection = true,
                tests = listOf(
                    ProLabTestPrice("CBC + ESR", 350, "3 Hours"),
                    ProLabTestPrice("Liver Function Test (LFT)", 600, "6 Hours"),
                    ProLabTestPrice("Kidney Function Test (KFT)", 600, "6 Hours"),
                    ProLabTestPrice("Vitamin D3 & B12 Combo", 1200, "12 Hours")
                )
            )
        )
    }

    val doctorDirectory = remember {
        mutableStateListOf(
            ProDoctorDirectoryItem(
                id = "D-101",
                name = "Dr. Vaibhav Halge",
                qualification = "BAMS / MD",
                specialty = "Ayurveda",
                city = "Nagpur",
                experienceYears = 7,
                consultFee = 400,
                rating = "4.9",
                reviewCount = 142,
                slots = listOf("10:30 AM", "11:30 AM", "06:30 PM", "07:30 PM"),
                treatments = listOf(
                    ProTreatmentFeeItem("OPD Consultation & Prakriti Pariksha", 400, "20 mins"),
                    ProTreatmentFeeItem("Abhyanga & Swedana Therapy", 1200, "45 mins"),
                    ProTreatmentFeeItem("Shirodhara / Basti Session", 1800, "60 mins")
                )
            ),
            ProDoctorDirectoryItem(
                id = "D-102",
                name = "Dr. Ananya Deshpande",
                qualification = "MD (Medicine)",
                specialty = "Allopathy",
                city = "Pune",
                experienceYears = 10,
                consultFee = 600,
                rating = "4.8",
                reviewCount = 218,
                slots = listOf("11:00 AM", "01:00 PM", "05:30 PM", "07:00 PM"),
                treatments = listOf(
                    ProTreatmentFeeItem("Physician Consultation", 600, "15-20 mins"),
                    ProTreatmentFeeItem("ECG & Vitals Evaluation", 450, "15 mins"),
                    ProTreatmentFeeItem("Chronic Care / Follow-up Review", 400, "15 mins")
                )
            ),
            ProDoctorDirectoryItem(
                id = "D-103",
                name = "Dr. Rohan Kulkarni",
                qualification = "BDS / MDS",
                specialty = "Dental",
                city = "Mumbai",
                experienceYears = 8,
                consultFee = 500,
                rating = "4.7",
                reviewCount = 96,
                slots = listOf("10:00 AM", "12:30 PM", "06:00 PM", "08:00 PM"),
                treatments = listOf(
                    ProTreatmentFeeItem("Dental Checkup & Scaling", 900, "30 mins"),
                    ProTreatmentFeeItem("Tooth Filling / Restoration", 1200, "35 mins"),
                    ProTreatmentFeeItem("Root Canal Treatment (RCT)", 4500, "45 mins")
                )
            )
        )
    }

    val bookedAppointments = remember {
        mutableStateListOf(
            ProBookedAppointment(
                id = "APT-501",
                doctorName = "Dr. Vaibhav Halge",
                specialty = "Ayurveda",
                city = "Nagpur",
                slot = "11:30 AM",
                patientName = "Rahul Deshmukh",
                patientMobile = "9823001100",
                fee = 400,
                status = "Confirmed"
            )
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
    var activeCheckedComplaint by remember { mutableStateOf("") }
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
                r.allergies, r.specialtyNote, r.chiefComplaints, r.diagnosis,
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
                        val meds = if (f[13].isBlank()) emptyList() else f[13].split("~").map { m ->
                            val mp = m.split("^")
                            ProMedicineItem(mp.getOrElse(0) { "" }, mp.getOrElse(1) { "" }, mp.getOrElse(2) { "" }, mp.getOrElse(3) { "" }, mp.getOrElse(4) { "" })
                        }
                        val rec = ProPatientEmrRecord(
                            id = f[0], visitLabel = f[1], patientName = f[2], mobile = f[3], ageSex = f[4],
                            bp = f[5], sugar = f[6], allergies = f[7], specialtyNote = f[8],
                            chiefComplaints = f[9], diagnosis = f[10], advisedTests = f[11], pathyaDiet = f[12],
                            medicines = meds, fee = f[14].toIntOrNull() ?: 400, followUpDays = f[15]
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
            lastCloudSyncLabel = "Live Synced ($cloudOrgId • ${emrRecords.size} Rx)"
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
            background = Color(0xFFFFFDF7)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (activePortal) {
                "AYU_COMPANION" -> {
                    var companionTab by remember { mutableStateOf(0) }
                    var pricingCurrency by remember { mutableStateOf("INR") }
                    var yogaSearch by remember { mutableStateOf("") }
                    var qBuild by remember { mutableStateOf("Slim / Light (Vata)") }
                    var qDigestion by remember { mutableStateOf("Strong / Sharp Hunger (Pitta)") }
                    var qSleep by remember { mutableStateOf("Deep & Heavy (Kapha)") }
                    var aiQuestion by remember { mutableStateOf("") }
                    var aiAnswer by remember { mutableStateOf("तुमची प्रकृती, ऋतुचर्या, आहार किंवा योग याबद्दल प्रश्न विचारा.") }
                    var bannerMsg by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "AyuMitra Wellness Companion",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)),
                                border = BorderStroke(1.dp, Color(0xFFD4A373))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Your Personal Ayurveda Health Companion", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0D5C46))
                                    Text("Fri, 4 Dec 2026 • $activeRitu", fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                    Text("$sessionCity • Active Dosha: $activeDoshaWindow", fontSize = 11.sp, color = Color(0xFF0D5C46), fontWeight = FontWeight.SemiBold)
                                    Text("Prakriti: $userPrakritiResult | Agni: $agniScore% | Oja: $ojaScore%", fontSize = 11.sp, color = Color(0xFF8D4004), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                        OutlinedButton(
                                            onClick = { hydrationGlasses++; bannerMsg = "Hydration updated: $hydrationGlasses glasses today!" },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) { Text("+1 Glass ($hydrationGlasses/8)", fontSize = 11.sp) }
                                        OutlinedButton(
                                            onClick = { companionTab = 1 },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) { Text("Live Yoga (${yogaClassesList.size})", fontSize = 11.sp) }
                                    }
                                }
                            }

                            ScrollableTabRow(selectedTabIndex = companionTab, edgePadding = 0.dp) {
                                Tab(selected = companionTab == 0, onClick = { companionTab = 0 }, text = { Text("Home & Clock", fontSize = 11.sp) })
                                Tab(selected = companionTab == 1, onClick = { companionTab = 1 }, text = { Text("Live Yoga (${yogaClassesList.size})", fontSize = 11.sp) })
                                Tab(selected = companionTab == 2, onClick = { companionTab = 2 }, text = { Text("Store (${ayuStoreProducts.size})", fontSize = 11.sp) })
                                Tab(selected = companionTab == 3, onClick = { companionTab = 3 }, text = { Text("Prakriti & AI", fontSize = 11.sp) })
                                Tab(selected = companionTab == 4, onClick = { companionTab = 4 }, text = { Text("Balance", fontSize = 11.sp) })
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            if (bannerMsg.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(bannerMsg, modifier = Modifier.padding(10.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        when (companionTab) {
                            0 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)), border = BorderStroke(1.dp, Color(0xFFD4A373))) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text("Live Ayu-Circadian Clock • $activeDoshaWindow", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                            Text("Body's Natural Focus Right Now: Natural slowing & soothing heaviness — prepare for deep restorative sleep.", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                            Text("Actionable Micro-Habit: Finish a warm, light dinner (khichdi, soup, or dal-phulka) by 7:30–8:00 PM, dim screens by 9:15 PM, and aim for bed before 10 PM.", fontSize = 12.sp, color = Color(0xFF0D5C46), modifier = Modifier.padding(top = 6.dp))
                                        }
                                    }
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text("Geo-Climat & Ritucharya • $activeRitu", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                            Text("Include all 6 tastes (Shadrasa) in moderation across a freshly cooked Indian thali with whole grains, dal, greens, and seasonal fruit. Hydration: $hydrationGlasses/8 glasses.", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7))) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Wellness Advisory: AyuMitra is a non-medical lifestyle companion (Ahara, Vihara, Ritucharya & Yoga). Consult a qualified medical doctor or Vaidya for medical diagnosis/treatment.", fontSize = 11.sp, color = Color(0xFF5D4037))
                                        }
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)), border = BorderStroke(1.dp, Color(0xFFD4A373))) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Live Yoga & Pranayama Studio", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0D5C46))
                                            Text("Certified teachers, INR / USD plans & live video classes", fontSize = 12.sp)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                                FilterChip(
                                                    selected = pricingCurrency == "INR",
                                                    onClick = { pricingCurrency = "INR" },
                                                    label = { Text("India (₹ INR / mo)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                FilterChip(
                                                    selected = pricingCurrency == "USD",
                                                    onClick = { pricingCurrency = "USD" },
                                                    label = { Text("Intl / NRI ($ USD / mo)", fontSize = 11.sp) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            OutlinedTextField(
                                                value = yogaSearch,
                                                onValueChange = { yogaSearch = it },
                                                label = { Text("Search instructor, Senior, Back-Care, Marathi...") },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                                singleLine = true
                                            )
                                        }
                                    }
                                }
                                val filteredYoga = yogaClassesList.filter {
                                    yogaSearch.isBlank() ||
                                        it.instructorName.contains(yogaSearch, true) ||
                                        it.styleTag.contains(yogaSearch, true) ||
                                        it.languages.contains(yogaSearch, true) ||
                                        it.shalaOrCity.contains(yogaSearch, true)
                                }
                                items(filteredYoga) { yc ->
                                    val feeLabel = if (pricingCurrency == "USD") "$${yc.monthlyFeeUsd} / month" else "₹${yc.monthlyFeeInr} / month"
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBF0)), border = BorderStroke(1.dp, Color(0xFFD4A373))) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(yc.instructorName, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                                                    Text(feeLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0D5C46), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                }
                                            }
                                            Text(yc.shalaOrCity, fontSize = 12.sp, color = Color.DarkGray)
                                            Text("★ ${yc.rating} (${yc.reviewCount} reviews)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBF6000))
                                            Text(yc.certification, fontSize = 11.sp, color = Color(0xFF0D5C46), modifier = Modifier.padding(top = 4.dp))
                                            Text("Style: ${yc.styleTag} | Languages: ${yc.languages}", fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                            Text(yc.summary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F2E7))) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("Morning Batch: ${yc.morningBatch} (${yc.morningSeats} seats)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                    Text("Evening Batch: ${yc.eveningBatch} (${yc.eveningSeats} seats)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    bannerMsg = "Booked ${yc.instructorName} ($feeLabel)!"
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("Book Monthly Plan ($feeLabel)", fontSize = 12.sp) }
                                            OutlinedButton(
                                                onClick = { previousPortal = "AYU_COMPANION"; activePortal = "TELECONSULT" },
                                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                            ) { Text("Preview Live Video Classroom", fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7)), border = BorderStroke(1.dp, Color(0xFFD4A373))) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Ayurvedic Wellness Store", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0D5C46))
                                            Text("Curated Daily Wellness, Skin & Hair Care Products (Owner Managed)", fontSize = 12.sp)
                                        }
                                    }
                                }
                                items(ayuStoreProducts) { prd ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(prd.productName, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                                Text("₹${prd.price}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Text("${prd.category} • ${prd.benefit}", fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                            Button(
                                                onClick = {
                                                    medicineOrders.add(
                                                        0,
                                                        ProMedicineOrder(
                                                            orderId = "PRD-${medicineOrders.size + 701}",
                                                            patientName = sessionPatientName.ifBlank { "Member" },
                                                            medicineName = prd.productName,
                                                            qty = 1,
                                                            address = sessionCity,
                                                            status = "Ordered"
                                                        )
                                                    )
                                                    saveState()
                                                    bannerMsg = "${prd.productName} ordered (₹${prd.price})!"
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("Order Now (₹${prd.price})", fontSize = 12.sp) }
                                        }
                                    }
                                }
                            }

                            3 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text("Discover Your Prakriti (प्रकृती परीक्षण):", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                            Text("1. Body Frame:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Slim / Light (Vata)", "Medium (Pitta)", "Broad / Solid (Kapha)").forEach { opt ->
                                                    FilterChip(selected = qBuild == opt, onClick = { qBuild = opt }, label = { Text(opt.substringBefore(" "), fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            Text("2. Agni / Digestion:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Irregular (Vata)", "Strong / Sharp Hunger (Pitta)", "Slow / Steady (Kapha)").forEach { opt ->
                                                    FilterChip(selected = qDigestion == opt, onClick = { qDigestion = opt }, label = { Text(opt.substringBefore(" "), fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            Text("3. Sleep Pattern:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("Light / Interrupted (Vata)", "Moderate (Pitta)", "Deep & Heavy (Kapha)").forEach { opt ->
                                                    FilterChip(selected = qSleep == opt, onClick = { qSleep = opt }, label = { Text(opt.substringBefore(" "), fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    val combined = "$qBuild $qDigestion $qSleep"
                                                    val vCount = combined.split("Vata").size - 1
                                                    val pCount = combined.split("Pitta").size - 1
                                                    val kCount = combined.split("Kapha").size - 1
                                                    userPrakritiResult = when {
                                                        vCount >= pCount && vCount >= kCount -> "Vata-Pitta Prakriti"
                                                        pCount >= vCount && pCount >= kCount -> "Pitta-Kapha Prakriti"
                                                        else -> "Kapha-Vata Prakriti"
                                                    }
                                                    bannerMsg = "Prakriti calculated: $userPrakritiResult"
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("Calculate My Prakriti") }

                                            Divider(modifier = Modifier.padding(vertical = 10.dp))
                                            Text("AI Lifestyle Coach:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
                                            OutlinedTextField(
                                                value = aiQuestion,
                                                onValueChange = { aiQuestion = it },
                                                label = { Text("Type or ask about Diet, Dosha, Sleep, Yoga...") },
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                singleLine = true
                                            )
                                            Button(
                                                onClick = {
                                                    val q = aiQuestion.lowercase()
                                                    aiAnswer = when {
                                                        q.contains("acid") || q.contains("pitta") || q.contains("पित्त") ->
                                                            "पित्त संतुलनासाठी कोमट पाण्यासोबत आवळा घ्या; तिखट, आंबट व तेलकट टाळा."
                                                        q.contains("sleep") || q.contains("vata") || q.contains("झोप") ->
                                                            "वात संतुलनासाठी रात्री कोमट दूध/तूप व वेळेवर झोप घ्या."
                                                        else ->
                                                            "$userPrakritiResult व $activeRitu नुसार ताजे, सात्त्विक अन्न व नियमित प्राणायाम घ्या."
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                            ) { Text("Ask AI Lifestyle Coach") }
                                            Text(aiAnswer, fontSize = 13.sp, color = Color(0xFF0D5C46), fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp))
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text("Daily Agni & Oja Balance Score: 60 / 100", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                                                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E7))) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Text("Agni (Digestion)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        Text("$agniScore%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBF6000))
                                                    }
                                                }
                                                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                        Text("Oja (Vitality)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        Text("$ojaScore%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                                    }
                                                }
                                            }
                                            Text("Today's 5 Lifestyle Pillars:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("1. Sleep Quality (Nidra): $sleepQualityNote\n2. Agni Rhythm: Timely meals & warm water\n3. Hydration: $hydrationGlasses / 8 glasses\n4. Movement & Pranayama: Daily yoga\n5. Evening Wind-down: Screen off before 9:30 PM", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "CLINIC_OPS_SUITE" -> {
                    var opsTab by remember { mutableStateOf(0) }
                    var brName by remember { mutableStateOf("") }
                    var brDoc by remember { mutableStateOf(docName) }
                    var brDays by remember { mutableStateOf("Mon - Sat") }
                    var brTiming by remember { mutableStateOf("10 AM - 6 PM") }
                    var brMins by remember { mutableStateOf("12") }
                    var opsBanner by remember { mutableStateOf("") }

                    var logType by remember { mutableStateOf("Vitals") }
                    var logTitle by remember { mutableStateOf("") }
                    var logDetail by remember { mutableStateOf("") }

                    var clmPatient by remember { mutableStateOf(sessionPatientName.ifBlank { "Patient" }) }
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
                                Text(
                                    "Schedules, Reports, TPA & Audit",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            ScrollableTabRow(selectedTabIndex = opsTab, edgePadding = 0.dp) {
                                Tab(selected = opsTab == 0, onClick = { opsTab = 0; opsBanner = "" }, text = { Text("Schedules & Wait", fontSize = 11.sp) })
                                Tab(selected = opsTab == 1, onClick = { opsTab = 1; opsBanner = "" }, text = { Text("Vitals/Labs/Vac", fontSize = 11.sp) })
                                Tab(selected = opsTab == 2, onClick = { opsTab = 2; opsBanner = "" }, text = { Text("TPA / Claims", fontSize = 11.sp) })
                                Tab(selected = opsTab == 3, onClick = { opsTab = 3; opsBanner = "" }, text = { Text("Audit & Shifts", fontSize = 11.sp) })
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
                                            Text("Multi-Doctor / Multi-Branch Schedule & Wait Time:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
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
                                    val estWait = opdQueue.size * sch.avgMinsPerToken
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${sch.branchName} • ${sch.doctorName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("${sch.days} | ${sch.timing}", fontSize = 11.sp)
                                                Text("Est. Wait: ~$estWait mins (${opdQueue.size} in queue @ ${sch.avgMinsPerToken}m)", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                            }
                                            Switch(checked = sch.active, onCheckedChange = { branchSchedules[idx] = sch.copy(active = it) })
                                        }
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Add Lab Report, Vitals Trend or Vaccination:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                                listOf("Vitals", "Lab Report", "Vaccination").forEach { tp ->
                                                    FilterChip(selected = logType == tp, onClick = { logType = tp }, label = { Text(tp, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            OutlinedTextField(value = logTitle, onValueChange = { logTitle = it }, label = { Text("Title (e.g. BP 124/82 / CBC / Vaccine)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            OutlinedTextField(value = logDetail, onValueChange = { logDetail = it }, label = { Text("Details / Notes") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (logTitle.isNotBlank()) {
                                                        healthLogs.add(0, ProHealthLogEntry("HL-${healthLogs.size + 1}", logType, logTitle.trim(), logDetail.trim(), "Logged"))
                                                        recordAudit(sessionPatientName.ifBlank { "User" }, "Added $logType: ${logTitle.trim()}")
                                                        logTitle = ""; logDetail = ""
                                                        opsBanner = "$logType entry saved!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Save $logType") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(healthLogs) { hl ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("[${hl.entryType}] ${hl.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("${hl.detail} (${hl.dateTag})", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            2 -> {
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

                "FAMILY_VAULT" -> {
                    var famName by remember { mutableStateOf("") }
                    var famRel by remember { mutableStateOf("Spouse / Child") }
                    var famAgeSex by remember { mutableStateOf("") }
                    var famBg by remember { mutableStateOf("B+") }
                    var famNote by remember { mutableStateOf("") }
                    var famBanner by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Family Health Vault",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Add Family Member Record:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                    OutlinedTextField(value = famName, onValueChange = { famName = it }, label = { Text("Member Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(value = famRel, onValueChange = { famRel = it }, label = { Text("Relation") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = famAgeSex, onValueChange = { famAgeSex = it }, label = { Text("Age / Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(value = famBg, onValueChange = { famBg = it }, label = { Text("Blood Group") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(value = famNote, onValueChange = { famNote = it }, label = { Text("BP / Sugar / Vaccine Note") }, modifier = Modifier.weight(2f), singleLine = true)
                                    }
                                    Button(
                                        onClick = {
                                            if (famName.isNotBlank()) {
                                                familyMembers.add(
                                                    0,
                                                    ProFamilyMember(
                                                        id = "FM-${familyMembers.size + 1}",
                                                        memberName = famName.trim(),
                                                        relation = famRel.trim(),
                                                        ageSex = famAgeSex.trim().ifBlank { "-" },
                                                        bloodGroup = famBg.trim().ifBlank { "-" },
                                                        healthNote = famNote.trim().ifBlank { "General Profile" }
                                                    )
                                                )
                                                famName = ""; famAgeSex = ""; famNote = ""
                                                famBanner = "Family member added to vault!"
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("+ Add Family Member") }
                                    if (famBanner.isNotEmpty()) {
                                        Text(famBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        items(familyMembers) { fm ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${fm.memberName} (${fm.relation})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${fm.ageSex} | Blood: ${fm.bloodGroup} | ${fm.healthNote}", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            sessionPatientName = fm.memberName
                                            famBanner = "Selected ${fm.memberName} as active patient"
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) { Text("Select", fontSize = 11.sp) }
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
                                Text(
                                    "Live Cloud Backend & Sync",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Cloud Status: $lastCloudSyncLabel", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                    Text("Org ID: $cloudOrgId | Pending Offline Queue: ${pendingSyncQueue.size}", fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Auto-Sync on Save", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Switch(
                                            checked = autoCloudSync,
                                            onCheckedChange = { autoCloudSync = it; saveState() }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Cloud Endpoint Configuration:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                    OutlinedTextField(
                                        value = cloudEndpointUrl,
                                        onValueChange = { cloudEndpointUrl = it },
                                        label = { Text("Cloud / API Endpoint URL") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = cloudOrgId,
                                        onValueChange = { cloudOrgId = it },
                                        label = { Text("Clinic / Hospital Org ID") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        singleLine = true
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                                        Button(
                                            onClick = {
                                                val bundle = serializeBackup()
                                                onSavePersistentState(bundle)
                                                onExportBackupJson(bundle)
                                                pendingSyncQueue.clear()
                                                lastCloudSyncLabel = "Synced with $cloudOrgId"
                                                syncBanner = "Cloud sync package pushed & queued!"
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
                                    OutlinedTextField(
                                        value = remotePayloadInput,
                                        onValueChange = { remotePayloadInput = it },
                                        label = { Text("Paste Cloud / Backup Snapshot") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        singleLine = true
                                    )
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

                "CARE_SERVICES" -> {
                    var serviceTab by remember { mutableStateOf(0) }
                    var ordPatient by remember { mutableStateOf(sessionPatientName.ifBlank { "Patient" }) }
                    var ordDrug by remember { mutableStateOf(pharmacyStock.firstOrNull()?.drugName ?: "Tab. Paracetamol 650mg") }
                    var ordQtyText by remember { mutableStateOf("2") }
                    var ordAddress by remember { mutableStateOf("Nagpur") }
                    var ordBanner by remember { mutableStateOf("") }

                    var labSelectedName by remember { mutableStateOf(pathologyLabs.firstOrNull()?.name ?: "Metro Care Pathology & Diagnostics") }
                    var labTestName by remember { mutableStateOf("Complete Blood Count (CBC)") }
                    var labSlot by remember { mutableStateOf("08:00 AM") }
                    var labAddress by remember { mutableStateOf("Nagpur") }

                    var remMed by remember { mutableStateOf("") }
                    var remTime by remember { mutableStateOf("08:00 AM") }
                    var remNote by remember { mutableStateOf("After Food") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Pharmacy, E-Lab & Reminders",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            ScrollableTabRow(selectedTabIndex = serviceTab, edgePadding = 0.dp) {
                                Tab(selected = serviceTab == 0, onClick = { serviceTab = 0; ordBanner = "" }, text = { Text("Medicine Order (${medicineOrders.size})", fontSize = 12.sp) })
                                Tab(selected = serviceTab == 1, onClick = { serviceTab = 1; ordBanner = "" }, text = { Text("E-Lab Home (${labHomeBookings.size})", fontSize = 12.sp) })
                                Tab(selected = serviceTab == 2, onClick = { serviceTab = 2; ordBanner = "" }, text = { Text("Reminders (${medReminders.size})", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            if (ordBanner.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(ordBanner, modifier = Modifier.padding(12.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        when (serviceTab) {
                            0 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Order Medicine from Clinic Pharmacy:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                                pharmacyStock.take(2).forEach { st ->
                                                    FilterChip(
                                                        selected = ordDrug == st.drugName,
                                                        onClick = { ordDrug = st.drugName },
                                                        label = { Text(st.drugName.take(16), fontSize = 10.sp) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                            OutlinedTextField(value = ordPatient, onValueChange = { ordPatient = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            OutlinedTextField(value = ordDrug, onValueChange = { ordDrug = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = ordQtyText, onValueChange = { ordQtyText = it.filter { ch -> ch.isDigit() } }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = ordAddress, onValueChange = { ordAddress = it }, label = { Text("Delivery Address") }, modifier = Modifier.weight(2f), singleLine = true)
                                            }
                                            Button(
                                                onClick = {
                                                    val q = ordQtyText.toIntOrNull() ?: 1
                                                    if (ordDrug.isNotBlank() && q > 0) {
                                                        val idx = pharmacyStock.indexOfFirst { it.drugName.equals(ordDrug.trim(), true) }
                                                        if (idx >= 0 && pharmacyStock[idx].stockQty >= q) {
                                                            val cur = pharmacyStock[idx]
                                                            pharmacyStock[idx] = cur.copy(stockQty = cur.stockQty - q)
                                                        }
                                                        val order = ProMedicineOrder(
                                                            orderId = "ORD-${medicineOrders.size + 701}",
                                                            patientName = ordPatient.ifBlank { "Patient" },
                                                            medicineName = ordDrug.trim(),
                                                            qty = q,
                                                            address = ordAddress.trim(),
                                                            status = "Confirmed"
                                                        )
                                                        medicineOrders.add(0, order)
                                                        saveState()
                                                        ordBanner = "Medicine Order ${order.orderId} confirmed!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("Place Medicine Order") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(medicineOrders) { o ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${o.orderId}: ${o.medicineName} (Qty: ${o.qty})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Patient: ${o.patientName} | Address: ${o.address} | ${o.status}", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Book Lab Home Sample Collection:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                                listOf("08:00 AM", "09:30 AM", "11:00 AM").forEach { sl ->
                                                    FilterChip(selected = labSlot == sl, onClick = { labSlot = sl }, label = { Text(sl, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            OutlinedTextField(value = labSelectedName, onValueChange = { labSelectedName = it }, label = { Text("Pathology Lab") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            OutlinedTextField(value = labTestName, onValueChange = { labTestName = it }, label = { Text("Test Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = labAddress, onValueChange = { labAddress = it }, label = { Text("Home Collection Address") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (labTestName.isNotBlank()) {
                                                        val matchedPrice = pathologyLabs.flatMap { it.tests }.firstOrNull { it.testName.equals(labTestName.trim(), true) }?.price ?: 450
                                                        val b = ProLabHomeBooking(
                                                            bookingId = "LAB-${labHomeBookings.size + 801}",
                                                            labName = labSelectedName.trim(),
                                                            testName = labTestName.trim(),
                                                            slot = labSlot,
                                                            address = labAddress.trim(),
                                                            price = matchedPrice
                                                        )
                                                        labHomeBookings.add(0, b)
                                                        saveState()
                                                        ordBanner = "Home Collection ${b.bookingId} booked for $labSlot!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("Book Home Collection ($labSlot)") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(labHomeBookings) { b ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${b.bookingId}: ${b.testName} - Rs. ${b.price}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("${b.labName} | Slot: ${b.slot} | ${b.address}", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Set Daily Medicine Reminder:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                                listOf("08:00 AM", "01:30 PM", "09:00 PM").forEach { tm ->
                                                    FilterChip(selected = remTime == tm, onClick = { remTime = tm }, label = { Text(tm, fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                                }
                                            }
                                            OutlinedTextField(value = remMed, onValueChange = { remMed = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            OutlinedTextField(value = remNote, onValueChange = { remNote = it }, label = { Text("Dose / Food Note") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (remMed.isNotBlank()) {
                                                        medReminders.add(0, ProMedReminder("REM-${medReminders.size + 1}", remMed.trim(), remTime, remNote.trim(), true))
                                                        remMed = ""
                                                        saveState()
                                                        ordBanner = "Medicine reminder added!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Reminder") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                itemsIndexed(medReminders) { idx, rm ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${rm.medicineName} (${rm.timeSlot})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("${rm.note} | ${if (rm.enabled) "ACTIVE" else "PAUSED"}", fontSize = 11.sp)
                                            }
                                            Switch(checked = rm.enabled, onCheckedChange = { medReminders[idx] = rm.copy(enabled = it); saveState() })
                                            TextButton(onClick = {
                                                onShareWhatsAppText(sessionPatientMobile.ifBlank { clinicPhone }, "Medicine Reminder: ${rm.medicineName} at ${rm.timeSlot} (${rm.note})")
                                            }) { Text("WA", fontSize = 11.sp) }
                                        }
                                    }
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
                                Text(
                                    "Billing & Revenue Analytics",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("COLLECTED (PAID)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                        Text("Rs. $paidTotal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                    }
                                }
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                                ) {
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
                                    OutlinedTextField(
                                        value = billPatName,
                                        onValueChange = { billPatName = it },
                                        label = { Text("Patient Name") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                        singleLine = true
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(
                                            value = billMobile,
                                            onValueChange = { billMobile = it },
                                            label = { Text("Mobile") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = billAmountText,
                                            onValueChange = { billAmountText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Gross (Rs.)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        OutlinedTextField(
                                            value = billDiscountText,
                                            onValueChange = { billDiscountText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Discount (Rs.)") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = billSplitText,
                                            onValueChange = { billSplitText = it },
                                            label = { Text("Split Note (e.g. UPI 200+Cash 200)") },
                                            modifier = Modifier.weight(2f),
                                            singleLine = true
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        listOf("OPD Consult", "IPD Ward", "Lab / Rx").forEach { cat ->
                                            FilterChip(
                                                selected = billCategory == cat,
                                                onClick = { billCategory = cat },
                                                label = { Text(cat, fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        listOf("UPI", "Cash", "Split (UPI+Cash)").forEach { mode ->
                                            FilterChip(
                                                selected = billMode == mode,
                                                onClick = { billMode = mode },
                                                label = { Text(mode, fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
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
                                                billBanner = "Created ${inv.invoiceNo}: Net Rs. $net (Disc Rs. $disc)"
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
                                    Text("Status: ${if (inv.isPaid) "PAID" else "PENDING"}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                        if (!inv.isPaid) {
                                            Button(
                                                onClick = { billingInvoices[idx] = inv.copy(isPaid = true); saveState() },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                            ) { Text("Mark Paid", fontSize = 11.sp) }
                                        }
                                        OutlinedButton(
                                            onClick = { onPrintLetterheadHtml(buildInvoiceHtml(inv)) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) { Text("Print Bill", fontSize = 11.sp) }
                                        OutlinedButton(
                                            onClick = {
                                                onShareWhatsAppText(
                                                    inv.mobile,
                                                    "Invoice ${inv.invoiceNo} from $clinicName: Patient ${inv.patientName}, Net Rs. $net (${inv.splitInfo}). UPI: $upiPaymentId"
                                                )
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
                    var chatSenderRole by remember { mutableStateOf(if (previousPortal == "DOCTOR") "Doctor" else "Patient") }
                    var chatInput by remember { mutableStateOf("") }
                    var consultNotes by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Live Video & Chat Room",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                TextButton(onClick = { activePortal = previousPortal }) {
                                    Text("<- Back")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = if (callActive) Color(0xFF0D5C46) else Color(0xFF37474F)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        if (callActive) "LIVE TELECONSULT ACTIVE" else "CALL PAUSED / ENDED",
                                        color = Color(0xFFFFD54F),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        "$docName • ${sessionPatientName.ifBlank { "Patient" }}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    Text(
                                        "Mic: ${if (micOn) "ON" else "MUTED"} | Camera: ${if (camOn) "ON" else "OFF"}",
                                        color = Color(0xFFE0F2F1),
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { micOn = !micOn },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(4.dp)
                                        ) { Text(if (micOn) "Mute Mic" else "Unmute", fontSize = 11.sp, color = Color.White) }
                                        OutlinedButton(
                                            onClick = { camOn = !camOn },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(4.dp)
                                        ) { Text(if (camOn) "Cam Off" else "Cam On", fontSize = 11.sp, color = Color.White) }
                                        Button(
                                            onClick = { callActive = !callActive },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(4.dp)
                                        ) { Text(if (callActive) "End Call" else "Rejoin", fontSize = 11.sp) }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onShareWhatsAppText(
                                                sessionPatientMobile.ifBlank { clinicPhone },
                                                "Video Consultation Link from $clinicName ($docName): $teleConsultUrl"
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) { Text("Share Video Link on WhatsApp", fontSize = 11.sp, color = Color.White) }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = consultNotes,
                                onValueChange = { consultNotes = it },
                                label = { Text("Consultation Notes / Vitals Summary") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Live Consultation Chat:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                                FilterChip(selected = chatSenderRole == "Patient", onClick = { chatSenderRole = "Patient" }, label = { Text("As Patient", fontSize = 11.sp) })
                                FilterChip(selected = chatSenderRole == "Doctor", onClick = { chatSenderRole = "Doctor" }, label = { Text("As Doctor", fontSize = 11.sp) })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(onClick = { consultMessages.add(ProConsultChatMsg(chatSenderRole, "रिपोर्ट्स सोबत जोडले आहेत.")) }, label = { Text("Report Sent", fontSize = 10.sp) })
                                AssistChip(onClick = { consultMessages.add(ProConsultChatMsg(chatSenderRole, "औषधे सुरू ठेवा व फॉलो-अप घ्या.")) }, label = { Text("Follow-up Advice", fontSize = 10.sp) })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    label = { Text("Type message...") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (chatInput.isNotBlank()) {
                                            consultMessages.add(ProConsultChatMsg(chatSenderRole, chatInput.trim()))
                                            chatInput = ""
                                        }
                                    },
                                    modifier = Modifier.height(54.dp)
                                ) { Text("Send", fontSize = 12.sp) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(consultMessages) { m ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (m.sender == "Doctor") Color(0xFFE8F5E9) else Color(0xFFE3F2FD)
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(m.sender, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(m.text, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                "PATIENT" -> {
                    var patTab by remember { mutableStateOf(0) }
                    var searchFilter by remember { mutableStateOf("") }
                    var selectedDocId by remember { mutableStateOf("D-101") }
                    var selectedSlot by remember { mutableStateOf("11:30 AM") }
                    var bookingPatientName by remember { mutableStateOf(sessionPatientName) }
                    var bookingPatientMobile by remember { mutableStateOf(sessionPatientMobile) }
                    var selectedLab by remember { mutableStateOf<ProSubscribedLab?>(null) }
                    var abhaNumber by remember { mutableStateOf("") }
                    var bookedAlert by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    t(lang, "रुग्ण आरोग्य व अपॉइंटमेंट हब", "मरीज़ स्वास्थ्य और अपॉइंटमेंट हब", "Patient Care & Booking Hub"),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) {
                                    Text("<- Back")
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Button(
                                    onClick = { previousPortal = "PATIENT"; activePortal = "AYU_COMPANION" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) { Text("Wellness / Yoga / Store", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "PATIENT"; activePortal = "FAMILY_VAULT" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) { Text("Family Vault", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                                OutlinedButton(
                                    onClick = { previousPortal = "PATIENT"; activePortal = "CARE_SERVICES" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Order/Lab", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "PATIENT"; activePortal = "CLINIC_OPS_SUITE" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Health/TPA", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "PATIENT"; activePortal = "TELECONSULT" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Call/Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Emergency Ambulance (108 / 112)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    Button(
                                        onClick = { onDialNumber("108") },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) { Text("Call 108", fontSize = 11.sp) }
                                }
                            }

                            ScrollableTabRow(selectedTabIndex = patTab, edgePadding = 0.dp) {
                                Tab(selected = patTab == 0, onClick = { patTab = 0 }, text = { Text("Doctors & Fees", fontSize = 12.sp) })
                                Tab(selected = patTab == 1, onClick = { patTab = 1 }, text = { Text("Hospitals", fontSize = 12.sp) })
                                Tab(selected = patTab == 2, onClick = { patTab = 2 }, text = { Text("Labs", fontSize = 12.sp) })
                                Tab(selected = patTab == 3, onClick = { patTab = 3 }, text = { Text("My Bookings (${bookedAppointments.size})", fontSize = 12.sp) })
                                Tab(selected = patTab == 4, onClick = { patTab = 4 }, text = { Text("ABHA & Diet", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            if (patTab == 0 || patTab == 1 || patTab == 2) {
                                OutlinedTextField(
                                    value = searchFilter,
                                    onValueChange = { searchFilter = it },
                                    label = { Text(t(lang, "डॉक्टर, शहर, ट्रीटमेंट किंवा स्पेशालिटी शोधा", "डॉक्टर, शहर, ट्रीटमेंट या स्पेशलिटी खोजें", "Search Doctor, City, Treatment or Specialty")) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (bookedAlert.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(bookedAlert, modifier = Modifier.padding(12.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }

                        when (patTab) {
                            0 -> {
                                item {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                                        OutlinedTextField(
                                            value = bookingPatientName,
                                            onValueChange = { bookingPatientName = it },
                                            label = { Text("Your Name") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = bookingPatientMobile,
                                            onValueChange = { bookingPatientMobile = it },
                                            label = { Text("Mobile") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                }
                                val filteredDocs = doctorDirectory.filter { doc ->
                                    searchFilter.isBlank() ||
                                        doc.name.contains(searchFilter, true) ||
                                        doc.city.contains(searchFilter, true) ||
                                        doc.specialty.contains(searchFilter, true) ||
                                        doc.treatments.any { it.treatmentName.contains(searchFilter, true) }
                                }
                                items(filteredDocs) { docItem ->
                                    val isSelected = selectedDocId == docItem.id
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, MaterialTheme.colorScheme.primary)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(docItem.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                                Text("Consult: ₹${docItem.consultFee}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                            }
                                            Text("${docItem.qualification} • ${docItem.specialty} (${docItem.city}) • ★ ${docItem.rating}", fontSize = 12.sp)
                                            Text("Exp: ${docItem.experienceYears} yrs", fontSize = 11.sp, color = Color.DarkGray)

                                            if (docItem.treatments.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text("Treatments & Fees:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                                docItem.treatments.forEach { tr ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text("• ${tr.treatmentName} (${tr.durationNote})", fontSize = 11.sp, modifier = Modifier.weight(1f))
                                                        Text("₹${tr.feeInr}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Available Time Slots:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                                docItem.slots.take(2).forEach { sl ->
                                                    FilterChip(
                                                        selected = isSelected && selectedSlot == sl,
                                                        onClick = { selectedDocId = docItem.id; selectedSlot = sl },
                                                        label = { Text(sl, fontSize = 10.sp) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                docItem.slots.drop(2).take(2).forEach { sl ->
                                                    FilterChip(
                                                        selected = isSelected && selectedSlot == sl,
                                                        onClick = { selectedDocId = docItem.id; selectedSlot = sl },
                                                        label = { Text(sl, fontSize = 10.sp) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = {
                                                    val pName = bookingPatientName.ifBlank { sessionPatientName.ifBlank { "Patient" } }
                                                    val pMob = bookingPatientMobile.ifBlank { sessionPatientMobile.ifBlank { "-" } }
                                                    val chosenSlot = if (isSelected) selectedSlot else docItem.slots.firstOrNull().orEmpty()
                                                    bookedAppointments.add(
                                                        0,
                                                        ProBookedAppointment(
                                                            id = "APT-${bookedAppointments.size + 501}",
                                                            doctorName = docItem.name,
                                                            specialty = docItem.specialty,
                                                            city = docItem.city,
                                                            slot = chosenSlot,
                                                            patientName = pName,
                                                            patientMobile = pMob,
                                                            fee = docItem.consultFee,
                                                            status = "Confirmed"
                                                        )
                                                    )
                                                    opdQueue.add(
                                                        ProQueueToken(
                                                            tokenNo = opdQueue.size + 1,
                                                            patientName = pName,
                                                            mobile = pMob,
                                                            ageSex = "OPD",
                                                            visitType = "Slot $chosenSlot",
                                                            status = "Waiting"
                                                        )
                                                    )
                                                    saveState()
                                                    bookedAlert = "${docItem.name} सोबत $chosenSlot वाजताची अपॉइंटमेंट (Fee: ₹${docItem.consultFee}) कन्फर्म झाली आहे!"
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                            ) { Text("Book Slot • ₹${docItem.consultFee} (${if (isSelected) selectedSlot else docItem.slots.first()})", fontSize = 12.sp) }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                val filteredHosp = hospitals.filter {
                                    searchFilter.isBlank() || it.city.contains(searchFilter, true) || it.name.contains(searchFilter, true)
                                }
                                items(filteredHosp) { hosp ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(hosp.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                                Text(hosp.city, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                            }
                                            Text("Specialties: ${hosp.specialties}", fontSize = 12.sp)
                                            Text("OPD: ${hosp.opdTiming} | Ph: ${hosp.phone}", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Button(
                                                    onClick = { bookedAlert = "${hosp.name} येथे OPD टोकन #${hosp.nextTokenAvailable} नोंदवले आहे." },
                                                    modifier = Modifier.weight(1f),
                                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                                ) { Text("Token #${hosp.nextTokenAvailable}", fontSize = 11.sp) }
                                                OutlinedButton(
                                                    onClick = { previousPortal = "PATIENT"; activePortal = "TELECONSULT" },
                                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                                ) { Text("Video", fontSize = 11.sp) }
                                                OutlinedButton(onClick = { onDialNumber(hosp.phone) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                                    Text("Call", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                val filteredLabs = pathologyLabs.filter {
                                    searchFilter.isBlank() || it.city.contains(searchFilter, true) || it.name.contains(searchFilter, true)
                                }
                                items(filteredLabs) { lab ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(lab.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                                Text(lab.city, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
                                            }
                                            Text("Ph: ${lab.phone} | ${if (lab.homeCollection) "Home Collection" else "Walk-in"}", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(onClick = { selectedLab = if (selectedLab == lab) null else lab }, modifier = Modifier.fillMaxWidth()) {
                                                Text(if (selectedLab == lab) "Hide Test Rates" else "View Test Rates (${lab.tests.size})", fontSize = 12.sp)
                                            }
                                            if (selectedLab == lab) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Divider(thickness = 1.dp)
                                                lab.tests.forEach { test ->
                                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(test.testName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                            Text("Report: ${test.reportTime}", fontSize = 11.sp, color = Color.Gray)
                                                        }
                                                        Text("Rs. ${test.price}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    Divider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
                                                }
                                                OutlinedButton(onClick = { onDialNumber(lab.phone) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                                    Text("Call Lab to Book")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            3 -> {
                                items(bookedAppointments) { apt ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("${apt.id}: ${apt.doctorName} (${apt.specialty})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Patient: ${apt.patientName} | Slot: ${apt.slot} (${apt.city})", fontSize = 12.sp)
                                            Text("Fee: Rs. ${apt.fee} | Status: ${apt.status}", fontSize = 12.sp, color = Color(0xFF0D5C46), fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text("ABHA Digital Health ID & Saved Prescriptions:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                            OutlinedTextField(
                                                value = abhaNumber,
                                                onValueChange = { abhaNumber = it },
                                                label = { Text("14-Digit ABHA Number / Address") },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            if (emrRecords.isEmpty()) {
                                                Text("तुमची प्रिस्क्रिप्शन नोंदी इथे दिसतील.", fontSize = 12.sp, color = Color.Gray)
                                            } else {
                                                emrRecords.take(5).forEach { r ->
                                                    Text("- ${r.patientName} (${r.visitLabel}): ${r.diagnosis}", fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text("आयुर्वेदिक निरोगी जीवनशैली मार्गदर्शक", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            Text("- दिनचर्या: सूर्योदयापूर्वी उठणे, कोमट पाणी पिणे व नियमित व्यायाम/प्राणायाम करणे.\n- ऋतुचर्या व सात्त्विक आहार: ऋतूनुसार ताजे व पचायला हलके अन्न घेणे.\n- योग्य निद्रा: रात्री वेळेवर झोपणे.\n\nटीप: हा विभाग सामान्य आरोग्य मार्गदर्शनासाठी आहे; कोणत्याही उपचारासाठी डॉक्टरांचा सल्ला घ्या.", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "HOSPITAL_LAB" -> {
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
                    val draftTests = remember { mutableStateListOf<ProLabTestPrice>() }
                    var msg by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Hospital & Lab Onboarding", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Back") }
                            }
                            TabRow(selectedTabIndex = tab) {
                                Tab(selected = tab == 0, onClick = { tab = 0; msg = "" }, text = { Text("Hospital") })
                                Tab(selected = tab == 1, onClick = { tab = 1; msg = "" }, text = { Text("Pathology Lab") })
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            if (tab == 0) {
                                Text(if (isFreeLaunchMode) "Hospital Listing (Rs. 0 - Free Launch):" else "Hospital Plan (Rs. 1,999/mo):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                OutlinedTextField(value = hName, onValueChange = { hName = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = hCity, onValueChange = { hCity = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = hSpec, onValueChange = { hSpec = it }, label = { Text("Departments") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = hPhone, onValueChange = { hPhone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                Button(
                                    onClick = {
                                        if (hName.isNotBlank() && hCity.isNotBlank()) {
                                            hospitals.add(0, ProSubscribedHospital(hName, hCity, hSpec, hPhone, "9 AM - 9 PM", 1))
                                            saveState()
                                            hName = ""; hCity = ""; hSpec = ""; hPhone = ""
                                            msg = "Hospital listed for patients!"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp)
                                ) { Text("Add Hospital Listing") }
                            } else {
                                Text(if (isFreeLaunchMode) "Lab Listing & Rate Card (Rs. 0 - Free Launch):" else "Lab Plan (Rs. 999/mo):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                OutlinedTextField(value = lName, onValueChange = { lName = it }, label = { Text("Pathology Lab Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = lCity, onValueChange = { lCity = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                OutlinedTextField(value = lPhone, onValueChange = { lPhone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                    OutlinedTextField(value = tName, onValueChange = { tName = it }, label = { Text("Test Name") }, modifier = Modifier.weight(2f), singleLine = true)
                                    OutlinedTextField(value = tPrice, onValueChange = { tPrice = it.filter { c -> c.isDigit() } }, label = { Text("Rate") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val p = tPrice.toIntOrNull() ?: 0
                                        if (tName.isNotBlank() && p > 0) {
                                            draftTests.add(ProLabTestPrice(tName, p, "6 Hours"))
                                            tName = ""; tPrice = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                ) { Text("+ Add Test (${draftTests.size})") }
                                Button(
                                    onClick = {
                                        if (lName.isNotBlank() && lCity.isNotBlank()) {
                                            val finalTests = if (draftTests.isEmpty()) listOf(ProLabTestPrice("CBC", 300, "4 Hours")) else draftTests.toList()
                                            pathologyLabs.add(0, ProSubscribedLab(lName, lCity, lPhone, true, finalTests))
                                            saveState()
                                            draftTests.clear(); lName = ""; lCity = ""; lPhone = ""
                                            msg = "Pathology Lab & Rates listed!"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
                                ) { Text("Add Pathology Lab") }
                            }
                            if (msg.isNotEmpty()) Text(msg, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                    val currentToken = opdQueue.firstOrNull { it.status == "In Cabin" } ?: opdQueue.firstOrNull()
                    val waitingList = opdQueue.filter { it != currentToken }
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("SMART WAITING ROOM TV", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = "RECEPTION" }) { Text("<- Desk") }
                            }
                            Text(clinicName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Doctor: $docName • Waiting: ${waitingList.size}", fontSize = 13.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46)), shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NOW SERVING", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        if (currentToken != null) "TOKEN #${currentToken.tokenNo}" else "NO TOKEN",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 34.sp
                                    )
                                    if (currentToken != null) {
                                        Text("${currentToken.patientName} (${currentToken.visitType})", color = Color.White, fontSize = 16.sp)
                                        Text("BP: ${currentToken.bp} | Sugar: ${currentToken.sugar} | Wt: ${currentToken.weight}", color = Color(0xFFE0F2F1), fontSize = 12.sp)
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
                    var pNurseNote by remember { mutableStateOf("") }
                    var vType by remember { mutableStateOf("New Visit") }
                    var deskBanner by remember { mutableStateOf("") }

                    val waitingCount = opdQueue.count { it.status == "Waiting" }
                    val activeTokenObj = opdQueue.firstOrNull { it.status == "In Cabin" }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Nurse & OPD Desk", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = { activePortal = "DOCTOR" },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) { Text("Doctor Live (${waitingCount} Wait)", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "RECEPTION"; activePortal = "BILLING_ANALYTICS" },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) { Text("Bills", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(onClick = { activePortal = "TV_DISPLAY" }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("TV", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Exit") }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Active Now: ${activeTokenObj?.let { "#${it.tokenNo} ${it.patientName}" } ?: "None"}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0D5C46))
                                        Text("Outside Waiting: $waitingCount patients • Live Sync -> Doctor Display", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { activePortal = "DOCTOR" },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) { Text("Open Doctor", fontSize = 10.sp) }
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
                            Text("Nurse Vitals Entry (Sent Live to Doctor):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                OutlinedTextField(value = pBp, onValueChange = { pBp = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = pSugar, onValueChange = { pSugar = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = pWeight, onValueChange = { pWeight = it }, label = { Text("Weight") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = pNurseNote, onValueChange = { pNurseNote = it }, label = { Text("Chief Complaint / Nurse Vitals Note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
                                        val cleanNote = pNurseNote.trim()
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
                                                nurseNote = cleanNote
                                            )
                                        )
                                        recordAudit("Nurse/Reception", "Token #$tNo $cleanName (BP:$cleanBp, Sugar:$cleanSugar, Wt:$cleanWt)")
                                        saveState()
                                        deskBanner = "Token #$tNo ($cleanName) pushed live to Doctor display!"
                                        pName = ""; pMob = ""; pAge = ""; pNurseNote = ""
                                    } else {
                                        deskBanner = "Please enter Patient Full Name."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) { Text("+ Add Token & Push Vitals to Doctor (#${opdQueue.size + 1})") }
                            Text("Active Queue (${opdQueue.size}) • Waiting: $waitingCount:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        itemsIndexed(opdQueue) { idx, token ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (token.status == "In Cabin") Color(0xFFE8F5E9) else Color.White
                                )
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Token #${token.tokenNo} - ${token.patientName} (${token.ageSex})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("BP: ${token.bp} | Sugar: ${token.sugar} | Wt: ${token.weight}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        if (token.nurseNote.isNotBlank()) Text("Note: ${token.nurseNote}", fontSize = 11.sp)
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
                                        activeCheckedComplaint = token.nurseNote
                                        saveState()
                                    }) {
                                        Text(if (token.status == "In Cabin") "Active" else "Call In", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "DOCTOR" -> {
                    var docTab by remember { mutableStateOf(0) }
                    var patName by remember { mutableStateOf(sessionPatientName) }
                    var patMobile by remember { mutableStateOf(sessionPatientMobile) }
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
                    val myTreatments = remember {
                        mutableStateListOf(
                            ProTreatmentFeeItem("OPD Consultation", defaultConsultFee.toIntOrNull() ?: 400, "20 mins"),
                            ProTreatmentFeeItem("Ayurvedic / Specialty Procedure", 1200, "45 mins")
                        )
                    }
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
                            if (activeCheckedComplaint.isNotBlank()) {
                                chiefComplaints = activeCheckedComplaint
                            }
                            docTab = 0
                            statusBanner = "Loaded Token #$activeCheckedTokenNo ($activeCheckedPatientName) with Nurse Vitals!"
                        }
                    }

                    val currentServingToken = opdQueue.firstOrNull { it.status == "In Cabin" }
                        ?: opdQueue.firstOrNull { it.patientName == activeCheckedPatientName }
                    val waitingPatients = opdQueue.filter { it.status == "Waiting" }
                    val outsideWaitingCount = waitingPatients.size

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
                              ${if (chiefComplaints.isNotBlank()) "<b>C/O:</b> $chiefComplaints<br/>" else ""}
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
                                OutlinedButton(
                                    onClick = { activePortal = "RECEPTION" },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) { Text("Nurse Desk", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("<- Exit") }
                            }

                            // डॉक्टरांचा Live Queue Display: सध्या कोणता नंबर चालू आहे आणि बाहेर किती रुग्ण आहेत
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("LIVE DOCTOR DISPLAY", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Surface(color = Color(0xFFFFD54F), shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                "OUTSIDE WAITING: $outsideWaitingCount",
                                                color = Color(0xFF0D5C46),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        currentServingToken?.let {
                                            "Now Serving: Token #${it.tokenNo} — ${it.patientName} (${it.ageSex})"
                                        } ?: "Now Serving: ${activeCheckedPatientName.ifBlank { "No active token — Tap a patient below" }}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                    val vitalsLine = currentServingToken?.let {
                                        "BP: ${it.bp} | Sugar: ${it.sugar} | Wt: ${it.weight}"
                                    } ?: "BP: $activeCheckedBp | Sugar: $activeCheckedSugar | Wt: $activeCheckedWeight"
                                    Text(vitalsLine, color = Color(0xFFE0F2F1), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))

                                    if (opdQueue.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Tap Patient Name to Load & Start Checkup:", color = Color(0xFFFFD54F), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        opdQueue.take(5).forEachIndexed { qIdx, qItem ->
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
                                                    activeCheckedComplaint = qItem.nurseNote
                                                    triggerLoadIntoDoctorRx++
                                                    saveState()
                                                },
                                                color = if (qItem.status == "In Cabin") Color(0xFF1B7A5E) else Color(0xFF144D3B),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("#${qItem.tokenNo} ${qItem.patientName} [${qItem.status}]", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                        Text("BP:${qItem.bp} | Sug:${qItem.sugar} | Wt:${qItem.weight}", color = Color(0xFFE0F2F1), fontSize = 10.sp)
                                                    }
                                                    Text("Checkup ->", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                when (letterheadMode) {
                                    "GALLERY_IMAGE" -> "Mode: Gallery Letterhead (${galleryLetterheadLabel.ifBlank { "Image Ready" }}) • Fee: ₹$consultVal"
                                    "CUSTOM_PREPRINTED" -> "Mode: Pre-Printed Paper (${topMm}mm Top) • Fee: ₹$consultVal"
                                    else -> "Mode: App Built-in Letterhead • Fee: ₹$consultVal"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                OutlinedButton(
                                    onClick = { previousPortal = "DOCTOR"; activePortal = "CLINIC_OPS_SUITE" },
                                    modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Ops/TPA", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "DOCTOR"; activePortal = "CLOUD_SYNC" },
                                    modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Cloud", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "DOCTOR"; activePortal = "BILLING_ANALYTICS" },
                                    modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Bills", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { previousPortal = "DOCTOR"; activePortal = "TELECONSULT" },
                                    modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                ) { Text("Call/Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            }

                            ScrollableTabRow(selectedTabIndex = docTab, edgePadding = 0.dp) {
                                Tab(selected = docTab == 0, onClick = { docTab = 0 }, text = { Text("Rx + AI", fontSize = 12.sp) })
                                Tab(selected = docTab == 1, onClick = { docTab = 1 }, text = { Text("Fees & Letterhead", fontSize = 12.sp) })
                                Tab(selected = docTab == 2, onClick = { docTab = 2 }, text = { Text("EMR (${emrRecords.size})", fontSize = 12.sp) })
                                Tab(selected = docTab == 3, onClick = { docTab = 3 }, text = { Text("Slots (${bookedAppointments.size})", fontSize = 12.sp) })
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
                                                        else "Go to Fees & Letterhead tab -> Pick Image from Gallery",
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
                                                    if (chiefComplaints.isNotBlank()) Text("C/O: $chiefComplaints", fontSize = 11.sp)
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
                                                onPrintLetterheadHtml(buildCertificateHtml("SPECIALIST REFERRAL", "Kindly evaluate <b>$pt</b> referred for <b>$dg</b>. BP: $bpVal, Sugar: $sugarVal."))
                                            },
                                            modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)
                                        ) { Text("Referral", fontSize = 10.sp) }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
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
                                    OutlinedTextField(value = chiefComplaints, onValueChange = { chiefComplaints = it }, label = { Text("Chief Complaints (Fever, Acidity, Sugar, BP, Joint Pain...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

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
                                                        allergies = allergies.trim(),
                                                        specialtyNote = specialtyNote.trim(),
                                                        chiefComplaints = chiefComplaints.trim(),
                                                        diagnosis = diagnosis.trim(),
                                                        advisedTests = advisedTests.trim(),
                                                        pathyaDiet = pathyaDiet.trim(),
                                                        medicines = rxDrugs.toList(),
                                                        fee = consultVal,
                                                        followUpDays = followUpDays.trim(),
                                                        weight = weightVal.trim()
                                                    )
                                                    // १. डॉक्टरांकडे EMR मध्ये सेव्ह
                                                    emrRecords.add(0, newRec)
                                                    // २. Owner कडे रेकॉर्डमध्ये सेव्ह
                                                    ownerSavedRecords.add(0, newRec)
                                                    // ३. बिल तयार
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
                                                    // ४. रांगेतील सध्याचा रुग्ण पूर्ण झाल्याचे नोंदवा
                                                    val qIdx = opdQueue.indexOfFirst {
                                                        it.status == "In Cabin" || it.patientName.equals(cleanPat, true)
                                                    }
                                                    if (qIdx >= 0) {
                                                        opdQueue[qIdx] = opdQueue[qIdx].copy(status = "Done")
                                                    }
                                                    recordAudit(docName, "Saved Rx (Doctor+Owner) & Sent WA for $cleanPat")
                                                    // ५. क्लाउड/पर्सिस्टंट स्टोअरमध्ये सेव्ह
                                                    saveState()
                                                    // ६. प्रिंट/PDF साठी पाठवा
                                                    onPrintLetterheadHtml(buildHtmlForSelectedLetterhead())
                                                    // ७. WhatsApp वर पाठवा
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
                                    Text("Doctor Fees, Treatments & Letterhead:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Consultation Fee & Treatments with Rates:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            OutlinedTextField(
                                                value = defaultConsultFee,
                                                onValueChange = { defaultConsultFee = it.filter { ch -> ch.isDigit() }; saveState() },
                                                label = { Text("Default OPD Consultation Fee (₹)") },
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                singleLine = true
                                            )
                                            OutlinedTextField(
                                                value = newTrName,
                                                onValueChange = { newTrName = it },
                                                label = { Text("Treatment / Procedure Name") },
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                singleLine = true
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(
                                                    value = newTrFee,
                                                    onValueChange = { newTrFee = it.filter { ch -> ch.isDigit() } },
                                                    label = { Text("Fee (₹)") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                                OutlinedTextField(
                                                    value = newTrDur,
                                                    onValueChange = { newTrDur = it },
                                                    label = { Text("Duration") },
                                                    modifier = Modifier.weight(1f),
                                                    singleLine = true
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    val f = newTrFee.toIntOrNull() ?: 0
                                                    if (newTrName.isNotBlank() && f > 0) {
                                                        val itemTr = ProTreatmentFeeItem(newTrName.trim(), f, newTrDur.trim().ifBlank { "30 mins" })
                                                        myTreatments.add(0, itemTr)
                                                        val dIdx = doctorDirectory.indexOfFirst { it.name.equals(docName, true) }
                                                        if (dIdx >= 0) {
                                                            val curDoc = doctorDirectory[dIdx]
                                                            doctorDirectory[dIdx] = curDoc.copy(
                                                                consultFee = defaultConsultFee.toIntOrNull() ?: curDoc.consultFee,
                                                                treatments = listOf(itemTr) + curDoc.treatments
                                                            )
                                                        }
                                                        newTrName = ""; newTrFee = ""
                                                        statusBanner = "Treatment & fee added!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Treatment & Fee") }
                                            myTreatments.forEach { tr ->
                                                Text("• ${tr.treatmentName} (${tr.durationNote}) — ₹${tr.feeInr}", fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        FilterChip(
                                            selected = letterheadMode == "BUILTIN",
                                            onClick = { letterheadMode = "BUILTIN"; saveState() },
                                            label = { Text("1. Built-in", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = letterheadMode == "GALLERY_IMAGE",
                                            onClick = { letterheadMode = "GALLERY_IMAGE"; saveState() },
                                            label = { Text("2. Gallery Image", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = letterheadMode == "CUSTOM_PREPRINTED",
                                            onClick = { letterheadMode = "CUSTOM_PREPRINTED"; saveState() },
                                            label = { Text("3. Pre-Printed", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    when (letterheadMode) {
                                        "GALLERY_IMAGE" -> {
                                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text("Upload Letterpad Image from Phone Gallery:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                                    Text(
                                                        if (galleryLetterheadLabel.isNotBlank()) "Selected: $galleryLetterheadLabel"
                                                        else "No image selected yet.",
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.padding(vertical = 6.dp)
                                                    )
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
                                                    Text("Doctor's Own Pre-Printed Paper Setup:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1565C0))
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedTextField(
                                                            value = customTopMarginMm,
                                                            onValueChange = { customTopMarginMm = it.filter { ch -> ch.isDigit() }; saveState() },
                                                            label = { Text("Top Blank (mm)") },
                                                            modifier = Modifier.weight(1f), singleLine = true
                                                        )
                                                        OutlinedTextField(
                                                            value = customBottomMarginMm,
                                                            onValueChange = { customBottomMarginMm = it.filter { ch -> ch.isDigit() }; saveState() },
                                                            label = { Text("Bottom Blank (mm)") },
                                                            modifier = Modifier.weight(1f), singleLine = true
                                                        )
                                                    }
                                                    OutlinedTextField(
                                                        value = customClinicHeaderNote,
                                                        onValueChange = { customClinicHeaderNote = it; saveState() },
                                                        label = { Text("Optional Branch / Sub-Header Note") },
                                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true
                                                    )
                                                }
                                            }
                                        }
                                        else -> {
                                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text("App Built-in Letterhead Details:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0D5C46))
                                                    OutlinedTextField(value = docName, onValueChange = { docName = it; saveState() }, label = { Text("Doctor Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docQualification, onValueChange = { docQualification = it; saveState() }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docSpecialty, onValueChange = { docSpecialty = it; saveState() }, label = { Text("Specialty") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it; saveState() }, label = { Text("Council Reg. No.") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicName, onValueChange = { clinicName = it; saveState() }, label = { Text("Clinic / Hospital Name") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicAddress, onValueChange = { clinicAddress = it; saveState() }, label = { Text("Clinic Address") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicPhone, onValueChange = { clinicPhone = it; saveState() }, label = { Text("Clinic Phone") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                                    OutlinedTextField(value = clinicTiming, onValueChange = { clinicTiming = it; saveState() }, label = { Text("OPD Timing") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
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
                                    Text("EMR History, Search & Backup/Restore:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = emrSearch,
                                        onValueChange = { emrSearch = it },
                                        label = { Text("Search Patient by Name / Mobile / Diagnosis...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            onExportBackupJson(serializeBackup())
                                            statusBanner = "Full Backup Exported!"
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Export Full Backup") }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = restorePaste,
                                        onValueChange = { restorePaste = it },
                                        label = { Text("Paste Backup Code to Restore...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            if (restoreFromBackup(restorePaste.trim())) {
                                                restorePaste = ""
                                                saveState()
                                                statusBanner = "Backup Restored Successfully!"
                                            } else statusBanner = "Invalid backup format."
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    ) { Text("Restore From Backup") }
                                    if (statusBanner.isNotEmpty()) {
                                        Text(statusBanner, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                val filtered = emrRecords.filter {
                                    emrSearch.isBlank() ||
                                        it.patientName.contains(emrSearch, true) ||
                                        it.mobile.contains(emrSearch, true) ||
                                        it.diagnosis.contains(emrSearch, true)
                                }
                                items(filtered) { rec ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("${rec.patientName} (${rec.visitLabel}) - Rs. ${rec.fee}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("BP: ${rec.bp} | Sugar: ${rec.sugar} | Wt: ${rec.weight.ifBlank { "-" }} | Diagnosis: ${rec.diagnosis}", fontSize = 12.sp)
                                            Text("Rx: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                Button(
                                                    onClick = {
                                                        patName = rec.patientName
                                                        patMobile = rec.mobile
                                                        patAgeSex = rec.ageSex
                                                        bpVal = rec.bp
                                                        sugarVal = rec.sugar
                                                        weightVal = rec.weight.ifBlank { "70 kg" }
                                                        allergies = rec.allergies
                                                        specialtyNote = rec.specialtyNote
                                                        chiefComplaints = rec.chiefComplaints
                                                        diagnosis = rec.diagnosis
                                                        advisedTests = rec.advisedTests
                                                        pathyaDiet = rec.pathyaDiet
                                                        rxDrugs.clear()
                                                        rxDrugs.addAll(rec.medicines)
                                                        docTab = 0
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                                ) { Text("Repeat Rx", fontSize = 11.sp) }
                                                OutlinedButton(
                                                    onClick = {
                                                        onShareWhatsAppText(rec.mobile, "Namaste ${rec.patientName}, follow-up reminder from *$clinicName* (${rec.followUpDays}). Ph: $clinicPhone")
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                                ) { Text("Reminder", fontSize = 11.sp) }
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                items(bookedAppointments) { apt ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${apt.patientName} (${apt.slot})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text("Doctor: ${apt.doctorName} | Mobile: ${apt.patientMobile} | Rs. ${apt.fee}", fontSize = 12.sp)
                                            }
                                            OutlinedButton(onClick = {
                                                patName = apt.patientName
                                                patMobile = apt.patientMobile
                                                docTab = 0
                                            }) { Text("Open Rx", fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "OWNER" -> {
                    var ownerTab by remember { mutableStateOf(0) }
                    var ownerMsg by remember { mutableStateOf("") }

                    var ygInstructor by remember { mutableStateOf("") }
                    var ygShalaCity by remember { mutableStateOf("Pune / Nagpur, Maharashtra") }
                    var ygCert by remember { mutableStateOf("Certified Yoga Instructor") }
                    var ygStyle by remember { mutableStateOf("Pranayama & Breathwork") }
                    var ygLangs by remember { mutableStateOf("Marathi • Hindi • English") }
                    var ygFeeInr by remember { mutableStateOf("999") }
                    var ygFeeUsd by remember { mutableStateOf("18") }
                    var ygMorning by remember { mutableStateOf("Mon - Sat (60 min) • 6:30 AM IST") }
                    var ygEvening by remember { mutableStateOf("Mon - Fri (50 min) • 7:00 PM IST") }

                    var prdName by remember { mutableStateOf("") }
                    var prdCat by remember { mutableStateOf("Ayurvedic Wellness") }
                    var prdBenefit by remember { mutableStateOf("") }
                    var prdPrice by remember { mutableStateOf("299") }

                    var newDocName by remember { mutableStateOf("") }
                    var newDocQual by remember { mutableStateOf("BAMS / MD") }
                    var newDocSpec by remember { mutableStateOf("Ayurveda") }
                    var newDocCity by remember { mutableStateOf("Nagpur") }
                    var newDocFee by remember { mutableStateOf("500") }
                    var newDocTreatment by remember { mutableStateOf("Panchakarma / Consultation") }
                    var newDocTreatFee by remember { mutableStateOf("1500") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Text("Owner Master Control", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Code 976350 • Saved Rx (${ownerSavedRecords.size}), Yoga, Products & Doctors", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (isFreeLaunchMode) "100% FREE LAUNCH" else "PAID MODE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Switch(checked = isFreeLaunchMode, onCheckedChange = { isFreeLaunchMode = it; saveState() })
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            ScrollableTabRow(selectedTabIndex = ownerTab, edgePadding = 0.dp) {
                                Tab(selected = ownerTab == 0, onClick = { ownerTab = 0; ownerMsg = "" }, text = { Text("Saved Rx (${ownerSavedRecords.size})", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 1, onClick = { ownerTab = 1; ownerMsg = "" }, text = { Text("Add Yoga (${yogaClassesList.size})", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 2, onClick = { ownerTab = 2; ownerMsg = "" }, text = { Text("Add Product (${ayuStoreProducts.size})", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 3, onClick = { ownerTab = 3; ownerMsg = "" }, text = { Text("Doctors & Fees (${doctorDirectory.size})", fontSize = 11.sp) })
                                Tab(selected = ownerTab == 4, onClick = { ownerTab = 4; ownerMsg = "" }, text = { Text("All Portals", fontSize = 11.sp) })
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            if (ownerMsg.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(ownerMsg, modifier = Modifier.padding(10.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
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
                                                Text("BP: ${rec.bp} | Sugar: ${rec.sugar} | Wt: ${rec.weight.ifBlank { "-" }}", fontSize = 11.sp)
                                                Text("Diagnosis: ${rec.diagnosis}", fontSize = 12.sp)
                                                Text("Rx: ${rec.medicines.joinToString { "${it.name} (${it.timing})" }}", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Add Yoga Class / Instructor (Shows in Patient Live Yoga):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                            OutlinedTextField(value = ygInstructor, onValueChange = { ygInstructor = it }, label = { Text("Yoga Teacher / Class Name *") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = ygShalaCity, onValueChange = { ygShalaCity = it }, label = { Text("Yoga Shala & City") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = ygCert, onValueChange = { ygCert = it }, label = { Text("Certification / Qualification") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = ygStyle, onValueChange = { ygStyle = it }, label = { Text("Yoga Style (e.g. Pranayama, Senior, Back-Care)") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = ygLangs, onValueChange = { ygLangs = it }, label = { Text("Languages") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = ygFeeInr, onValueChange = { ygFeeInr = it.filter { ch -> ch.isDigit() } }, label = { Text("Fee ₹/mo") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = ygFeeUsd, onValueChange = { ygFeeUsd = it.filter { ch -> ch.isDigit() } }, label = { Text("Intl $/mo") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            OutlinedTextField(value = ygMorning, onValueChange = { ygMorning = it }, label = { Text("Morning Batch & Seats") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = ygEvening, onValueChange = { ygEvening = it }, label = { Text("Evening Batch & Seats") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (ygInstructor.isNotBlank()) {
                                                        yogaClassesList.add(
                                                            0,
                                                            ProYogaClassItem(
                                                                id = "YG-${yogaClassesList.size + 101}",
                                                                instructorName = ygInstructor.trim(),
                                                                shalaOrCity = ygShalaCity.trim().ifBlank { "AyuMitra Yoga Studio" },
                                                                certification = ygCert.trim().ifBlank { "Certified Yoga Instructor" },
                                                                styleTag = ygStyle.trim().ifBlank { "Yoga & Pranayama" },
                                                                languages = ygLangs.trim().ifBlank { "Marathi • Hindi • English" },
                                                                monthlyFeeInr = ygFeeInr.toIntOrNull() ?: 999,
                                                                monthlyFeeUsd = ygFeeUsd.toIntOrNull() ?: 18,
                                                                rating = "5.0",
                                                                reviewCount = 1,
                                                                morningBatch = ygMorning.trim(),
                                                                morningSeats = 8,
                                                                eveningBatch = ygEvening.trim(),
                                                                eveningSeats = 8,
                                                                summary = "Live guided yoga & breathwork session added by Owner."
                                                            )
                                                        )
                                                        recordAudit("Owner", "Added Yoga class: ${ygInstructor.trim()}")
                                                        ygInstructor = ""
                                                        ownerMsg = "Yoga class added! Visible in Wellness -> Live Yoga."
                                                    } else ownerMsg = "Enter Yoga Teacher / Class Name."
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Yoga Class") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(yogaClassesList) { yc ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${yc.instructorName} — ₹${yc.monthlyFeeInr}/mo ($${yc.monthlyFeeUsd}/mo)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("${yc.shalaOrCity} | ${yc.styleTag}", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            2 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Add Wellness Store Product (Shows in Store):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            OutlinedTextField(value = prdName, onValueChange = { prdName = it }, label = { Text("Product Name *") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = prdCat, onValueChange = { prdCat = it }, label = { Text("Category (e.g. Hair Care, Immunity)") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = prdBenefit, onValueChange = { prdBenefit = it }, label = { Text("Key Benefits") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            OutlinedTextField(value = prdPrice, onValueChange = { prdPrice = it.filter { ch -> ch.isDigit() } }, label = { Text("Price (₹)") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Button(
                                                onClick = {
                                                    if (prdName.isNotBlank()) {
                                                        ayuStoreProducts.add(
                                                            0,
                                                            ProAyuStoreProduct(
                                                                id = "PRD-${ayuStoreProducts.size + 1}",
                                                                productName = prdName.trim(),
                                                                category = prdCat.trim().ifBlank { "Ayurveda" },
                                                                benefit = prdBenefit.trim().ifBlank { "Classical Ayurvedic wellness product" },
                                                                price = prdPrice.toIntOrNull() ?: 250
                                                            )
                                                        )
                                                        recordAudit("Owner", "Added Store Product: ${prdName.trim()}")
                                                        prdName = ""; prdBenefit = ""
                                                        ownerMsg = "Product added to Store!"
                                                    } else ownerMsg = "Enter Product Name."
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Product to Store") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(ayuStoreProducts) { prd ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${prd.productName} — ₹${prd.price}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("${prd.category} • ${prd.benefit}", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            3 -> {
                                item {
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Add Doctor, Treatment & Fee:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                            OutlinedTextField(value = newDocName, onValueChange = { newDocName = it }, label = { Text("Doctor Name *") }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = newDocQual, onValueChange = { newDocQual = it }, label = { Text("Qualification") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = newDocSpec, onValueChange = { newDocSpec = it }, label = { Text("Specialty") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = newDocCity, onValueChange = { newDocCity = it }, label = { Text("City") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = newDocFee, onValueChange = { newDocFee = it.filter { ch -> ch.isDigit() } }, label = { Text("Consult Fee ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                                OutlinedTextField(value = newDocTreatment, onValueChange = { newDocTreatment = it }, label = { Text("Treatment Name") }, modifier = Modifier.weight(2f), singleLine = true)
                                                OutlinedTextField(value = newDocTreatFee, onValueChange = { newDocTreatFee = it.filter { ch -> ch.isDigit() } }, label = { Text("Treat Fee ₹") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            Button(
                                                onClick = {
                                                    if (newDocName.isNotBlank()) {
                                                        val cFee = newDocFee.toIntOrNull() ?: 500
                                                        val tFee = newDocTreatFee.toIntOrNull() ?: 1200
                                                        doctorDirectory.add(
                                                            0,
                                                            ProDoctorDirectoryItem(
                                                                id = "D-${doctorDirectory.size + 101}",
                                                                name = newDocName.trim(),
                                                                qualification = newDocQual.trim().ifBlank { "BAMS / MD" },
                                                                specialty = newDocSpec.trim().ifBlank { "Ayurveda" },
                                                                city = newDocCity.trim().ifBlank { "Nagpur" },
                                                                experienceYears = 5,
                                                                consultFee = cFee,
                                                                rating = "4.9",
                                                                reviewCount = 25,
                                                                slots = listOf("10:30 AM", "12:00 PM", "06:00 PM", "07:30 PM"),
                                                                treatments = listOf(
                                                                    ProTreatmentFeeItem("OPD Consultation", cFee, "20 mins"),
                                                                    ProTreatmentFeeItem(newDocTreatment.trim().ifBlank { "Special Therapy" }, tFee, "45 mins")
                                                                )
                                                            )
                                                        )
                                                        recordAudit("Owner", "Added Doctor ${newDocName.trim()} (Fee ₹$cFee)")
                                                        newDocName = ""
                                                        ownerMsg = "Doctor, treatment & fee added!"
                                                    } else ownerMsg = "Enter Doctor Name."
                                                },
                                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                            ) { Text("+ Add Doctor & Treatments") }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(doctorDirectory) { d ->
                                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${d.name} (${d.qualification}) • Consult: ₹${d.consultFee}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Treatments: ${d.treatments.joinToString { "${it.treatmentName} (₹${it.feeInr})" }}", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            else -> {
                                item {
                                    Button(onClick = { activePortal = "DOCTOR" }, modifier = Modifier.fillMaxWidth().height(46.dp)) { Text("Doctor Cabin") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "AYU_COMPANION" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("AyuMitra Wellness, Yoga & Store") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "CLINIC_OPS_SUITE" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Schedules, Reports, TPA & Audit") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "CLOUD_SYNC" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Live Cloud Backend & Sync") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "FAMILY_VAULT" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Family Health Vault") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "CARE_SERVICES" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Medicine Orders, E-Lab & Reminders") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "BILLING_ANALYTICS" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Billing & Revenue Analytics") }
                                    OutlinedButton(onClick = { previousPortal = "OWNER"; activePortal = "TELECONSULT" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Live Video & Chat Room") }
                                    OutlinedButton(onClick = { activePortal = "RECEPTION" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("OPD Queue & Reception") }
                                    OutlinedButton(onClick = { activePortal = "TV_DISPLAY" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Smart Waiting Room TV") }
                                    OutlinedButton(onClick = { activePortal = "PHARMACY_IPD" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Pharmacy Stock & IPD Beds") }
                                    OutlinedButton(onClick = { activePortal = "PATIENT" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Patient Hub, Doctors & Fees") }
                                    OutlinedButton(onClick = { activePortal = "HOSPITAL_LAB" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(46.dp)) { Text("Hospital & Lab Onboarding") }
                                }
                            }
                        }

                        item {
                            TextButton(onClick = { isOwnerMode = false; activePortal = "LOGIN" }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("Logout") }
                        }
                    }
                }

                else -> {
                    var patName by remember { mutableStateOf(sessionPatientName) }
                    var patContact by remember { mutableStateOf(sessionPatientMobile) }
                    var patCity by remember { mutableStateOf(sessionCity) }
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
                            Text(t(lang, "सर्व पॅथी डॉक्टर्स • हॉस्पिटल्स • लॅब्स • योग व आयुर्वेद", "सभी पैथी डॉक्टर्स • हॉस्पिटल • लैब • योग व आयुर्वेद", "Healthcare, Hospital OS & Ayurveda Companion"), fontSize = 12.sp)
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
                                                else {
                                                    sessionPatientName = patName.trim()
                                                    sessionPatientMobile = patContact.trim()
                                                    if (patCity.isNotBlank()) sessionCity = patCity.trim()
                                                    isOwnerMode = false
                                                    activePortal = "PATIENT"
                                                }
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
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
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
                                                else if (recPinInput == receptionPin) { isOwnerMode = false; activePortal = "RECEPTION" }
                                                else errText = "Invalid Reception PIN!"
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text("Open OPD Queue") }
                                    }
                                }
                            }

                            if (errText.isNotEmpty()) Text(errText, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                    else { isOwnerMode = false; activePortal = "HOSPITAL_LAB" }
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(if (isFreeLaunchMode) "Hospital & Lab Free Listing" else "Hospital & Lab Portal")
                            }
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

