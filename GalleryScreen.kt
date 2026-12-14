package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.GalleryPhotoEntity
import com.example.ui.theme.DangerRed
import com.example.util.AppLang
import com.example.util.AppStrings.tr
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    photos: List<GalleryPhotoEntity>,
    lang: AppLang,
    onUploadPhoto: (uri: Uri, category: String, caption: String, isPublic: Boolean) -> Unit,
    onTogglePublic: (GalleryPhotoEntity) -> Unit,
    onDeletePhoto: (GalleryPhotoEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var previewPhoto by remember { mutableStateOf<GalleryPhotoEntity?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingUri = uri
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
                text = tr(lang, "📸 काम की फोटो गैलरी", "📸 Work Photo Gallery"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("pick_gallery_photo_btn")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(tr(lang, "फोटो जोड़ें", "Upload"))
            }
        }

        if (photos.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr(
                            lang,
                            "अपने टाइल, बाथरूम, किचन और ग्रेनाइट काम के फोटो डालें ताकि ग्राहक आपकी पब्लिक वेबसाइट पर देख सकें।",
                            "Upload photos of your tile, bathroom, kitchen, and granite projects so customers can see them on your public profile."
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Text(tr(lang, "गैलरी से फोटो चुनें", "Choose Photo"))
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(photos, key = { it.id }) { photo ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            AsyncImage(
                                model = File(photo.photoPath),
                                contentDescription = photo.caption.ifBlank { photo.category },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clickable { previewPhoto = photo }
                            )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = photo.caption.ifBlank { photo.category },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${photo.category} • ${if (photo.isPublic) "🌐 Public" else "🔒 Private"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onTogglePublic(photo) }) {
                                        Icon(
                                            if (photo.isPublic) Icons.Default.Public else Icons.Default.VisibilityOff,
                                            contentDescription = null
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (photo.isPublic) "Hide" else "Show")
                                    }
                                    IconButton(onClick = { onDeletePhoto(photo) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Photo", tint = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingUri?.let { uri ->
        var category by remember { mutableStateOf("Floor") }
        var caption by remember { mutableStateOf("") }
        var isPublic by remember { mutableStateOf(true) }
        var catExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { pendingUri = null },
            title = { Text(tr(lang, "फोटो विवरण", "Photo Details")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Selected photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                    ExposedDropdownMenuBox(
                        expanded = catExpanded,
                        onExpandedChange = { catExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr(lang, "कैटेगरी", "Category")) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false }
                        ) {
                            listOf("Floor", "Bathroom", "Kitchen", "Granite", "Elevation").forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = {
                                        category = c
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text(tr(lang, "विवरण (Caption)", "Caption")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPublic, onCheckedChange = { isPublic = it })
                        Text(tr(lang, "ग्राहक वेबसाइट पर दिखाएं (Public)", "Show on Public Website"))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUploadPhoto(uri, category, caption, isPublic)
                    pendingUri = null
                }) {
                    Text(tr(lang, "अपलोड करें", "Save Photo"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUri = null }) {
                    Text(tr(lang, "रद्द करें", "Cancel"))
                }
            }
        )
    }

    previewPhoto?.let { p ->
        AlertDialog(
            onDismissRequest = { previewPhoto = null },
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
                TextButton(onClick = { previewPhoto = null }) {
                    Text(tr(lang, "बंद करें", "Close"))
                }
            }
        )
    }
}
