package com.school.attendance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.attendance.data.StudentEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    students: List<StudentEntity>,
    scannedQrCode: String,
    onRequestScanQr: () -> Unit,
    onClearScannedQr: () -> Unit,
    onSaveStudent: (existingId: Int?, name: String, rollNumber: String, phone: String, qrCode: String) -> Unit,
    onDeleteStudent: (Int) -> Unit,
    onBack: () -> Unit
) {
    var editingId by remember { mutableStateOf<Int?>(null) }
    var name by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var qrCode by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(scannedQrCode) {
        if (scannedQrCode.isNotBlank()) {
            qrCode = scannedQrCode
            onClearScannedQr()
        }
    }

    val filteredStudents = remember(students, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) students
        else students.filter {
            it.name.lowercase().contains(q) || it.rollNumber.lowercase().contains(q)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("طلبہ کا انتظام") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "واپس")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (editingId == null) "نیا طالبعلم شامل کریں" else "طالبعلم کی معلومات میں ترمیم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("طالبعلم کا نام") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = rollNumber,
                            onValueChange = { rollNumber = it },
                            label = { Text("رول نمبر / کلاس") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("سرپرست کا موبائل نمبر") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = qrCode,
                                onValueChange = { qrCode = it },
                                label = { Text("QR کوڈ") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            IconButton(onClick = onRequestScanQr) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "QR اسکین")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (name.isNotBlank() && rollNumber.isNotBlank() && phone.isNotBlank() && qrCode.isNotBlank()) {
                                        onSaveStudent(editingId, name.trim(), rollNumber.trim(), phone.trim(), qrCode.trim())
                                        editingId = null
                                        name = ""
                                        rollNumber = ""
                                        phone = ""
                                        qrCode = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (editingId == null) "محفوظ کریں" else "ترمیم محفوظ کریں")
                            }

                            if (editingId != null) {
                                OutlinedButton(
                                    onClick = {
                                        editingId = null
                                        name = ""
                                        rollNumber = ""
                                        phone = ""
                                        qrCode = ""
                                    }
                                ) {
                                    Text("منسوخ")
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("طالبعلم تلاش کریں (نام یا رول نمبر)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            items(filteredStudents, key = { it.id }) { student ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${student.name} (${student.rollNumber})",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "فون: ${student.guardianPhone} | QR: ${student.qrCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                editingId = student.id
                                name = student.name
                                rollNumber = student.rollNumber
                                phone = student.guardianPhone
                                qrCode = student.qrCode
                            }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "ترمیم")
                        }
                        IconButton(onClick = { onDeleteStudent(student.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "خارج کریں",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
