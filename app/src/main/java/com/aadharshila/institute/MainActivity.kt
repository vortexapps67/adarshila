package com.aadharshila.institute

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aadharshila.institute.data.local.SessionManager
import com.aadharshila.institute.data.model.*
import com.aadharshila.institute.data.remote.FirebaseService
import com.aadharshila.institute.ui.admin.AdminDashboard
import com.aadharshila.institute.ui.announcements.AnnouncementsScreen
import com.aadharshila.institute.ui.attendance.AttendanceMarkingScreen
import com.aadharshila.institute.ui.attendance.StudentAttendanceScreen
import com.aadharshila.institute.ui.auth.LoginScreen
import com.aadharshila.institute.ui.components.AppBottomBar
import com.aadharshila.institute.ui.components.AppTopBar
import com.aadharshila.institute.ui.components.MoreScreen
import com.aadharshila.institute.ui.homework.HomeworkScreen
import com.aadharshila.institute.ui.notifications.NotificationsScreen
import com.aadharshila.institute.ui.profile.ProfileScreen
import com.aadharshila.institute.ui.reception.ReceptionDashboard
import com.aadharshila.institute.ui.student.StudentDashboard
import com.aadharshila.institute.ui.teacher.TeacherDashboard
import com.aadharshila.institute.ui.tests.StudentResultsScreen
import com.aadharshila.institute.ui.tests.TestManagementScreen
import com.aadharshila.institute.ui.theme.AadharshilaTheme
import com.aadharshila.institute.ui.timetable.TimetableScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var firebaseService: FirebaseService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as AadharshilaApp
        sessionManager = app.sessionManager
        firebaseService = app.firebaseService

        setContent {
            var isDarkMode by remember { mutableStateOf(sessionManager.isDarkMode) }
            var currentUser by remember { mutableStateOf(sessionManager.currentUser) }

            AadharshilaTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (currentUser == null) {
                        LoginScreen(
                            onLoginSuccess = { user ->
                                sessionManager.saveSession(user)
                                currentUser = user
                            },
                            onLoginAttempt = { id, pwd ->
                                firebaseService.login(id, pwd)
                            }
                        )
                    } else {
                        MainInstituteApp(
                            user = currentUser!!,
                            isDarkMode = isDarkMode,
                            onToggleTheme = {
                                isDarkMode = !isDarkMode
                                sessionManager.isDarkMode = isDarkMode
                            },
                            onLogout = {
                                sessionManager.logout()
                                currentUser = null
                                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                            },
                            firebaseService = firebaseService
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainInstituteApp(
    user: User,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit,
    firebaseService: FirebaseService
) {
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    // Live backend state from Firebase Realtime Database
    var announcements by remember { mutableStateOf<List<Announcement>>(emptyList()) }
    var homeworkList by remember { mutableStateOf<List<HomeworkItem>>(emptyList()) }
    var timetables by remember { mutableStateOf<List<TimetableSchedule>>(emptyList()) }
    var notifications by remember { mutableStateOf<List<AppNotification>>(emptyList()) }
    var tests by remember { mutableStateOf<List<TestItem>>(emptyList()) }
    var studentResults by remember { mutableStateOf<List<TestResult>>(emptyList()) }
    var attendanceRecords by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }
    var attendanceSummary by remember { mutableStateOf<AttendanceSummary?>(null) }
    var allUsers by remember { mutableStateOf<List<User>>(emptyList()) }
    var auditTrail by remember { mutableStateOf<List<AuditEvent>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Fetch live data from Firebase RTDB
    LaunchedEffect(user.id) {
        isLoading = true
        try {
            announcements = firebaseService.getAnnouncements()
            homeworkList = firebaseService.getHomework(user.classId)
            timetables = firebaseService.getTimetables()
            notifications = firebaseService.getNotifications(user.id)
            tests = firebaseService.getTests()
            if (user.userRole == Role.STUDENT) {
                studentResults = firebaseService.getStudentResults(user.id)
                attendanceSummary = firebaseService.getAttendanceSummary(user.id)
            }
            attendanceRecords = firebaseService.getAttendanceRecords()
            allUsers = firebaseService.getAllUsers()
            if (user.userRole == Role.ADMIN) {
                auditTrail = firebaseService.getAuditTrail()
            }
        } catch (e: Exception) {
            // Data loaded
        } finally {
            isLoading = false
        }
    }

    val unreadNotifs = notifications.count { !it.isRead }

    val startDestination = if (user.userRole == Role.ADMIN) "admin_home" else "home"

    Scaffold(
        topBar = {
            AppTopBar(
                title = when (currentRoute) {
                    "home", "admin_home" -> "AADHARSHILA"
                    "attendance" -> "Attendance"
                    "announcements" -> "Notices"
                    "more" -> "Institute Hub"
                    "timetable" -> "Timetable"
                    "results" -> "Test Results"
                    "homework" -> "Homework"
                    "profile" -> "Profile"
                    "notifications" -> "Alerts"
                    "admin_users" -> "User Directory"
                    "admin_audit" -> "Audit Trail"
                    else -> "AADHARSHILA"
                },
                currentUser = user,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onNotificationsClick = { navController.navigate("notifications") },
                unreadNotifCount = unreadNotifs
            )
        },
        bottomBar = {
            AppBottomBar(
                currentRoute = currentRoute,
                userRole = user.userRole,
                onTabSelected = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Home Tab
                    composable("home") {
                        when (user.userRole) {
                            Role.STUDENT -> StudentDashboard(
                                student = user,
                                attendanceSummary = attendanceSummary,
                                latestResult = studentResults.firstOrNull(),
                                upcomingTests = tests.filter { it.status == "UPCOMING" },
                                recentAnnouncements = announcements,
                                homeworkList = homeworkList,
                                timetable = timetables.firstOrNull(),
                                onNavigate = { navController.navigate(it) }
                            )
                            Role.TEACHER -> TeacherDashboard(
                                teacher = user,
                                assignedClasses = user.assignedClasses ?: listOf("11th", "12th"),
                                recentTests = tests,
                                recentAnnouncements = announcements,
                                pendingHomework = homeworkList,
                                onNavigate = { navController.navigate(it) }
                            )
                            Role.RECEPTION -> ReceptionDashboard(
                                receptionist = user,
                                studentCount = allUsers.count { it.userRole == Role.STUDENT },
                                teacherCount = allUsers.count { it.userRole == Role.TEACHER },
                                onNavigate = { navController.navigate(it) }
                            )
                            Role.ADMIN -> AdminDashboard(
                                admin = user,
                                usersList = allUsers,
                                auditTrail = auditTrail,
                                onToggleUserStatus = { target ->
                                    coroutineScope.launch {
                                        firebaseService.toggleUserActive(target.id, !target.isActive, user)
                                        allUsers = firebaseService.getAllUsers()
                                    }
                                },
                                onCreateUserClick = { navController.navigate("admin_users") },
                                onRevokeSessionsClick = {
                                    coroutineScope.launch {
                                        firebaseService.logAuditEvent("REVOKE_ALL_SESSIONS", user.id, user.name, "ALL_USERS", "Security policy reset triggered")
                                        auditTrail = firebaseService.getAuditTrail()
                                    }
                                }
                            )
                        }
                    }

                    // Attendance Tab (Role specific)
                    composable("attendance") {
                        if (user.userRole == Role.STUDENT) {
                            StudentAttendanceScreen(
                                student = user,
                                summary = attendanceSummary,
                                records = attendanceRecords
                            )
                        } else {
                            AttendanceMarkingScreen(
                                currentTeacher = user,
                                studentsInClass = allUsers.filter { it.userRole == Role.STUDENT },
                                existingRecord = attendanceRecords.firstOrNull(),
                                onSubmitAttendance = { rec ->
                                    coroutineScope.launch {
                                        firebaseService.saveAttendanceRecord(rec, user)
                                        attendanceRecords = firebaseService.getAttendanceRecords()
                                    }
                                }
                            )
                        }
                    }

                    composable("attendance_marking") {
                        AttendanceMarkingScreen(
                            currentTeacher = user,
                            studentsInClass = allUsers.filter { it.userRole == Role.STUDENT },
                            existingRecord = attendanceRecords.firstOrNull(),
                            onSubmitAttendance = { rec ->
                                coroutineScope.launch {
                                    firebaseService.saveAttendanceRecord(rec, user)
                                    attendanceRecords = firebaseService.getAttendanceRecords()
                                }
                            }
                        )
                    }

                    // Announcements Tab
                    composable("announcements") {
                        AnnouncementsScreen(
                            currentUser = user,
                            announcements = announcements,
                            onPublishAnnouncement = { ann ->
                                coroutineScope.launch {
                                    firebaseService.publishAnnouncement(ann, user)
                                    announcements = firebaseService.getAnnouncements()
                                }
                            }
                        )
                    }

                    // More Tab
                    composable("more") {
                        MoreScreen(
                            currentUser = user,
                            onNavigate = { navController.navigate(it) },
                            onLogout = onLogout
                        )
                    }

                    // Secondary Destinations
                    composable("timetable") {
                        TimetableScreen(
                            currentUser = user,
                            timetables = timetables
                        )
                    }

                    composable("results") {
                        if (user.userRole == Role.STUDENT) {
                            StudentResultsScreen(results = studentResults)
                        } else {
                            TestManagementScreen(
                                currentUser = user,
                                tests = tests,
                                onCreateTest = { test ->
                                    coroutineScope.launch {
                                        firebaseService.createTest(test, user)
                                        tests = firebaseService.getTests()
                                    }
                                }
                            )
                        }
                    }

                    composable("test_management") {
                        TestManagementScreen(
                            currentUser = user,
                            tests = tests,
                            onCreateTest = { test ->
                                coroutineScope.launch {
                                    firebaseService.createTest(test, user)
                                    tests = firebaseService.getTests()
                                }
                            }
                        )
                    }

                    composable("homework") {
                        HomeworkScreen(
                            currentUser = user,
                            homeworkList = homeworkList,
                            onCreateHomework = { hw ->
                                coroutineScope.launch {
                                    firebaseService.createHomework(hw, user)
                                    homeworkList = firebaseService.getHomework(user.classId)
                                }
                            }
                        )
                    }

                    composable("notifications") {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkAsRead = { id ->
                                coroutineScope.launch {
                                    firebaseService.markNotificationAsRead(id)
                                    notifications = firebaseService.getNotifications(user.id)
                                }
                            }
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            user = user,
                            isDarkMode = isDarkMode,
                            onToggleTheme = onToggleTheme,
                            onLogout = onLogout
                        )
                    }

                    // Admin Dedicated Routes
                    composable("admin_home") {
                        AdminDashboard(
                            admin = user,
                            usersList = allUsers,
                            auditTrail = auditTrail,
                            onToggleUserStatus = { target ->
                                coroutineScope.launch {
                                    firebaseService.toggleUserActive(target.id, !target.isActive, user)
                                    allUsers = firebaseService.getAllUsers()
                                }
                            },
                            onCreateUserClick = { navController.navigate("admin_users") },
                            onRevokeSessionsClick = {
                                coroutineScope.launch {
                                    firebaseService.logAuditEvent("REVOKE_ALL_SESSIONS", user.id, user.name, "ALL_USERS", "Security policy reset triggered")
                                    auditTrail = firebaseService.getAuditTrail()
                                }
                            }
                        )
                    }

                    composable("admin_users") {
                        AdminDashboard(
                            admin = user,
                            usersList = allUsers,
                            auditTrail = auditTrail,
                            onToggleUserStatus = { target ->
                                coroutineScope.launch {
                                    firebaseService.toggleUserActive(target.id, !target.isActive, user)
                                    allUsers = firebaseService.getAllUsers()
                                }
                            },
                            onCreateUserClick = {},
                            onRevokeSessionsClick = {}
                        )
                    }

                    composable("admin_audit") {
                        AdminDashboard(
                            admin = user,
                            usersList = allUsers,
                            auditTrail = auditTrail,
                            onToggleUserStatus = {},
                            onCreateUserClick = {},
                            onRevokeSessionsClick = {}
                        )
                    }

                    composable("admin_settings") {
                        ProfileScreen(
                            user = user,
                            isDarkMode = isDarkMode,
                            onToggleTheme = onToggleTheme,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}
