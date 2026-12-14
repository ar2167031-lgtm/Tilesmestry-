package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomerEntity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.CustomerSummary
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomersScreen(
    customers: List<CustomerSummary>,
    lang: AppLang,
    onSaveCustomer: (id: Long, name: String, phone: String, address: String, notes: String) -> Unit,
    onDeleteCustomer: (Long) -> Unit,
    onCreateBillForCustomer: (Long) -> Unit
) {
    val context = LocalContext.current
    var search by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<CustomerEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val filtered = remember(customers, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) customers
        else customers.filter {
            it.customer.name.lowercase().contains(q) || it.customer.phone.contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr(lang, "👥 ग्राहक रिकॉर्ड", "👥 Customer Records"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = {
                    editing = null
                    showDialog = true
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_customer_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(tr(lang, "नया ग्राहक", "Add"))
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text(tr(lang, "नाम या फोन से खोजें...", "Search by name or phone...")) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("customer_search_input")
        )

        if (filtered.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = tr(
                        lang,
                        "अभी कोई ग्राहक नहीं है। '+ नया ग्राहक' दबाकर जोड़ें।",
                        "No customer records yet. Tap '+ Add' to add one."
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
                items(filtered, key = { it.customer.id }) { summary ->
                    val c = summary.customer
                    val due = summary.pendingDue.roundToLong()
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
                                    Text(c.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "📞 ${c.phone}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (c.address.isNotBlank()) {
                                        Text(
                                            "📍 ${c.address}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                StatusBadge(
                                    text = if (due > 0) tr(lang, "बाकी ₹$due", "Due ₹$due")
                                    else tr(lang, "साफ़ ✓", "Clear ✓"),
                                    containerColor = if (due > 0) DangerRedBg else SuccessGreenBg,
                                    contentColor = if (due > 0) DangerRed else SuccessGreen
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { dialPhone(context, c.phone) },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "कॉल", "Call"))
                                }
                                Button(
                                    onClick = { openWhatsApp(context, c.phone) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("WhatsApp")
                                }
                                Button(
                                    onClick = { onCreateBillForCustomer(c.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmber),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "बिल", "Bill"))
                                }
                                IconButton(onClick = {
                                    editing = c
                                    showDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Customer")
                                }
                                IconButton(onClick = { onDeleteCustomer(c.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Customer", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
        var phone by remember(editing) { mutableStateOf(editing?.phone ?: "") }
        var address by remember(editing) { mutableStateOf(editing?.address ?: "") }
        var notes by remember(editing) { mutableStateOf(editing?.notes ?: "") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(
                    if (editing == null) tr(lang, "नया ग्राहक जोड़ें", "Add Customer")
                    else tr(lang, "ग्राहक जानकारी बदलें", "Edit Customer")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(tr(lang, "ग्राहक का नाम *", "Customer Name *")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text(tr(lang, "मोबाइल नंबर *", "Phone Number *")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(tr(lang, "पता (Address)", "Address")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(tr(lang, "नोट्स", "Notes")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCustomer(editing?.id ?: 0L, name, phone, address, notes)
                    showDialog = false
                }) {
                    Text(tr(lang, "सेव करें", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(tr(lang, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}
