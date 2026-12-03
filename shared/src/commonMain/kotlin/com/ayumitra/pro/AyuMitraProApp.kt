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
    val isOccupied: Boolean
)

data class ProPharmacyStock(
    val drugName: String,
    val stockQty: Int,
    val mrp: Int
)

data class ProPatientRecord(
    val id: String,
    val patientName: String,
    val abhaId: String,
    val mobile: String,
    val ageSex: String,
    val bp: String,
    val sugar: String,
    val allergies: String,
    val diagnosis: String,
    val advisedTests: String,
    val pathyaDiet: String,
    val medicines: List<ProMedicineItem>,
    val totalBill: Int,
    val paymentStatus: String
)

data class SubscribedHospital(
    val name: String,
    val city: String,
    val specialties: String,
    val phone: String,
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

private fun checkSafetyAlert(drugs: List<ProMedicineItem>, allergies: String): String {
    val allg = allergies.lowercase()
    val names = drugs.map { it.name.lowercase() }
    if (allg.contains("penicillin") && names.any { it.contains("amoxicillin") || it.contains("clavulanic") }) {
        return "🚨 ALLERGY ALERT: Penicillin Allergy! Avoid Amoxicillin/Clavulanate."
    }
    if (names.count { it.contains("aceclofenac") || it.contains("ibuprofen") || it.contains("diclofenac") || it.contains("aspirin") } >= 2) {
        return "⚠️ INTERACTION WARNING: Multiple NSAIDs selected together."
    }
    return ""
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
    var clinicName by remember { mutableStateOf("AyuMitra Multispeciality Clinic") }
    var clinicAddress by remember { mutableStateOf("Nagpur, Maharashtra") }
    var clinicPhone by remember { mutableStateOf("9823000000") }
    var clinicLogoBadge by remember { mutableStateOf("⚕️") }
    var digitalSignatureText by remember { mutableStateOf("Dr. Vaibhav Halge (Digitally Signed)") }
    var upiPaymentId by remember { mutableStateOf("clinic@upi") }
    var defaultConsultFee by remember { mutableStateOf("400") }
    var receptionPin by remember { mutableStateOf("1234") }

    val hospitals = remember {
        mutableStateListOf(
            SubscribedHospital("AyuMitra Multi-Specialty Hospital", "Nagpur", "Allopathy, Ayurveda, ICU", "9823001122", 14),
            SubscribedHospital("Shree Dhanwantari Hospital", "Pune", "Medicine, Ortho, Ayurveda", "9822003344", 8),
            SubscribedHospital("City Care Hospital", "Mumbai", "General, Dental, Pediatrics", "9820005566", 21)
        )
    }

    val pathologyLabs = remember {
        mutableStateListOf(
            SubscribedPathologyLab(
                "Metro Care Pathology", "Nagpur", "9823112233", true,
                listOf(LabTestPrice("CBC", 300, "4 Hrs"), LabTestPrice("Thyroid (T3,T4,TSH)", 550, "6 Hrs"), LabTestPrice("HbA1c", 450, "4 Hrs"))
            ),
            SubscribedPathologyLab(
                "Accurate Bio-Lab", "Pune", "9822445566", true,
                listOf(LabTestPrice("CBC + ESR", 350, "3 Hrs"), LabTestPrice("LFT", 600, "6 Hrs"), LabTestPrice("KFT", 600, "6 Hrs"))
            )
        )
    }

    val opdQueue = remember {
        mutableStateListOf(
            ProQueueToken(1, "Rahul Deshmukh", "9823001100", "32y/M", "New Visit", "Waiting"),
            ProQueueToken(2, "Sneha Kulkarni", "9823002200", "28y/F", "Follow-up", "Waiting")
        )
    }

    val hospitalBeds = remember {
        mutableStateListOf(
            ProHospitalBed("GEN-01", "General Ward", 1200, "Suresh Patil", true),
            ProHospitalBed("GEN-02", "General Ward", 1200, "", false),
            ProHospitalBed("ICU-01", "ICU", 5500, "Anand Joshi", true)
        )
    }

    val pharmacyStock = remember {
        mutableStateListOf(
            ProPharmacyStock("Tab. Paracetamol 650mg", 120, 32),
            ProPharmacyStock("Tab. Amoxicillin 500mg + Clavulanic Acid", 7, 185),
            ProPharmacyStock("Avipattikar Churna", 25, 110)
        )
    }

    val patientRecords = remember { mutableStateListOf<ProPatientRecord>() }

    fun serializeVault(): String {
        val header = listOf(
            docName, docSpecialty, docQualification, docRegNo, clinicName, clinicAddress,
            clinicPhone, clinicLogoBadge, digitalSignatureText, upiPaymentId, defaultConsultFee,
            receptionPin, isFreeLaunchMode.toString(), docRegistered.toString(), savedDocId,
            savedDocPass, consentAccepted.toString()
        ).joinToString("||")
        val recs = patientRecords.joinToString(";;") { r ->
            val meds = r.medicines.joinToString("~") { "${it.name}^${it.dose}^${it.timing}^${it.duration}^${it.instruction}" }
            listOf(
                r.id, r.patientName, r.abhaId, r.mobile, r.ageSex, r.bp, r.sugar,
                r.allergies, r.diagnosis, r.advisedTests, r.pathyaDiet, meds,
                r.totalBill.toString(), r.paymentStatus
            ).joinToString("|")
        }
        return "AYUPRO_V6##$header##$recs"
    }

    fun restoreVault(raw: String): Boolean {
        if (!raw.startsWith("AYUPRO_V6##")) return false
        return try {
            val parts = raw.split("##")
            val h = parts[1].split("||")
            if (h.size >= 17) {
                docName = h[0]; docSpecialty = h[1]; docQualification = h[2]; docRegNo = h[3]
                clinicName = h[4]; clinicAddress = h[5]; clinicPhone = h[6]; clinicLogoBadge = h[7]
                digitalSignatureText = h[8]; upiPaymentId = h[9]; defaultConsultFee = h[10]
                receptionPin = h[11]; isFreeLaunchMode = h[12].toBooleanStrictOrNull() ?: true
                docRegistered = h[13].toBooleanStrictOrNull() ?: false; savedDocId = h[14]
                savedDocPass = h[15]; consentAccepted = h[16].toBooleanStrictOrNull() ?: false
            }
            if (parts.size > 2 && parts[2].isNotBlank()) {
                patientRecords.clear()
                parts[2].split(";;").forEach { row ->
                    val f = row.split("|")
                    if (f.size >= 14) {
                        val meds = if (f[11].isBlank()) emptyList() else f[11].split("~").map { m ->
                            val mp = m.split("^")
                            ProMedicineItem(mp.getOrElse(0) { "" }, mp.getOrElse(1) { "" }, mp.getOrElse(2) { "" }, mp.getOrElse(3) { "" }, mp.getOrElse(4) { "" })
                        }
                        patientRecords.add(
                            ProPatientRecord(
                                id = f[0], patientName = f[1], abhaId = f[2], mobile = f[3], ageSex = f[4],
                                bp = f[5], sugar = f[6], allergies = f[7], diagnosis = f[8], advisedTests = f[9],
                                pathyaDiet = f[10], medicines = meds, totalBill = f[12].toIntOrNull() ?: 0,
                                paymentStatus = f[13]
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
        if (initialSavedState.isNotBlank()) restoreVault(initialSavedState)
    }

    fun syncSave() {
        onSavePersistentState(serializeVault())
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
                    var tab by remember { mutableStateOf(0) }
                    var cityFilter by remember { mutableStateOf("") }
                    var selectedLab by remember { mutableStateOf<SubscribedPathologyLab?>(null) }
                    var alertMsg by remember { mutableStateOf("") }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LanguageBar(lang = lang, onSelect = { lang = it })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(t(lang, "रुग्ण पोर्टल", "मरीज़ पोर्टल", "Patient Portal"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Row {
                                    OutlinedButton(onClick = { onDialNumber("108") }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                        Text("🚑 108", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("← Back") }
                                }
                            }
                            TabRow(selectedTabIndex = tab) {
                                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("🏥 Hospitals", fontSize = 12.sp) })
                                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("🔬 Labs", fontSize = 12.sp) })
                                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("📂 Locker", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (tab < 2) {
                                OutlinedTextField(value = cityFilter, onValueChange = { cityFilter = it }, label = { Text(t(lang, "शहर शोधा", "शहर खोजें", "Search City")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (alertMsg.isNotEmpty()) {
                                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                    Text(alertMsg, modifier = Modifier.padding(10.dp), color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        if (tab == 0) {
                            items(hospitals.filter { cityFilter.isBlank() || it.city.contains(cityFilter, true) }) { h ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("🏥 ${h.name} (${h.city})", fontWeight = FontWeight.Bold)
                                        Text("${h.specialties} | Ph: ${h.phone}", fontSize = 12.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                            Button(onClick = { alertMsg = "✅ Token #${h.nextTokenAvailable} booked at ${h.name}" }, modifier = Modifier.weight(1f)) {
                                                Text("Token #${h.nextTokenAvailable}", fontSize = 11.sp)
                                            }
                                            OutlinedButton(onClick = { onDialNumber(h.phone) }) { Text("Call", fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }
                        } else if (tab == 1) {
                            items(pathologyLabs.filter { cityFilter.isBlank() || it.city.contains(cityFilter, true) }) { l ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("🔬 ${l.name} (${l.city})", fontWeight = FontWeight.Bold)
                                        Text("Ph: ${l.phone} | ${if (l.homeCollection) "Home Collection" else "Walk-in"}", fontSize = 12.sp)
                                        Button(onClick = { selectedLab = if (selectedLab == l) null else l }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                                            Text(if (selectedLab == l) "Hide Tests" else "View Test Rates (${l.tests.size})", fontSize = 11.sp)
                                        }
                                        if (selectedLab == l) {
                                            l.tests.forEach { tst ->
                                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("${tst.testName} (${tst.reportTime})", fontSize = 12.sp)
                                                    Text("₹${tst.price}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(patientRecords) { rec ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("${rec.patientName} ${if (rec.abhaId.isNotBlank()) "• ABHA: ${rec.abhaId}" else ""}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Diagnosis: ${rec.diagnosis} | BP: ${rec.bp}", fontSize = 12.sp)
                                        Text("Rx: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp, color = Color(0xFF0D5C46))
                                    }
                                }
                            }
                        }
                    }
                }

                "RECEPTION" -> {
                    var pName by remember { mutableStateOf("") }
                    var pMob by remember { mutableStateOf("") }
                    var pAge by remember { mutableStateOf("") }
                    var admitName by remember { mutableStateOf("") }
                    var tvMode by remember { mutableStateOf(false) }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LanguageBar(lang = lang, onSelect = { lang = it })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("🛎️ Reception & IPD — $clinicName", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = { tvMode = !tvMode }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text(if (tvMode) "Desk" else "📺 TV", fontSize = 11.sp)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("← Exit") }
                            }
                        }
                        if (tvMode) {
                            item {
                                val current = opdQueue.firstOrNull()
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF0D5C46))) {
                                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("NOW SERVING", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                                        Text(if (current != null) "TOKEN #${current.tokenNo}" else "NO TOKEN", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                        if (current != null) Text(current.patientName, color = Color.White, fontSize = 18.sp)
                                    }
                                }
                            }
                            items(opdQueue) { q ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                    Text("Token #${q.tokenNo} — ${q.patientName} (${q.visitType})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            item {
                                OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = pMob, onValueChange = { pMob = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = pAge, onValueChange = { pAge = it }, label = { Text("Age/Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Button(
                                    onClick = {
                                        if (pName.isNotBlank()) {
                                            opdQueue.add(ProQueueToken(opdQueue.size + 1, pName, pMob, pAge, "OPD", "Waiting"))
                                            pName = ""; pMob = ""; pAge = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                ) { Text("+ Generate Token #${opdQueue.size + 1}") }

                                Text("🛏️ IPD Beds:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                OutlinedTextField(value = admitName, onValueChange = { admitName = it }, label = { Text("Patient Name for Bed") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            }
                            itemsIndexed(hospitalBeds) { idx, bed ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${bed.bedId} (${bed.wardType}) — ₹${bed.dailyCharge}/d", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text(if (bed.isOccupied) "Patient: ${bed.patientName}" else "AVAILABLE", fontSize = 11.sp)
                                        }
                                        if (bed.isOccupied) {
                                            OutlinedButton(onClick = { hospitalBeds[idx] = bed.copy(patientName = "", isOccupied = false) }) { Text("Discharge", fontSize = 11.sp) }
                                        } else {
                                            Button(onClick = {
                                                hospitalBeds[idx] = bed.copy(patientName = admitName.ifBlank { "Patient" }, isOccupied = true)
                                                admitName = ""
                                            }) { Text("Admit", fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }
                            items(opdQueue) { q ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                    Text("Token #${q.tokenNo} — ${q.patientName} | ${q.mobile}", modifier = Modifier.padding(10.dp), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                "DOCTOR" -> {
                    var tab by remember { mutableStateOf(0) }
                    var patName by remember { mutableStateOf("") }
                    var abhaId by remember { mutableStateOf("") }
                    var patMobile by remember { mutableStateOf("") }
                    var patAgeSex by remember { mutableStateOf("") }
                    var bpVal by remember { mutableStateOf("120/80") }
                    var sugarVal by remember { mutableStateOf("98 mg/dL") }
                    var allergies by remember { mutableStateOf("None") }
                    var diagnosis by remember { mutableStateOf("") }
                    var advisedTests by remember { mutableStateOf("") }
                    var pathyaDiet by remember { mutableStateOf("गरम पाणी व हलका सात्त्विक आहार.") }
                    var medName by remember { mutableStateOf("") }
                    var medDose by remember { mutableStateOf("1 Tab") }
                    var medTiming by remember { mutableStateOf("1-0-1") }
                    var medDays by remember { mutableStateOf("5 Days") }
                    val rxDrugs = remember { mutableStateListOf<ProMedicineItem>() }
                    var statusMsg by remember { mutableStateOf("") }
                    var searchQ by remember { mutableStateOf("") }

                    val smartMeds = listOf("Tab. Paracetamol 650mg", "Tab. Amoxicillin 500mg + Clavulanic Acid", "Cap. Pantoprazole 40mg", "Avipattikar Churna", "Arsenicum Album 200C")
                    val smartDiags = listOf("Acute Viral Fever / URI", "Essential Hypertension", "Type 2 Diabetes Mellitus", "Urdhwaga Amlapitta", "Acute Periapical Periodontitis")
                    val safetyWarning = checkSafetyAlert(rxDrugs, allergies)
                    val totalBill = (defaultConsultFee.toIntOrNull() ?: 400)

                    fun buildHtml(): String {
                        val rows = rxDrugs.mapIndexed { i, d -> "<tr><td>${i + 1}</td><td><b>${d.name}</b></td><td>${d.dose}</td><td>${d.timing}</td><td>${d.duration}</td></tr>" }.joinToString("")
                        return "<html><body style='font-family:sans-serif;padding:20px;'><h2>$clinicLogoBadge $docName ($docQualification)</h2><p>Reg: $docRegNo | $clinicName — $clinicAddress | Ph: $clinicPhone</p><p><b>Patient:</b> $patName ($patAgeSex) | Mob: $patMobile ${if (abhaId.isNotBlank()) "| ABHA: $abhaId" else ""}<br/><b>BP:</b> $bpVal | <b>Sugar:</b> $sugarVal | <b>Allergy:</b> $allergies<br/><b>Diagnosis:</b> $diagnosis</p><table border='1' cellpadding='5' cellspacing='0' style='width:100%;'><tr><th>#</th><th>Medicine</th><th>Dose</th><th>Timing</th><th>Days</th></tr>$rows</table>${if (advisedTests.isNotBlank()) "<p><b>Tests:</b> $advisedTests</p>" else ""}<p><b>Diet/Care:</b> $pathyaDiet</p><p><b>Bill:</b> ₹$totalBill</p><p style='text-align:right;'><b>$digitalSignatureText</b></p></body></html>"
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        item {
                            LanguageBar(lang = lang, onSelect = { lang = it })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("$clinicLogoBadge $docName", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) { Text("← Exit") }
                            }
                            TabRow(selectedTabIndex = tab) {
                                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("📄 Rx", fontSize = 12.sp) })
                                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("💊 Stock", fontSize = 12.sp) })
                                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("📊 EMR (${patientRecords.size})", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (tab == 0) {
                            item {
                                if (safetyWarning.isNotEmpty()) {
                                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                        Text(safetyWarning, modifier = Modifier.padding(10.dp), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                Surface(color = Color(0xFFFFFDF8), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, Color(0xFF0D5C46)), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("UPI: $upiPaymentId", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D5C46))
                                            Button(onClick = { onPrintLetterheadHtml(buildHtml()) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp), modifier = Modifier.height(28.dp)) {
                                                Text("🖨️ Print", fontSize = 10.sp)
                                            }
                                        }
                                        Text("$clinicLogoBadge $docName ($docSpecialty)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0D5C46))
                                        Text("$clinicName | Reg: $docRegNo", fontSize = 11.sp)
                                        Text("Patient: ${patName.ifBlank { "____" }} | BP: $bpVal | Sugar: $sugarVal", fontSize = 11.sp)
                                        if (diagnosis.isNotBlank()) Text("Diagnosis: $diagnosis", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        rxDrugs.forEachIndexed { idx, d -> Text("${idx + 1}. ${d.name} (${d.dose}, ${d.timing}, ${d.duration})", fontSize = 11.sp) }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(value = patName, onValueChange = { patName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = patMobile, onValueChange = { patMobile = it }, label = { Text("Mobile") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = patAgeSex, onValueChange = { patAgeSex = it }, label = { Text("Age/Sex") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = abhaId, onValueChange = { abhaId = it }, label = { Text("ABHA ID (Optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = bpVal, onValueChange = { bpVal = it }, label = { Text("BP") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = sugarVal, onValueChange = { sugarVal = it }, label = { Text("Sugar") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergy") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                val sugDiag = if (diagnosis.length >= 2) smartDiags.filter { it.contains(diagnosis, true) }.take(2) else emptyList()
                                if (sugDiag.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        sugDiag.forEach { sd -> AssistChip(onClick = { diagnosis = sd }, label = { Text(sd, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f)) }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = advisedTests, onValueChange = { advisedTests = it }, label = { Text("Lab Tests (CBC, Thyroid, HbA1c...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(value = pathyaDiet, onValueChange = { pathyaDiet = it }, label = { Text("Diet / Pathya") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(8.dp))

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
                                val sugMed = if (medName.length >= 2) smartMeds.filter { it.contains(medName, true) }.take(2) else emptyList()
                                if (sugMed.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                        sugMed.forEach { sm -> AssistChip(onClick = { medName = sm }, label = { Text(sm, fontSize = 10.sp, maxLines = 1) }, modifier = Modifier.weight(1f)) }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                    OutlinedTextField(value = medDays, onValueChange = { medDays = it }, label = { Text("Days") }, modifier = Modifier.weight(1f), singleLine = true)
                                    Button(
                                        onClick = {
                                            if (medName.isNotBlank()) {
                                                rxDrugs.add(ProMedicineItem(medName.trim(), medDose, medTiming, medDays, ""))
                                                medName = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(54.dp)
                                    ) { Text("+ Add Drug", fontSize = 11.sp) }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (patName.isNotBlank()) {
                                            val rec = ProPatientRecord(
                                                id = "EMR-${(1000..9999).random()}", patientName = patName, abhaId = abhaId,
                                                mobile = patMobile, ageSex = patAgeSex, bp = bpVal, sugar = sugarVal,
                                                allergies = allergies, diagnosis = diagnosis, advisedTests = advisedTests,
                                                pathyaDiet = pathyaDiet, medicines = rxDrugs.toList(), totalBill = totalBill, paymentStatus = "Paid"
                                            )
                                            patientRecords.add(0, rec)
                                            syncSave()
                                            onShareWhatsAppText(patMobile, "*$docName ($clinicName)*\nPatient: $patName\nDiagnosis: $diagnosis\nRx: ${rxDrugs.joinToString { "${it.name} (${it.timing})" }}")
                                            statusMsg = "✅ Saved & Shared!"
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("💾 Save & Share WhatsApp") }
                                if (statusMsg.isNotEmpty()) Text(statusMsg, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                            }
                        } else if (tab == 1) {
                            itemsIndexed(pharmacyStock) { idx, item ->
                                val low = item.stockQty <= 10
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = if (low) Color(0xFFFFEBEE) else Color.White)) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.drugName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Stock: ${item.stockQty} | MRP: ₹${item.mrp} ${if (low) "⚠️ LOW!" else ""}", fontSize = 11.sp)
                                        }
                                        OutlinedButton(onClick = { pharmacyStock[idx] = item.copy(stockQty = item.stockQty + 20) }) { Text("+20", fontSize = 11.sp) }
                                    }
                                }
                            }
                        } else {
                            item {
                                OutlinedTextField(value = searchQ, onValueChange = { searchQ = it }, label = { Text("Search Patient...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(onClick = { onExportBackupJson(serializeVault()) }, modifier = Modifier.fillMaxWidth()) { Text("☁️ Export Backup") }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            items(patientRecords.filter { searchQ.isBlank() || it.patientName.contains(searchQ, true) || it.mobile.contains(searchQ) }) { rec ->
                                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("${rec.patientName} — ₹${rec.totalBill}", fontWeight = FontWeight.Bold)
                                        Text("Diagnosis: ${rec.diagnosis} | BP: ${rec.bp}", fontSize = 12.sp)
                                        Text("Rx: ${rec.medicines.joinToString { it.name }}", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "OWNER" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LanguageBar(lang = lang, onSelect = { lang = it })
                            Text("⚕️ Owner Master Control", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Code 976350 Verified", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (isFreeLaunchMode) "🎉 100% FREE LAUNCH" else "💳 PAID MODE", fontWeight = FontWeight.Bold)
                                    Switch(checked = isFreeLaunchMode, onCheckedChange = { isFreeLaunchMode = it; syncSave() })
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { activePortal = "DOCTOR" }, modifier = Modifier.fillMaxWidth()) { Text("👨‍⚕️ Doctor Cabin") }
                            OutlinedButton(onClick = { activePortal = "RECEPTION" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("🛎️ Reception & IPD") }
                            OutlinedButton(onClick = { activePortal = "PATIENT" }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) { Text("🏥 Patient Portal") }
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Live Counts:", fontWeight = FontWeight.Bold)
                                    Text("• Doctors Registered: ${if (docRegistered) 1 else 0}")
                                    Text("• Hospitals: ${hospitals.size} | Labs: ${pathologyLabs.size}")
                                    Text("• IPD Beds Occupied: ${hospitalBeds.count { it.isOccupied }}/${hospitalBeds.size}")
                                    Text("• Patient EMRs: ${patientRecords.size}")
                                }
                            }
                            TextButton(onClick = { isOwnerMode = false; activePortal = "LOGIN" }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Logout") }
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
                            LanguageBar(lang = lang, onSelect = { lang = it })
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("⚕️ AyuMitra Pro", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(t(lang, "सर्व पॅथी डॉक्टर्स • हॉस्पिटल्स • लॅब्स", "सभी पैथी डॉक्टर्स • हॉस्पिटल • लैब", "Healthcare & Hospital OS"), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = consentAccepted, onCheckedChange = { consentAccepted = it; errText = ""; syncSave() })
                                    Text(
                                        t(lang, "मी Privacy Policy व Location Access स्वीकारतो.", "मैं Privacy Policy और Location स्वीकार करता हूँ।", "I accept Privacy Policy & Location Access."),
                                        fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0D5C46)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            TabRow(selectedTabIndex = loginTab) {
                                Tab(selected = loginTab == 0, onClick = { loginTab = 0; errText = "" }, text = { Text("Patient", fontSize = 12.sp) })
                                Tab(selected = loginTab == 1, onClick = { loginTab = 1; errText = "" }, text = { Text("Doctor", fontSize = 12.sp) })
                                Tab(selected = loginTab == 2, onClick = { loginTab = 2; errText = "" }, text = { Text("Reception", fontSize = 12.sp) })
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            if (loginTab == 0) {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(t(lang, "रुग्ण लॉगिन", "मरीज़ लॉगिन", "Patient Login"), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(value = patName, onValueChange = { patName = it }, label = { Text(t(lang, "नाव", "नाम", "Name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(value = patContact, onValueChange = { patContact = it }, label = { Text("Mobile / Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(value = patCity, onValueChange = { patCity = it }, label = { Text(t(lang, "शहर / लोकेशन", "शहर / लोकेशन", "City / Location")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                else if (patContact.isBlank()) errText = "Please enter Mobile or Email."
                                                else { isOwnerMode = false; activePortal = "PATIENT" }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text(t(lang, "प्रवेश करा", "प्रवेश करें", "Continue")) }
                                    }
                                }
                            } else if (loginTab == 1) {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(selected = !isNewDoc, onClick = { isNewDoc = false; errText = "" }, label = { Text("Login", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                                            FilterChip(selected = isNewDoc, onClick = { isNewDoc = true; errText = "" }, label = { Text("1st Time Reg.", fontSize = 11.sp) }, modifier = Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (isNewDoc) {
                                            OutlinedTextField(value = docName, onValueChange = { docName = it }, label = { Text("Doctor Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docRegNo, onValueChange = { docRegNo = it }, label = { Text("Council Reg. No. *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docQualification, onValueChange = { docQualification = it }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docIdInput, onValueChange = { docIdInput = it }, label = { Text("Create Mobile / Email ID *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Create Password *") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                    else if (docName.isBlank() || docRegNo.isBlank() || docIdInput.isBlank() || docPassInput.isBlank()) errText = "Fill all * fields."
                                                    else {
                                                        docRegistered = true; savedDocId = docIdInput.trim(); savedDocPass = docPassInput
                                                        isNewDoc = false; syncSave(); isOwnerMode = false; activePortal = "DOCTOR"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) { Text("Register & Open Cabin") }
                                        } else {
                                            OutlinedTextField(value = docIdInput, onValueChange = { docIdInput = it }, label = { Text("Mobile / Email ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(value = docPassInput, onValueChange = { docPassInput = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                    else if (!docRegistered) { errText = "Please complete 1st Time Registration first."; isNewDoc = true }
                                                    else if (docIdInput.trim().equals(savedDocId, true) && docPassInput == savedDocPass) { isOwnerMode = false; activePortal = "DOCTOR" }
                                                    else errText = "Invalid ID or Password!"
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) { Text("Fast Login") }
                                        }
                                    }
                                }
                            } else {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        OutlinedTextField(
                                            value = recPinInput, onValueChange = { if (it.length <= 4) recPinInput = it },
                                            label = { Text("Reception PIN (1234)") }, visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier.fillMaxWidth(), singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) errText = "Please accept Privacy Policy & Location."
                                                else if (recPinInput == receptionPin) { isOwnerMode = false; activePortal = "RECEPTION" }
                                                else errText = "Invalid Reception PIN!"
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) { Text("Open Reception") }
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
                                        if (wrongPinCount >= 3) errText = "🔒 Locked! Restart app."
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
private fun LanguageBar(lang: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("mr" to "मराठी", "hi" to "हिन्दी", "en" to "English").forEach { (code, label) ->
            if (lang == code) {
                Button(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) {
                    Text("✓ $label", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(onClick = { onSelect(code) }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) {
                    Text(label, fontSize = 11.sp)
                }
            }
        }
    }
}
