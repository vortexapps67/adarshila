package com.aadharshila.institute.ui.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.*
import com.aadharshila.institute.ui.components.SectionHeader
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*

@Composable
fun TeacherDashboard(
    teacher: User,
    assignedClasses: List<String>,
    recentTests: List<TestItem>,
    recentAnnouncements: List<Announcement>,
    pendingHomework: List<HomeworkItem>,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(modifier = Modifier.background(Brush.linearGradient(listOf(AadharshilaNavy, AadharshilaDarkNavy))).padding(20.dp)) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Faculty Portal", style = MaterialTheme.typography.labelMedium.copy(color = AadharshilaLightOrange))
                                Text(text = teacher.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = NeutralWhite, fontSize = 22.sp))
                                Text(text = teacher.title ?: "Senior Faculty", style = MaterialTheme.typography.bodySmall.copy(color = NeutralGrey300))
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = AadharshilaOrange) {
                                Text(text = "TEACHER", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = NeutralWhite), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onNavigate("attendance_marking") },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Take Today's Attendance", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Today's Assigned Batches")
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                assignedClasses.forEach { cls ->
                    Card(
                        modifier = Modifier.weight(1f).clickable { onNavigate("attendance_marking") },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "Class $cls", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = if (cls == "12th") "JEE-Target (Hall A)" else "JEE-A1 (Room 102)", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Mark Roll Call →", style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Faculty Actions")
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TeacherActionItem("Create Test", Icons.Default.Assessment, Modifier.weight(1f)) { onNavigate("test_management") }
                TeacherActionItem("Post Homework", Icons.Default.Edit, Modifier.weight(1f)) { onNavigate("homework") }
                TeacherActionItem("Announcement", Icons.Default.Notifications, Modifier.weight(1f)) { onNavigate("announcements") }
                TeacherActionItem("Schedule", Icons.Default.DateRange, Modifier.weight(1f)) { onNavigate("timetable") }
            }
        }

        item {
            SectionHeader(title = "Tests & Result Publication", actionLabel = "Manage Tests", onAction = { onNavigate("test_management") })
        }

        items(recentTests) { test ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onNavigate("test_management") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = test.classId, style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange, fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadge(status = test.status)
                        }
                        Text(text = test.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(vertical = 2.dp))
                        Text(text = "Date: ${test.date} | Max Marks: ${test.maxMarks}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { SectionHeader(title = "Current Homework Assignments", actionLabel = "Add New", onAction = { onNavigate("homework") }) }

        items(pendingHomework) { hw ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "${hw.subject} • Class ${hw.classId}", style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange, fontWeight = FontWeight.Bold))
                        Text(text = "Due: ${hw.deadline.take(10)}", style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Text(text = hw.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(vertical = 4.dp))
                    Text(text = hw.description, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant), maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun TeacherActionItem(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).clickable { onClick() },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = title, tint = AadharshilaNavy, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), maxLines = 1)
        }
    }
}