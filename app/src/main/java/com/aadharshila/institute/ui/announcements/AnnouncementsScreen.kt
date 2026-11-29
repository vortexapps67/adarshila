package com.aadharshila.institute.ui.announcements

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.Announcement
import com.aadharshila.institute.data.model.Attachment
import com.aadharshila.institute.data.model.Role
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*
import java.util.*

@Composable
fun AnnouncementsScreen(
    currentUser: User,
    announcements: List<Announcement>,
    onPublishAnnouncement: (Announcement) -> Unit
) {
    var showPublishDialog by remember { mutableStateOf(false) }
    val canPublish = currentUser.userRole != Role.STUDENT

    Scaffold(
        floatingActionButton = {
            if (canPublish) {
                FloatingActionButton(
                    onClick = { showPublishDialog = true },
                    containerColor = AadharshilaOrange,
                    contentColor = NeutralWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Publish Announcement")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Institute Circulars & Notices",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Official updates, schedules, and academic bulletins",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            items(announcements) { ann ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ann.isPinned) {
                                    StatusBadge(status = "PINNED")
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = "Audience: ${ann.targetAudience}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AadharshilaOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Text(
                                text = ann.publishedAt.take(10),
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = ann.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = ann.content,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                        )

                        // Attachments per PRD Section 4.4
                        if (ann.attachments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ann.attachments.forEach { att ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Attachment,
                                            contentDescription = null,
                                            tint = AadharshilaNavy,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = att.name,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                color = AadharshilaNavy
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "VIEW",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = AadharshilaOrange
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Published by ${ann.authorName} (${ann.authorRole})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        PublishAnnouncementDialog(
            currentUser = currentUser,
            onDismiss = { showPublishDialog = false },
            onConfirm = { newAnn ->
                onPublishAnnouncement(newAnn)
                showPublishDialog = false
            }
        )
    }
}

@Composable
private fun PublishAnnouncementDialog(
    currentUser: User,
    onDismiss: () -> Unit,
    onConfirm: (Announcement) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var targetAudience by remember { mutableStateOf("Everyone") }
    var isPinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Message Body") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it },
                    label = { Text("Target Audience (e.g. Everyone, Class 11th, Class 12th)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isPinned = !isPinned }
                ) {
                    Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pin as Important Notice")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        val ann = Announcement(
                            id = "ann_" + UUID.randomUUID().toString().take(6),
                            title = title,
                            content = content,
                            authorId = currentUser.id,
                            authorName = currentUser.name,
                            authorRole = currentUser.role,
                            targetAudience = targetAudience,
                            targetClass = "ALL",
                            isPinned = isPinned,
                            publishedAt = Date().toString()
                        )
                        onConfirm(ann)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
            ) {
                Text("Broadcast Notice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
