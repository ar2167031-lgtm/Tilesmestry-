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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkRateEntity
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedBg
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberDark
import com.example.ui.theme.WarmAmberLight
import com.example.ui.viewmodel.CalculatorState
import com.example.ui.viewmodel.DoorWindowEntry
import com.example.ui.viewmodel.DoorWindowUnitType
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    calcState: CalculatorState,
    rates: List<WorkRateEntity>,
    lang: AppLang,
    onAddArea: (name: String, lf: Double, li: Double, wf: Double, wi: Double, isDeduction: Boolean) -> Unit,
    onRemoveArea: (Long) -> Unit,
    onAddDoorWindowEntry: (
        title: String,
        unitType: DoorWindowUnitType,
        length: Double,
        height: Double,
        quantity: Double,
        rate: Double
    ) -> Unit,
    onUpdateDoorWindowEntry: (DoorWindowEntry) -> Unit,
    onRemoveDoorWindowEntry: (Long) -> Unit,
    onUpdateTileRate: (Double) -> Unit,
    onUpdateBoxParams: (Double, Double, Int, Double) -> Unit,
    onAddExtra: (title: String, qty: Double, unit: String, rate: Double) -> Unit,
    onRemoveExtra: (Long) -> Unit,
    onPushToBill: () -> Unit
) {
    var areaName by rememberSaveable { mutableStateOf("") }
    var lenFt by rememberSaveable { mutableStateOf("") }
    var lenIn by rememberSaveable { mutableStateOf("0") }
    var widFt by rememberSaveable { mutableStateOf("") }
    var widIn by rememberSaveable { mutableStateOf("0") }
    var isDeduction by rememberSaveable { mutableStateOf(false) }

    var rateText by rememberSaveable(calcState.tileRatePerSqft) {
        mutableStateOf(
            if (calcState.tileRatePerSqft % 1.0 == 0.0) calcState.tileRatePerSqft.toInt().toString()
            else calcState.tileRatePerSqft.toString()
        )
    }
    var rateMenuExpanded by remember { mutableStateOf(false) }

    // Tile box fields
    var tileW by rememberSaveable { mutableStateOf("24") }
    var tileL by rememberSaveable { mutableStateOf("24") }
    var tilesPerBox by rememberSaveable { mutableStateOf("4") }
    var wastage by rememberSaveable { mutableStateOf("10") }

    // Extra work fields
    var extraTitle by rememberSaveable { mutableStateOf("") }
    var extraQty by rememberSaveable { mutableStateOf("") }
    var extraUnit by rememberSaveable { mutableStateOf("rft") }
    var extraRate by rememberSaveable { mutableStateOf("") }
    var unitMenuExpanded by remember { mutableStateOf(false) }

    // Door / Window Subtraction fields
    var dwModeIsRft by rememberSaveable { mutableStateOf(false) }
    var dwTitle by rememberSaveable { mutableStateOf("") }
    var dwLength by rememberSaveable { mutableStateOf("") }
    var dwHeight by rememberSaveable { mutableStateOf("") }
    var dwQty by rememberSaveable { mutableStateOf("1") }
    var dwRate by rememberSaveable { mutableStateOf("") }
    var editingDoorWindow by remember { mutableStateOf<DoorWindowEntry?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Tile Work Area Calculator
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "📐 टाइल एरिया कैलकुलेटर", "📐 Tile Work Area Calculator"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = areaName,
                    onValueChange = { areaName = it },
                    label = { Text(tr(lang, "जगह का नाम (हॉल / बाथरूम / किचन)", "Area Name (e.g. Hall Floor)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_area_name")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lenFt,
                        onValueChange = { lenFt = it },
                        label = { Text(tr(lang, "लंबाई (फुट)", "Length (ft)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_len_ft")
                    )
                    OutlinedTextField(
                        value = lenIn,
                        onValueChange = { lenIn = it },
                        label = { Text(tr(lang, "इंच", "Inch")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.7f)
                            .testTag("calc_len_in")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widFt,
                        onValueChange = { widFt = it },
                        label = { Text(tr(lang, "चौड़ाई (फुट)", "Width (ft)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_wid_ft")
                    )
                    OutlinedTextField(
                        value = widIn,
                        onValueChange = { widIn = it },
                        label = { Text(tr(lang, "इंच", "Inch")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.7f)
                            .testTag("calc_wid_in")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isDeduction,
                        onCheckedChange = { isDeduction = it },
                        modifier = Modifier.testTag("calc_deduct_checkbox")
                    )
                    Text(
                        text = tr(lang, "घटाएं (दरवाजा / खिड़की)", "Subtract (Door / Window)"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = {
                        onAddArea(
                            areaName,
                            lenFt.toDoubleOrNull() ?: 0.0,
                            lenIn.toDoubleOrNull() ?: 0.0,
                            widFt.toDoubleOrNull() ?: 0.0,
                            widIn.toDoubleOrNull() ?: 0.0,
                            isDeduction
                        )
                        areaName = ""
                        lenFt = ""
                        lenIn = "0"
                        widFt = ""
                        widIn = "0"
                        isDeduction = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("calc_add_area_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "कमरा / दीवार जोड़ें", "Add Area / Wall"))
                }

                if (calcState.areas.isNotEmpty()) {
                    HorizontalDivider()
                    calcState.areas.forEach { a ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = (if (a.isDeduction) "➖ " else "➕ ") + a.name,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${a.lengthFt.toInt()}ft ${a.lengthIn.toInt()}in × ${a.widthFt.toInt()}ft ${a.widthIn.toInt()}in = ${String.format(Locale.US, "%.2f", a.sqft)} sq.ft",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRemoveArea(a.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove area", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tr(
                                lang,
                                "कुल क्षेत्रफल (Net Area): ${String.format(Locale.US, "%.2f", calcState.netSqft)} sq.ft",
                                "Net Area: ${String.format(Locale.US, "%.2f", calcState.netSqft)} sq.ft"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (rates.isNotEmpty()) {
                                ExposedDropdownMenuBox(
                                    expanded = rateMenuExpanded,
                                    onExpandedChange = { rateMenuExpanded = it },
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    OutlinedTextField(
                                        value = tr(lang, "रेट चुनें", "Pick Rate"),
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rateMenuExpanded) },
                                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = rateMenuExpanded,
                                        onDismissRequest = { rateMenuExpanded = false }
                                    ) {
                                        rates.filter { it.unit == "sqft" }.forEach { r ->
                                            DropdownMenuItem(
                                                text = { Text("${r.title} (₹${r.rate.roundToLong()})") },
                                                onClick = {
                                                    rateText = r.rate.roundToLong().toString()
                                                    onUpdateTileRate(r.rate)
                                                    rateMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = rateText,
                                onValueChange = {
                                    rateText = it
                                    onUpdateTileRate(it.toDoubleOrNull() ?: 0.0)
                                },
                                label = { Text(tr(lang, "रेट ₹/sqft", "Rate ₹/sqft")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calc_tile_rate_input")
                            )
                        }

                        Text(
                            text = tr(
                                lang,
                                "टाइल मजदूरी: ₹${calcState.tileLaborCost.roundToLong()}",
                                "Tile Labor Cost: ₹${calcState.tileLaborCost.roundToLong()}"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // 1b. Door / Window Subtraction Section (Square Feet & Running Feet)
        val dwUnitType = if (dwModeIsRft) DoorWindowUnitType.RFT else DoorWindowUnitType.SQFT
        val parsedDwLen = dwLength.toDoubleOrNull() ?: 0.0
        val parsedDwHeight = dwHeight.toDoubleOrNull() ?: 0.0
        val parsedDwQty = dwQty.toDoubleOrNull() ?: 0.0
        val effectiveDefaultRate = if (!dwModeIsRft && dwRate.isBlank()) {
            calcState.tileRatePerSqft
        } else {
            dwRate.toDoubleOrNull() ?: 0.0
        }
        val previewMeasurement = if (dwModeIsRft) {
            parsedDwLen * parsedDwQty
        } else {
            parsedDwLen * parsedDwHeight * parsedDwQty
        }
        val previewAmount = previewMeasurement * effectiveDefaultRate

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "🚪 दरवाजा / खिड़की घटाव (Door / Window)",
                        "🚪 Door / Window Subtraction"
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // Simple Selection Buttons for Square Feet and Running Feet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !dwModeIsRft,
                        onClick = { dwModeIsRft = false },
                        label = {
                            Text(
                                text = tr(lang, "वर्ग फुट (Sq. Ft.)", "Square Feet (Sq. Ft.)"),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dw_mode_sqft")
                    )
                    FilterChip(
                        selected = dwModeIsRft,
                        onClick = { dwModeIsRft = true },
                        label = {
                            Text(
                                text = tr(lang, "रनिंग फुट (Rft.)", "Running Feet (Rft.)"),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dw_mode_rft")
                    )
                }

                OutlinedTextField(
                    value = dwTitle,
                    onValueChange = { dwTitle = it },
                    label = {
                        Text(
                            if (dwModeIsRft) {
                                tr(lang, "नाम (जैसे: दरवाजा चौखट / पट्टी)", "Label (e.g. Door Frame / Patti)")
                            } else {
                                tr(lang, "नाम (जैसे: दरवाजा / खिड़की)", "Label (e.g. Main Door / Window)")
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dw_title_input")
                )

                if (!dwModeIsRft) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dwLength,
                            onValueChange = { dwLength = it },
                            label = { Text(tr(lang, "लंबाई (Length ft)", "Length (ft)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_length_input")
                        )
                        OutlinedTextField(
                            value = dwHeight,
                            onValueChange = { dwHeight = it },
                            label = { Text(tr(lang, "ऊंचाई (Height ft)", "Height (ft)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_height_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dwQty,
                            onValueChange = { dwQty = it },
                            label = { Text(tr(lang, "संख्या (Quantity)", "Quantity")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_qty_input")
                        )
                        OutlinedTextField(
                            value = dwRate,
                            onValueChange = { dwRate = it },
                            label = { Text(tr(lang, "रेट ₹/Sq. Ft.", "Rate ₹/Sq. Ft.")) },
                            placeholder = {
                                val def = calcState.tileRatePerSqft
                                Text(if (def % 1.0 == 0.0) def.toInt().toString() else def.toString())
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_rate_input")
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dwLength,
                            onValueChange = { dwLength = it },
                            label = { Text(tr(lang, "लंबाई (Length ft)", "Length (ft)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_length_input")
                        )
                        OutlinedTextField(
                            value = dwQty,
                            onValueChange = { dwQty = it },
                            label = { Text(tr(lang, "संख्या (Quantity)", "Quantity")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_qty_input")
                        )
                    }
                    OutlinedTextField(
                        value = dwRate,
                        onValueChange = { dwRate = it },
                        label = { Text(tr(lang, "रेट प्रति रनिंग फुट (₹/Rft.)", "Rate per Running Feet (₹/Rft.)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dw_rate_input")
                    )
                }

                // Automatic Live Preview Box
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (dwModeIsRft) {
                                tr(
                                    lang,
                                    "कुल रनिंग फुट: ${String.format(Locale.US, "%.2f", previewMeasurement)} Rft.",
                                    "Total Running Feet: ${String.format(Locale.US, "%.2f", previewMeasurement)} Rft."
                                )
                            } else {
                                tr(
                                    lang,
                                    "क्षेत्रफल (Area): ${String.format(Locale.US, "%.2f", previewMeasurement)} Sq. Ft.",
                                    "Calculated Area: ${String.format(Locale.US, "%.2f", previewMeasurement)} Sq. Ft."
                                )
                            },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("dw_preview_qty")
                        )
                        Text(
                            text = tr(
                                lang,
                                "कुल राशि (Total Amount): ₹${formatRupee(previewAmount)}",
                                "Total Amount: ₹${formatRupee(previewAmount)}"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("dw_preview_amount")
                        )
                    }
                }

                Button(
                    onClick = {
                        val isValid = parsedDwLen > 0.0 &&
                            parsedDwQty > 0.0 &&
                            (dwModeIsRft || parsedDwHeight > 0.0)
                        onAddDoorWindowEntry(
                            dwTitle,
                            dwUnitType,
                            parsedDwLen,
                            parsedDwHeight,
                            parsedDwQty,
                            effectiveDefaultRate
                        )
                        if (isValid) {
                            dwTitle = ""
                            dwLength = ""
                            dwHeight = ""
                            dwQty = "1"
                            dwRate = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dwModeIsRft) WarmAmber else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dw_add_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (dwModeIsRft) {
                            tr(lang, "रनिंग फुट एंट्री जोड़ें", "Add Running Feet Entry")
                        } else {
                            tr(lang, "घटाव (Sq. Ft.) जोड़ें", "Add Sq. Ft. Subtraction")
                        }
                    )
                }

                if (calcState.doorWindowEntries.isNotEmpty()) {
                    HorizontalDivider()
                    calcState.doorWindowEntries.forEach { entry ->
                        val isRft = entry.unitType == DoorWindowUnitType.RFT
                        val qtyDisplay = formatCleanNumber(entry.quantity)
                        val lenDisplay = formatCleanNumber(entry.length)
                        val heightDisplay = formatCleanNumber(entry.height)
                        val rateDisplay = formatRupee(entry.rate)
                        val breakdown = if (isRft) {
                            "$lenDisplay ft × $qtyDisplay = ${String.format(Locale.US, "%.2f", entry.totalMeasurement)} Rft. × ₹$rateDisplay"
                        } else {
                            "$lenDisplay × $heightDisplay × $qtyDisplay = ${String.format(Locale.US, "%.2f", entry.totalMeasurement)} Sq. Ft. × ₹$rateDisplay"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.title,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusBadge(
                                        text = if (isRft) "Rft." else "Sq. Ft.",
                                        containerColor = if (isRft) WarmAmberLight else DangerRedBg,
                                        contentColor = if (isRft) WarmAmberDark else DangerRed
                                    )
                                }
                                Text(
                                    text = breakdown,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${if (isRft) "+" else "-"}₹${formatRupee(entry.totalAmount)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isRft) WarmAmberDark else DangerRed
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { editingDoorWindow = entry },
                                    modifier = Modifier.testTag("dw_edit_${entry.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit entry")
                                }
                                IconButton(
                                    onClick = { onRemoveDoorWindowEntry(entry.id) },
                                    modifier = Modifier.testTag("dw_delete_${entry.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete entry", tint = DangerRed)
                                }
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (calcState.doorWindowSqftTotal > 0.0) {
                                Text(
                                    text = tr(
                                        lang,
                                        "कुल घटाव (Sq. Ft.): -${String.format(Locale.US, "%.2f", calcState.doorWindowSqftTotal)} Sq. Ft. (-₹${formatRupee(calcState.doorWindowSqftAmount)})",
                                        "Total Sq. Ft. Deducted: -${String.format(Locale.US, "%.2f", calcState.doorWindowSqftTotal)} Sq. Ft. (-₹${formatRupee(calcState.doorWindowSqftAmount)})"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = DangerRed
                                )
                            }
                            if (calcState.doorWindowRftTotal > 0.0) {
                                Text(
                                    text = tr(
                                        lang,
                                        "कुल रनिंग फुट (Rft.): ${String.format(Locale.US, "%.2f", calcState.doorWindowRftTotal)} Rft. (+₹${formatRupee(calcState.doorWindowRftAmount)})",
                                        "Total Running Feet (Rft.): ${String.format(Locale.US, "%.2f", calcState.doorWindowRftTotal)} Rft. (+₹${formatRupee(calcState.doorWindowRftAmount)})"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = WarmAmberDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Tile Box & Wastage Estimator
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "📦 टाइल बॉक्स गिनती", "📦 Tile Box & Wastage Calculator"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tileW,
                        onValueChange = {
                            tileW = it
                            onUpdateBoxParams(
                                it.toDoubleOrNull() ?: 24.0,
                                tileL.toDoubleOrNull() ?: 24.0,
                                tilesPerBox.toIntOrNull() ?: 4,
                                wastage.toDoubleOrNull() ?: 10.0
                            )
                        },
                        label = { Text(tr(lang, "चौड़ाई (इंच)", "Width (in)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tileL,
                        onValueChange = {
                            tileL = it
                            onUpdateBoxParams(
                                tileW.toDoubleOrNull() ?: 24.0,
                                it.toDoubleOrNull() ?: 24.0,
                                tilesPerBox.toIntOrNull() ?: 4,
                                wastage.toDoubleOrNull() ?: 10.0
                            )
                        },
                        label = { Text(tr(lang, "लंबाई (इंच)", "Length (in)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tilesPerBox,
                        onValueChange = {
                            tilesPerBox = it
                            onUpdateBoxParams(
                                tileW.toDoubleOrNull() ?: 24.0,
                                tileL.toDoubleOrNull() ?: 24.0,
                                it.toIntOrNull() ?: 4,
                                wastage.toDoubleOrNull() ?: 10.0
                            )
                        },
                        label = { Text(tr(lang, "1 बॉक्स में टाइल", "Tiles/Box")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wastage,
                        onValueChange = {
                            wastage = it
                            onUpdateBoxParams(
                                tileW.toDoubleOrNull() ?: 24.0,
                                tileL.toDoubleOrNull() ?: 24.0,
                                tilesPerBox.toIntOrNull() ?: 4,
                                it.toDoubleOrNull() ?: 10.0
                            )
                        },
                        label = { Text(tr(lang, "वेस्टेज %", "Wastage %")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    color = WarmAmberLight,
                    contentColor = WarmAmberDark,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            lang,
                            "जरूरी बॉक्स: ${calcState.totalBoxesNeeded} बॉक्स (${calcState.totalTilesNeeded} टाइल, ${wastage}% वेस्टेज सहित)",
                            "Boxes Needed: ${calcState.totalBoxesNeeded} boxes (${calcState.totalTilesNeeded} tiles incl. ${wastage}% wastage)"
                        ),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 3. Extra Work Calculations
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(lang, "🛠️ एक्स्ट्रा काम का हिसाब (Extra Work)", "🛠️ Extra Work Calculations"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // Quick Preset Chips
                val presets = listOf(
                    Triple(tr(lang, "स्कर्टिंग (Skirting)", "Tile Skirting"), "rft", "15"),
                    Triple(tr(lang, "सीढ़ी ग्रेनाइट", "Granite Stair Step"), "piece", "350"),
                    Triple(tr(lang, "पिलर बॉक्सिंग", "Pillar Boxing"), "sqft", "30"),
                    Triple(tr(lang, "इपॉक्सी ग्राउट", "Epoxy Grouting"), "sqft", "10"),
                    Triple(tr(lang, "पुरानी टाइल तोड़ना", "Old Tile Breaking"), "sqft", "12")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (title, unit, rate) ->
                        FilterChip(
                            selected = extraTitle == title,
                            onClick = {
                                extraTitle = title
                                extraUnit = unit
                                extraRate = rate
                            },
                            label = { Text(title) }
                        )
                    }
                }

                OutlinedTextField(
                    value = extraTitle,
                    onValueChange = { extraTitle = it },
                    label = { Text(tr(lang, "एक्स्ट्रा काम का नाम", "Extra Work Name")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extra_work_title")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraQty,
                        onValueChange = { extraQty = it },
                        label = { Text(tr(lang, "मात्रा (Qty)", "Qty")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("extra_work_qty")
                    )

                    ExposedDropdownMenuBox(
                        expanded = unitMenuExpanded,
                        onExpandedChange = { unitMenuExpanded = it },
                        modifier = Modifier.weight(0.9f)
                    ) {
                        OutlinedTextField(
                            value = extraUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr(lang, "इकाई", "Unit")) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitMenuExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = unitMenuExpanded,
                            onDismissRequest = { unitMenuExpanded = false }
                        ) {
                            listOf("rft", "sqft", "piece", "lumpsum").forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        extraUnit = u
                                        unitMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = extraRate,
                        onValueChange = { extraRate = it },
                        label = { Text(tr(lang, "रेट ₹", "Rate ₹")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("extra_work_rate")
                    )
                }

                Button(
                    onClick = {
                        onAddExtra(
                            extraTitle,
                            extraQty.toDoubleOrNull() ?: 0.0,
                            extraUnit,
                            extraRate.toDoubleOrNull() ?: 0.0
                        )
                        extraTitle = ""
                        extraQty = ""
                        extraRate = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmber),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_extra_work_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "एक्स्ट्रा काम जोड़ें", "Add Extra Work"))
                }

                if (calcState.extras.isNotEmpty()) {
                    HorizontalDivider()
                    calcState.extras.forEach { ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.title, fontWeight = FontWeight.Bold)
                                Text(
                                    "${ex.qty} ${ex.unit} × ₹${ex.rate.roundToLong()} = ₹${ex.amount.roundToLong()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRemoveExtra(ex.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete extra", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Grand Summary & Push to Bill
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = WarmAmberLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        lang,
                        "कुल अनुमान (Grand Total): ₹${calcState.grandTotal.roundToLong()}",
                        "Grand Total Estimate: ₹${calcState.grandTotal.roundToLong()}"
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmAmberDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Button(
                    onClick = onPushToBill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("push_calc_to_bill_btn")
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "इस हिसाब से बिल बनाएं", "Create Bill from Calculation"))
                }
            }
        }
    }

    editingDoorWindow?.let { existing ->
        var editIsRft by remember(existing.id) { mutableStateOf(existing.unitType == DoorWindowUnitType.RFT) }
        var editTitle by remember(existing.id) { mutableStateOf(existing.title) }
        var editLen by remember(existing.id) { mutableStateOf(formatCleanNumber(existing.length)) }
        var editHeight by remember(existing.id) {
            mutableStateOf(if (existing.height > 0.0) formatCleanNumber(existing.height) else "")
        }
        var editQty by remember(existing.id) { mutableStateOf(formatCleanNumber(existing.quantity)) }
        var editRate by remember(existing.id) { mutableStateOf(formatCleanNumber(existing.rate)) }

        val eLen = editLen.toDoubleOrNull() ?: 0.0
        val eHeight = editHeight.toDoubleOrNull() ?: 0.0
        val eQty = editQty.toDoubleOrNull() ?: 0.0
        val eRate = editRate.toDoubleOrNull() ?: 0.0
        val eMeasure = if (editIsRft) eLen * eQty else eLen * eHeight * eQty
        val eAmt = eMeasure * eRate

        AlertDialog(
            onDismissRequest = { editingDoorWindow = null },
            title = { Text(tr(lang, "एंट्री एडिट करें", "Edit Door / Window Entry")) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !editIsRft,
                            onClick = { editIsRft = false },
                            label = { Text("Sq. Ft.", maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dw_edit_mode_sqft")
                        )
                        FilterChip(
                            selected = editIsRft,
                            onClick = { editIsRft = true },
                            label = { Text("Rft.", maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dw_edit_mode_rft")
                        )
                    }
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(tr(lang, "नाम", "Title")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dw_edit_title_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editLen,
                            onValueChange = { editLen = it },
                            label = { Text(tr(lang, "लंबाई (ft)", "Length (ft)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_edit_length_input")
                        )
                        if (!editIsRft) {
                            OutlinedTextField(
                                value = editHeight,
                                onValueChange = { editHeight = it },
                                label = { Text(tr(lang, "ऊंचाई (ft)", "Height (ft)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dw_edit_height_input")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editQty,
                            onValueChange = { editQty = it },
                            label = { Text(tr(lang, "संख्या (Qty)", "Qty")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_edit_qty_input")
                        )
                        OutlinedTextField(
                            value = editRate,
                            onValueChange = { editRate = it },
                            label = { Text(tr(lang, "रेट ₹", "Rate ₹")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dw_edit_rate_input")
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.2f", eMeasure)} ${if (editIsRft) "Rft." else "Sq. Ft."} • ₹${formatRupee(eAmt)}",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(10.dp)
                                .testTag("dw_edit_preview")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val isValid = eLen > 0.0 && eQty > 0.0 && (editIsRft || eHeight > 0.0)
                        onUpdateDoorWindowEntry(
                            existing.copy(
                                title = editTitle.trim().ifBlank { existing.title },
                                unitType = if (editIsRft) DoorWindowUnitType.RFT else DoorWindowUnitType.SQFT,
                                length = eLen,
                                height = if (editIsRft) 0.0 else eHeight,
                                quantity = eQty,
                                rate = eRate
                            )
                        )
                        if (isValid) {
                            editingDoorWindow = null
                        }
                    },
                    modifier = Modifier.testTag("dw_edit_save_btn")
                ) {
                    Text(tr(lang, "सेव करें", "Save"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingDoorWindow = null },
                    modifier = Modifier.testTag("dw_edit_cancel_btn")
                ) {
                    Text(tr(lang, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

private fun formatCleanNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        value.toString().trimEnd('0').trimEnd('.')
    }
}

private fun formatRupee(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        amount.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", amount)
    }
}
