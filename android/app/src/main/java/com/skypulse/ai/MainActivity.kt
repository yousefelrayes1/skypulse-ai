package com.skypulse.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skypulse.ai.core.ShakeKillSwitch
import com.skypulse.ai.ui.BadgesTab
import com.skypulse.ai.ui.RouterTab
import com.skypulse.ai.ui.ScenariosTab
import com.skypulse.ai.ui.SettingsAndShieldTab
import com.skypulse.ai.ui.SimulatorTab
import com.skypulse.ai.ui.SkyBg
import com.skypulse.ai.ui.SkyPrimary
import com.skypulse.ai.ui.SkyPulseTheme
import com.skypulse.ai.ui.SkyPulseViewModel
import com.skypulse.ai.ui.StudioHeader

class MainActivity : ComponentActivity() {

    private val vm: SkyPulseViewModel by viewModels()
    private lateinit var shakeKillSwitch: ShakeKillSwitch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shakeKillSwitch = ShakeKillSwitch(this) {
            runOnUiThread { vm.triggerKillSwitch("هزّة الطوارئ") }
        }

        setContent {
            SkyPulseTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val state by vm.uiState.collectAsState()
                    val tabs = listOf(
                        "⚡ المحاكي",
                        "🚀 18 سيناريو",
                        "🧠 الراوتر",
                        "🛡️ الإعدادات والجسر",
                        "🏆 الأوسمة"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SkyBg)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioHeader(state)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tabs.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = state.selectedTab == idx,
                                    onClick = { vm.selectTab(idx) },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SkyPrimary,
                                        selectedLabelColor = Color(0xFF062033)
                                    )
                                )
                            }
                        }

                        when (state.selectedTab) {
                            0 -> SimulatorTab(state, vm)
                            1 -> ScenariosTab(state, vm)
                            2 -> RouterTab(state, vm)
                            3 -> SettingsAndShieldTab(state, vm)
                            4 -> BadgesTab(state, vm)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        shakeKillSwitch.start()
    }

    override fun onPause() {
        shakeKillSwitch.stop()
        super.onPause()
    }
}
