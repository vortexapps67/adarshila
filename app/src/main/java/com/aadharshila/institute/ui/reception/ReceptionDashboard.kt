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
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Reception Greeting & Daily Counter Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AadharshilaNavy)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Front Desk & Operations",
                        style = MaterialTheme.typography.labelMedium.copy(color = AadharshilaLightOrange)
                    )
                    Text(
                        text = receptionist.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = NeutralWhite
                        )
                    )
                    Text(
                        text = "Active Session • AADHARSHILA Central Campus",
                        style = MaterialTheme.typography.bodySmall.copy(color = NeutralGrey300),
                        modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                    )

                    // Operational Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBox("Active Students", "$studentCount", Modifier.weight(1f))
                        MetricBox("Faculty Members", "$teacherCount", Modifier.weight(1f))
                        MetricBox("Campus Status", "Running", Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Operational Modules Grid per PRD Section 3.4
        item {
            SectionHeader(title = "Institute Operations")
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OperationCard(
                        title = "Student Directory",
                        desc = "View & manage student admissions & batches",
                        icon = Icons.Default.School,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("user_directory") }

                    OperationCard(
                        title = "Faculty Roster",
                        desc = "Teachers, assigned subjects & classes",
                        icon = Icons.Default.AccountBox,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("user_directory") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OperationCard(
                        title = "Timetable Desk",
                        desc = "Daily schedules & temporary adjustments",
                        icon = Icons.Default.DateRange,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("timetable") }

                    OperationCard(
                        title = "Attendance Log",
                        desc = "Daily institute attendance overview",
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("attendance") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OperationCard(
                        title = "Publish Notice",
                        desc = "Broadcast announcements to institute",
                        icon = Icons.Default.Notifications,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("announcements") }

                    OperationCard(
                        title = "Test Records",
                        desc = "Review mock tests & published results",
                        icon = Icons.Default.Assessment,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("results") }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        color = NeutralWhite.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = AadharshilaLightOrange
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = NeutralGrey300, fontSize = 9.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OperationCard(
    title: String,
    desc: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AadharshilaOrange,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                ),
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
