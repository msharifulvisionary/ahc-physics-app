package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.remote.CloudinaryConfig
import com.example.data.remote.CloudinaryUploadService
import com.example.domain.model.AcademicYear
import com.example.domain.model.StudentProfile
import com.example.domain.model.UserPreferences
import com.example.ui.components.AcademicDialogActionRow
import com.example.ui.components.AcademicStyledDialog
import com.example.ui.components.ProfileImageCropDialog
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.UrgentCrimson

@Composable
fun StudentPortalProfileSettingsTab(
    profile: StudentProfile,
    cloudinaryConfig: CloudinaryConfig,
    isAvatarUploading: Boolean,
    onUploadCroppedAvatar: (Bitmap) -> Unit,
    onUpdateAvatarUrl: (String) -> Unit,
    onSaveCloudinaryConfig: (cloudName: String, uploadPreset: String) -> Unit,
    onUpdateProfile: (fullName: String, session: String, year: AcademicYear, roll: String, regNo: String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showCloudinaryCard by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    pendingCropUri?.let { uri ->
        ProfileImageCropDialog(
            imageUri = uri,
            onDismiss = { pendingCropUri = null },
            onConfirmCrop = { bitmap ->
                pendingCropUri = null
                onUploadCroppedAvatar(bitmap)
            }
        )
    }

    if (showUrlDialog) {
        var urlInput by remember { mutableStateOf(profile.avatarUrl.takeIf { it.startsWith("https://") }.orEmpty()) }
        var urlError by remember { mutableStateOf<String?>(null) }
        AcademicStyledDialog(
            onDismissRequest = { showUrlDialog = false },
            title = "ছবির লিংক যুক্ত করুন",
            icon = Icons.Rounded.Link,
            footer = {
                AcademicDialogActionRow(
                    primaryText = "সেভ করুন",
                    onPrimaryClick = {
                        val trimmed = urlInput.trim()
                        if (CloudinaryUploadService.isValidImageUrl(trimmed)) {
                            onUpdateAvatarUrl(trimmed)
                            showUrlDialog = false
                        } else {
                            urlError = "সঠিক https:// ছবির লিংক দিন"
                        }
                    },
                    secondaryText = "বাতিল",
                    onSecondaryClick = { showUrlDialog = false }
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Cloudinary বা যেকোনো পাবলিক HTTPS ছবির সরাসরি লিংক পেস্ট করুন।",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                    color = InkMuted
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        urlError = null
                    },
                    label = { Text("HTTPS Image URL", fontSize = 12.sp) },
                    placeholder = { Text("https://res.cloudinary.com/...", fontSize = 11.5.sp) },
                    isError = urlError != null,
                    supportingText = urlError?.let { { Text(it, fontFamily = AnekBanglaFont) } },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_avatar_url_input")
                )
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileInlineDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, session, year, roll, regNo ->
                onUpdateProfile(name, session, year, roll, regNo)
                showEditProfileDialog = false
            }
        )
    }

    if (showLogoutDialog) {
        AcademicStyledDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = "লগআউট নিশ্চিত করুন",
            icon = Icons.AutoMirrored.Rounded.Logout,
            footer = {
                AcademicDialogActionRow(
                    primaryText = "লগআউট",
                    onPrimaryClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    primaryColor = UrgentCrimson,
                    secondaryText = "থাকুন",
                    onSecondaryClick = { showLogoutDialog = false }
                )
            }
        ) {
            Text(
                text = "আপনার প্রোফাইল ও সিলেবাস অগ্রগতি নিরাপদ থাকবে। পরবর্তীতে পুনরায় লগইন করতে পারবেন।",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                color = InkPrimary
            )
        }
    }

    val initials = remember(profile.fullName) {
        profile.fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "ST" }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("portal_settings_profile_tab"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Profile Photo & Upload Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Surface(
                        shape = CircleShape,
                        color = AcademicNavy,
                        border = BorderStroke(2.5.dp, AcademicTeal),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(92.dp)
                    ) {
                        if (profile.avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = profile.avatarUrl,
                                contentDescription = profile.fullName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .testTag("portal_settings_avatar_image")
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(listOf(AcademicNavy, AcademicTealDeep))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FrauncesFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (isAvatarUploading) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = SkyHighlight,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${profile.username} • ${profile.academicYear.labelBn}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 12.sp
                        ),
                        color = InkMuted
                    )
                }

                // Primary Photo Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isAvatarUploading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AcademicTealDeep,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("portal_pick_avatar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ছবি বাছাই করুন",
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { showUrlDialog = true },
                        enabled = !isAvatarUploading,
                        border = BorderStroke(1.dp, AcademicNavy.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("portal_avatar_url_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = AcademicNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ইমেজ লিংক",
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = AcademicNavy
                        )
                    }
                }

                if (profile.avatarUrl.isNotBlank()) {
                    TextButton(
                        onClick = { onUpdateAvatarUrl("") },
                        enabled = !isAvatarUploading,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("portal_remove_avatar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = UrgentCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "প্রোফাইল ছবি মুছে ফেলুন",
                            fontFamily = AnekBanglaFont,
                            fontSize = 12.sp,
                            color = UrgentCrimson
                        )
                    }
                }

                // Cloudinary status strip
                Surface(
                    onClick = { showCloudinaryCard = !showCloudinaryCard },
                    shape = RoundedCornerShape(12.dp),
                    color = if (cloudinaryConfig.isConfigured) SuccessEmeraldTint else CardSurfaceTinted,
                    border = BorderStroke(
                        0.8.dp,
                        if (cloudinaryConfig.isConfigured) SuccessEmerald.copy(alpha = 0.35f) else SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("portal_cloudinary_toggle_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = if (cloudinaryConfig.isConfigured) SuccessEmerald else AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (cloudinaryConfig.isConfigured) {
                                "Cloudinary সক্রিয় (${cloudinaryConfig.cloudName})"
                            } else {
                                "Cloudinary আপলোড সেটআপ (ঐচ্ছিক)"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = if (cloudinaryConfig.isConfigured) SuccessEmerald else AcademicNavy,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = if (showCloudinaryCard) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle Cloudinary config",
                            tint = InkMuted
                        )
                    }
                }

                AnimatedVisibility(visible = showCloudinaryCard) {
                    var cloudInput by remember(cloudinaryConfig.cloudName) {
                        mutableStateOf(cloudinaryConfig.cloudName)
                    }
                    var presetInput by remember(cloudinaryConfig.uploadPreset) {
                        mutableStateOf(cloudinaryConfig.uploadPreset)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "শুধুমাত্র Cloud Name ও Unsigned Upload Preset দিন (API Secret কখনো দেবেন না)। সেট না করলে ছবি ডিভাইসেই নিরাপদে সেভ হবে।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.sp
                            ),
                            color = InkMuted
                        )
                        OutlinedTextField(
                            value = cloudInput,
                            onValueChange = { cloudInput = it },
                            label = { Text("Cloud Name", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloudinary_cloud_name_input")
                        )
                        OutlinedTextField(
                            value = presetInput,
                            onValueChange = { presetInput = it },
                            label = { Text("Unsigned Upload Preset", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloudinary_upload_preset_input")
                        )
                        Button(
                            onClick = {
                                onSaveCloudinaryConfig(cloudInput, presetInput)
                                showCloudinaryCard = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcademicNavy,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("cloudinary_save_config_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cloudinary সেভ করুন", fontFamily = AnekBanglaFont, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }

        // 2. Profile Information Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealTint,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "শিক্ষার্থীর তথ্য",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = AcademicNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { showEditProfileDialog = true },
                        shape = RoundedCornerShape(50),
                        color = AcademicTealTint,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("portal_settings_edit_profile_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "সম্পাদনা",
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = AcademicTealDeep
                            )
                        }
                    }
                }

                HorizontalDivider(color = SlateBorder)

                ProfileDetailRow("পূর্ণ নাম", profile.fullName)
                ProfileDetailRow("ইউজারনেম", "@${profile.username}")
                ProfileDetailRow("বর্ষ", profile.academicYear.labelBn)
                ProfileDetailRow("সেশন", profile.academicSession)
                ProfileDetailRow("রোল নম্বর", profile.rollNumber)
                ProfileDetailRow("রেজিস্ট্রেশন নম্বর", profile.registrationNumber)
                ProfileDetailRow(
                    "সিঙ্ক অবস্থা",
                    if (profile.isCloudSynced) "ক্লাউড সিঙ্কড" else "লোকাল প্রোফাইল"
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UrgentCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("portal_settings_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "লগআউট করুন",
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = AnekBanglaFont,
                fontSize = 12.sp
            ),
            color = InkMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AnekBanglaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp
            ),
            color = AcademicNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EditProfileInlineDialog(
    profile: StudentProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, AcademicYear, String, String) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var session by remember { mutableStateOf(profile.academicSession) }
    var year by remember { mutableStateOf(profile.academicYear) }
    var roll by remember { mutableStateOf(profile.rollNumber) }
    var regNo by remember { mutableStateOf(profile.registrationNumber) }

    val sessionChoices = UserPreferences.AVAILABLE_SESSIONS.filter { !it.equals("All", ignoreCase = true) }

    AcademicStyledDialog(
        onDismissRequest = onDismiss,
        title = "প্রোফাইল সম্পাদনা",
        icon = Icons.Rounded.Edit,
        footer = {
            AcademicDialogActionRow(
                primaryText = "আপডেট",
                onPrimaryClick = { onSave(fullName, session, year, roll, regNo) },
                secondaryText = "বাতিল",
                onSecondaryClick = onDismiss
            )
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("পূর্ণ নাম", fontFamily = AnekBanglaFont, fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AcademicYear.entries.forEach { y ->
                    FilterChip(
                        selected = year == y,
                        onClick = { year = y },
                        label = { Text(y.labelBn, fontFamily = AnekBanglaFont, fontSize = 11.5.sp) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sessionChoices.forEach { s ->
                    FilterChip(
                        selected = session == s,
                        onClick = { session = s },
                        label = { Text(s, fontFamily = FrauncesFont, fontSize = 11.5.sp) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("রোল", fontFamily = AnekBanglaFont, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = regNo,
                    onValueChange = { regNo = it },
                    label = { Text("রেজিস্ট্রেশন", fontFamily = AnekBanglaFont, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
