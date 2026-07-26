package com.example.iotandroid.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Devices : Screen("devices", "Devices", Icons.Default.Devices)
    object EditDevice : Screen("edit_device", "Edit Device", Icons.Default.Edit)
    object DeviceInfo : Screen("device_info", "Device Info", Icons.Default.Info)
    object Jobs : Screen("jobs", "Jobs", Icons.Default.Work)
    object EditJob : Screen("edit_job", "Edit Job", Icons.Default.Edit)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.Task)
    object Users : Screen("users", "Users", Icons.Default.People)
    object Configs : Screen("configs", "Configs", Icons.Default.Settings)
    object ChangePassword : Screen("change_password", "Change Password", Icons.Default.Lock)
}

@Composable
fun NavDrawerContent(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "IoT Admin",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.headlineSmall
        )
        HorizontalDivider()
        
        NavigationDrawerItem(
            label = { Text(Screen.Devices.title) },
            selected = currentScreen == Screen.Devices || currentScreen == Screen.EditDevice,
            onClick = { onScreenSelected(Screen.Devices) },
            icon = { Icon(Screen.Devices.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = { Text(Screen.DeviceInfo.title) },
            selected = currentScreen == Screen.DeviceInfo,
            onClick = { onScreenSelected(Screen.DeviceInfo) },
            icon = { Icon(Screen.DeviceInfo.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = { Text(Screen.Jobs.title) },
            selected = currentScreen == Screen.Jobs || currentScreen == Screen.EditJob,
            onClick = { onScreenSelected(Screen.Jobs) },
            icon = { Icon(Screen.Jobs.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = { Text(Screen.Tasks.title) },
            selected = currentScreen == Screen.Tasks,
            onClick = { onScreenSelected(Screen.Tasks) },
            icon = { Icon(Screen.Tasks.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider()

        NavigationDrawerItem(
            label = { Text(Screen.Users.title) },
            selected = currentScreen == Screen.Users,
            onClick = { onScreenSelected(Screen.Users) },
            icon = { Icon(Screen.Users.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = { Text(Screen.Configs.title) },
            selected = currentScreen == Screen.Configs,
            onClick = { onScreenSelected(Screen.Configs) },
            icon = { Icon(Screen.Configs.icon, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )

        NavigationDrawerItem(
            label = { Text("Logout") },
            selected = false,
            onClick = onLogout,
            icon = { Icon(Icons.Default.Logout, contentDescription = null) },
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}
