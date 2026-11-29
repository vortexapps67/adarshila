package com.aadharshila.institute.data.model

import com.google.gson.annotations.SerializedName

enum class Role {
    STUDENT,
    TEACHER,
    RECEPTION,
    ADMIN;

    companion object {
        fun fromString(value: String?): Role {
            return when (value?.uppercase()?.trim()) {
                "STUDENT" -> STUDENT
                "TEACHER" -> TEACHER
                "RECEPTION" -> RECEPTION
                "ADMIN" -> ADMIN
                else -> STUDENT
            }
        }
    }
}

data class User(
    val id: String = "",
    val name: String = "",
    val role: String = "STUDENT",
    val title: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val password: String = "",
    @SerializedName("isActive")
    val isActive: Boolean = true,
    val lastLogin: String? = null,

    // Student specific fields
    val classId: String? = null,
    val batchId: String? = null,
    val batchName: String? = null,
    val rollNo: String? = null,
    val guardianName: String? = null,
    val guardianPhone: String? = null,

    // Teacher specific fields
    val subjects: List<String>? = null,
    val assignedClasses: List<String>? = null
) {
    val userRole: Role get() = Role.fromString(role)
}

data class InstituteClass(
    val id: String = "",
    val name: String = "",
    val category: String = ""
)

data class Batch(
    val id: String = "",
    val name: String = "",
    val classId: String = "",
    val targetExam: String = ""
)

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE,
    EXCUSED
}

data class StudentAttendanceItem(
    val studentId: String = "",
    val studentName: String = "",
    val status: String = "PRESENT",
    val note: String? = null
) {
    val attendanceStatus: AttendanceStatus
        get() = try {
            AttendanceStatus.valueOf(status)
        } catch (e: Exception) {
            AttendanceStatus.PRESENT
        }
}

data class AttendanceRecord(
    val id: String = "",
    val date: String = "",
    val classId: String = "",
    val batchId: String = "",
    val status: String = "DRAFT", // DRAFT or SUBMITTED
    val markedBy: String = "",
    val markedByName: String = "",
    val submittedAt: String? = null,
    val lastEditedBy: String? = null,
    val lastEditedAt: String? = null,
    val editReason: String? = null,
    val records: Map<String, StudentAttendanceItem> = emptyMap()
)

data class AttendanceSummary(
    val studentId: String = "",
    val totalDays: Int = 0,
    val presentDays: Int = 0,
    val absentDays: Int = 0,
    val lateDays: Int = 0,
    val attendancePercentage: Double = 0.0
)

data class TestItem(
    val id: String = "",
    val name: String = "",
    val date: String = "",
    val classId: String = "",
    val batchId: String = "",
    val maxMarks: Int = 100,
    val status: String = "UPCOMING", // UPCOMING or PUBLISHED
    val createdBy: String = "",
    val createdByName: String = "",
    val subjects: List<String> = emptyList()
)

data class SubjectMark(
    val subject: String = "",
    val marks: Int = 0,
    val maxMarks: Int = 100
)

data class TestResult(
    val id: String = "",
    val testId: String = "",
    val testName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val totalMarks: Int = 0,
    val maxMarks: Int = 100,
    val percentage: Double = 0.0,
    val subjectMarks: List<SubjectMark> = emptyList(),
    val publishedAt: String = ""
)

data class Attachment(
    val name: String = "",
    val type: String = "PDF", // PDF, IMAGE, DOC, LINK
    val url: String = ""
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    val targetAudience: String = "Everyone",
    val targetClass: String = "ALL",
    val isPinned: Boolean = false,
    val publishedAt: String = "",
    val attachments: List<Attachment> = emptyList()
)

data class HomeworkItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val classId: String = "",
    val batchId: String = "",
    val subject: String = "",
    val deadline: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val createdAt: String = "",
    val attachments: List<Attachment> = emptyList()
)

data class TimetablePeriod(
    val periodNo: Int = 1,
    val startTime: String = "",
    val endTime: String = "",
    val subject: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val room: String = ""
)

data class TimetableSchedule(
    val id: String = "",
    val classId: String = "",
    val batchId: String = "",
    val type: String = "REGULAR", // REGULAR or TEMPORARY
    val effectiveFrom: String = "",
    val effectiveTo: String = "",
    val note: String? = null,
    val periods: List<TimetablePeriod> = emptyList()
)

enum class NotificationCategory {
    ANNOUNCEMENT,
    ATTENDANCE,
    RESULTS,
    HOMEWORK,
    TIMETABLE,
    SYSTEM
}

data class AppNotification(
    val id: String = "",
    val recipientId: String = "",
    val category: String = "SYSTEM",
    val title: String = "",
    val body: String = "",
    val linkedId: String? = null,
    val isRead: Boolean = false,
    val timestamp: String = ""
) {
    val notifCategory: NotificationCategory
        get() = try {
            NotificationCategory.valueOf(category.uppercase())
        } catch (e: Exception) {
            NotificationCategory.SYSTEM
        }
}

data class AuditEvent(
    val id: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val action: String = "",
    val affectedRecord: String = "",
    val timestamp: String = "",
    val details: String = ""
)

data class RolePermissions(
    val canViewPersonalProfile: Boolean = true,
    val canViewOwnAttendance: Boolean = true,
    val canViewOwnResults: Boolean = true,
    val canViewAnnouncements: Boolean = true,
    val canViewTimetable: Boolean = true,
    val canViewHomework: Boolean = true,
    val canSubmitHomework: Boolean = false,
    val canBrowseStudentDirectory: Boolean = false,
    val canMarkAttendance: Boolean = false,
    val canEditAttendance: Boolean = false,
    val canCreateTests: Boolean = false,
    val canPublishResults: Boolean = false,
    val canPublishHomework: Boolean = false,
    val canPublishAnnouncements: Boolean = false,
    val canManageStudents: Boolean = false,
    val canManageTeachers: Boolean = false,
    val canManageTimetables: Boolean = false,
    val canManageUsers: Boolean = false,
    val canConfigurePermissions: Boolean = false,
    val canViewAuditTrail: Boolean = false,
    val canRevokeSessions: Boolean = false
)
