package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.EnquiryEntity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WarmAmberDark
import com.example.ui.theme.WarmAmberLight
import com.example.ui.theme.WhatsAppGreen
import com.example.util.AppLang
import com.example.util.AppStrings.tr

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EnquiriesScreen(
    enquiries: List<EnquiryEntity>,
    lang: AppLang,
    onUpdateStatus: (EnquiryEntity, String) -> Unit,
    onConvertToCustomer: (EnquiryEntity) -> Unit,
    onDeleteEnquiry: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = tr(lang, "📩 ग्राहक पूछताछ और ऑर्डर", "📩 Customer Enquiries & Orders"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (enquiries.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = tr(
                        lang,
                        "अभी कोई पूछताछ नहीं आई है। अपनी पब्लिक वेबसाइट ग्राहकों के साथ शेयर करें!",
                        "No enquiries yet. Share your public customer profile so clients can contact and book you!"
                    ),
                    modifier = Modifier.padding(18.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(enquiries, key = { it.id }) { q ->
                    var statusExpanded by remember(q.id) { mutableStateOf(false) }
                    val bg = when (q.status) {
                        "new" -> DangerRedBg
                        "confirmed", "completed" -> SuccessGreenBg
                        else -> WarmAmberLight
                    }
                    val fg = when (q.status) {
                        "new" -> DangerRed
                        "confirmed", "completed" -> SuccessGreen
                        else -> WarmAmberDark
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.customerName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "📞 ${q.customerPhone}" + if (q.location.isNotBlank()) " • 📍 ${q.location}" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(
                                    text = q.status.uppercase(),
                                    containerColor = bg,
                                    contentColor = fg
                                )
                            }

                            if (q.workType.isNotBlank() || q.approxArea.isNotBlank()) {
                                Text(
                                    text = "${tr(lang, "काम", "Work")}: ${q.workType} ${if (q.approxArea.isNotBlank()) "(${q.approxArea})" else ""}",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (q.message.isNotBlank()) {
                                Text(
                                    text = "\"${q.message}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = statusExpanded,
                                onExpandedChange = { statusExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = q.status,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr(lang, "ऑर्डर स्टेटस", "Order Status")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = statusExpanded,
                                    onDismissRequest = { statusExpanded = false }
                                ) {
                                    listOf("new", "contacted", "confirmed", "completed", "cancelled").forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text(st) },
                                            onClick = {
                                                onUpdateStatus(q, st)
                                                statusExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { dialPhone(context, q.customerPhone) },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "कॉल", "Call"))
                                }
                                Button(
                                    onClick = { openWhatsApp(context, q.customerPhone) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("WhatsApp")
                                }
                                OutlinedButton(
                                    onClick = { onConvertToCustomer(q) },
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("convert_enquiry_${q.id}")
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "ग्राहक बनाएं", "Save Customer"))
                                }
                                IconButton(onClick = { onDeleteEnquiry(q.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Enquiry", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
