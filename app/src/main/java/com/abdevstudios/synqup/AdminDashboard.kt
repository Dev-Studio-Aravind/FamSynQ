package com.abdevstudios.synqup

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Universal System Data Models
data class TeamMember(val id: Int, val name: String, val mobile: String)
data class Task(val memberId: Int, val description: String, val status: String)
data class Transaction(val title: String, val amount: String, val category: String, val date: String)

// Core Operational Models
data class PersonalTask(val id: Int, val description: String, val time: String, val isCompleted: Boolean = false)
data class PersonalExpense(val id: Int, val title: String, val amount: Double, val date: String)

@Composable
fun AdminDashboard(
    onBackClicked: () -> Unit,
    teamMembers: List<TeamMember>,
    onAddMember: (String, String) -> Unit,
    taskList: List<Task>,
    onAssignTask: (Int, String) -> Unit
) {
    val context = LocalContext.current

    // Input form states for Team Sync
    var memberName by remember { mutableStateOf("") }
    var memberMobile by remember { mutableStateOf("") }

    // Task Assignment Sheet State
    var showTaskSheetForMember by remember { mutableStateOf<TeamMember?>(null) }
    var newTaskDescription by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp)
    ) {
        // --- HEADER NAVIGATION BAR ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClicked) {
                Text(text = "← Back", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Admin Control Room", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        // --- DIRECT CLEAN WORKSPACE VIEW (Tabs Removed) ---
        Column(modifier = Modifier.fillMaxSize()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Onboard Team Member", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    OutlinedTextField(value = memberName, onValueChange = { memberName = it }, label = { Text("Member Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = memberMobile, onValueChange = { memberMobile = it }, label = { Text("Mobile Number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(
                        onClick = {
                            if (memberName.isNotBlank() && memberMobile.isNotBlank()) {
                                onAddMember(memberName, memberMobile)
                                Toast.makeText(context, "$memberName Added!", Toast.LENGTH_SHORT).show()
                                memberName = ""
                                memberMobile = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Member to Space")
                    }
                }
            }

            Text(text = "Active Team Members (${teamMembers.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(teamMembers) { member ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = member.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = member.mobile, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Button(
                                onClick = { showTaskSheetForMember = member },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Assign Task")
                            }
                        }
                    }
                }
            }
        }
    }

    // --- ASSIGN TASK BOTTOM COMPONENT OVERLAY ---
    showTaskSheetForMember?.let { member ->
        AlertDialog(
            onDismissRequest = { showTaskSheetForMember = null },
            confirmButton = {
                TextButton(onClick = { showTaskSheetForMember = null }) { Text("Close") }
            },
            title = { Text("Tasks for ${member.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTaskDescription,
                        onValueChange = { newTaskDescription = it },
                        label = { Text("New Task Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (newTaskDescription.isNotBlank()) {
                                onAssignTask(member.id, newTaskDescription)
                                newTaskDescription = ""
                                Toast.makeText(context, "Task Assigned & Synced!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Assign & Trigger Notification")
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(text = "Current Task List & Status:", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                    val memberTasks = taskList.filter { it.memberId == member.id }
                    if (memberTasks.isEmpty()) {
                        Text("No tasks assigned yet.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.height(150.dp)) {
                            items(memberTasks) { task ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "• ${task.description}", fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Text(text = task.status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (task.status == "COMPLETED") Color(0xFF10B981) else Color(0xFFF59E0B))
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}