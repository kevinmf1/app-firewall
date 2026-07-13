package com.vinz.appfirewall.ui.home

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vinz.appfirewall.data.PrefsManager
import com.vinz.appfirewall.service.BlockerService
import com.vinz.appfirewall.service.BlockerState
import com.vinz.appfirewall.ui.theme.Green500
import com.vinz.appfirewall.ui.theme.Orange500
import com.vinz.appfirewall.ui.theme.Red500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    blockerService: BlockerService?,
    onNavigateToAppPicker: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToBlocklist: () -> Unit,
    onNavigateToDnsLog: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onRequestVpnPermission: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val serviceState by blockerService?.state?.collectAsState()
        ?: remember { mutableStateOf(BlockerState()) }

    val targetPackages = viewModel.prefs.targetPackages
    val targetAppNames = viewModel.prefs.targetAppNames

    // Re-check usage stats permission when returning from Settings
    var hasUsagePermission by remember { mutableStateOf(viewModel.hasUsageStatsPermission()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsagePermission = viewModel.hasUsageStatsPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "App Firewall",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Hero: status + main action ──────────────────────────────
            HeroStatusCard(
                serviceState = serviceState,
                hasTargets = targetPackages.isNotEmpty(),
                onToggle = {
                    if (serviceState.isRunning) {
                        stopBlockerService(context)
                    } else {
                        if (!hasUsagePermission) {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        } else {
                            onRequestVpnPermission()
                        }
                    }
                }
            )

            // ── Permission warning ──────────────────────────────────────
            if (!hasUsagePermission) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Usage Stats permission required",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Needed to detect which app is in the foreground.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FilledTonalButton(onClick = {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }) {
                            Text("Grant Permission")
                        }
                    }
                }
            }

            // ── Blocking targets ────────────────────────────────────────
            BlockingTargetsCard(
                targetPackages = targetPackages,
                targetAppNames = targetAppNames,
                viewModel = viewModel,
                onNavigateToAppPicker = onNavigateToAppPicker
            )

            // ── Grouped navigation ──────────────────────────────────────
            Text(
                text = "Explore",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                NavRow(
                    icon = Icons.Default.Dns,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Domain Blocklists",
                    subtitle = if (serviceState.blockedDomainCount > 0)
                        "${formatCount(serviceState.blockedDomainCount)} domains loaded"
                    else "Configure blocklist URLs",
                    onClick = onNavigateToBlocklist
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
                NavRow(
                    icon = Icons.Default.History,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = "Traffic Log",
                    subtitle = "Blocked & allowed traffic (DNS, IP)",
                    onClick = onNavigateToDnsLog
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
                NavRow(
                    icon = Icons.Default.SwapHoriz,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    title = "Profiles",
                    subtitle = "Save & switch blocking configurations",
                    onClick = onNavigateToProfiles
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────

@Composable
internal fun HeroStatusCard(
    serviceState: BlockerState,
    hasTargets: Boolean,
    onToggle: () -> Unit
) {
    val (statusColor, statusText, statusDetail) = when {
        !serviceState.isRunning -> Triple(
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Inactive",
            "Your traffic is not filtered"
        )
        serviceState.isPaused -> Triple(Orange500, "Paused", "Blocking temporarily suspended")
        serviceState.isBlocking -> Triple(Red500, "Blocking", "Target app in foreground")
        else -> Triple(Green500, "Protected", "Watching for target apps")
    }

    val heroTint by animateColorAsState(
        targetValue = if (serviceState.isRunning) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(500),
        label = "heroTint"
    )

    // Gentle pulse on the status dot while the service is live
    val pulse = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (serviceState.isRunning) 0.35f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(heroTint, heroTint.copy(alpha = 0.55f))
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = statusDetail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (serviceState.lastBlockedAt != null) {
                Spacer(modifier = Modifier.height(2.dp))
                val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault())
                    .format(Date(serviceState.lastBlockedAt!!))
                val label = if (serviceState.isBlocking) {
                    "Blocking since $timeStr"
                } else {
                    "Last blocked at $timeStr"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (hasTargets) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onToggle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = if (serviceState.isRunning) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    }
                ) {
                    Icon(
                        imageVector = if (serviceState.isRunning) Icons.Default.Stop
                        else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (serviceState.isRunning) "Disable Blocker" else "Enable Blocker",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
internal fun NavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun IconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun BlockingTargetsCard(
    targetPackages: Set<String>,
    targetAppNames: Map<String, String>,
    viewModel: HomeViewModel,
    onNavigateToAppPicker: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            var listExpanded by remember { mutableStateOf(false) }
            val chevronRotation by animateFloatAsState(
                targetValue = if (listExpanded) 180f else 0f,
                label = "chevron"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = targetPackages.isNotEmpty()) {
                            listExpanded = !listExpanded
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(icon = Icons.Default.Apps, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Blocking Targets",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        if (targetPackages.isNotEmpty()) {
                            Text(
                                text = "${targetPackages.size} app${if (targetPackages.size > 1) "s" else ""} selected",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "No apps selected yet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (targetPackages.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (listExpanded) "Hide apps" else "Show apps",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.rotate(chevronRotation)
                        )
                    }
                }
                IconButton(onClick = onNavigateToAppPicker) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit apps")
                }
            }

            if (targetPackages.isNotEmpty()) {
                AnimatedVisibility(
                    visible = listExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))

                        var expandedPkg by remember { mutableStateOf<String?>(null) }
                        var showAll by remember { mutableStateOf(false) }

                        // Cap initial render — 400+ rows in a non-lazy Column
                        // trigger an ANR ("isn't responding") on expand.
                        val visiblePackages =
                            if (showAll || targetPackages.size <= INITIAL_TARGET_LIMIT) {
                                targetPackages
                            } else {
                                targetPackages.take(INITIAL_TARGET_LIMIT).toSet()
                            }

                        visiblePackages.forEach { pkg ->
                            TargetAppRow(
                                pkg = pkg,
                                appName = targetAppNames[pkg] ?: pkg,
                                viewModel = viewModel,
                                isExpanded = expandedPkg == pkg,
                                onToggleExpand = {
                                    expandedPkg = if (expandedPkg == pkg) null else pkg
                                }
                            )
                        }

                        if (!showAll && targetPackages.size > INITIAL_TARGET_LIMIT) {
                            TextButton(
                                onClick = { showAll = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Show all ${targetPackages.size} apps")
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onNavigateToAppPicker,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Select Apps to Block")
                }
            }
        }
    }
}

@Composable
private fun TargetAppRow(
    pkg: String,
    appName: String,
    viewModel: HomeViewModel,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val mode = viewModel.getAppMode(pkg)
    val modeLabel = if (mode == PrefsManager.MODE_BLOCK_ALL) "Block All" else "Block Domains"
    val modeColor = if (mode == PrefsManager.MODE_BLOCK_ALL) Red500 else MaterialTheme.colorScheme.primary
    val bgBlocking = viewModel.isBackgroundBlocking(pkg)

    val summaryParts = mutableListOf(modeLabel)
    if (bgBlocking) summaryParts.add("BG Blocked")
    val summaryText = summaryParts.joinToString(" · ")

    val rowChevron by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "rowChevron"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleExpand)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (mode == PrefsManager.MODE_BLOCK_ALL) Icons.Default.Block else Icons.Default.Dns,
                contentDescription = null,
                tint = modeColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rowChevron)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { viewModel.toggleAppMode(pkg) },
                    label = {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = modeColor.copy(alpha = 0.12f),
                        labelColor = modeColor
                    )
                )
                AssistChip(
                    onClick = { viewModel.toggleBackgroundBlocking(pkg) },
                    label = {
                        Text(
                            text = if (bgBlocking) "BG Blocked" else "BG Allowed",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        if (bgBlocking) {
                            Icon(
                                Icons.Default.WifiOff,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (bgBlocking) Orange500.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = if (bgBlocking) Orange500
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

private fun stopBlockerService(context: Context) {
    val intent = Intent(context, BlockerService::class.java).apply {
        action = BlockerService.ACTION_STOP
    }
    context.startService(intent)
}

// ponytail: 20 rows renders instantly; nested LazyColumn would need a layout rewrite.
private const val INITIAL_TARGET_LIMIT = 20

private fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}
