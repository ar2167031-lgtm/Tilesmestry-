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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BillEntity
import com.example.data.local.BillLineItem
import com.example.data.local.CustomerEntity
import com.example.data.local.UserEntity
import com.example.data.local.WorkRateEntity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WarmAmberDark
import com.example.ui.theme.WarmAmberLight
import com.example.ui.theme.WhatsAppGreen
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import com.example.util.PdfBillGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
    mason: UserEntity,
    bills: List<BillEntity>,
    customers: List<CustomerEntity>,
    rates: List<WorkRateEntity>,
    pendingBillItems: List<BillLineItem>?,
    preselectedCustomerId: Long?,
    consumePending: () -> Pair<List<BillLineItem>?, Long?>,
    lang: AppLang,
    onCreateBill: (
        customerId: Long?,
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        workDate: String,
        discount: Double,
        paidAmount: Double,
        notes: String,
        items: List<BillLineItem>
    ) -> Unit,
    onUpdatePayment: (BillEntity, Double, String) -> Unit,
    onDeleteBill: (Long) -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var initialItems by remember { mutableStateOf<List<BillLineItem>?>(null) }
    var initialCustomerId by remember { mutableStateOf<Long?>(null) }
    var paymentBill by remember { mutableStateOf<BillEntity?>(null) }

    LaunchedEffect(pendingBillItems, preselectedCustomerId) {
        if (pendingBillItems != null || preselectedCustomerId != null) {
            val (items, custId) = consumePending()
            initialItems = items
            initialCustomerId = custId
            showCreateDialog = true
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
                text = tr(lang, "🧾 बिल और PDF रसीद", "🧾 Bills & PDF Receipts"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = {
                    initialItems = null
                    initialCustomerId = null
                    showCreateDialog = true
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("new_bill_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(tr(lang, "नया बिल", "New Bill"))
            }
        }

        if (bills.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = tr(
                        lang,
                        "अभी कोई बिल नहीं बना है। '+ नया बिल' दबाएं या कैलकुलेटर से सीधा बिल बनाएं।",
                        "No bills created yet. Tap '+ New Bill' or create one directly from the Calculator."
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
                items(bills, key = { it.id }) { bill ->
                    val due = (bill.totalAmount - bill.paidAmount).coerceAtLeast(0.0).roundToLong()
                    val badgeBg = when (bill.status) {
                        "paid" -> SuccessGreenBg
                        "partial" -> WarmAmberLight
                        else -> DangerRedBg
                    }
                    val badgeFg = when (bill.status) {
                        "paid" -> SuccessGreen
                        "partial" -> WarmAmberDark
                        else -> DangerRed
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
                                    Text(
                                        "${bill.customerName} (${bill.billNumber})",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "📅 ${bill.workDate} • ${tr(lang, "कुल", "Total")}: ₹${bill.totalAmount.roundToLong()} • ${tr(lang, "जमा", "Paid")}: ₹${bill.paidAmount.roundToLong()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(
                                    text = if (due > 0) tr(lang, "बाकी ₹$due", "Due ₹$due") else "Paid ✓",
                                    containerColor = badgeBg,
                                    contentColor = badgeFg
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val file = PdfBillGenerator.generateBillPdf(context, mason, bill)
                                        PdfBillGenerator.viewPdf(context, file)
                                    },
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("view_pdf_btn_${bill.id}")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val file = PdfBillGenerator.generateBillPdf(context, mason, bill)
                                        PdfBillGenerator.sharePdf(context, file)
                                    },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "PDF भेजें", "Share PDF"))
                                }
                                OutlinedButton(
                                    onClick = { PdfBillGenerator.printBillHtml(context, mason, bill) },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "प्रिंट", "Print"))
                                }
                                Button(
                                    onClick = { PdfBillGenerator.shareBillOnWhatsApp(context, mason, bill) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("WhatsApp")
                                }
                                OutlinedButton(
                                    onClick = { paymentBill = bill },
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "पेमेंट", "Payment"))
                                }
                                IconButton(onClick = { onDeleteBill(bill.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Bill", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateBillDialog(
            customers = customers,
            rates = rates,
            initialItems = initialItems,
            preselectedCustomerId = initialCustomerId,
            lang = lang,
            onDismiss = { showCreateDialog = false },
            onSave = { cId, cName, cPhone, cAddr, date, disc, paid, notes, items ->
                onCreateBill(cId, cName, cPhone, cAddr, date, disc, paid, notes, items)
                showCreateDialog = false
            }
        )
    }

    paymentBill?.let { b ->
        var paidStr by remember(b) { mutableStateOf(b.paidAmount.roundToLong().toString()) }
        var notesStr by remember(b) { mutableStateOf(b.notes) }
        AlertDialog(
            onDismissRequest = { paymentBill = null },
            title = { Text(tr(lang, "पेमेंट अपडेट करें", "Update Bill Payment")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${tr(lang, "कुल बिल", "Total Bill")}: ₹${b.totalAmount.roundToLong()}",
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = paidStr,
                        onValueChange = { paidStr = it },
                        label = { Text(tr(lang, "कुल जमा राशि (₹)", "Total Paid Amount (₹)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesStr,
                        onValueChange = { notesStr = it },
                        label = { Text(tr(lang, "नोट", "Notes")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdatePayment(b, paidStr.toDoubleOrNull() ?: 0.0, notesStr)
                    paymentBill = null
                }) {
                    Text(tr(lang, "सेव करें", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { paymentBill = null }) {
                    Text(tr(lang, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateBillDialog(
    customers: List<CustomerEntity>,
    rates: List<WorkRateEntity>,
    initialItems: List<BillLineItem>?,
    preselectedCustomerId: Long?,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (
        customerId: Long?,
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        workDate: String,
        discount: Double,
        paidAmount: Double,
        notes: String,
        items: List<BillLineItem>
    ) -> Unit
) {
    val preCust = customers.find { it.id == preselectedCustomerId }
    var selectedCustomerId by remember { mutableStateOf(preCust?.id) }
    var custName by remember { mutableStateOf(preCust?.name ?: "") }
    var custPhone by remember { mutableStateOf(preCust?.phone ?: "") }
    var custAddress by remember { mutableStateOf(preCust?.address ?: "") }
    var workDate by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var discountStr by remember { mutableStateOf("0") }
    var paidStr by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var custMenuExpanded by remember { mutableStateOf(false) }

    val lineItems = remember {
        mutableStateListOf<BillLineItem>().apply {
            if (!initialItems.isNullOrEmpty()) {
                addAll(initialItems)
            } else {
                add(
                    BillLineItem(
                        description = rates.firstOrNull()?.title ?: "Floor Tile Fitting",
                        qty = 100.0,
                        unit = rates.firstOrNull()?.unit ?: "sqft",
                        rate = rates.firstOrNull()?.rate ?: 18.0,
                        amount = 100.0 * (rates.firstOrNull()?.rate ?: 18.0)
                    )
                )
            }
        }
    }

    val subtotal = lineItems.sumOf { it.amount }
    val disc = discountStr.toDoubleOrNull() ?: 0.0
    val total = (subtotal - disc).coerceAtLeast(0.0)
    val paid = paidStr.toDoubleOrNull() ?: 0.0
    val due = (total - paid).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "नया बिल बनाएं", "Create New Bill")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (customers.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = custMenuExpanded,
                        onExpandedChange = { custMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = customers.find { it.id == selectedCustomerId }?.name
                                ?: tr(lang, "-- ग्राहक चुनें (या नीचे लिखें) --", "-- Pick Customer (or type) --"),
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = custMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = custMenuExpanded,
                            onDismissRequest = { custMenuExpanded = false }
                        ) {
                            customers.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("${c.name} (${c.phone})") },
                                    onClick = {
                                        selectedCustomerId = c.id
                                        custName = c.name
                                        custPhone = c.phone
                                        custAddress = c.address
                                        custMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = custName,
                    onValueChange = { custName = it },
                    label = { Text(tr(lang, "ग्राहक का नाम *", "Customer Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = custPhone,
                        onValueChange = { custPhone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text(tr(lang, "मोबाइल", "Phone")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workDate,
                        onValueChange = { workDate = it },
                        label = { Text(tr(lang, "तारीख", "Date")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = custAddress,
                    onValueChange = { custAddress = it },
                    label = { Text(tr(lang, "पता", "Address")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
                Text(tr(lang, "काम का विवरण", "Bill Items"), fontWeight = FontWeight.Bold)

                lineItems.forEachIndexed { idx, item ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = item.description,
                                onValueChange = { lineItems[idx] = item.copy(description = it) },
                                label = { Text(tr(lang, "काम", "Work")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = if (item.qty % 1.0 == 0.0) item.qty.toInt().toString() else item.qty.toString(),
                                    onValueChange = { v ->
                                        val q = v.toDoubleOrNull() ?: 0.0
                                        lineItems[idx] = item.copy(qty = q, amount = q * item.rate)
                                    },
                                    label = { Text("Qty") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = item.rate.roundToLong().toString(),
                                    onValueChange = { v ->
                                        val r = v.toDoubleOrNull() ?: 0.0
                                        lineItems[idx] = item.copy(rate = r, amount = item.qty * r)
                                    },
                                    label = { Text("₹") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { if (lineItems.size > 1) lineItems.removeAt(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove item", tint = DangerRed)
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = { lineItems.add(BillLineItem("", 1.0, "sqft", 0.0, 0.0)) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(tr(lang, "और काम जोड़ें", "Add Item"))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text(tr(lang, "छूट ₹", "Discount ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paidStr,
                        onValueChange = { paidStr = it },
                        label = { Text(tr(lang, "जमा ₹", "Paid ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(tr(lang, "नोट", "Notes")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = WarmAmberLight,
                    contentColor = WarmAmberDark,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${tr(lang, "कुल", "Total")}: ₹${total.roundToLong()} | ${tr(lang, "जमा", "Paid")}: ₹${paid.roundToLong()} | ${tr(lang, "बाकी", "Due")}: ₹${due.roundToLong()}",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    selectedCustomerId,
                    custName,
                    custPhone,
                    custAddress,
                    workDate,
                    disc,
                    paid,
                    notes,
                    lineItems.toList()
                )
            }) {
                Text(tr(lang, "बिल सेव करें", "Save Bill"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "रद्द करें", "Cancel"))
            }
        }
    )
}
