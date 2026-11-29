package com.aadharshila.institute.ui.admin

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.AuditEvent
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.components.SectionHeader
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*

@Composable
fun AdminDashboard(
    admin: User,
    usersList: List<User>,
    auditTrail: List<AuditEvent>,
    onToggleUserStatus: (User) -> Unit,
    onCreateUserClick: () -> Unit,
    onRevokeSessionsClick: () -> Unit
) {
    var selectedSection by remember { mutableStateOf("OVERVIEW") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Admin Header & Security Status
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AadharshilaDarkNavy)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Admin Control Suite",
                                style = MaterialTheme.typography.labelSmall.copy(color = AadharshilaOrange, letterSpacing = 1.sp)
                            )
                            Text(
                                text = admin.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralWhite
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AadharshilaOrange
                        ) {
                            Text(
                                text = "ROOT ADMIN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = NeutralWhite
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Admin Quick Counters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatPill("Total Users", "${usersList.size}", Modifier.weight(1f))
                        AdminStatPill("Audit Logs", "${auditTrail.size}", Modifier.weight(1f))
                        AdminStatPill("Security Policy", "Active", Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Revoke Sessions & Security Control per PRD Section 6.1
                    OutlinedButton(
                        onClick = onRevokeSessionsClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = AadharshilaLightOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Security: Revoke All Active Sessions")
                    }
                }
            }
        }

        // 2. Admin Sub-navigation Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSection == "OVERVIEW",
                    onClick = { selectedSection = "OVERVIEW" },
                    label = { Text("Overview & Accounts") }
                )
                FilterChip(
                    selected = selectedSection == "AUDIT",
                    onClick = { selectedSection = "AUDIT" },
                    label = { Text("Audit Trail") }
                )
            }
        }

        if (selectedSection == "OVERVIEW") {
            // User Accounts Section per PRD Section 6.1
            item {
                SectionHeader(
                    title = "User Accounts Management",
                    actionLabel = "+ Create User",
                    onAction = onCreateUserClick
                )
            }

            items(usersList) { u ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AadharshilaNavy.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (u.userRole) {
                                    com.aadharshila.institute.data.model.Role.ADMIN -> Icons.Default.Security
                                    com.aadharshila.institute.data.model.Role.TEACHER -> Icons.Default.School
                                    com.aadharshila.institute.data.model.Role.RECEPTION -> Icons.Default.AccountBox
                                    else -> Icons.Default.Person
                                },
                                contentDescription = null,
                                tint = AadharshilaNavy
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = u.id,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AadharshilaOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = if (u.isActive) "ACTIVE" else "DEACTIVATED")
                            }
                            Text(
                                text = u.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Role: ${u.role} • ${u.email ?: "no email"}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        IconButton(onClick = { onToggleUserStatus(u) }) {
                            Icon(
                                imageVector = if (u.isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                                contentDescription = if (u.isActive) "Deactivate" else "Activate",
                                tint = if (u.isActive) MaterialTheme.colorScheme.error else StatusPresent
                            )
                        }
                    }
                }
            }
        } else {
            // Live Audit Trail Section per PRD Section 6.3
            item {
                SectionHeader(title = "System Audit Trail (Immutable Log)")
            }

            items(auditTrail) { event ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusBadge(status = event.action)
                            Text(
                                text = event.timestamp.take(19).replace("T", " "),
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = event.details,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "Actor: ${event.actorName} (${event.actorId}) • Target: ${event.affectedRecord}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(8.dp)),
        color = NeutralWhite.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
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
