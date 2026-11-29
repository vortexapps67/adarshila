package com.aadharshila.institute.ui.homework

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.HomeworkItem
import com.aadharshila.institute.data.model.Role
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.theme.*
import java.util.*

@Composable
fun HomeworkScreen(
    currentUser: User,
    homeworkList: List<HomeworkItem>,
    onCreateHomework: (HomeworkItem) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    val canCreate = currentUser.userRole == Role.TEACHER || currentUser.userRole == Role.ADMIN

    Scaffold(
        floatingActionButton = {
            if (canCreate) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = AadharshilaOrange,
                    contentColor = NeutralWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Homework")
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
                    text = "Homework & Assignments",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (currentUser.userRole == Role.STUDENT)
                        "Review practice problem sets and revision exercises (Submission in person)"
                    else
                        "Publish DPPs, worksheets, and chapter assignments for your batches",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            items(homeworkList) { hw ->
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
                            Text(
                                text = "${hw.subject} • Class ${hw.classId}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AadharshilaOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StatusLate.copy(alpha = 0.15f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = StatusLate,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Due: ${hw.deadline.take(10)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = StatusLate,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = hw.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = hw.description,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                        )

                        if (hw.attachments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            hw.attachments.forEach { att ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Attachment, contentDescription = null, tint = AadharshilaNavy)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = att.name,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "DOWNLOAD",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = AadharshilaOrange,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Assigned by ${hw.authorName}",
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

    if (showCreateDialog) {
        CreateHomeworkDialog(
            currentUser = currentUser,
            onDismiss = { showCreateDialog = false },
            onConfirm = { newHw ->
                onCreateHomework(newHw)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateHomeworkDialog(
    currentUser: User,
    onDismiss: () -> Unit,
    onConfirm: (HomeworkItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Physics") }
    var classId by remember { mutableStateOf("12th") }
    var deadline by remember { mutableStateOf("2026-12-05") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign New Homework") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. DPP 05 - Electromagnetism") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Instructions & Exercises") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = classId,
                        onValueChange = { classId = it },
                        label = { Text("Class") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Submission Deadline (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val hw = HomeworkItem(
                            id = "hw_" + UUID.randomUUID().toString().take(6),
                            title = title,
                            description = description,
                            classId = classId,
                            batchId = "b_${classId}_target",
                            subject = subject,
                            deadline = "${deadline}T23:59:00Z",
                            authorId = currentUser.id,
                            authorName = currentUser.name,
                            createdAt = Date().toString()
                        )
                        onConfirm(hw)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
            ) {
                Text("Publish Homework")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
