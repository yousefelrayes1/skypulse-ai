package com.skypulse.ai.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skypulse.ai.core.ProviderId
import com.skypulse.ai.core.SkyPulseData
import com.skypulse.ai.core.StepTone
import com.skypulse.ai.services.FloatingOrbService
import kotlin.math.roundToInt

@Composable
fun StudioHeader(state: SkyPulseUiState) {
    Surface(
        color = SkyCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SkyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("⚡ نبض • SkyPulse AI", color = SkyText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("بديل Skydive لأندرويد • محرك هجين + درع أمان", color = SkyMuted, fontSize = 12.sp)
                }
                Surface(color = SkyPrimary, shape = RoundedCornerShape(99.dp)) {
                    Text(
                        "Lvl ${state.stats.level}",
                        color = Color(0xFF062033),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SkyContent, RoundedCornerShape(12.dp))
                    .border(1.dp, SkyBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatPill("XP", "${state.stats.xp}", SkyText)
                StatPill("توكن موفّر", "${state.stats.tokensSaved}", SkySuccess)
                StatPill("وقت موفّر", "${state.stats.minutesSaved} د", SkyAccent)
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = SkyMuted, fontSize = 11.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorTab(state: SkyPulseUiState, vm: SkyPulseViewModel) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Persona Bar
        SectionCard(title = "اختر شخصية نبض (${state.persona.tag})") {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkyPulseData.PERSONAS.forEach { persona ->
                    val selected = persona.id == state.persona.id
                    FilterChip(
                        selected = selected,
                        onClick = { vm.selectPersona(persona) },
                        label = { Text("${persona.emoji} ${persona.title}", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyAccent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Command input & Quick Chips
        SectionCard(title = "أمرك الصوتي أو النصي") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.commandInput,
                    onValueChange = vm::updateCommandInput,
                    placeholder = { Text("مثلاً: شغّل الكشاف أو حوّل 500 جنيه", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { vm.executeCommand(state.commandInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                ) {
                    Text("نفّذ", color = Color(0xFF062033), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SkyPulseData.QUICK_COMMANDS.forEach { cmd ->
                    OutlinedButton(
                        onClick = { vm.executeCommand(cmd) },
                        border = BorderStroke(1.dp, SkyBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(cmd, fontSize = 11.sp, color = SkyText)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { vm.triggerKillSwitch("زر الإيقاف") },
                border = BorderStroke(1.dp, SkyError),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("⛔ إيقاف الطوارئ (Kill Switch)", color = SkyError, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Status Nodes Grid
        SectionCard(title = state.bannerTitle, subtitle = state.bannerSub) {
            val nodes = listOf(
                "whatsapp" to "💬 واتساب",
                "otp" to "📡 رادار OTP",
                "pc" to "💻 جسر PC",
                "focus" to "🎯 تركيز / منبه",
                "torch" to "🔦 الكشاف",
                "shield" to "🛡️ درع الأمان"
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 3
            ) {
                nodes.forEach { (key, label) ->
                    val active = state.activeNode == key
                    Surface(
                        color = if (active) SkyPrimary.copy(alpha = 0.18f) else SkyContent,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) SkyPrimary else SkyBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)) {
                            Text(label, color = if (active) SkyPrimary else SkyText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Step Log
        SectionCard(title = "خط التنفيذ اللحظي", subtitle = state.activeRouteLabel) {
            state.steps.forEach { step ->
                val color = when (step.tone) {
                    StepTone.OK -> SkySuccess
                    StepTone.WARN -> SkyWarning
                    StepTone.ERROR -> SkyError
                    StepTone.INFO -> SkyPrimary
                }
                Surface(
                    color = SkyContent,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(step.title, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(step.detail, color = SkyText, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // Safety Gate Approval Dialog
    state.pendingApproval?.let { pending ->
        AlertDialog(
            onDismissRequest = { vm.resolveApproval(false) },
            title = { Text("🛡️ بوابة اللمسة الأخيرة", color = SkyWarning, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("هل تؤكد تنفيذ: «${pending.command}»؟", color = SkyText)
                    Text(pending.approvalReason, color = SkyMuted, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.resolveApproval(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = SkySuccess)
                ) {
                    Text("موافق، نفّذ ✅", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { vm.resolveApproval(false) },
                    border = BorderStroke(1.dp, SkyError)
                ) {
                    Text("إيقاف ✋", color = SkyError)
                }
            }
        )
    }
}

@Composable
fun ScenariosTab(state: SkyPulseUiState, vm: SkyPulseViewModel) {
    val cats = remember { listOf("الكل") + SkyPulseData.SCENARIOS.map { it.category }.distinct() }
    val filtered = SkyPulseData.SCENARIOS.filter { s ->
        (state.scenarioCategory == "الكل" || s.category == state.scenarioCategory) &&
            (state.scenarioSearch.isBlank() ||
                "${s.title} ${s.description} ${s.category} ${s.command}".contains(state.scenarioSearch, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = state.scenarioSearch,
            onValueChange = vm::updateScenarioSearch,
            placeholder = { Text("ابحث في 18 سيناريو...", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            cats.forEach { cat ->
                FilterChip(
                    selected = cat == state.scenarioCategory,
                    onClick = { vm.updateScenarioCategory(cat) },
                    label = { Text(cat, fontSize = 11.sp) }
                )
            }
        }
        filtered.forEach { sc ->
            SectionCard(title = sc.title, subtitle = "${sc.category} • ${sc.routeLabel}") {
                Text(sc.description, color = SkyMuted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { vm.executeCommand(sc.command) },
                    border = BorderStroke(1.dp, SkyPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("جرّب في المحاكي ←", color = SkyPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun RouterTab(state: SkyPulseUiState, vm: SkyPulseViewModel) {
    val naive = state.dailyCommands * 30 * 0.0076
    val pulse = state.dailyCommands * 30 * 0.00035
    val savingsPct = ((1.0 - pulse / naive) * 100.0).roundToInt()
    var keyDraft by remember(state.selectedProvider) { mutableStateOf(state.apiKeyInput) }
    var ollamaDraft by remember(state.ollamaUrl) { mutableStateOf(state.ollamaUrl) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "حاسبة التوفير (Smart Routing + Skill Cache)") {
            Text("أوامرك اليومية: ${state.dailyCommands} / يوم", color = SkyText, fontSize = 12.sp)
            Slider(
                value = state.dailyCommands.toFloat(),
                onValueChange = { vm.updateDailyCommands(it.roundToInt()) },
                valueRange = 10f..300f
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatPill("التقليدي", "$${"%.2f".format(naive)}/ش", SkyError)
                StatPill("نبض الهجين", "$${"%.2f".format(pulse)}/ش", SkySuccess)
                StatPill("التوفير", "$savingsPct% أقل", SkyAccent)
            }
        }

        SectionCard(title = "اختيار مزود الذكاء (BYO Key — محلي على جهازك فقط)") {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SkyPulseData.AI_PROVIDERS.forEach { pr ->
                    FilterChip(
                        selected = pr.id == state.selectedProvider,
                        onClick = { vm.selectProvider(pr.id) },
                        label = { Text(pr.name, fontSize = 11.sp) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (state.selectedProvider == ProviderId.OLLAMA) {
                OutlinedTextField(
                    value = ollamaDraft,
                    onValueChange = { ollamaDraft = it },
                    label = { Text("رابط Ollama المحلي") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = keyDraft,
                    onValueChange = { keyDraft = it },
                    label = { Text("مفتاح API لـ ${state.selectedProvider.name}") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.saveProviderConfig(keyDraft, ollamaDraft) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("حفظ إعدادات المزوّد")
            }
        }

        SkyPulseData.AI_PROVIDERS.forEach { pr ->
            SectionCard(title = "${pr.name} • ${pr.badge}", subtitle = "${pr.defaultModel} • ${pr.speedLabel} • ${pr.privacyLabel}") {
                Text(pr.note, color = SkyMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SettingsAndShieldTab(state: SkyPulseUiState, vm: SkyPulseViewModel) {
    val context = LocalContext.current
    var urlDraft by remember(state.bridgeUrl) { mutableStateOf(state.bridgeUrl) }
    var tokDraft by remember(state.bridgeToken) { mutableStateOf(state.bridgeToken) }
    var newPkg by remember { mutableStateOf("") }
    var skillTrigger by remember { mutableStateOf("") }
    var skillSummary by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "صلاحيات أندرويد الحقيقية", subtitle = "تُفعَّل يدوياً بواسطة المستخدم") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.weight(1f)
                ) { Text("Accessibility", fontSize = 11.sp) }
                OutlinedButton(
                    onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    modifier = Modifier.weight(1f)
                ) { Text("رادار OTP", fontSize = 11.sp) }
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (Settings.canDrawOverlays(context)) {
                        context.startService(Intent(context, FloatingOrbService::class.java))
                    } else {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تشغيل كرة نبض العائمة (Overlay)")
            }
        }

        SectionCard(title = "جسر الويندوز (PC Bridge)", subtitle = state.bridgeStatus) {
            OutlinedTextField(
                value = urlDraft,
                onValueChange = { urlDraft = it },
                label = { Text("رابط الجسر (LAN / Tailscale)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = tokDraft,
                onValueChange = { tokDraft = it },
                label = { Text("Bearer Token") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.saveAndTestBridge(urlDraft, tokDraft) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("حفظ وفحص الاتصال") }
        }

        SectionCard(title = "مسجّل المهارات (Skill Cache • 0 توكن)") {
            OutlinedTextField(
                value = skillTrigger,
                onValueChange = { skillTrigger = it },
                label = { Text("عبارة التشغيل") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = skillSummary,
                onValueChange = { skillSummary = it },
                label = { Text("وصف الخطوات") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    vm.saveCustomSkill(skillTrigger, skillSummary)
                    skillTrigger = ""; skillSummary = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("حفظ مهارة جديدة") }
            Spacer(Modifier.height(8.dp))
            state.cachedSkills.forEach { sk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .background(SkyContent, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sk.triggerPhrase, color = SkyPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(sk.actionSummary, color = SkyMuted, fontSize = 11.sp)
                    }
                    Text(
                        "حذف",
                        color = SkyError,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable { vm.deleteSkill(sk.id) }
                            .padding(horizontal = 8.dp)
                    )
                }
            }
        }

        SectionCard(title = "درع الخصوصية (حظر قراءة تطبيقات البنوك)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newPkg,
                    onValueChange = { newPkg = it },
                    placeholder = { Text("com.example.bank", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { vm.addBlockedPackage(newPkg); newPkg = "" }) { Text("إضافة") }
            }
            Spacer(Modifier.height(6.dp))
            state.blockedPackages.sorted().forEach { pkg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(pkg, color = SkyText, fontSize = 11.sp)
                    Text("إزالة", color = SkyError, fontSize = 11.sp, modifier = Modifier.clickable { vm.removeBlockedPackage(pkg) })
                }
            }
        }
    }
}

@Composable
fun BadgesTab(state: SkyPulseUiState, vm: SkyPulseViewModel) {
    val badges = vm.getBadges()
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionCard(title = "🎲 ماكينة أفكار الأتمتة اليومية") {
            Text(SkyPulseData.IDEAS[state.ideaIndex], color = SkyText, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = vm::spinIdea, modifier = Modifier.weight(1f)) { Text("فاجئني بفكرة ✨") }
                OutlinedButton(
                    onClick = { vm.executeCommand(SkyPulseData.QUICK_COMMANDS[state.ideaIndex % SkyPulseData.QUICK_COMMANDS.size]) },
                    modifier = Modifier.weight(1f)
                ) { Text("جرّبها") }
            }
        }
        badges.forEach { b ->
            SectionCard(
                title = "${b.emoji} ${b.title} ${if (b.unlocked) "✅" else "🔒"}",
                subtitle = b.description
            ) {}
        }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SkyCard),
        border = BorderStroke(1.dp, SkyBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = SkyText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = SkyMuted, fontSize = 11.sp)
            }
            content()
        }
    }
}
