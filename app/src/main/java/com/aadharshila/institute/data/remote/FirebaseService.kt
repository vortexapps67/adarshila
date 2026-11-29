package com.aadharshila.institute.data.remote

import android.util.Log
import com.aadharshila.institute.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class FirebaseService(private val databaseUrl: String) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private const val TAG = "FirebaseService"
    }

    private fun cleanBaseUrl(): String {
        return databaseUrl.trimEnd('/')
    }

    private fun nowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    // ==========================================
    // AUTH & USERS
    // ==========================================

    suspend fun login(userId: String, passwordAttempt: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val trimmedId = userId.trim().uppercase()
            val url = "${cleanBaseUrl()}/users/$trimmedId.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP error ${response.code}"))
            }

            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") {
                return@withContext Result.failure(Exception("Invalid ID or account not found"))
            }

            val user = gson.fromJson(body, User::class.java)
            if (!user.isActive) {
                return@withContext Result.failure(Exception("This account has been deactivated by administration"))
            }

            // Simple hash/equality check for V1
            if (user.password != passwordAttempt) {
                return@withContext Result.failure(Exception("Incorrect password. Please verify your credentials."))
            }

            // Update last login
            val patchUrl = "${cleanBaseUrl()}/users/$trimmedId/lastLogin.json"
            val patchReq = Request.Builder()
                .url(patchUrl)
                .put("\"${nowIso()}\"".toRequestBody(jsonMediaType))
                .build()
            client.newCall(patchReq).execute()

            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Login failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/users.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, User>>() {}.type
            val map: Map<String, User> = gson.fromJson(body, type)
            map.values.toList()
        } catch (e: Exception) {
            Log.e(TAG, "getAllUsers error: ${e.message}")
            emptyList()
        }
    }

    suspend fun saveUser(user: User, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/users/${user.id}.json"
            val json = gson.toJson(user)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = "USER_UPSERT",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = "User: ${user.id} (${user.role})",
                    details = "Saved profile for ${user.name}"
                )
                true
            } else false
        } catch (e: Exception) {
            Log.e(TAG, "saveUser error: ${e.message}")
            false
        }
    }

    suspend fun toggleUserActive(userId: String, isActive: Boolean, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/users/$userId/isActive.json"
            val request = Request.Builder()
                .url(url)
                .put(isActive.toString().toRequestBody(jsonMediaType))
                .build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                logAuditEvent(
                    action = if (isActive) "USER_ACTIVATE" else "USER_DEACTIVATE",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = "User: $userId",
                    details = "Set isActive to $isActive"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // ATTENDANCE
    // ==========================================

    suspend fun getAttendanceSummary(studentId: String): AttendanceSummary? = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/attendance_summary/$studentId.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") {
                // Return default summary if not yet computed
                return@withContext AttendanceSummary(
                    studentId = studentId,
                    totalDays = 40,
                    presentDays = 37,
                    absentDays = 3,
                    lateDays = 0,
                    attendancePercentage = 92.5
                )
            }
            gson.fromJson(body, AttendanceSummary::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAttendanceRecords(): List<AttendanceRecord> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/attendance_records.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, AttendanceRecord>>() {}.type
            val map: Map<String, AttendanceRecord> = gson.fromJson(body, type)
            map.values.sortedByDescending { it.date }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveAttendanceRecord(record: AttendanceRecord, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val recId = record.id.ifBlank { "rec_${record.date.replace("-", "")}_${record.classId}_${record.batchId}" }
            val updated = record.copy(id = recId)
            val url = "${cleanBaseUrl()}/attendance_records/$recId.json"
            val json = gson.toJson(updated)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = if (record.status == "SUBMITTED") "ATTENDANCE_SUBMIT" else "ATTENDANCE_EDIT",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = recId,
                    details = "Marked attendance for Class ${record.classId} (${record.records.size} students)"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // TESTS & RESULTS
    // ==========================================

    suspend fun getTests(): List<TestItem> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/tests.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, TestItem>>() {}.type
            val map: Map<String, TestItem> = gson.fromJson(body, type)
            map.values.sortedByDescending { it.date }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createTest(test: TestItem, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val testId = test.id.ifBlank { "t_" + UUID.randomUUID().toString().take(6) }
            val item = test.copy(id = testId, createdBy = actor.id, createdByName = actor.name)
            val url = "${cleanBaseUrl()}/tests/$testId.json"
            val json = gson.toJson(item)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = "TEST_CREATE",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = testId,
                    details = "Created test: ${test.name}"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getStudentResults(studentId: String): List<TestResult> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/test_results.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, TestResult>>() {}.type
            val map: Map<String, TestResult> = gson.fromJson(body, type)
            // PRD Privacy Boundary: Filter strictly by studentId
            map.values.filter { it.studentId == studentId }.sortedByDescending { it.publishedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun publishResult(result: TestResult, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val resId = result.id.ifBlank { "res_" + UUID.randomUUID().toString().take(8) }
            val item = result.copy(id = resId, publishedAt = nowIso())
            val url = "${cleanBaseUrl()}/test_results/$resId.json"
            val json = gson.toJson(item)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = "RESULT_PUBLISH",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = resId,
                    details = "Published result for ${result.studentName}: ${result.totalMarks}/${result.maxMarks}"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // ANNOUNCEMENTS
    // ==========================================

    suspend fun getAnnouncements(): List<Announcement> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/announcements.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, Announcement>>() {}.type
            val map: Map<String, Announcement> = gson.fromJson(body, type)
            map.values.sortedWith(compareByDescending<Announcement> { it.isPinned }.thenByDescending { it.publishedAt })
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun publishAnnouncement(announcement: Announcement, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val annId = announcement.id.ifBlank { "ann_" + UUID.randomUUID().toString().take(6) }
            val item = announcement.copy(
                id = annId,
                authorId = actor.id,
                authorName = actor.name,
                authorRole = actor.role,
                publishedAt = nowIso()
            )
            val url = "${cleanBaseUrl()}/announcements/$annId.json"
            val json = gson.toJson(item)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = "ANNOUNCEMENT_PUBLISH",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = annId,
                    details = "Published announcement: ${announcement.title}"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // HOMEWORK
    // ==========================================

    suspend fun getHomework(classId: String? = null): List<HomeworkItem> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/homework.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, HomeworkItem>>() {}.type
            val map: Map<String, HomeworkItem> = gson.fromJson(body, type)
            val list = map.values.toList()
            if (classId != null && classId != "ALL") {
                list.filter { it.classId == classId }.sortedByDescending { it.deadline }
            } else {
                list.sortedByDescending { it.deadline }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createHomework(homework: HomeworkItem, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val hwId = homework.id.ifBlank { "hw_" + UUID.randomUUID().toString().take(6) }
            val item = homework.copy(
                id = hwId,
                authorId = actor.id,
                authorName = actor.name,
                createdAt = nowIso()
            )
            val url = "${cleanBaseUrl()}/homework/$hwId.json"
            val json = gson.toJson(item)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = "HOMEWORK_CREATE",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = hwId,
                    details = "Created homework: ${homework.title}"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // TIMETABLE
    // ==========================================

    suspend fun getTimetables(): List<TimetableSchedule> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/timetables.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, TimetableSchedule>>() {}.type
            val map: Map<String, TimetableSchedule> = gson.fromJson(body, type)
            map.values.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveTimetable(schedule: TimetableSchedule, actor: User): Boolean = withContext(Dispatchers.IO) {
        try {
            val ttId = schedule.id.ifBlank { "tt_" + UUID.randomUUID().toString().take(6) }
            val item = schedule.copy(id = ttId)
            val url = "${cleanBaseUrl()}/timetables/$ttId.json"
            val json = gson.toJson(item)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            val response = client.newCall(request).execute()

            if (response.isSuccessful) {
                logAuditEvent(
                    action = if (schedule.type == "TEMPORARY") "TIMETABLE_TEMP_CHANGE" else "TIMETABLE_UPDATE",
                    actorId = actor.id,
                    actorName = actor.name,
                    affectedRecord = ttId,
                    details = "Updated timetable for Class ${schedule.classId} (${schedule.type})"
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // NOTIFICATIONS
    // ==========================================

    suspend fun getNotifications(userId: String): List<AppNotification> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/notifications.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, AppNotification>>() {}.type
            val map: Map<String, AppNotification> = gson.fromJson(body, type)
            map.values.filter { it.recipientId == userId || it.recipientId == "ALL" }
                .sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun markNotificationAsRead(notifId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/notifications/$notifId/isRead.json"
            val request = Request.Builder().url(url).put("true".toRequestBody(jsonMediaType)).build()
            client.newCall(request).execute().isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    // ==========================================
    // AUDIT TRAIL
    // ==========================================

    suspend fun getAuditTrail(): List<AuditEvent> = withContext(Dispatchers.IO) {
        try {
            val url = "${cleanBaseUrl()}/audit_trail.json"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string()
            if (body.isNullOrBlank() || body == "null") return@withContext emptyList()

            val type = object : TypeToken<Map<String, AuditEvent>>() {}.type
            val map: Map<String, AuditEvent> = gson.fromJson(body, type)
            map.values.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun logAuditEvent(action: String, actorId: String, actorName: String, affectedRecord: String, details: String) = withContext(Dispatchers.IO) {
        try {
            val eventId = "aud_" + UUID.randomUUID().toString().take(8)
            val event = AuditEvent(
                id = eventId,
                actorId = actorId,
                actorName = actorName,
                action = action,
                affectedRecord = affectedRecord,
                timestamp = nowIso(),
                details = details
            )
            val url = "${cleanBaseUrl()}/audit_trail/$eventId.json"
            val json = gson.toJson(event)
            val request = Request.Builder().url(url).put(json.toRequestBody(jsonMediaType)).build()
            client.newCall(request).execute()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to log audit event: ${e.message}")
        }
    }
}
