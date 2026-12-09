package com.school.attendance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.school.attendance.data.StudentEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintsScreen(
    students: List<StudentEntity>,
    onSendComplaintSms: (StudentEntity, String) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var complaintMessage by remember { mutableStateOf("") }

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
                title = { Text("شکایات SMS") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "واپس")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("طالبعلم تلاش کریں (نام لکھتے ہی فہرست آئے گی)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            selectedStudent?.let { student ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "منتخب طالبعلم: ${student.name} (${student.rollNumber}) - ${student.guardianPhone}",
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = complaintMessage,
                            onValueChange = { complaintMessage = it },
                            label = { Text("شکایت کا پیغام لکھیں") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (complaintMessage.isNotBlank()) {
                                        onSendComplaintSms(student, complaintMessage.trim())
                                        complaintMessage = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("SMS بھیجیں")
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedStudent = null
                                    complaintMessage = ""
                                }
                            ) {
                                Text("واپس")
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    Card(
                        onClick = { selectedStudent = student },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${student.name} (${student.rollNumber})",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "سرپرست نمبر: ${student.guardianPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "منتخب کریں",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
