package com.aadharshila.institute.ui.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.*
import com.aadharshila.institute.ui.components.AttendanceGauge
import com.aadharshila.institute.ui.components.SectionHeader
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*

@Composable
fun StudentDashboard(
    student: User,
    attendanceSummary: AttendanceSummary?,
    latestResult: TestResult?,
    upcomingTests: List<TestItem>,
    recentAnnouncements: List<Announcement>,
    homeworkList: List<HomeworkItem>,
    timetable: TimetableSchedule?,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Personalized Greeting
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AadharshilaNavy)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back,",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AadharshilaLightOrange)
                        )
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = NeutralWhite
                            )
                        )
                        Text(
                            text = "${student.classId ?: "Class 12th"} • ${student.batchName ?: "JEE Target"}",
                            style = MaterialTheme.typography.bodySmall.copy(color = NeutralGrey300),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // Attendance Gauge preview inside hero
                    AttendanceGauge(
                        percentage = attendanceSummary?.attendancePercentage ?: 92.4,
                        size = 85.dp,
                        strokeWidth = 7.dp
                    )
                }
            }
        }

        // 2. Next Upcoming Class
        item {
            val nextPeriod = timetable?.periods?.firstOrNull()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(AadharshilaOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = AadharshilaOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Next Class • ${nextPeriod?.startTime ?: "08:30 AM"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AadharshilaOrange,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = nextPeriod?.subject ?: "Physics - Mechanics",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${nextPeriod?.teacherName ?: "Prof. Alok Gupta"} | ${nextPeriod?.room ?: "Room 204"}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        // 3. Quick Access Shortcuts per PRD Section 3.2
        item {
            SectionHeader(title = "Quick Shortcuts")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShortcutButton("Timetable", Icons.Default.CalendarMonth, Modifier.weight(1f)) { onNavigate("timetable") }
                ShortcutButton("Results", Icons.Default.AssignmentTurnedIn, Modifier.weight(1f)) { onNavigate("results") }
                ShortcutButton("Homework", Icons.Default.MenuBook, Modifier.weight(1f)) { onNavigate("homework") }
                ShortcutButton("Profile", Icons.Default.AccountCircle, Modifier.weight(1f)) { onNavigate("profile") }
            }
        }

        // 4. Latest Test Result per PRD Section 3.2 & 4.3
        item {
            SectionHeader(
                title = "Latest Test Result",
                actionLabel = "View All",
                onAction = { onNavigate("results") }
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = latestResult?.testName ?: "All India Test Series (AITS-04)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(status = "PUBLISHED")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Score Obtained",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "${latestResult?.totalMarks ?: 264} / ${latestResult?.maxMarks ?: 300}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AadharshilaNavy
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StatusPresent.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${latestResult?.percentage ?: 88.0}%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = StatusPresent
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Recent Announcements per PRD Section 3.2
        item {
            SectionHeader(
                title = "Institute Notices",
                actionLabel = "See All",
                onAction = { onNavigate("announcements") }
            )
        }

        items(recentAnnouncements.take(2)) { ann ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { onNavigate("announcements") },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (ann.isPinned) {
                            StatusBadge(status = "PINNED")
                        }
                        Text(
                            text = ann.targetAudience,
                            style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange)
                        )
                    }
                    Text(
                        text = ann.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = ann.content,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        maxLines = 2
                    )
                }
            }
        }

        // 6. Active Homework Preview per PRD Section 3.2
        item {
            SectionHeader(
                title = "Pending Homework",
                actionLabel = "View All",
                onAction = { onNavigate("homework") }
            )
        }

        items(homeworkList.take(2)) { hw ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable { onNavigate("homework") },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AadharshilaNavy.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = AadharshilaNavy)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${hw.subject} • Due ${hw.deadline.take(10)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = hw.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // 7. Institute Contact & Support per PRD Section 3.2
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AADHARSHILA Helpdesk",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Direct Support: +91 98100 67890 | frontdesk@aadharshila.edu",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Text(
                        text = "Main Campus: Knowledge Park II, Institutional Area",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortcutButton(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = AadharshilaOrange,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                maxLines = 1
            )
        }
    }
}
