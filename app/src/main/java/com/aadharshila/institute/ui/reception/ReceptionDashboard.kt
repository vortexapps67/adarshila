package com.aadharshila.institute.ui.reception

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.components.SectionHeader
import com.aadharshila.institute.ui.theme.*

@Composable
fun ReceptionDashboard(
    receptionist: User,
    studentCount: Int,
    teacherCount: Int,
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
                        Text(text = "Front Desk & Operations", style = MaterialTheme.typography.labelMedium.copy(color = AadharshilaLightOrange))
                        Text(text = receptionist.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = NeutralWhite, fontSize = 22.sp))
                        Text(text = "Active Session • AADHARSHILA Central Campus", style = MaterialTheme.typography.bodySmall.copy(color = NeutralGrey300), modifier = Modifier.padding(top = 2.dp, bottom = 16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricBox("Active Students", "$studentCount", Modifier.weight(1f))
                            MetricBox("Faculty Members", "$teacherCount", Modifier.weight(1f))
                            MetricBox("Campus Status", "Running", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "Institute Operations") }

        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OperationCard("Student Directory", "View & manage student admissions & batches", Icons.Default.School, Modifier.weight(1f)) { onNavigate("user_directory") }
                    OperationCard("Faculty Roster", "Teachers, assigned subjects & classes", Icons.Default.AccountBox, Modifier.weight(1f)) { onNavigate("user_directory") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OperationCard("Timetable Desk", "Daily schedules & temporary adjustments", Icons.Default.DateRange, Modifier.weight(1f)) { onNavigate("timetable") }
                    OperationCard("Attendance Log", "Daily institute attendance overview", Icons.Default.CheckCircle, Modifier.weight(1f)) { onNavigate("attendance") }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OperationCard("Publish Notice", "Broadcast announcements to institute", Icons.Default.Notifications, Modifier.weight(1f)) { onNavigate("announcements") }
                    OperationCard("Test Records", "Review mock tests & published results", Icons.Default.Assessment, Modifier.weight(1f)) { onNavigate("results") }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.clip(RoundedCornerShape(12.dp)), color = NeutralWhite.copy(alpha = 0.10f)) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = AadharshilaLightOrange), maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = NeutralGrey300, fontSize = 9.sp), maxLines = 1)
        }
    }
}

@Composable
private fun OperationCard(title: String, desc: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AadharshilaOrange.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = AadharshilaOrange, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(text = desc, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp), maxLines = 2, modifier = Modifier.padding(top = 2.dp))
        }
    }
}