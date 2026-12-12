package com.caffeineaura

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.caffeineaura.data.AppStore
import com.caffeineaura.ui.AuraBackground
import com.caffeineaura.ui.AuraButton
import com.caffeineaura.ui.HistoryScreen
import com.caffeineaura.ui.LogSheet
import com.caffeineaura.ui.ProfileScreen
import com.caffeineaura.ui.TodayScreen
import com.caffeineaura.ui.theme.Aura
import com.caffeineaura.ui.theme.AuraTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        val store = AppStore(applicationContext)
        setContent {
            AuraTheme { App(store) }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Filled.Home),
    HISTORY("History", Icons.Filled.DateRange),
    PROFILE("Profile", Icons.Filled.Person),
}

@Composable
private fun App(store: AppStore) {
    AuraBackground {
        val profile = store.profile
        if (profile == null) {
            Box(Modifier.systemBarsPadding()) { ProfileScreen(store, onboarding = true) }
        } else {
            var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
            var showLog by remember { mutableStateOf(false) }
            var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(30_000)
                    now = System.currentTimeMillis()
                }
            }

            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    NavigationBar(containerColor = Aura.Surface.copy(alpha = 0.88f)) {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = tab == t,
                                onClick = { tab = t },
                                icon = { Icon(t.icon, contentDescription = null) },
                                label = { Text(t.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Aura.Text,
                                    selectedTextColor = Aura.Text,
                                    indicatorColor = Aura.Violet.copy(alpha = 0.35f),
                                    unselectedIconColor = Aura.Muted,
                                    unselectedTextColor = Aura.Muted,
                                ),
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (tab != Tab.PROFILE) {
                        AuraButton("Log drink", icon = Icons.Filled.Add) { showLog = true }
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (tab) {
                        Tab.TODAY -> TodayScreen(store, profile, now)
                        Tab.HISTORY -> HistoryScreen(store, profile, now)
                        Tab.PROFILE -> ProfileScreen(store, onboarding = false)
                    }
                }
            }

            if (showLog) {
                LogSheet(
                    onDismiss = { showLog = false },
                    onLog = { e ->
                        store.add(e)
                        now = System.currentTimeMillis()
                        showLog = false
                    },
                )
            }
        }
    }
}
