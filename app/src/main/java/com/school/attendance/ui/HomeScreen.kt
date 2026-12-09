package com.school.attendance.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppRoute {
    HOME,
    MORNING_SCAN,
    EXIT_SCAN,
    MANUAL_ATTENDANCE,
    STUDENTS,
    EXAM_RESULTS,
    COMPLAINTS,
    REPORTS
}

private data class MenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: AppRoute
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    schoolName: String,
    onNavigate: (AppRoute) -> Unit
) {
    val todayText = SimpleDateFormat("yyyy-MM-dd (EEEE)", Locale.getDefault()).format(Date())

    val menuItems = listOf(
        MenuItem(
            title = "صبح کی حاضری (انٹری اسکین)",
            subtitle = "مقررہ وقت میں حاضری اور سرپرست کو SMS",
            icon = Icons.Default.QrCodeScanner,
            route = AppRoute.MORNING_SCAN
        ),
        MenuItem(
            title = "چھٹی کا ایگزٹ اسکین",
            subtitle = "واپسی کا وقت محفوظ اور نکلنے کا SMS",
            icon = Icons.Default.Logout,
            route = AppRoute.EXIT_SCAN
        ),
        MenuItem(
            title = "دستی حاضری اور غائب الرٹ",
            subtitle = "نام سرچ فلٹر، دستی اصلاح اور نامکمل ایگزٹ",
            icon = Icons.Default.EditCalendar,
            route = AppRoute.MANUAL_ATTENDANCE
        ),
        MenuItem(
            title = "طلبہ کا انتظام",
            subtitle = "نیا اندراج، ترمیم اور اخراج (ایپ کے اندر)",
            icon = Icons.Default.Groups,
            route = AppRoute.STUDENTS
        ),
        MenuItem(
            title = "امتحان کے نتائج",
            subtitle = "انفرادی SMS رزلٹ کارڈ اور نوٹس بورڈ PDF",
            icon = Icons.Default.Assignment,
            route = AppRoute.EXAM_RESULTS
        ),
        MenuItem(
            title = "شکایات",
            subtitle = "طالبعلم چن کر بدلتا ہوا شکایتی SMS بھیجیں",
            icon = Icons.Default.ReportProblem,
            route = AppRoute.COMPLAINTS
        ),
        MenuItem(
            title = "ماہانہ رپورٹس",
            subtitle = "ماہانہ SMS اور میٹنگ کے لیے PDF رپورٹ",
            icon = Icons.Default.PictureAsPdf,
            route = AppRoute.REPORTS
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = schoolName.ifBlank { "اسکول حاضری نظام" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = todayText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(menuItems) { item ->
                Card(
                    onClick = { onNavigate(item.route) },
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}
