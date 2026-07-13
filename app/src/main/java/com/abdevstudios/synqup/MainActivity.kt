package com.abdevstudios.synqup

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

enum class AppAuthState {
    WELCOME_GATEWAY,
    REGISTRATION_FLOW,
    LOGIN_FLOW,
    UNIFIED_DASHBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentAuthState by remember { mutableStateOf(AppAuthState.WELCOME_GATEWAY) }
            var isDarkThemeMode by remember { mutableStateOf(true) }

            // Registered Credentials Vault
            var registeredName by remember { mutableStateOf("") }
            var registeredEmail by remember { mutableStateOf("") }
            var registeredMobile by remember { mutableStateOf("") }
            var registeredPassword by remember { mutableStateOf("") }

            // Master Application Data Repositories
            val personalTaskList = remember { mutableStateListOf<PersonalTask>() }
            val teamMembers = remember { mutableStateListOf<TeamMember>() }
            val teamTaskList = remember { mutableStateListOf<Task>() }
            val personalExpenses = remember { mutableStateListOf<PersonalExpense>() }

            MaterialTheme(
                colorScheme = if (isDarkThemeMode) darkColorScheme() else lightColorScheme()
            ) {
                Scaffold(
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { isDarkThemeMode = !isDarkThemeMode },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.padding(bottom = 65.dp)
                        ) {
                            Text(text = if (isDarkThemeMode) "☀️" else "🌙", fontSize = 20.sp)
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentAuthState) {
                            AppAuthState.WELCOME_GATEWAY -> {
                                WelcomeGatewayScreen(
                                    onNavigateToRegister = { currentAuthState = AppAuthState.REGISTRATION_FLOW },
                                    onNavigateToLogin = { currentAuthState = AppAuthState.LOGIN_FLOW }
                                )
                            }
                            AppAuthState.REGISTRATION_FLOW -> {
                                RegistrationScreen(
                                    onRegisterComplete = { name, email, mobile, pass ->
                                        registeredName = name
                                        registeredEmail = email
                                        registeredMobile = mobile
                                        registeredPassword = pass
                                        currentAuthState = AppAuthState.LOGIN_FLOW
                                    },
                                    onBackToGateway = { currentAuthState = AppAuthState.WELCOME_GATEWAY }
                                )
                            }
                            AppAuthState.LOGIN_FLOW -> {
                                LoginScreen(
                                    correctEmail = registeredEmail,
                                    correctPassword = registeredPassword,
                                    onLoginSuccess = {
                                        currentAuthState = AppAuthState.UNIFIED_DASHBOARD
                                    },
                                    onBackToGateway = { currentAuthState = AppAuthState.WELCOME_GATEWAY }
                                )
                            }
                            AppAuthState.UNIFIED_DASHBOARD -> {
                                UnifiedDashboard(
                                    // FIXED: Passes the actual user name typed during registration cleanly
                                    adminName = if (registeredName.isBlank()) "User" else registeredName,
                                    personalTasks = personalTaskList,
                                    onAddPersonalTask = { desc, timeStr ->
                                        personalTaskList.add(PersonalTask(id = personalTaskList.size + 1, description = desc, time = timeStr))
                                    },
                                    teamMembers = teamMembers,
                                    onAddTeamMember = { name, mobile ->
                                        teamMembers.add(TeamMember(id = teamMembers.size + 1, name = name, mobile = mobile))
                                    },
                                    teamTasks = teamTaskList,
                                    onAssignTeamTask = { id, desc ->
                                        teamTaskList.add(Task(memberId = id, description = desc, status = "PENDING"))
                                    },
                                    expenses = personalExpenses,
                                    onAddExpense = { title, amt ->
                                        val dateNow = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
                                        personalExpenses.add(PersonalExpense(id = personalExpenses.size + 1, title = title, amount = amt, date = dateNow))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 🚀 TRENDY STARTUP LANDING SPLASH
// ==========================================
@Composable
fun WelcomeGatewayScreen(onNavigateToRegister: () -> Unit, onNavigateToLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.background)
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("⚡", fontSize = 42.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "SynqUp", fontSize = 46.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, letterSpacing = (-1).sp)
        Text(
            text = "Next-gen workspace sync engine for operations, task pipelines, and live ledger accounts.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onNavigateToRegister,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Create Workspace Profile 🚀", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onNavigateToLogin,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        ) {
            Text("Open Portal Login 🔑", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

// ==========================================
// 📝 STEP 1: INITIAL PROFILE REGISTRATION
// ==========================================
@Composable
fun RegistrationScreen(onRegisterComplete: (String, String, String, String) -> Unit, onBackToGateway: () -> Unit) {
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var mobileInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Register Core Profile", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        Text(text = "Configure system primary admin root configurations", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        OutlinedTextField(value = emailInput, onValueChange = { emailInput = it }, label = { Text("Corporate Email / GSuite") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        OutlinedTextField(value = mobileInput, onValueChange = { mobileInput = it }, label = { Text("Mobile Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        OutlinedTextField(value = passwordInput, onValueChange = { passwordInput = it }, label = { Text("Secure Access Password") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp))

        Button(
            onClick = {
                if (nameInput.isBlank() || emailInput.isBlank() || mobileInput.isBlank() || passwordInput.isBlank()) {
                    Toast.makeText(context, "All fields must be filled.", Toast.LENGTH_SHORT).show()
                } else {
                    onRegisterComplete(nameInput, emailInput, mobileInput, passwordInput)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save & Proceed ✓", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Cancel", color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp, modifier = Modifier.clickable { onBackToGateway() })
    }
}

// ==========================================
// 🔓 STEP 2: GATEWAY PORTAL LOGIN SIGN IN
// ==========================================
@Composable
fun LoginScreen(correctEmail: String, correctPassword: String, onLoginSuccess: () -> Unit, onBackToGateway: () -> Unit) {
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Portal Authentication", fontSize = 28.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
        Text(text = "Provide security keys to launch environment", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 24.dp))

        OutlinedTextField(value = emailInput, onValueChange = { emailInput = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        OutlinedTextField(value = passwordInput, onValueChange = { passwordInput = it }, label = { Text("Password Key") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp))

        Button(
            onClick = {
                if (correctEmail.isNotBlank() && (emailInput != correctEmail || passwordInput != correctPassword)) {
                    Toast.makeText(context, "Invalid credentials.", Toast.LENGTH_SHORT).show()
                } else {
                    onLoginSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Unlock Portal Engine 🔑", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Go Back", color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp, modifier = Modifier.clickable { onBackToGateway() })
    }
}

// ==========================================
// 🏢 MASTER UNIFIED CONTROLLER HUB
// ==========================================
@Composable
fun UnifiedDashboard(
    adminName: String,
    personalTasks: List<PersonalTask>,
    onAddPersonalTask: (String, String) -> Unit,
    teamMembers: List<TeamMember>,
    onAddTeamMember: (String, String) -> Unit,
    teamTasks: List<Task>,
    onAssignTeamTask: (Int, String) -> Unit,
    expenses: List<PersonalExpense>,
    onAddExpense: (String, Double) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 12.dp) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Launchpad") },
                    label = { Text("Launchpad", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Tasks") },
                    label = { Text("My Tasks", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Team") },
                    label = { Text("Team Hub", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Payments, contentDescription = "Expenses") },
                    label = { Text("Expenses", fontSize = 10.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> LaunchpadDashboardHUD(adminName, personalTasks.size, teamMembers.size, expenses.sumOf { it.amount })
                1 -> PersonalTasksTab(personalTasks, onAddPersonalTask)
                2 -> TeamWorkspaceTab(adminName, teamMembers, onAddTeamMember, teamTasks, onAssignTeamTask)
                3 -> PersonalExpensesTab(expenses, onAddExpense)
            }
        }
    }
}

// ==========================================
// 🔥 LAUNCHPAD HUD CORE
// ==========================================
@Composable
fun LaunchpadDashboardHUD(adminName: String, taskCount: Int, teamCount: Int, totalSpend: Double) {
    val currentTimeLabel = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "CORE TELEMETRY", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text(text = currentTimeLabel, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            orNullSubChip()
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "Welcome back,", fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                // DYNAMIC HEADING UPDATED HERE!
                Text(text = "$adminName ⚡", fontSize = 32.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer, letterSpacing = (-1).sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "All modules synced successfully. Switch view metrics below via navigation tabs to operate live subsystems.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                    lineHeight = 18.sp
                )
            }
        }

        Text(text = "ENVIRONMENT WORKSPACE SUMMARY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f).height(110.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.Center) {
                    Text("My Alarms", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$taskCount Armed", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
            }
            Card(modifier = Modifier.weight(1f).height(110.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.Center) {
                    Text("Active Squad", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("$teamCount Members", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth().height(90.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Account Expense Ledgers", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Text("₹ ${String.format(Locale.getDefault(), "%,.2f", totalSpend)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFFEF4444))
                }
                Text("📊", fontSize = 28.sp)
            }
        }
    }
}

@Composable
fun orNullSubChip() {
    SuggestionChip(onClick = {}, label = { Text("SYSTEM ONLINE ●", color = Color(0xFF22C55E), fontSize = 10.sp, fontWeight = FontWeight.Bold) })
}

// ==========================================
// 📌 TAB SECTION 1: PERSONAL LIVE REMINDERS
// ==========================================
@Composable
fun PersonalTasksTab(tasks: List<PersonalTask>, onAddPersonalTask: (String, String) -> Unit) {
    var taskDesc by remember { mutableStateOf("") }
    var taskTimeMinutes by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text(text = "My Personal Workspace", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
        Text(text = "Add custom operational milestones and configure system alarms.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(value = taskDesc, onValueChange = { taskDesc = it }, label = { Text("What is your next objective?") }, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp))
                OutlinedTextField(value = taskTimeMinutes, onValueChange = { taskTimeMinutes = it }, label = { Text("Trigger reminder in (X) minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp))

                Button(
                    onClick = {
                        if (taskDesc.isBlank() || taskTimeMinutes.isBlank()) {
                            Toast.makeText(context, "Provide parameters.", Toast.LENGTH_SHORT).show()
                        } else {
                            val totalMinutes = taskTimeMinutes.toIntOrNull() ?: 1
                            onAddPersonalTask(taskDesc, "In $totalMinutes Min")
                            triggerSystemNotification(context, taskDesc, totalMinutes)
                            taskDesc = ""
                            taskTimeMinutes = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Arm Hardware System Reminder ⏰")
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks) { task ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = task.description, fontWeight = FontWeight.Medium)
                            Text(text = "System Trigger: ${task.time}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                        SuggestionChip(onClick = {}, label = { Text("Armed ✓", fontSize = 11.sp) })
                    }
                }
            }
        }
    }
}

// ==========================================
// 👥 TAB SECTION 2: CLEAN TEAM SYNC WORKSPACE
// ==========================================
@Composable
fun TeamWorkspaceTab(adminName: String, members: List<TeamMember>, onAddMember: (String, String) -> Unit, tasks: List<Task>, onAssignTask: (Int, String) -> Unit) {
    AdminDashboard(
        onBackClicked = {},
        teamMembers = members,
        onAddMember = onAddMember,
        taskList = tasks,
        onAssignTask = onAssignTask
    )
}

// ==========================================
// 💰 TAB SECTION 3: PERSONAL EXPENSE TRACKER
// ==========================================
@Composable
fun PersonalExpensesTab(expenses: List<PersonalExpense>, onAddExpense: (String, Double) -> Unit) {
    var expenseTitle by remember { mutableStateOf("") }
    var expenseAmt by remember { mutableStateOf("") }
    val context = LocalContext.current
    val totalSum = expenses.sumOf { it.amount }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Text(text = "Real-Time Ledger Engine", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "TOTAL SYSTEM ACCUMULATED OUTFLOW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = "₹ ${String.format(Locale.getDefault(), "%,.2f", totalSum)}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            }
        }

        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
            Column(modifier = Modifier.padding(14.dp)) {
                OutlinedTextField(value = expenseTitle, onValueChange = { expenseTitle = it }, label = { Text("Expense Item Destination") }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                OutlinedTextField(value = expenseAmt, onValueChange = { expenseAmt = it }, label = { Text("Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))

                Button(onClick = {
                    val amountParsed = expenseAmt.toDoubleOrNull()
                    if (expenseTitle.isNotBlank() && amountParsed != null) {
                        onAddExpense(expenseTitle, amountParsed)
                        expenseTitle = ""
                        expenseAmt = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Log Ledger Entry ✓")
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(expenses) { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp)).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = entry.title, fontWeight = FontWeight.Bold)
                        Text(text = entry.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = "₹ ${entry.amount}", fontWeight = FontWeight.Black, color = Color(0xFFEF4444))
                }
            }
        }
    }
}

fun triggerSystemNotification(context: Context, description: String, delayInMinutes: Int) {
    try {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            context.startActivity(intent)
            return
        }
        val triggerTimeInMillis = System.currentTimeMillis() + (delayInMinutes * 60 * 1000)
        val intent = Intent(context, ComponentActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeInMillis, pendingIntent)
    } catch (e: Exception) {}
}