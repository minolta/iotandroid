package com.example.iotandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iotandroid.data.Device
import com.example.iotandroid.data.SettingsManager
import com.example.iotandroid.data.TokenManager
import com.example.iotandroid.ui.ConfigScreen
import com.example.iotandroid.ui.ConfigViewModel
import com.example.iotandroid.ui.DeviceInfoScreen
import com.example.iotandroid.ui.DeviceInfoViewModel
import com.example.iotandroid.ui.DeviceViewModel
import com.example.iotandroid.ui.EditDeviceScreen
import com.example.iotandroid.ui.EditJobScreen
import com.example.iotandroid.ui.JobListScreen
import com.example.iotandroid.ui.JobViewModel
import com.example.iotandroid.ui.LoginScreen
import com.example.iotandroid.ui.LoginViewModel
import com.example.iotandroid.ui.NavDrawerContent
import com.example.iotandroid.ui.RunningTasksScreen
import com.example.iotandroid.ui.Screen
import com.example.iotandroid.ui.TaskViewModel
import com.example.iotandroid.ui.theme.IotandroidTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IotandroidTheme {
                val context = LocalContext.current
                val tokenManager = TokenManager(context)
                val token by tokenManager.token.collectAsState(initial = null)

                if (token == null) {
                    val settingsManager = remember { SettingsManager(context) }
                    val loginViewModel: LoginViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return LoginViewModel(tokenManager, settingsManager) as T
                            }
                        }
                    )
                    LoginScreen(viewModel = loginViewModel)
                } else {
                    val context = LocalContext.current
                    val settingsManager = remember { SettingsManager(context) }
                    
                    val deviceViewModel: DeviceViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return DeviceViewModel(settingsManager) as T
                            }
                        }
                    )
                    
                    val deviceInfoViewModel: DeviceInfoViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return DeviceInfoViewModel(settingsManager) as T
                            }
                        }
                    )
                    
                    val jobViewModel: JobViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return JobViewModel(settingsManager) as T
                            }
                        }
                    )
                    
                    val taskViewModel: TaskViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return TaskViewModel(settingsManager) as T
                            }
                        }
                    )
                    
                    val configViewModel: ConfigViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return ConfigViewModel(settingsManager) as T
                            }
                        }
                    )

                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Devices) }
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            NavDrawerContent(
                                currentScreen = currentScreen,
                                onScreenSelected = { screen ->
                                    currentScreen = screen
                                    scope.launch { drawerState.close() }
                                },
                                onLogout = {
                                    scope.launch {
                                        tokenManager.clearToken()
                                        drawerState.close()
                                    }
                                }
                            )
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = {
                                TopAppBar(
                                    title = { Text(currentScreen.title) },
                                    navigationIcon = {
                                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                )
                            }
                        ) { innerPadding ->
                            // If unauthorized, clear token to show login screen
                            if (deviceViewModel.isUnauthorized.value || 
                                jobViewModel.isUnauthorized.value ||
                                taskViewModel.isUnauthorized.value ||
                                deviceInfoViewModel.isUnauthorized.value) {
                                LaunchedEffect(Unit) {
                                    tokenManager.clearToken()
                                }
                            }

                            Box(modifier = Modifier.padding(innerPadding)) {
                                when (currentScreen) {
                                    Screen.Devices -> {
                                        LaunchedEffect(Unit) {
                                            deviceViewModel.fetchDevices(context)
                                        }
                                        DeviceListScreen(
                                            viewModel = deviceViewModel,
                                            onDeviceClick = { device ->
                                                deviceViewModel.setEditingDevice(device)
                                                currentScreen = Screen.EditDevice
                                            }
                                        )
                                    }
                                    Screen.EditDevice -> {
                                        EditDeviceScreen(
                                            viewModel = deviceViewModel,
                                            onSave = { currentScreen = Screen.Devices },
                                            onCancel = { currentScreen = Screen.Devices }
                                        )
                                    }
                                    Screen.DeviceInfo -> {
                                        DeviceInfoScreen(
                                            viewModel = deviceInfoViewModel,
                                            onDeviceClick = { device ->
                                                deviceViewModel.setEditingDevice(device)
                                                currentScreen = Screen.EditDevice
                                            }
                                        )
                                    }
                                    Screen.Jobs -> {
                                        LaunchedEffect(Unit) {
                                            jobViewModel.fetchJobs(context)
                                        }
                                        JobListScreen(
                                            viewModel = jobViewModel,
                                            onJobClick = { job ->
                                                jobViewModel.setEditingJob(job)
                                                currentScreen = Screen.EditJob
                                            }
                                        )
                                    }
                                    Screen.EditJob -> {
                                        LaunchedEffect(Unit) {
                                            deviceViewModel.fetchDevices(context)
                                            jobViewModel.fetchJobTypes(context)
                                        }
                                        EditJobScreen(
                                            viewModel = jobViewModel,
                                            deviceViewModel = deviceViewModel,
                                            onSave = {
                                                currentScreen = Screen.Jobs
                                            },
                                            onCancel = {
                                                currentScreen = Screen.Jobs
                                            }
                                        )
                                    }
                                    Screen.Tasks -> {
                                        RunningTasksScreen(
                                            viewModel = taskViewModel,
                                            onTaskClick = { jobId ->
                                                jobViewModel.findAndEditJob(context, jobId) {
                                                    currentScreen = Screen.EditJob
                                                }
                                            }
                                        )
                                    }
                                    Screen.Configs -> {
                                        ConfigScreen(viewModel = configViewModel)
                                    }
                                    else -> {
                                        PlaceholderScreen(currentScreen.title)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$title Screen (Coming Soon)", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun DeviceListScreen(
    viewModel: DeviceViewModel,
    onDeviceClick: (Device) -> Unit,
    modifier: Modifier = Modifier
) {
    val devices = viewModel.devices.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value
    val searchQuery = viewModel.searchQuery.value
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        Column {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    viewModel.setSearchQuery(it)
                    viewModel.searchDevices(context, it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search devices...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            if (isLoading && devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null && devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Error: $error",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(devices, key = { it.id }) { device ->
                        DeviceItem(device, onClick = { onDeviceClick(device) })
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceItem(device: Device, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = device.name ?: "Unknown Device", style = MaterialTheme.typography.titleMedium)
            Text(text = "IP: ${device.ip ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "MAC: ${device.mac ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
