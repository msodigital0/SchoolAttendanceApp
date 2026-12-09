package com.school.attendance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    statusMessage: String,
    onExportMonthlyPdf: (yearMonth: String) -> Unit,
    onSendMonthlyParentSms: (yearMonth: String) -> Unit,
    onBack: () -> Unit
) {
    val defaultMonth = remember {
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }
    var yearMonth by remember { mutableStateOf(defaultMonth) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ماہانہ رپورٹس") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = yearMonth,
                onValueChange = { yearMonth = it },
                label = { Text("مہینہ (مثال: 2026-12)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اساتذہ کی میٹنگ کے لیے اجتماعی رپورٹ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "مہینے کے حاضر، غیر حاضر اور نامکمل ایگزٹ کی فہرست ڈاؤن لوڈ فولڈر میں PDF کے طور پر محفوظ کرے گا۔",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            if (yearMonth.isNotBlank()) {
                                onExportMonthlyPdf(yearMonth.trim())
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ماہانہ حاضری PDF ڈاؤن لوڈ کریں")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "سرپرستوں کو ماہانہ حاضری SMS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ہر طالبعلم کے حاضر اور غیر حاضر دن گن کر سرپرست کے موبائل نمبر پر SMS بھیجے گا۔",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(
                        onClick = {
                            if (yearMonth.isNotBlank()) {
                                onSendMonthlyParentSms(yearMonth.trim())
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("سب سرپرستوں کو ماہانہ SMS بھیجیں")
                    }
                }
            }

            if (statusMessage.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusMessage,
                        modifier = Modifier.padding(14.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
