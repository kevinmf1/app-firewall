package com.vinz.appfirewall.ui.home

// This file is intentionally kept free of any reference to BlockerService.
// Preview's ClassLoader can't resolve android.net.VpnService (BlockerService's
// superclass), so any file that mentions BlockerService fails to render its
// previews. Sub-composables live in HomeScreen.kt with `internal` visibility
// and are invoked from here.

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vinz.appfirewall.service.BlockerState
import com.vinz.appfirewall.ui.theme.AppTrafficBlockerTheme

@Preview(name = "Hero — Protected", showBackground = true)
@Composable
private fun HeroProtectedPreview() {
    AppTrafficBlockerTheme {
        HeroStatusCard(
            serviceState = BlockerState(
                isRunning = true,
                isBlocking = false,
                targetPackages = setOf("com.instagram.android"),
                lastBlockedAt = System.currentTimeMillis() - 60_000
            ),
            hasTargets = true,
            onToggle = {}
        )
    }
}

@Preview(name = "Hero — Blocking", showBackground = true)
@Composable
private fun HeroBlockingPreview() {
    AppTrafficBlockerTheme {
        HeroStatusCard(
            serviceState = BlockerState(isRunning = true, isBlocking = true),
            hasTargets = true,
            onToggle = {}
        )
    }
}

@Preview(name = "Hero — Inactive", showBackground = true)
@Composable
private fun HeroInactivePreview() {
    AppTrafficBlockerTheme {
        HeroStatusCard(
            serviceState = BlockerState(),
            hasTargets = false,
            onToggle = {}
        )
    }
}

@Preview(name = "Nav rows", showBackground = true)
@Composable
private fun NavRowsPreview() {
    AppTrafficBlockerTheme {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            NavRow(
                icon = Icons.Default.Dns,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Domain Blocklists",
                subtitle = "12.4K domains loaded",
                onClick = {}
            )
            HorizontalDivider(modifier = Modifier.padding(start = 68.dp))
            NavRow(
                icon = Icons.Default.History,
                iconTint = MaterialTheme.colorScheme.secondary,
                title = "Traffic Log",
                subtitle = "Blocked & allowed traffic",
                onClick = {}
            )
        }
    }
}
