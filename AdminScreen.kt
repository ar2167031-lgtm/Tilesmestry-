package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WarmAmberDark
import com.example.ui.theme.WarmAmberLight
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import kotlin.math.roundToLong

@Composable
fun AdminScreen(
    settings: AppSettingsEntity,
    plans: List<SubscriptionPlanEntity>,
    masons: List<UserEntity>,
    totalBills: Int,
    totalCustomers: Int,
    totalEnquiries: Int,
    lang: AppLang,
    onSaveSettings: (
        appName: String,
        supportPhone: String,
        announcement: String,
        freeLaunchMode: Boolean,
        subscriptionsEnabled: Boolean
    ) -> Unit,
    onToggleMasonActive: (UserEntity) -> Unit,
    onToggleMasonVerified: (UserEntity) -> Unit,
    onUpdatePlan: (SubscriptionPlanEntity) -> Unit,
    onOpenPublicProfile: (String) -> Unit
) {
    var appName by remember(settings.appName) { mutableStateOf(settings.appName) }
    var supportPhone by remember(settings.supportPhone) { mutableStateOf(settings.supportPhone) }
    var announcement by remember(settings.announcement) { mutableStateOf(settings.announcement) }
    var freeLaunchMode by remember(settings.freeLaunchMode) { mutableStateOf(settings.freeLaunchMode) }
    var subscriptionsEnabled by remember(settings.subscriptionsEnabled) { mutableStateOf(settings.subscriptionsEnabled) }
    var editingPlan by remember { mutableStateOf<SubscriptionPlanEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = tr(lang, "🛡️ एडमिन पैनल (Admin Settings)", "🛡️ Admin Panel & Settings"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Platform Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatSummaryCard(
                value = masons.size.toString(),
                label = tr(lang, "कुल मिस्त्री", "Masons"),
                onClick = {},
                testTag = "admin_stat_masons",
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                value = totalBills.toString(),
                label = tr(lang, "कुल बिल", "Total Bills"),
                onClick = {},
                testTag = "admin_stat_bills",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatSummaryCard(
                value = totalCustomers.toString(),
                label = tr(lang, "कुल ग्राहक", "Customers"),
                onClick = {},
                testTag = "admin_stat_customers",
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                value = totalEnquiries.toString(),
                label = tr(lang, "पूछताछ", "Enquiries"),
                onClick = {},
                testTag = "admin_stat_enquiries",
                modifier = Modifier.weight(1f)
            )
        }

        // Global App Settings + Future Optional Subscription Settings
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "⚙️ ऐप सेटिंग्स (Global Settings)", "⚙️ Global App Settings"),
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = appName,
                    onValueChange = { appName = it },
                    label = { Text(tr(lang, "ऐप का नाम", "App Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = supportPhone,
                    onValueChange = { supportPhone = it },
                    label = { Text(tr(lang, "सपोर्ट मोबाइल नंबर", "Support Phone")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = announcement,
                    onValueChange = { announcement = it },
                    label = { Text(tr(lang, "सूचना बैनर (Announcement)", "Announcement Banner")) },
                    placeholder = { Text("सभी मिस्त्री भाइयों के लिए ऐप 100% फ्री है!") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "फ्री लॉन्च मोड (No Payment Prompts)", "Free Launch Mode"),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(lang, "कोई पेमेंट पॉपअप नहीं दिखेगा", "Keeps app 100% free at launch"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = freeLaunchMode,
                        onCheckedChange = { freeLaunchMode = it },
                        modifier = Modifier.testTag("admin_free_launch_switch")
                    )
                }

                HorizontalDivider()

                Text(
                    text = tr(lang, "💳 भविष्य के सब्सक्रिप्शन सेटिंग्स (Default: बंद)", "💳 Future Subscription Settings (Disabled by Default)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(
                        lang,
                        "लॉन्च के समय इसे बंद रखें। भविष्य में बिना ऐप अपडेट किए सब्सक्रिप्शन चालू किया जा सकता है।",
                        "Keep disabled during free launch. Ready for future use without code changes."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(lang, "पेड सब्सक्रिप्शन चालू करें", "Enable Paid Subscriptions"),
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = subscriptionsEnabled,
                        onCheckedChange = { subscriptionsEnabled = it },
                        modifier = Modifier.testTag("admin_subscriptions_switch")
                    )
                }

                Button(
                    onClick = {
                        onSaveSettings(appName, supportPhone, announcement, freeLaunchMode, subscriptionsEnabled)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_save_settings_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "सेटिंग्स सेव करें", "Save Settings"))
                }
            }
        }

        // Prepared Subscription Plans
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "📋 तैयार सब्सक्रिप्शन प्लान", "📋 Prepared Subscription Plans"),
                    style = MaterialTheme.typography.titleMedium
                )
                plans.forEach { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                StatusBadge(
                                    text = if (p.isActive) "Active" else "Standby",
                                    containerColor = if (p.isActive) SuccessGreenBg else WarmAmberLight,
                                    contentColor = if (p.isActive) SuccessGreen else WarmAmberDark
                                )
                            }
                            Text(
                                text = "₹${p.priceInr.roundToLong()} / ${p.durationDays} days • ${p.features}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editingPlan = p }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Plan")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        // Registered Masons
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "👷 रजिस्टर्ड मिस्त्री (${masons.size})", "👷 Registered Masons (${masons.size})"),
                    style = MaterialTheme.typography.titleMedium
                )
                masons.forEach { m ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(m.name, fontWeight = FontWeight.Bold)
                                    if (m.isVerified) {
                                        Spacer(Modifier.width(6.dp))
                                        StatusBadge("✓ Verified", InfoBlueBg, InfoBlue)
                                    }
                                }
                                Text(
                                    text = "📞 ${m.phone} • ${m.city.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(
                                text = if (m.isActive) "Active" else "Suspended",
                                containerColor = if (m.isActive) SuccessGreenBg else DangerRedBg,
                                contentColor = if (m.isActive) SuccessGreen else DangerRed
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onToggleMasonActive(m) },
                                modifier = Modifier.height(42.dp)
                            ) {
                                Text(if (m.isActive) tr(lang, "रोकें", "Suspend") else tr(lang, "चालू करें", "Activate"))
                            }
                            Button(
                                onClick = { onToggleMasonVerified(m) },
                                modifier = Modifier.height(42.dp)
                            ) {
                                Text(if (m.isVerified) "Unverify" else "✓ Verify")
                            }
                            OutlinedButton(
                                onClick = { onOpenPublicProfile(m.slug) },
                                modifier = Modifier.height(42.dp)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(tr(lang, "प्रोफाइल", "Profile"))
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    editingPlan?.let { p ->
        var name by remember(p) { mutableStateOf(p.name) }
        var price by remember(p) { mutableStateOf(p.priceInr.roundToLong().toString()) }
        var days by remember(p) { mutableStateOf(p.durationDays.toString()) }
        var features by remember(p) { mutableStateOf(p.features) }
        var active by remember(p) { mutableStateOf(p.isActive) }

        AlertDialog(
            onDismissRequest = { editingPlan = null },
            title = { Text(tr(lang, "प्लान बदलें", "Edit Subscription Plan")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") })
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (₹)") })
                    OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Duration (Days)") })
                    OutlinedTextField(value = features, onValueChange = { features = it }, label = { Text("Features") })
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active")
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePlan(
                        p.copy(
                            name = name,
                            priceInr = price.toDoubleOrNull() ?: 0.0,
                            durationDays = days.toIntOrNull() ?: 30,
                            features = features,
                            isActive = active
                        )
                    )
                    editingPlan = null
                }) {
                    Text(tr(lang, "सेव करें", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPlan = null }) {
                    Text(tr(lang, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}
