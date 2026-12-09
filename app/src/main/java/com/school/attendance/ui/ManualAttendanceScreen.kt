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
import com.school.attendance.data.AttendanceEntity
import com.school.attendance.data.StudentEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAttendanceScreen(
    dateText: String,
    students: List<StudentEntity>,
    todayAttendance: List<AttendanceEntity>,
    onMarkAttendance: (studentId: Int, status: String) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val attendanceByStudent = remember(todayAttendance) {
        todayAttendance.associateBy { it.studentId }
    }

    val filteredStudents = remember(students, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) students
        else students.filter {
            it.name.lowercase().contains(q) || it.rollNumber.lowercase().contains(q)
        }
    }

    val missingExitCount = remember(todayAttendance) {
        todayAttendance.count { it.status == "MISSING_EXIT" || (it.entryTime != null && it.exitTime == null) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("دستی حاضری اور غائب الرٹ ($dateText)") },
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
            if (missingExitCount > 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "الرٹ: $missingExitCount طلبہ کی انٹری موجود ہے مگر چھٹی کا ایگزٹ درج نہیں ہوا۔",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("طالبعلم کا نام لکھیں (فہرست خود چھن جائے گی)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    val record = attendanceByStudent[student.id]
                    val currentStatus = record?.status ?: "NOT_MARKED"
                    val isMissingExit = record != null && record.entryTime != null && record.exitTime == null

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (isMissingExit) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${student.name} (${student.rollNumber})",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "انٹری: ${record?.entryTime ?: "-"} | ایگزٹ: ${record?.exitTime ?: "-"} | حالت: $currentStatus",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onMarkAttendance(student.id, "PRESENT") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("حاضر")
                                }
                                OutlinedButton(
                                    onClick = { onMarkAttendance(student.id, "ABSENT") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("غیر حاضر")
                                }
                                OutlinedButton(
                                    onClick = { onMarkAttendance(student.id, "EXITED") },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("چھٹی")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
