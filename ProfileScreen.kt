package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.AppSettingsEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.util.AppLang
import com.example.util.AppStrings.tr

@Composable
fun ProfileScreen(
    user: UserEntity,
    settings: AppSettingsEntity,
    lang: AppLang,
    onSaveProfile: (
        name: String,
        phone: String,
        whatsapp: String,
        city: String,
        experienceYears: Int,
        bio: String,
        slug: String,
        pickedPhotoUri: Uri?,
        newPassword: String
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var name by remember(user.id) { mutableStateOf(user.name) }
    var phone by remember(user.id) { mutableStateOf(user.phone) }
    var whatsapp by remember(user.id) { mutableStateOf(user.whatsapp.ifBlank { user.phone }) }
    var city by remember(user.id) { mutableStateOf(user.city) }
    var exp by remember(user.id) { mutableStateOf(user.experienceYears.toString()) }
    var slug by remember(user.id) { mutableStateOf(user.slug) }
    var bio by remember(user.id) { mutableStateOf(user.bio) }
    var newPassword by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = tr(lang, "👤 मेरी प्रोफाइल", "👤 My Mason Profile"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (pickedPhotoUri != null) {
                        AsyncImage(
                            model = pickedPhotoUri,
                            contentDescription = "New Profile Photo",
                            modifier = Modifier
                                .height(72.dp)
                                .width(72.dp)
                        )
                    } else {
                        MasonAvatar(photoPath = user.photoPath, contentDescription = user.name, size = 72.dp)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("change_profile_photo_btn")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "फोटो बदलें", "Change Photo"))
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr(lang, "पूरा नाम *", "Full Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text(tr(lang, "मोबाइल नंबर *", "Phone *")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("WhatsApp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(tr(lang, "शहर / इलाका", "City / Area")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = exp,
                        onValueChange = { exp = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text(tr(lang, "अनुभव (साल)", "Exp (Years)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedTextField(
                    value = slug,
                    onValueChange = { slug = it },
                    label = { Text(tr(lang, "पब्लिक वेबसाइट लिंक (Slug)", "Public Profile Link Slug")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(tr(lang, "अपने काम के बारे में लिखें (Bio)", "About Your Work (Bio)")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text(tr(lang, "नया पासवर्ड (बदलना हो तो ही लिखें)", "New Password (optional)")) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSaveProfile(
                            name,
                            phone,
                            whatsapp,
                            city,
                            exp.toIntOrNull() ?: 0,
                            bio,
                            slug,
                            pickedPhotoUri,
                            newPassword
                        )
                        newPassword = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "प्रोफाइल सेव करें", "Save Profile"))
                }
            }
        }

        // Completely Free Launch indicator (no payment prompts)
        if (settings.freeLaunchMode && !settings.subscriptionsEnabled) {
            Surface(
                color = SuccessGreenBg,
                contentColor = SuccessGreen,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = tr(
                            lang,
                            "मुफ्त सेवा चालू है — सभी सुविधाएं (बिल, PDF, कैलकुलेटर, वेबसाइट) बिना किसी शुल्क के उपलब्ध हैं।",
                            "Free Launch Plan Active — All tools, PDFs, gallery & public website are 100% free."
                        ),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
