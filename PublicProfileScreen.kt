package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.local.GalleryPhotoEntity
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.PublicProfileViewModel
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import com.example.util.PublicSiteHtmlExporter
import java.io.File

/**
 * Completely separate Public Customer Profile Website experience.
 * Uses isolated PublicProfileViewModel which NEVER queries or displays
 * mason work rates, bills, customer records, or private photos.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PublicProfileScreen(
    initialSlug: String?,
    lang: AppLang,
    onToggleLang: () -> Unit,
    onBack: () -> Unit,
    publicVm: PublicProfileViewModel = viewModel()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val directory by publicVm.masonDirectory.collectAsStateWithLifecycle()
    val mason by publicVm.publicMason.collectAsStateWithLifecycle()
    val photos by publicVm.publicPhotos.collectAsStateWithLifecycle()
    val feedback by publicVm.enquiryFeedback.collectAsStateWithLifecycle()

    LaunchedEffect(initialSlug) {
        publicVm.loadMasonBySlug(initialSlug)
    }

    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var lightboxPhoto by remember { mutableStateOf<GalleryPhotoEntity?>(null) }

    // Enquiry Form State
    var enqName by rememberSaveable { mutableStateOf("") }
    var enqPhone by rememberSaveable { mutableStateOf("") }
    var enqLocation by rememberSaveable { mutableStateOf("") }
    var enqWorkType by rememberSaveable { mutableStateOf("Floor Tile (फर्श)") }
    var enqArea by rememberSaveable { mutableStateOf("") }
    var enqMessage by rememberSaveable { mutableStateOf("") }
    var workMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tr(lang, "मिस्त्री प्रोफाइल वेबसाइट", "Mason Public Profile"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("public_profile_back_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onToggleLang) {
                        Text(
                            text = if (lang == AppLang.HI) "English" else "हिंदी",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (directory.size > 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    directory.forEach { entry ->
                        FilterChip(
                            selected = entry.slug == mason?.slug,
                            onClick = { publicVm.selectMasonSlug(entry.slug) },
                            label = { Text(entry.name) }
                        )
                    }
                }
            }

            val m = mason
            if (m == null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = tr(lang, "प्रोफाइल लोड हो रही है...", "Loading mason profile..."),
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                // Public Mason Profile Header Card (NO rates, NO bills!)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MasonAvatar(
                            photoPath = m.photoPath,
                            contentDescription = m.name,
                            size = 96.dp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = m.name,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                            if (m.isVerified) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = InfoBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = buildString {
                                if (m.city.isNotBlank()) append("📍 ${m.city}")
                                if (m.experienceYears > 0) {
                                    if (isNotEmpty()) append("  •  ")
                                    append("🛠️ ${m.experienceYears} ${tr(lang, "साल अनुभव", "Years Exp")}")
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (m.bio.isNotBlank()) {
                            Text(
                                text = m.bio,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { dialPhone(context, m.phone) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("public_call_btn")
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(tr(lang, "कॉल करें", "Call Now"))
                            }
                            Button(
                                onClick = {
                                    openWhatsApp(
                                        context,
                                        m.whatsapp.ifBlank { m.phone },
                                        "नमस्ते ${m.name} जी, मुझे टाइल/ग्रेनाइट काम के बारे में बात करनी है।"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("public_whatsapp_btn")
                            ) {
                                Text("WhatsApp")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                PublicSiteHtmlExporter.exportAndSharePublicHtml(context, m, photos)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("public_export_html_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(tr(lang, "वेबसाइट पेज शेयर करें (.HTML)", "Share Public Webpage (.HTML)"))
                        }
                    }
                }

                // Public Work Photo Gallery
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(lang, "📸 हमारे काम के फोटो", "📸 Work Photo Gallery"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        val categories = listOf("All") + photos.map { it.category }.distinct()
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = {
                                        Text(
                                            if (cat == "All") tr(lang, "सभी", "All") else cat
                                        )
                                    }
                                )
                            }
                        }

                        val visiblePhotos = if (selectedCategory == "All") photos
                        else photos.filter { it.category == selectedCategory }

                        if (visiblePhotos.isEmpty()) {
                            Text(
                                text = tr(
                                    lang,
                                    "अभी पब्लिक फोटो नहीं जोड़ी गई हैं।",
                                    "No public work photos uploaded yet."
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            visiblePhotos.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { photo ->
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { lightboxPhoto = photo }
                                        ) {
                                            Column {
                                                AsyncImage(
                                                    model = File(photo.photoPath),
                                                    contentDescription = photo.caption.ifBlank { photo.category },
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(140.dp)
                                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                                )
                                                Text(
                                                    text = photo.caption.ifBlank { photo.category },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Customer Work Enquiry & Order Form
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(lang, "📩 काम के लिए पूछताछ / ऑर्डर भेजें", "📩 Send Work Enquiry / Book Mason"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = enqName,
                            onValueChange = { enqName = it },
                            label = { Text(tr(lang, "आपका नाम *", "Your Name *")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("public_enq_name")
                        )
                        OutlinedTextField(
                            value = enqPhone,
                            onValueChange = { enqPhone = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text(tr(lang, "मोबाइल नंबर (10 अंक) *", "Mobile Number (10 digits) *")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("public_enq_phone")
                        )
                        OutlinedTextField(
                            value = enqLocation,
                            onValueChange = { enqLocation = it },
                            label = { Text(tr(lang, "आपका शहर / कॉलोनी", "Location / Area")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = workMenuExpanded,
                                onExpandedChange = { workMenuExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = enqWorkType,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr(lang, "काम का प्रकार", "Work Type")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = workMenuExpanded) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                )
                                ExposedDropdownMenu(
                                    expanded = workMenuExpanded,
                                    onDismissRequest = { workMenuExpanded = false }
                                ) {
                                    listOf(
                                        "Floor Tile (फर्श)",
                                        "Bathroom / Kitchen",
                                        "Granite / Marble",
                                        "Full House Work"
                                    ).forEach { w ->
                                        DropdownMenuItem(
                                            text = { Text(w) },
                                            onClick = {
                                                enqWorkType = w
                                                workMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = enqArea,
                                onValueChange = { enqArea = it },
                                label = { Text(tr(lang, "अनुमानित नाप", "Approx Area")) },
                                placeholder = { Text("500 sqft") },
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                        OutlinedTextField(
                            value = enqMessage,
                            onValueChange = { enqMessage = it },
                            label = { Text(tr(lang, "अतिरिक्त जानकारी", "Message")) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!feedback.isNullOrBlank()) {
                            Surface(
                                color = SuccessGreenBg,
                                contentColor = SuccessGreen,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(feedback!!, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                publicVm.clearFeedback()
                                publicVm.submitEnquiry(
                                    masonId = m.id,
                                    customerName = enqName,
                                    customerPhone = enqPhone,
                                    location = enqLocation,
                                    workType = enqWorkType,
                                    approxArea = enqArea,
                                    message = enqMessage
                                ) {
                                    enqName = ""
                                    enqPhone = ""
                                    enqLocation = ""
                                    enqArea = ""
                                    enqMessage = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WarmAmber),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("public_enq_submit_btn")
                        ) {
                            Text(tr(lang, "पूछताछ भेजें (Send Enquiry)", "Send Enquiry"))
                        }
                    }
                }
            }
        }
    }

    lightboxPhoto?.let { p ->
        AlertDialog(
            onDismissRequest = { lightboxPhoto = null },
            title = { Text(p.caption.ifBlank { p.category }) },
            text = {
                AsyncImage(
                    model = File(p.photoPath),
                    contentDescription = p.caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { lightboxPhoto = null }) {
                    Text(tr(lang, "बंद करें", "Close"))
                }
            }
        )
    }
}
