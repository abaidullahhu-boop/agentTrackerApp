package com.st.callcollector.ui.dashboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.widget.Toast


import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CallMade
import androidx.compose.material.icons.outlined.CallMissed
import androidx.compose.material.icons.outlined.CallReceived
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.st.callcollector.CallDatabase
import com.st.callcollector.CallMonitorService
import com.st.callcollector.CallEntity
import com.st.callcollector.CrmConfig
import com.st.callcollector.LoginActivity
import com.st.callcollector.SessionUserId
import com.st.callcollector.SyncStatus
import com.st.callcollector.ui.theme.DashboardEmeraldAccent
import com.st.callcollector.ui.theme.DashboardError
import com.st.callcollector.ui.theme.DashboardOutline
import com.st.callcollector.ui.theme.DashboardOnPrimaryContainer
import com.st.callcollector.ui.theme.DashboardPrimaryContainer
import com.st.callcollector.ui.theme.DashboardPrimary
import com.st.callcollector.ui.theme.DashboardSecondary
import com.st.callcollector.ui.theme.DashboardSurface
import com.st.callcollector.ui.theme.DashboardSurfaceVariant
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.Instant
import java.time.ZoneId
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import androidx.compose.runtime.rememberCoroutineScope
import com.st.callcollector.CallDetectionService
import kotlinx.coroutines.launch

private const val AGENT_PORTRAIT_URL =
    "https://lh3.googleusercontent.com/aida-public/AB6AXuBYh6kuEY41KKib2gIrp8e1d9MM2f-uhN6nSr09MSNOI2gCyaep2CoCdHhDYvRXhAS14r0v20CO1iTkmH7LBArsp31-ptJX8s87dMknTJETl0MafGaM4sAxftuQTflrbhzFHLOBuSciQQdIzmd1M8kEI0GUK50ks5ahbX_QDRvr_8rYWic_U5Kk4sYzQIaN__Vi9TdewVBfYV6AWaP00AqnsQCOp1QnL1JXm68y_16FAT3WZ2GNKn9wOWI1T4MWerg4zkRb6LRQ4J0"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(
    permissionsGranted: Boolean,
    onRequestPermissions: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember {
        context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
    }
    val agentName = prefs.getString("userName", "Agent").orEmpty().ifEmpty { "Marcus Thorne" }

    var tab by remember { mutableIntStateOf(0) }

    val sessionStarted = remember { System.currentTimeMillis() }
    var elapsedSec by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1000)
            elapsedSec = (System.currentTimeMillis() - sessionStarted) / 1000L
        }
    }

    var totalCalls by remember { mutableIntStateOf(0) }
    var recentCalls by remember { mutableStateOf<List<CallEntity>>(emptyList()) }
    var pendingCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (isActive) {
            runCatching {
                val (total, pending, rows) = withContext(Dispatchers.IO) {
                    val db = CallDatabase(context)
                    val currentUserId = SessionUserId.resolve(context)
                    Triple(
                        db.getTotalCount(currentUserId),
                        db.getPendingCount(currentUserId),
                        db.getRecentCalls(currentUserId, 80)
                    )
                }
                totalCalls = total
                pendingCount = pending
                recentCalls = rows
            }
            delay(5000)
        }
    }

    val networkHint = connectivityLabel(context)
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(shadowElevation = 1.dp, color = DashboardSurface) {
                TopAppBar(
                    modifier = Modifier.statusBarsPadding(),
                    navigationIcon = {
                        IconButton(onClick = { }) {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = "Menu",
                                tint = DashboardEmeraldAccent,
                            )
                        }
                    },
                    title = {
                        Text(
                            "Call Collector",
                            fontWeight = FontWeight.ExtraBold,
                            color = DashboardEmeraldAccent,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    },
                    actions = {
                        IconButton(onClick = { }) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Account",
                                tint = DashboardOutline.copy(alpha = 0.7f),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = DashboardSurface),
                )
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding(),
                tonalElevation = 0.dp,
                containerColor = DashboardSurface.copy(alpha = 0.95f),
            ) {
                val emerald = DashboardEmeraldAccent
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = {
                        Icon(
                            Icons.Filled.Dashboard,
                            contentDescription = null,
                            tint = if (tab == 0) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    label = {
                        Text(
                            "DASHBOARD",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (tab == 0) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = emerald.copy(alpha = 0f),
                    ),
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = {
                        Icon(
                            Icons.Filled.Call,
                            contentDescription = null,
                            tint = if (tab == 1) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    label = {
                        Text(
                            "CALLS",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (tab == 1) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = emerald.copy(alpha = 0f),
                    ),
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = null,
                            tint = if (tab == 2) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    label = {
                        Text(
                            "SETTINGS",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (tab == 2) emerald else DashboardOutline.copy(alpha = 0.65f),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = emerald.copy(alpha = 0f),
                    ),
                )
            }
        },
    ) { innerPadding ->
        when (tab) {
            0 -> Column(
                Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                if (!permissionsGranted) {
                    Card(
                        modifier = Modifier.padding(top = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Permissions needed to capture calls.",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = onRequestPermissions) {
                                Text("Grant permissions")
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                AgentStatusRow(agentName)

                ActiveListeningCard(
                    listening = permissionsGranted,
                    elapsedLabel = formatElapsed(elapsedSec),
                    callsCaptured = totalCalls.toString(),
                )

                SyncAndNetworkGrid(
                    pendingCount = pendingCount,
                    pendingLabelPretty = pendingLabelPretty(pendingCount),
                    connectionLabel = networkHint,
                    iconForNetwork = connectionIcon(networkHint),
                )

                CaptureHistorySection(
                    historyItems = recentCalls.take(12),
                    timeFmt = timeFmt,
                    onViewAll = { tab = 1 },
                )

                Spacer(Modifier.navigationBarsPadding())
                Spacer(Modifier.height(24.dp))
            }

            1 -> {
                var callFilter by remember { mutableIntStateOf(0) } // 0=All,1=Incoming,2=Outgoing,3=Missed

                val filteredCalls = remember(recentCalls, callFilter) {
                    when (callFilter) {
                        1 -> recentCalls.filter { it.type.equals("INCOMING", ignoreCase = true) }
                        2 -> recentCalls.filter { it.type.equals("OUTGOING", ignoreCase = true) }
                        3 -> recentCalls.filter { it.type.equals("MISSED", ignoreCase = true) }
                        else -> recentCalls
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxSize(),
                    ) {
                        Text(
                            "Calls",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                        )
                        Text(
                            "Review and sync your communication history.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = DashboardOutline.copy(alpha = 0.88f),
                            modifier = Modifier.padding(bottom = 16.dp),
                        )

                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilterPill(label = "All", selected = callFilter == 0, onClick = { callFilter = 0 })
                            FilterPill(
                                label = "Incoming",
                                selected = callFilter == 1,
                                onClick = { callFilter = 1 },
                            )
                            FilterPill(
                                label = "Outgoing",
                                selected = callFilter == 2,
                                onClick = { callFilter = 2 },
                            )
                            FilterPill(
                                label = "Missed",
                                selected = callFilter == 3,
                                onClick = { callFilter = 3 },
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            if (filteredCalls.isEmpty()) {
                                item {
                                    Text(
                                        "No calls to display.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DashboardOutline.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                                    )
                                }
                            } else {
                                lazyItems(filteredCalls, key = { it.id }) { call ->
                                    CallListCard(
                                        call = call,
                                        timeFmt = timeFmt,
                                        onStatusIconClick = {
                                            if (call.syncStatus != SyncStatus.SYNCED) {
                                                scope.launch(Dispatchers.IO) {
                                                    runCatching {
                                                        CallDetectionService(context.applicationContext).syncNowWithResult()
                                                    }.onFailure { t ->
                                                        Log.e("CallCollector", "Retry tap sync failed", t)
                                                    }.onSuccess { summary ->
                                                        withContext(Dispatchers.Main) {
                                                            val message = when {
                                                                summary.skippedMissingCredentials ->
                                                                    "Sync skipped: please login again."
                                                                summary.totalPending == 0 ->
                                                                    "No pending call logs to sync."
                                                                summary.syncedCount > 0 && summary.failedCount == 0 ->
                                                                    "Synced ${summary.syncedCount} call log(s)."
                                                                summary.syncedCount > 0 ->
                                                                    "Synced ${summary.syncedCount}, failed ${summary.failedCount}."
                                                                else ->
                                                                    "Sync failed. Please retry."
                                                            }
                                                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            }

                            item { Spacer(Modifier.navigationBarsPadding()) }
                            item { Spacer(Modifier.height(80.dp)) }
                        }
                    }

                    FloatingActionButton(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                runCatching {
                                    CallDetectionService(context.applicationContext).syncNowWithResult()
                                }.onSuccess { summary ->
                                    withContext(Dispatchers.Main) {
                                        val message = when {
                                            summary.skippedMissingCredentials ->
                                                "Sync skipped: please login again."
                                            summary.totalPending == 0 ->
                                                "No pending call logs to sync."
                                            summary.syncedCount > 0 && summary.failedCount == 0 ->
                                                "Synced ${summary.syncedCount} call log(s)."
                                            summary.syncedCount > 0 ->
                                                "Synced ${summary.syncedCount}, failed ${summary.failedCount}."
                                            else ->
                                                "Sync failed. Please retry."
                                        }
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp, bottom = 16.dp),
                        containerColor = DashboardPrimaryContainer,
                        contentColor = DashboardOnPrimaryContainer,
                    ) {
                        Icon(Icons.Outlined.Sync, contentDescription = "Sync now")
                    }
                }
            }

            else -> SettingsTabContent(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                permissionsGranted = permissionsGranted,
                onRequestPermissions = onRequestPermissions,
            )
        }
    }
}

@Composable
private fun SettingsTabContent(
    modifier: Modifier = Modifier,
    permissionsGranted: Boolean,
    onRequestPermissions: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var trackingEnabled by remember { mutableStateOf(true) }
    var showCrmDialog by remember { mutableStateOf(false) }
    var crmUrlInput by remember { mutableStateOf(CrmConfig.getBaseUrl(context).orEmpty()) }

    if (showCrmDialog) {
        AlertDialog(
            onDismissRequest = { showCrmDialog = false },
            title = { Text("Change CRM URL") },
            text = {
                OutlinedTextField(
                    value = crmUrlInput,
                    onValueChange = { crmUrlInput = it },
                    label = { Text("CRM Base URL") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val savedUrl = CrmConfig.saveBaseUrl(context, crmUrlInput)
                        if (savedUrl == null) {
                            Toast.makeText(context, "Please enter a valid CRM URL", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        context.stopService(Intent(context, CallMonitorService::class.java))
                        context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
                            .edit()
                            .remove("token")
                            .remove("userId")
                            .remove("userName")
                            .remove("userEmail")
                            .apply()
                        showCrmDialog = false
                        val loginIntent = Intent(context, LoginActivity::class.java).apply {
                            putExtra(LoginActivity.EXTRA_FORCE_CRM_SETUP, true)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        context.startActivity(loginIntent)
                        activity?.finish()
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCrmDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Spacer(Modifier.height(10.dp))

        Text(
            "Settings",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            "Manage tracking, permissions, and account configuration.",
            style = MaterialTheme.typography.bodyLarge,
            color = DashboardOutline.copy(alpha = 0.88f),
            modifier = Modifier.padding(bottom = 14.dp),
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DashboardSurface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Tracking Status", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Enable automatic call logging to CRM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DashboardOutline.copy(alpha = 0.85f),
                    )
                }
                Switch(
                    checked = trackingEnabled,
                    onCheckedChange = { trackingEnabled = it },
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        PermissionCard(
            title = "Call Logs",
            description = "Required to read call history and timestamps.",
            granted = permissionsGranted,
        )
        Spacer(Modifier.height(10.dp))
        PermissionCard(
            title = "Phone State",
            description = "Detect active calls and contact details in real-time.",
            granted = permissionsGranted,
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onRequestPermissions,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DashboardPrimaryContainer,
                contentColor = DashboardOnPrimaryContainer,
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Re-check Permissions")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                crmUrlInput = CrmConfig.getBaseUrl(context).orEmpty()
                showCrmDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Change CRM URL")
        }

        Spacer(Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DashboardSurface),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        ) {
            Column {
                Text(
                    "Account",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp),
                )
                SettingsRow("Personal Information")
                SettingsRow("Notification Preferences")
                SettingsRow("Data & Privacy")
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = DashboardOutline.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Your device is currently optimized for call collection and processing.",
                style = MaterialTheme.typography.bodyMedium,
                color = DashboardOutline.copy(alpha = 0.8f),
            )
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = {
                context.stopService(Intent(context, CallMonitorService::class.java))
                context.getSharedPreferences("callcollector", Context.MODE_PRIVATE)
                    .edit()
                    .remove("token")
                    .remove("userId")
                    .remove("userName")
                    .remove("userEmail")
                    .apply()
                val loginIntent = Intent(context, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(loginIntent)
                activity?.finish()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DashboardError.copy(alpha = 0.18f),
                contentColor = DashboardError,
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Logout", fontWeight = FontWeight.SemiBold)
        }

        Text(
            "Version 2.4.0 (Build 108)",
            style = MaterialTheme.typography.labelMedium,
            color = DashboardOutline.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 10.dp, bottom = 24.dp),
        )
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DashboardSurface),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (granted) DashboardPrimaryContainer.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        if (granted) "Granted" else "Missing",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (granted) DashboardPrimary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = DashboardOutline.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun SettingsRow(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = DashboardOutline.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(percent = 50),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) DashboardPrimaryContainer else DashboardSurfaceVariant,
            contentColor = if (selected) DashboardOnPrimaryContainer else DashboardOutline.copy(alpha = 0.9f),
        ),
        elevation = null,
        modifier = Modifier
            .height(38.dp)
            .border(
                width = 1.dp,
                color = if (selected) DashboardPrimaryContainer.copy(alpha = 0f) else DashboardOutline.copy(alpha = 0.22f),
                shape = RoundedCornerShape(percent = 50),
            ),
    ) {
        Text(
            label.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CallListCard(
    call: CallEntity,
    timeFmt: SimpleDateFormat,
    onStatusIconClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dayLabel = relativeDayLabel(call.timestamp)
    val timeLabel = timeFmt.format(Date(call.timestamp))
    val typeUpper = call.type.uppercase(Locale.getDefault())

    val typeIcon: ImageVector
    val typeCircleBg: androidx.compose.ui.graphics.Color
    val typeTint: androidx.compose.ui.graphics.Color
    val typeText: String

    when (typeUpper) {
        "INCOMING" -> {
            typeIcon = Icons.Outlined.CallReceived
            typeCircleBg = DashboardPrimaryContainer.copy(alpha = 0.25f)
            typeTint = DashboardPrimary
            typeText = "Incoming"
        }
        "OUTGOING" -> {
            typeIcon = Icons.Outlined.CallMade
            typeCircleBg = DashboardSecondary.copy(alpha = 0.18f)
            typeTint = DashboardSecondary
            typeText = "Outgoing"
        }
        "MISSED" -> {
            typeIcon = Icons.Outlined.CallMissed
            typeCircleBg = DashboardError.copy(alpha = 0.18f)
            typeTint = DashboardError
            typeText = "Missed"
        }
        else -> {
            typeIcon = Icons.Outlined.CallReceived
            typeCircleBg = DashboardSurfaceVariant.copy(alpha = 0.45f)
            typeTint = DashboardOutline
            typeText = "Call"
        }
    }

    val badgeBg: androidx.compose.ui.graphics.Color
    val badgeFg: androidx.compose.ui.graphics.Color
    val badgeText: String

    when (call.syncStatus) {
        SyncStatus.SYNCED -> {
            badgeBg = DashboardPrimaryContainer.copy(alpha = 0.12f)
            badgeFg = DashboardPrimaryContainer
            badgeText = "Synced"
        }
        SyncStatus.PENDING -> {
            badgeBg = DashboardSecondary.copy(alpha = 0.12f)
            badgeFg = DashboardSecondary
            badgeText = "Pending"
        }
        SyncStatus.FAILED -> {
            badgeBg = DashboardError.copy(alpha = 0.12f)
            badgeFg = DashboardError
            badgeText = "Failed"
        }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DashboardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = typeCircleBg,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                tint = typeTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.padding(top = 2.dp)) {
                        Text(
                            truncateLabel(call.number),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "$dayLabel, $timeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = DashboardOutline.copy(alpha = 0.85f),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                ) {
                    Text(
                        badgeText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = DashboardOutline.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            formatDuration(call.duration),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DashboardOutline.copy(alpha = 0.9f),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            typeText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                val rightIcon = when (call.syncStatus) {
                    SyncStatus.SYNCED -> Icons.Outlined.ChevronRight
                    SyncStatus.PENDING -> Icons.Outlined.Sync
                    SyncStatus.FAILED -> Icons.Outlined.ErrorOutline
                }
                val rightTint = when (call.syncStatus) {
                    SyncStatus.SYNCED -> DashboardOutline.copy(alpha = 0.6f)
                    SyncStatus.PENDING -> MaterialTheme.colorScheme.primary
                    SyncStatus.FAILED -> DashboardError
                }
                IconButton(onClick = onStatusIconClick) {
                    Icon(
                        imageVector = rightIcon,
                        contentDescription = null,
                        tint = rightTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

private fun relativeDayLabel(timestamp: Long): String {
    val zone = ZoneId.systemDefault()
    val callDate: LocalDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
    val today: LocalDate = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(zone).toLocalDate()
    val diffDays = ChronoUnit.DAYS.between(callDate, today).toInt()
    return when (diffDays) {
        0 -> "Today"
        1 -> "Yesterday"
        else -> callDate.format(DateTimeFormatter.ofPattern("MMM d"))
    }
}

@Composable
private fun AgentStatusRow(agentName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubcomposeAsyncImage(
                model = AGENT_PORTRAIT_URL,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(DashboardPrimaryContainer.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                },
                error = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(DashboardPrimaryContainer.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            agentName.take(1).uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                success = { SubcomposeAsyncImageContent() },
            )
            Spacer(modifier = Modifier.size(16.dp))
            Column {
                Text(
                    "AGENT",
                    style = MaterialTheme.typography.labelMedium,
                    color = DashboardOutline.copy(alpha = 0.95f),
                )
                Text(
                    agentName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(
                    1.dp,
                    DashboardPrimaryContainer.copy(alpha = 0.35f),
                    RoundedCornerShape(percent = 50),
                )
                .background(DashboardPrimaryContainer.copy(alpha = 0.1f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Box(
                Modifier
                    .padding(end = 6.dp)
                    .size(8.dp)
                    .background(DashboardPrimaryContainer, CircleShape),
            )
            Text(
                "Tracking: Online",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ActiveListeningCard(listening: Boolean, elapsedLabel: String, callsCaptured: String) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scalePulse",
    )
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = DashboardSurface),
    ) {
        Box(Modifier.padding(22.dp)) {
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DashboardPrimaryContainer.copy(alpha = 0.12f),
                        ) {
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = DashboardPrimaryContainer,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(28.dp),
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.Sensors,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "LIVE SYSTEM",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    if (listening) "Agent is active" else "Agent paused — missing permissions",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Listening for incoming professional calls and synthesizing data points in real-time.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = DashboardOutline,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Active Session", style = MaterialTheme.typography.labelMedium, color = DashboardOutline)
                        Text(elapsedLabel, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Calls Captured", style = MaterialTheme.typography.labelMedium, color = DashboardOutline)
                        Text(callsCaptured, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncAndNetworkGrid(
    pendingCount: Int,
    pendingLabelPretty: String,
    connectionLabel: String,
    iconForNetwork: ImageVector,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = DashboardSurface),
                elevation = CardDefaults.cardElevation(4.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.Sync,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Text(
                            if (pendingCount == 0) "Sync Status: Healthy" else "Pending: ${pendingCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DashboardPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Database Sync", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        pendingLabelPretty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DashboardOutline,
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = DashboardSurface),
                elevation = CardDefaults.cardElevation(4.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                iconForNetwork,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Connection", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        connectionLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DashboardOutline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CaptureHistorySection(
    historyItems: List<CallEntity>,
    timeFmt: SimpleDateFormat,
    onViewAll: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DashboardSurface),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Capture History",
                    style = MaterialTheme.typography.headlineMedium,
                )
                TextButton(onClick = onViewAll) {
                    Text("View All", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            historyItems.take(4).forEachIndexed { idx, call ->
                if (idx > 0) Spacer(Modifier.height(14.dp))
                CallHistoryRow(entity = call, timeFmt = timeFmt)
                if (idx < minOf(historyItems.size - 1, 3)) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    )
                }
            }
            if (historyItems.isEmpty()) {
                Text(
                    "No calls captured yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DashboardOutline,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun CallHistoryRow(entity: CallEntity, timeFmt: SimpleDateFormat) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        val inbound = entity.type.lowercase(Locale.getDefault()).contains("incoming") ||
            entity.type == "INCOMING"
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (inbound) Icons.Outlined.CallReceived else Icons.Outlined.CallMade,
                    contentDescription = null,
                    tint = DashboardOutline.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.padding(horizontal = 12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "${typeLabel(entity)} · ${truncateLabel(entity.number)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            val durMin = entity.duration.takeIf { it > 0 }
                ?.let { ((it + 59) / 60).toInt() }
                ?: 1
            Text(
                "$durMin min duration • ${statusLabel(entity.syncStatus)}",
                style = MaterialTheme.typography.bodyMedium,
                color = DashboardOutline,
            )
        }
        Text(
            timeFmt.format(Date(entity.timestamp)),
            style = MaterialTheme.typography.labelMedium,
            color = DashboardOutline.copy(alpha = 0.95f),
        )
    }
}

private fun typeLabel(call: CallEntity): String =
    when {
        call.type.contains("incoming", ignoreCase = true) -> "Inbound"
        call.type.contains("outgoing", ignoreCase = true) -> "Outbound"
        call.type.contains("missed", ignoreCase = true) -> "Missed"
        else -> "Call"
    }

private fun truncateLabel(number: String): String =
    if (number.length > 28) "${number.take(14)}…" else number.ifEmpty { "Unknown" }

private fun formatElapsed(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun connectionIcon(label: String): ImageVector = when {
    label.contains("Wi", ignoreCase = true) -> Icons.Outlined.Wifi
    else -> Icons.Outlined.SignalCellularAlt
}

@Suppress("DEPRECATION")
private fun connectivityLabel(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return "No connection"
    val caps = cm.getNetworkCapabilities(network) ?: return "Unknown connection"
    val kbps = caps.linkDownstreamBandwidthKbps
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Stable Wi‑Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
            if (kbps >= 15_000) "Stable 5G network" else "Stable mobile network"
        }
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Connected"
    }
}

private fun pendingLabelPretty(pending: Int): String =
    when {
        pending == 0 -> "All records synced recently"
        pending == 1 -> "Last sync pending: 1 call"
        else -> "$pending calls pending sync"
    }

private fun statusLabel(sync: SyncStatus): String = when (sync) {
    SyncStatus.PENDING -> "Syncing..."
    SyncStatus.SYNCED -> "Processed"
    SyncStatus.FAILED -> "Sync failed"
}