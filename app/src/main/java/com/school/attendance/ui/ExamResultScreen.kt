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
import com.school.attendance.data.ExamResultEntity
import com.school.attendance.data.StudentEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamResultScreen(
    students: List<StudentEntity>,
    resultsForPaper: List<ExamResultEntity>,
    onPaperSelected: (String) -> Unit,
    onSaveResult: (studentId: Int, paperName: String, obtained: Double, total: Double) -> Unit,
    onSendIndividualSms: (StudentEntity, ExamResultEntity) -> Unit,
    onExportNoticeBoardPdf: (String) -> Unit,
    onBack: () -> Unit
) {
    var paperName by remember { mutableStateOf("") }
    var totalMarksText by remember { mutableStateOf("100") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var obtainedMarksText by remember { mutableStateOf("") }

    val resultsByStudent = remember(resultsForPaper) {
        resultsForPaper.associateBy { it.studentId }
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
                title = { Text("امتحان کے نتائج") },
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = paperName,
                    onValueChange = {
                        paperName = it
                        onPaperSelected(it.trim())
                    },
                    label = { Text("پیپر کا نام") },
                    modifier = Modifier.weight(1.4f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = totalMarksText,
                    onValueChange = { totalMarksText = it },
                    label = { Text("کل نمبر") },
                    modifier = Modifier.weight(0.6f),
                    singleLine = true
                )
            }

            Button(
                onClick = {
                    if (paperName.isNotBlank()) {
                        onExportNoticeBoardPdf(paperName.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("نوٹس بورڈ کے لیے اجتماعی رزلٹ PDF بنائیں")
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("طالبعلم تلاش کریں (نام لکھتے ہی فہرست آئے گی)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    val existingResult = resultsByStudent[student.id]
                    val isSelected = selectedStudent?.id == student.id

                    Card(modifier = Modifier.fillMaxWidth()) {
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
                                        text = if (existingResult != null) {
                                            "نمبر: ${existingResult.obtainedMarks} / ${existingResult.totalMarks}"
                                        } else {
                                            "نمبر ابھی درج نہیں ہوئے"
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedStudent = student
                                            obtainedMarksText = existingResult?.obtainedMarks?.toString() ?: ""
                                        }
                                    ) {
                                        Text(if (existingResult == null) "نمبر لکھیں" else "تصحیح")
                                    }
                                    if (existingResult != null) {
                                        Button(
                                            onClick = { onSendIndividualSms(student, existingResult) }
                                        ) {
                                            Text("SMS")
                                        }
                                    }
                                }
                            }

                            if (isSelected) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = obtainedMarksText,
                                        onValueChange = { obtainedMarksText = it },
                                        label = { Text("حاصل کردہ نمبر") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = {
                                            val obtained = obtainedMarksText.toDoubleOrNull()
                                            val total = totalMarksText.toDoubleOrNull() ?: 100.0
                                            if (obtained != null && paperName.isNotBlank()) {
                                                onSaveResult(student.id, paperName.trim(), obtained, total)
                                                selectedStudent = null
                                                obtainedMarksText = ""
                                            }
                                        }
                                    ) {
                                        Text("محفوظ")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
