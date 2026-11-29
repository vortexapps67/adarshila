package com.aadharshila.institute.ui.tests

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aadharshila.institute.data.model.TestItem
import com.aadharshila.institute.data.model.User
import com.aadharshila.institute.ui.components.StatusBadge
import com.aadharshila.institute.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TestManagementScreen(
    currentUser: User,
    tests: List<TestItem>,
    onCreateTest: (TestItem) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = AadharshilaOrange,
                contentColor = NeutralWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Test")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Test & Assessment Manager",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Create IIT-JEE & NEET mock tests, schedule dates, and publish marks",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }

            items(tests) { test ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Class ${test.classId} • ${test.subjects.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AadharshilaOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            StatusBadge(status = test.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = test.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Exam Date: ${test.date}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "Max Marks: ${test.maxMarks}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateTestDialog(
            currentUser = currentUser,
            onDismiss = { showCreateDialog = false },
            onConfirm = { newTest ->
                onCreateTest(newTest)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateTestDialog(
    currentUser: User,
    onDismiss: () -> Unit,
    onConfirm: (TestItem) -> Unit
) {
    var testName by remember { mutableStateOf("") }
    var classId by remember { mutableStateOf("12th") }
    var subject by remember { mutableStateOf("Physics") }
    var maxMarks by remember { mutableStateOf("100") }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Test") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = testName,
                    onValueChange = { testName = it },
                    label = { Text("Test Name") },
                    placeholder = { Text("e.g. Minor Test 08") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = classId,
                    onValueChange = { classId = it },
                    label = { Text("Target Class (5th - 12th)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxMarks,
                    onValueChange = { maxMarks = it },
                    label = { Text("Maximum Marks") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (testName.isNotBlank()) {
                        val test = TestItem(
                            id = "t_" + UUID.randomUUID().toString().take(6),
                            name = testName,
                            date = today,
                            classId = classId,
                            batchId = "b_${classId}_target",
                            maxMarks = maxMarks.toIntOrNull() ?: 100,
                            status = "PUBLISHED",
                            createdBy = currentUser.id,
                            createdByName = currentUser.name,
                            subjects = listOf(subject)
                        )
                        onConfirm(test)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AadharshilaOrange)
            ) {
                Text("Create & Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
