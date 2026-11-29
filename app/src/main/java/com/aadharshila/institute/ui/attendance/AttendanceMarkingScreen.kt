package com.aadharshila.institute.ui.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.*
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AttendanceMarkingScreen(
    currentTeacher: User,
    studentsInClass: List<User>,
    existingRecord: AttendanceRecord?,
    onSubmitAttendance: (AttendanceRecord) -> Unit
) {
    var selectedClass by remember { mutableStateOf("12th") }
    var selectedBatch by remember { mutableStateOf("b_12_jee") }
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    // Map studentId -> AttendanceStatus
    // Default: Every student initially marked PRESENT per PRD Section 4.2!
    val attendanceMap = remember {
        mutableStateMapOf<String, AttendanceStatus>().apply {
            studentsInClass.forEach { s ->
                val existingStatus = existingRecord?.records?.get(s.id)?.attendanceStatus
                this[s.id] = existingStatus ?: AttendanceStatus.PRESENT
            }
        }
    }

    var isSubmitted by remember { mutableStateOf(existingRecord?.status == "SUBMITTED") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val presentCount = attendanceMap.values.count { it == AttendanceStatus.PRESENT }
    val absentCount = attendanceMap.values.count { it == AttendanceStatus.ABSENT }
    val lateCount = attendanceMap.values.count { it == AttendanceStatus.LATE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Filter Bar
        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Roll Call",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Date: $todayDate • Default: All Present",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }

                    StatusBadge(status = if (isSubmitted) "SUBMITTED" else "DRAFT")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Classes 5th to 12th per PRD Section 4.1
                Text(
                    text = "Select Class:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    val classes = listOf("5th", "6th", "7th", "8th", "9th", "10th", "11th", "12th")
                    items(classes) { c ->
                        FilterChip(
                            selected = selectedClass == c,
                            onClick = { selectedClass = c },
                            label = { Text(c) }
                        )
                    }
                }
            }
        }

        // Summary Statistics Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttendanceSummaryPill("Present", "$presentCount", StatusPresent, Modifier.weight(1f))
            AttendanceSummaryPill("Absent", "$absentCount", StatusAbsent, Modifier.weight(1f))
            AttendanceSummaryPill("Late", "$lateCount", StatusLate, Modifier.weight(1f))
        }

        // Student Roster List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filteredStudents = studentsInClass.filter { it.classId == selectedClass || selectedClass == "12th" }

            items(filteredStudents) { student ->
                val currentStatus = attendanceMap[student.id] ?: AttendanceStatus.PRESENT

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Roll: ${student.rollNo ?: student.id} • ${student.batchName ?: "JEE Target"}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        // Toggle Buttons: Present / Absent / Late
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusToggleOption(
                                label = "P",
                                isSelected = currentStatus == AttendanceStatus.PRESENT,
                                activeColor = StatusPresent
                            ) {
                                attendanceMap[student.id] = AttendanceStatus.PRESENT
                            }
                            StatusToggleOption(
                                label = "A",
                                isSelected = currentStatus == AttendanceStatus.ABSENT,
                                activeColor = StatusAbsent
                            ) {
                                attendanceMap[student.id] = AttendanceStatus.ABSENT
                            }
                            StatusToggleOption(
                                label = "L",
                                isSelected = currentStatus == AttendanceStatus.LATE,
                                activeColor = StatusLate
                            ) {
                                attendanceMap[student.id] = AttendanceStatus.LATE
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar: Submit Attendance
        Surface(
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSubmitted) "Update Submitted Attendance" else "Review & Submit Attendance",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Attendance Submission") },
            text = {
                Text(
                    "You are submitting attendance for Class $selectedClass ($todayDate).\n\n" +
                            "• Present: $presentCount\n• Absent: $absentCount\n• Late: $lateCount\n\n" +
                            "This action will record your Teacher ID in the audit trail."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        isSubmitted = true
                        val recordItems = attendanceMap.mapValues { entry ->
                            val sName = studentsInClass.find { it.id == entry.key }?.name ?: entry.key
                            StudentAttendanceItem(
                                studentId = entry.key,
                                studentName = sName,
                                status = entry.value.name
                            )
                        }
                        val newRecord = AttendanceRecord(
                            id = "rec_${todayDate.replace("-", "")}_${selectedClass}_$selectedBatch",
                            date = todayDate,
                            classId = selectedClass,
                            batchId = selectedBatch,
                            status = "SUBMITTED",
                            markedBy = currentTeacher.id,
                            markedByName = currentTeacher.name,
                            submittedAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()),
                            records = recordItems
                        )
                        onSubmitAttendance(newRecord)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
                ) {
                    Text("Confirm & Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StatusToggleOption(
    label: String,
    isSelected: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (isSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) NeutralWhite else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun AttendanceSummaryPill(
    label: String,
    count: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        color = color.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = color)
            )
            Text(
                text = count,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, color = color)
            )
        }
    }
}
