package com.school.attendance.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    // Students
    @Query("SELECT * FROM students WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE isActive = 1 AND (name LIKE '%' || :query || '%' OR rollNumber LIKE '%' || :query || '%') ORDER BY name ASC")
    fun searchStudents(query: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE qrCode = :qr AND isActive = 1 LIMIT 1")
    suspend fun getStudentByQr(qr: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("UPDATE students SET isActive = 0 WHERE id = :studentId")
    suspend fun deactivateStudent(studentId: Int)

    // Attendance
    @Query("SELECT * FROM attendance_records WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getStudentAttendanceOnDate(studentId: Int, date: String): AttendanceEntity?

    @Query("SELECT * FROM attendance_records WHERE date LIKE :yearMonth || '%'")
    suspend fun getAttendanceForMonth(yearMonth: String): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceEntity)

    @Update
    suspend fun updateAttendance(record: AttendanceEntity)

    // Exam Results
    @Query("SELECT * FROM exam_results WHERE paperName = :paperName")
    fun getResultsByPaper(paperName: String): Flow<List<ExamResultEntity>>

    @Query("SELECT DISTINCT paperName FROM exam_results")
    fun getAllPaperNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResult(result: ExamResultEntity)

    // Complaints
    @Query("SELECT * FROM complaints ORDER BY id DESC")
    fun getAllComplaints(): Flow<List<ComplaintEntity>>

    @Insert
    suspend fun insertComplaint(complaint: ComplaintEntity)
}
