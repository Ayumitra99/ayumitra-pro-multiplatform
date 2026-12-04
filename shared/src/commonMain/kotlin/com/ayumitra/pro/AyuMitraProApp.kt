package com.ayumitra.pro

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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

private fun t(lang: String, mr: String, hi: String, en: String): String = when (lang) {
    "mr" -> mr
    "hi" -> hi
    else -> en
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
    var receptionPin by remember { mutableStateOf("1234") }

    fun saveState() {
        val payload = listOf(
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
            receptionPin
        ).joinToString("||")
        onSavePersistentState("AYUPRO_S1##$payload")
    }

    LaunchedEffect(initialSavedState) {
        if (initialSavedState.startsWith("AYUPRO_S1##")) {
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
                "PATIENT" -> {
                    var patCity by remember { mutableStateOf("Nagpur") }
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    t(lang, "रुग्ण पोर्टल", "मरीज़ पोर्टल", "Patient Portal"),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row {
                                    OutlinedButton(
                                        onClick = { onDialNumber("108") },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("108 SOS", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) {
                                        Text("<- Back")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = patCity,
                                onValueChange = { patCity = it },
                                label = { Text(t(lang, "तुमचे शहर / लोकेशन", "आपका शहर / लोकेशन", "City / Location")) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        t(lang, "सुरुवातीचा पाया तयार", "शुरुआती आधार तैयार", "Clean Base Ready"),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        t(
                                            lang,
                                            "बिल्ड हिरवा आल्यावर पुढील फीचर्स टप्प्याटप्प्याने जोडता येतील.",
                                            "बिल्ड सफल होने के बाद अगले फीचर्स चरणबद्ध जोड़े जा सकेंगे।",
                                            "Once the build is green, next modules can be added step by step."
                                        ),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                "DOCTOR" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(docName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("$docSpecialty | Reg: $docRegNo | $clinicName", fontSize = 12.sp)
                                }
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) {
                                    Text("<- Exit")
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Doctor Cabin Base Ready", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Ready for incremental feature modules after a clean build.", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                "RECEPTION" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Reception Desk - $clinicName",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activePortal = if (isOwnerMode) "OWNER" else "LOGIN" }) {
                                    Text("<- Exit")
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Reception Base Ready", fontWeight = FontWeight.Bold)
                                    Text("OPD queue and IPD modules can be added in the next step.", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                "OWNER" -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Text("Owner Master Control", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Code 976350 Verified", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isFreeLaunchMode) "100% FREE LAUNCH" else "PAID MODE", fontWeight = FontWeight.Bold)
                                    Switch(checked = isFreeLaunchMode, onCheckedChange = { isFreeLaunchMode = it; saveState() })
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { activePortal = "DOCTOR" }, modifier = Modifier.fillMaxWidth()) {
                                Text("Open Doctor Cabin")
                            }
                            OutlinedButton(
                                onClick = { activePortal = "RECEPTION" },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text("Open Reception")
                            }
                            OutlinedButton(
                                onClick = { activePortal = "PATIENT" },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text("Open Patient Portal")
                            }
                            TextButton(
                                onClick = { isOwnerMode = false; activePortal = "LOGIN" },
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                            ) {
                                Text("Logout")
                            }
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

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            LangBar(lang = lang, onSelect = { lang = it; saveState() })
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("AyuMitra Pro", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                t(lang, "सर्व पॅथी डॉक्टर्स • हॉस्पिटल्स • लॅब्स", "सभी पैथी डॉक्टर्स • हॉस्पिटल • लैब", "Healthcare & Hospital OS"),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = consentAccepted,
                                        onCheckedChange = { consentAccepted = it; errText = ""; saveState() }
                                    )
                                    Text(
                                        t(
                                            lang,
                                            "मी Privacy Policy, अटी व Location Access स्वीकारतो.",
                                            "मैं Privacy Policy और Location Access स्वीकार करता हूँ।",
                                            "I accept Privacy Policy, Terms & Location Access."
                                        ),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0D5C46)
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
                                        Text(
                                            t(lang, "रुग्ण लॉगिन (Mobile / Email)", "मरीज़ लॉगिन (Mobile / Email)", "Patient Login (Mobile / Email)"),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = patName,
                                            onValueChange = { patName = it },
                                            label = { Text(t(lang, "पूर्ण नाव", "पूरा नाम", "Full Name")) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = patContact,
                                            onValueChange = { patContact = it },
                                            label = { Text("Mobile Number / Email ID") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = patCity,
                                            onValueChange = { patCity = it },
                                            label = { Text(t(lang, "शहर / लोकेशन", "शहर / लोकेशन", "City / Location")) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) {
                                                    errText = t(
                                                        lang,
                                                        "कृपया Privacy Policy व Location स्वीकार करा.",
                                                        "कृपया Privacy Policy और Location स्वीकार करें।",
                                                        "Please accept Privacy Policy & Location."
                                                    )
                                                } else if (patContact.isBlank()) {
                                                    errText = t(
                                                        lang,
                                                        "मोबाईल नंबर किंवा ईमेल टाका.",
                                                        "मोबाइल नंबर या ईमेल दर्ज करें।",
                                                        "Enter Mobile Number or Email."
                                                    )
                                                } else {
                                                    isOwnerMode = false
                                                    activePortal = "PATIENT"
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Text(t(lang, "प्रवेश करा", "प्रवेश करें", "Continue"))
                                        }
                                    }
                                }
                            } else if (loginTab == 1) {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FilterChip(
                                                selected = !isNewDoc,
                                                onClick = { isNewDoc = false; errText = "" },
                                                label = { Text("Login (ID/Pass)", fontSize = 11.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            FilterChip(
                                                selected = isNewDoc,
                                                onClick = { isNewDoc = true; errText = "" },
                                                label = { Text("1st Time Reg.", fontSize = 11.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (isNewDoc) {
                                            OutlinedTextField(
                                                value = docName,
                                                onValueChange = { docName = it },
                                                label = { Text("Doctor Name *") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docRegNo,
                                                onValueChange = { docRegNo = it },
                                                label = { Text("Council Reg. No. *") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docSpecialty,
                                                onValueChange = { docSpecialty = it },
                                                label = { Text("Specialty (Allopathy/Ayurveda/Dental/Homeo)") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docQualification,
                                                onValueChange = { docQualification = it },
                                                label = { Text("Qualification") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = clinicName,
                                                onValueChange = { clinicName = it },
                                                label = { Text("Clinic / Hospital Name") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docIdInput,
                                                onValueChange = { docIdInput = it },
                                                label = { Text("Create Mobile / Email ID *") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docPassInput,
                                                onValueChange = { docPassInput = it },
                                                label = { Text("Create Password *") },
                                                visualTransformation = PasswordVisualTransformation(),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) {
                                                        errText = "Please accept Privacy Policy & Location."
                                                    } else if (docName.isBlank() || docRegNo.isBlank() || docIdInput.isBlank() || docPassInput.isBlank()) {
                                                        errText = "Please fill all * fields."
                                                    } else {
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
                                            ) {
                                                Text("Register & Open Cabin")
                                            }
                                        } else {
                                            OutlinedTextField(
                                                value = docIdInput,
                                                onValueChange = { docIdInput = it },
                                                label = { Text("Mobile Number or Email ID") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = docPassInput,
                                                onValueChange = { docPassInput = it },
                                                label = { Text("Password") },
                                                visualTransformation = PasswordVisualTransformation(),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = {
                                                    if (!consentAccepted) {
                                                        errText = "Please accept Privacy Policy & Location."
                                                    } else if (!docRegistered) {
                                                        errText = "Complete 1st Time Registration first."
                                                        isNewDoc = true
                                                    } else if (docIdInput.trim().equals(savedDocId, true) && docPassInput == savedDocPass) {
                                                        isOwnerMode = false
                                                        activePortal = "DOCTOR"
                                                    } else {
                                                        errText = "Invalid Mobile/Email ID or Password!"
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Text("Fast Login")
                                            }
                                        }
                                    }
                                }
                            } else {
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        OutlinedTextField(
                                            value = recPinInput,
                                            onValueChange = { if (it.length <= 4) recPinInput = it },
                                            label = { Text("Reception PIN (1234)") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                if (!consentAccepted) {
                                                    errText = "Please accept Privacy Policy & Location."
                                                } else if (recPinInput == receptionPin) {
                                                    isOwnerMode = false
                                                    activePortal = "RECEPTION"
                                                } else {
                                                    errText = "Invalid Reception PIN!"
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Text("Open Reception")
                                        }
                                    }
                                }
                            }

                            if (errText.isNotEmpty()) {
                                Text(
                                    errText,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            TextButton(
                                onClick = { showOwnerBox = !showOwnerBox },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Owner Access")
                            }
                            if (showOwnerBox) {
                                OutlinedTextField(
                                    value = ownerPinInput,
                                    onValueChange = { if (it.length <= 6) ownerPinInput = it },
                                    label = { Text("6-Digit Owner Code") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    enabled = wrongPinCount < 3,
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (wrongPinCount >= 3) {
                                            errText = "Locked! Restart app."
                                        } else if (ownerPinInput == "976350") {
                                            wrongPinCount = 0
                                            ownerPinInput = ""
                                            isOwnerMode = true
                                            activePortal = "OWNER"
                                        } else {
                                            wrongPinCount++
                                            ownerPinInput = ""
                                            errText = "Invalid Code! (${3 - wrongPinCount} left)"
                                        }
                                    },
                                    enabled = wrongPinCount < 3,
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                ) {
                                    Text("Unlock")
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
private fun LangBar(lang: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("mr" to "मराठी", "hi" to "हिन्दी", "en" to "English").forEach { (code, label) ->
            if (lang == code) {
                Button(
                    onClick = { onSelect(code) },
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = { onSelect(code) },
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(label, fontSize = 11.sp)
                }
            }
        }
    }
}
