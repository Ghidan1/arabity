package com.ahmed.arabity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.ahmed.arabity.ui.AppDialogs
import com.ahmed.arabity.ui.ArabityTheme
import com.ahmed.arabity.ui.HistoryScreen
import com.ahmed.arabity.ui.HomeScreen
import com.ahmed.arabity.ui.LocalPalette
import com.ahmed.arabity.ui.MaintenanceScreen
import com.ahmed.arabity.ui.ProfileScreen

class MainActivity : ComponentActivity() {
    private lateinit var vm: ArabityViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vm = ViewModelProvider(this)[ArabityViewModel::class.java]
        setContent {
            ArabityTheme {
                // Force RTL for the Arabic UI regardless of system language.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = LocalPalette.current.background,
                    ) {
                        if (vm.profile == null) {
                            ProfileScreen(vm = vm, isSetup = true)
                        } else {
                            MainScaffold(vm)
                        }
                        AppDialogs(vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun MainScaffold(vm: ArabityViewModel) {
    val palette = LocalPalette.current
    Scaffold(
        containerColor = palette.background,
        bottomBar = {
            if (vm.screen != Screen.PROFILE) {
                NavigationBar(containerColor = palette.surface) {
                    val items = listOf(
                        Triple(Screen.HOME, "الرئيسية", Icons.Filled.Home),
                        Triple(Screen.HISTORY, "السجل", Icons.Filled.ReceiptLong),
                        Triple(Screen.MAINTENANCE, "الصيانة", Icons.Filled.Build),
                    )
                    for ((s, label, icon) in items) {
                        NavigationBarItem(
                            selected = vm.screen == s,
                            onClick = { vm.screen = s },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.amber,
                                selectedTextColor = palette.amber,
                                unselectedIconColor = palette.muted,
                                unselectedTextColor = palette.muted,
                                indicatorColor = palette.amber.copy(alpha = 0.15f),
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = vm.screen,
            transitionSpec = {
                (fadeIn() + slideInHorizontally(initialOffsetX = { it / 4 })) togetherWith
                    (fadeOut() + slideOutHorizontally(targetOffsetX = { -it / 4 }))
            },
            label = "screen",
            modifier = Modifier.padding(padding),
        ) { screen ->
            when (screen) {
                Screen.HOME -> HomeScreen(vm)
                Screen.HISTORY -> HistoryScreen(vm)
                Screen.MAINTENANCE -> MaintenanceScreen(vm)
                Screen.PROFILE -> ProfileScreen(vm = vm, isSetup = false)
            }
        }
    }
}
