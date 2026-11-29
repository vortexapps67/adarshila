package com.aadharshila.institute.ui.components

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
import com.aadharshila.institute.data.model.Role
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.theme.AadharshilaNavy
import com.aadharshila.institute.ui.theme.AadharshilaOrange

@Composable
fun MoreScreen(
    currentUser: User,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Institute Hub & Services",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Academic tools and account management",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }

        // Academic Group per PRD Section 3.1
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "ACADEMICS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AadharshilaOrange,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    MoreMenuItem(title = "Timetable & Classes", subtitle = "Daily schedules and classroom timings", icon = Icons.Default.DateRange) {
                        onNavigate("timetable")
                    }
                    Divider(modifier = Modifier.padding(horizontal = 12.dp))

                    MoreMenuItem(title = "Tests & Results", subtitle = "Mock tests, scorecards and performance", icon = Icons.Default.Assessment) {
                        onNavigate("results")
                    }
                    Divider(modifier = Modifier.padding(horizontal = 12.dp))

                    MoreMenuItem(title = "Homework & Assignments", subtitle = "Practice sheets and revision problems", icon = Icons.Default.Book) {
                        onNavigate("homework")
                    }

                    if (currentUser.userRole == Role.TEACHER || currentUser.userRole == Role.RECEPTION) {
                        Divider(modifier = Modifier.padding(horizontal = 12.dp))
                        MoreMenuItem(title = "Batch Attendance Register", subtitle = "Roll call and attendance records", icon = Icons.Default.CheckCircle) {
                            onNavigate("attendance_marking")
                        }
                    }
                }
            }
        }

        // Operational / Directory Group (Staff only) per PRD Section 2.1 & 2.2
        if (currentUser.userRole != Role.STUDENT) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "INSTITUTE DIRECTORY & OPERATIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AadharshilaOrange,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )

                        MoreMenuItem(title = "Student Directory", subtitle = "Browse enrolled batches and student records", icon = Icons.Default.School) {
                            onNavigate("admin_users")
                        }
                        Divider(modifier = Modifier.padding(horizontal = 12.dp))

                        MoreMenuItem(title = "Faculty Directory", subtitle = "Teachers and assigned subjects", icon = Icons.Default.AccountBox) {
                            onNavigate("admin_users")
                        }
                    }
                }
            }
        }

        // Account & Security Group
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "ACCOUNT & SETTINGS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = AadharshilaOrange,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    MoreMenuItem(title = "My Profile Record", subtitle = "Official institute information", icon = Icons.Default.AccountCircle) {
                        onNavigate("profile")
                    }
                    Divider(modifier = Modifier.padding(horizontal = 12.dp))

                    MoreMenuItem(title = "Notification Center", subtitle = "Circulars, alerts, and deadline reminders", icon = Icons.Default.Notifications) {
                        onNavigate("notifications")
                    }
                    Divider(modifier = Modifier.padding(horizontal = 12.dp))

                    MoreMenuItem(
                        title = "Log Out",
                        subtitle = "Terminate active session on this device",
                        icon = Icons.Default.ExitToApp,
                        tintColor = MaterialTheme.colorScheme.error,
                        onClick = onLogout
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tintColor: androidx.compose.ui.graphics.Color = AadharshilaNavy,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tintColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
