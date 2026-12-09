package com.school.attendance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNumber: String,
    val guardianPhone: String,
    val qrCode: String,
    val isActive: Boolean = true
)

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String,
    val entryTime: String? = null,
    val exitTime: String? = null,
    val status: String, // "PRESENT", "ABSENT", "MISSING_EXIT"
    val isManual: Boolean = false
)

@Entity(tableName = "exam_results")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val paperName: String,
    val obtainedMarks: Double,
    val totalMarks: Double
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String,
    val message: String,
    val sent: Boolean = false
)
