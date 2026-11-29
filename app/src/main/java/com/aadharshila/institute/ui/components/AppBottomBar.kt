package com.aadharshila.institute.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.aadharshila.institute.data.model.Role
import com.aadharshila.institute.ui.theme.AadharshilaOrange

sealed class NavigationTab(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    // Primary 3 tabs for Student, Teacher, Reception per PRD Section 3.1
    object Home : NavigationTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Attendance : NavigationTab("attendance", "Attendance", Icons.Filled.FactCheck, Icons.Outlined.FactCheck)
    object Announcements : NavigationTab("announcements", "Notices", Icons.Filled.Campaign, Icons.Outlined.Campaign)
    object More : NavigationTab("more", "More", Icons.Filled.GridView, Icons.Outlined.GridView)

    // Admin Dedicated Navigation Tabs per PRD Section 3.1
    object AdminDashboard : NavigationTab("admin_home", "Overview", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object AdminUsers : NavigationTab("admin_users", "Accounts", Icons.Filled.Group, Icons.Outlined.Group)
    object AdminAudit : NavigationTab("admin_audit", "Audit Trail", Icons.Filled.HistoryEdu, Icons.Outlined.HistoryEdu)
    object AdminSettings : NavigationTab("admin_settings", "Settings", Icons.Filled.Tune, Icons.Outlined.Tune)
}

@Composable
fun AppBottomBar(
    currentRoute: String,
    userRole: Role,
    onTabSelected: (String) -> Unit
) {
    val items = if (userRole == Role.ADMIN) {
        listOf(
            NavigationTab.AdminDashboard,
            NavigationTab.AdminUsers,
            NavigationTab.AdminAudit,
            NavigationTab.AdminSettings
        )
    } else {
        listOf(
            NavigationTab.Home,
            NavigationTab.Attendance,
            NavigationTab.Announcements,
            NavigationTab.More
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = NavigationBarDefaults.Elevation
    ) {
        items.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.title
                    )
                },
                label = { Text(tab.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
