package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PublicMasonInfo
import com.example.data.local.UserEntity
import com.example.ui.theme.CraftTeal
import com.example.ui.theme.CraftTealLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueBg
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaLight
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberLight
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.DashboardStats
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import com.example.util.PublicSiteHtmlExporter
import kotlin.math.roundToLong

@Composable
fun HomeDashboardScreen(
    user: UserEntity,
    stats: DashboardStats,
    settings: AppSettingsEntity,
    gallery: List<GalleryPhotoEntity>,
    lang: AppLang,
    onNavigateTab: (String) -> Unit,
    onOpenPublicPreview: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val publicUrl = "https://tilemistri.app/m/${user.slug}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (settings.announcement.isNotBlank()) {
            Surface(
                color = WarmAmberLight,
                contentColor = Color(0xFF78350F),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "Announcement")
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = settings.announcement,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Mason Welcome Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MasonAvatar(
                    photoPath = user.photoPath,
                    contentDescription = user.name,
                    size = 68.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "नमस्ते,", "Welcome,"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (user.isVerified) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Verified Mason",
                                tint = InfoBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "📞 ${user.phone}" + if (user.city.isNotBlank()) "  •  📍 ${user.city}" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Public Customer Website Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr(lang, "आपकी पब्लिक ग्राहक वेबसाइट", "Your Public Customer Website"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = publicUrl,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(
                        lang,
                        "ग्राहक केवल आपके काम के फोटो और संपर्क नंबर देख सकेंगे — आपके रेट और बिल पूरी तरह सुरक्षित रहते हैं।",
                        "Customers see only your work photos & contact details — rates and bills stay 100% private."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenPublicPreview(user.slug) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("preview_public_site_btn")
                    ) {
                        Text(tr(lang, "वेबसाइट देखें", "Open Site"), maxLines = 1)
                    }
                    Button(
                        onClick = {
                            val publicInfo = PublicMasonInfo(
                                id = user.id,
                                slug = user.slug,
                                name = user.name,
                                phone = user.phone,
                                whatsapp = user.whatsapp,
                                city = user.city,
                                experienceYears = user.experienceYears,
                                bio = user.bio,
                                photoPath = user.photoPath,
                                isVerified = user.isVerified
                            )
                            PublicSiteHtmlExporter.exportAndSharePublicHtml(
                                context = context,
                                mason = publicInfo,
                                publicPhotos = gallery.filter { it.isPublic }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_public_html_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr(lang, "वेब पेज भेजें", "Share Page"), maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val msg = "नमस्ते! मेरे टाइल व ग्रेनाइट काम के फोटो और संपर्क के लिए मेरी प्रोफाइल देखें:\n$publicUrl\nकॉल करें: ${user.phone}"
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(msg)}"))
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_whatsapp_link_btn")
                    ) {
                        Text(tr(lang, "WhatsApp लिंक", "WhatsApp Link"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Public Link", publicUrl))
                            onShowToast(tr(lang, "लिंक कॉपी हो गया!", "Link copied!"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_public_link_btn")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr(lang, "कॉपी लिंक", "Copy"), maxLines = 1)
                    }
                }
            }
        }

        // 2x2 Summary Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatSummaryCard(
                value = stats.customerCount.toString(),
                label = tr(lang, "कुल ग्राहक", "Customers"),
                onClick = { onNavigateTab("customers") },
                testTag = "stat_customers",
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                value = stats.billCount.toString(),
                label = tr(lang, "कुल बिल", "Total Bills"),
                onClick = { onNavigateTab("bills") },
                testTag = "stat_bills",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatSummaryCard(
                value = "₹${stats.pendingDue.roundToLong()}",
                label = tr(lang, "बाकी पैसा", "Pending Due"),
                valueColor = if (stats.pendingDue > 0) WarmAmber else CraftTeal,
                onClick = { onNavigateTab("bills") },
                testTag = "stat_due",
                modifier = Modifier.weight(1f)
            )
            StatSummaryCard(
                value = stats.newEnquiriesCount.toString(),
                label = tr(lang, "नई पूछताछ", "New Enquiries"),
                valueColor = if (stats.newEnquiriesCount > 0) DangerRed else CraftTeal,
                onClick = { onNavigateTab("enquiries") },
                testTag = "stat_enquiries",
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Actions Grid
        Text(
            text = tr(lang, "तेज़ काम (Quick Actions)", "Quick Actions"),
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LargeQuickActionCard(
                icon = Icons.Default.Calculate,
                title = tr(lang, "टाइल व एक्स्ट्रा हिसाब", "Area & Extra Calc"),
                subtitle = tr(lang, "फुट-इंच, बॉक्स, सीढ़ी", "Sq.ft, Boxes, Stairs"),
                tint = CraftTeal,
                bgTint = CraftTealLight,
                onClick = { onNavigateTab("calc") },
                testTag = "qa_calc",
                modifier = Modifier.weight(1f)
            )
            LargeQuickActionCard(
                icon = Icons.Default.ReceiptLong,
                title = tr(lang, "बिल व PDF", "Bills & PDF"),
                subtitle = tr(lang, "रसीद बनाएं व भेजें", "Create & Share PDF"),
                tint = WarmAmber,
                bgTint = WarmAmberLight,
                onClick = { onNavigateTab("bills") },
                testTag = "qa_bills",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LargeQuickActionCard(
                icon = Icons.Default.AttachMoney,
                title = tr(lang, "काम के रेट", "Work Rates"),
                subtitle = tr(lang, "फर्श, दीवार, ग्रेनाइट", "Floor, Wall, Granite"),
                tint = Terracotta,
                bgTint = TerracottaLight,
                onClick = { onNavigateTab("rates") },
                testTag = "qa_rates",
                modifier = Modifier.weight(1f)
            )
            LargeQuickActionCard(
                icon = Icons.Default.PhotoLibrary,
                title = tr(lang, "काम की फोटो", "Photo Gallery"),
                subtitle = tr(lang, "${stats.photoCount} फोटो अपलोड", "${stats.photoCount} Photos"),
                tint = InfoBlue,
                bgTint = InfoBlueBg,
                onClick = { onNavigateTab("gallery") },
                testTag = "qa_gallery",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LargeQuickActionCard(
                icon = Icons.Default.MailOutline,
                title = tr(lang, "ग्राहक ऑर्डर", "Enquiries"),
                subtitle = tr(lang, "${stats.newEnquiriesCount} नई पूछताछ", "${stats.newEnquiriesCount} New"),
                tint = DangerRed,
                bgTint = Color(0xFFFEE2E2),
                onClick = { onNavigateTab("enquiries") },
                testTag = "qa_enquiries",
                modifier = Modifier.weight(1f)
            )
            LargeQuickActionCard(
                icon = Icons.Default.Person,
                title = tr(lang, "मेरी प्रोफाइल", "My Profile"),
                subtitle = tr(lang, "नाम, फोटो, पब्लिक लिंक", "Photo, Phone, Bio"),
                tint = CraftTeal,
                bgTint = CraftTealLight,
                onClick = { onNavigateTab("profile") },
                testTag = "qa_profile",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
