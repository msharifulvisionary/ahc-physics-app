package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

/**
 * Teachers directory screen synced from exact Supabase `teachers` schema:
 * id, name, designation, image_url, mobile, facebook_link, education, slug, display_order, created_at
 * Deliberately excludes any "বিস্তারিত প্রোফাইল" (View Detail Profile) button on cards.
 */
@Composable
fun TeachersScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var previewProfile by remember { mutableStateOf<ProfilePhotoPreview?>(null) }

    val filteredTeachers = remember(uiState.teachers, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) uiState.teachers
        else uiState.teachers.filter { t ->
            t.name.lowercase().contains(q) ||
                t.designation.lowercase().contains(q) ||
                t.qualification.lowercase().contains(q) ||
                t.phone.lowercase().contains(q)
        }
    }

    val uniqueDesignations = remember(uiState.teachers) {
        uiState.teachers.mapNotNull { it.designation.takeIf(String::isNotBlank) }.distinct().size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Teachers",
            titleBn = "শিক্ষক তালিকা",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("teachers_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenInAppLink(AppEndpoints.WEBSITE_TEACHERS_URL, "শিক্ষক তালিকা") },
                    modifier = Modifier.testTag("teachers_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Website",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally)
                .testTag("teachers_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item(key = "teachers_stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DirectoryStatCard(
                        icon = Icons.Rounded.Groups,
                        accent = SuccessEmerald,
                        tint = SuccessEmeraldTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(uiState.teachers.size.toString())} জন",
                        label = "মোট শিক্ষক",
                        modifier = Modifier.weight(1f)
                    )
                    DirectoryStatCard(
                        icon = Icons.Rounded.WorkOutline,
                        accent = AcademicTealDeep,
                        tint = AcademicTealTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(uniqueDesignations.toString())} টি",
                        label = "পদবি সংখ্যা",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "teachers_search") {
                DirectorySearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "শিক্ষকের নাম, পদবি বা শিক্ষাগত যোগ্যতা খুঁজুন...",
                    accentColor = SuccessEmerald,
                    testTag = "teachers_search_input"
                )
            }

            if (filteredTeachers.isEmpty()) {
                item(key = "teachers_empty") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Groups,
                        titleEn = "শিক্ষক তালিকা পাওয়া যায়নি",
                        titleBn = "সিঙ্ক করুন অথবা মূল ওয়েবসাইটে দেখুন",
                        actionLabel = "ওয়েবসাইটে দেখুন",
                        onActionClick = {
                            onOpenInAppLink(AppEndpoints.WEBSITE_TEACHERS_URL, "শিক্ষক তালিকা")
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = filteredTeachers,
                    key = { idx, item -> "teacher_card_${idx}_${item.id}" }
                ) { _, teacher ->
                    DirectoryProfileCard(
                        name = teacher.name,
                        designation = teacher.designation,
                        education = teacher.qualification,
                        mobile = teacher.phone,
                        facebookLink = teacher.facebookLink,
                        photoUrl = teacher.photoUrl,
                        accentColor = SuccessEmerald,
                        tintColor = SuccessEmeraldTint,
                        onPhotoClick = {
                            if (teacher.photoUrl.isNotBlank()) {
                                previewProfile = ProfilePhotoPreview(
                                    name = teacher.name,
                                    designation = teacher.designation,
                                    photoUrl = teacher.photoUrl
                                )
                            }
                        },
                        testTag = "teacher_profile_card_${teacher.id}"
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    previewProfile?.let { profile ->
        ProfilePhotoPreviewDialog(
            preview = profile,
            accentColor = SuccessEmerald,
            tintColor = SuccessEmeraldTint,
            onDismiss = { previewProfile = null }
        )
    }
}

/**
 * Staff directory screen synced from exact Supabase `staff` schema:
 * id, name, designation, image_url, mobile, facebook_link, slug, display_order, created_at
 * Deliberately excludes any "বিস্তারিত প্রোফাইল" (View Detail Profile) button on cards.
 */
@Composable
fun StaffScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var previewProfile by remember { mutableStateOf<ProfilePhotoPreview?>(null) }

    val filteredStaff = remember(uiState.staff, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) uiState.staff
        else uiState.staff.filter { s ->
            s.name.lowercase().contains(q) ||
                s.designation.lowercase().contains(q) ||
                s.phone.lowercase().contains(q)
        }
    }

    val uniqueDesignations = remember(uiState.staff) {
        uiState.staff.mapNotNull { it.designation.takeIf(String::isNotBlank) }.distinct().size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Staff",
            titleBn = "কর্মচারী তালিকা",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("staff_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenInAppLink(AppEndpoints.WEBSITE_STAFF_URL, "কর্মচারী তালিকা") },
                    modifier = Modifier.testTag("staff_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Website",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally)
                .testTag("staff_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item(key = "staff_stats_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DirectoryStatCard(
                        icon = Icons.Rounded.Badge,
                        accent = AmberWarm,
                        tint = Color(0xFFFFF7ED),
                        value = "${AcademicScheduleLogic.toBengaliDigits(uiState.staff.size.toString())} জন",
                        label = "মোট কর্মচারী",
                        modifier = Modifier.weight(1f)
                    )
                    DirectoryStatCard(
                        icon = Icons.Rounded.WorkOutline,
                        accent = AcademicNavy,
                        tint = AcademicNavyTint,
                        value = "${AcademicScheduleLogic.toBengaliDigits(uniqueDesignations.toString())} টি",
                        label = "পদবি সংখ্যা",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(key = "staff_search") {
                DirectorySearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "কর্মচারীর নাম বা পদবি খুঁজুন...",
                    accentColor = AmberWarm,
                    testTag = "staff_search_input"
                )
            }

            if (filteredStaff.isEmpty()) {
                item(key = "staff_empty") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Badge,
                        titleEn = "কর্মচারী তালিকা পাওয়া যায়নি",
                        titleBn = "সিঙ্ক করুন অথবা মূল ওয়েবসাইটে দেখুন",
                        actionLabel = "ওয়েবসাইটে দেখুন",
                        onActionClick = {
                            onOpenInAppLink(AppEndpoints.WEBSITE_STAFF_URL, "কর্মচারী তালিকা")
                        }
                    )
                }
            } else {
                itemsIndexed(
                    items = filteredStaff,
                    key = { idx, item -> "staff_card_${idx}_${item.id}" }
                ) { _, member ->
                    DirectoryProfileCard(
                        name = member.name,
                        designation = member.designation,
                        education = "",
                        mobile = member.phone,
                        facebookLink = member.facebookLink,
                        photoUrl = member.photoUrl,
                        accentColor = AmberWarm,
                        tintColor = Color(0xFFFFF7ED),
                        onPhotoClick = {
                            if (member.photoUrl.isNotBlank()) {
                                previewProfile = ProfilePhotoPreview(
                                    name = member.name,
                                    designation = member.designation,
                                    photoUrl = member.photoUrl
                                )
                            }
                        },
                        testTag = "staff_profile_card_${member.id}"
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    previewProfile?.let { profile ->
        ProfilePhotoPreviewDialog(
            preview = profile,
            accentColor = AmberWarm,
            tintColor = Color(0xFFFFF7ED),
            onDismiss = { previewProfile = null }
        )
    }
}

@Composable
private fun DirectoryStatCard(
    icon: ImageVector,
    accent: Color,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    ),
                    color = AcademicNavy
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.5.sp
                    ),
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun DirectorySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 12.5.sp
                        ),
                        color = InkMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 12.5.sp,
                        color = InkPrimary
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = "Clear",
                        tint = InkMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean, compact profile card for Teachers and Staff matching the exact verified DB columns.
 * Intentionally contains NO "বিস্তারিত প্রোফাইল" button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryProfileCard(
    name: String,
    designation: String,
    education: String,
    mobile: String,
    facebookLink: String,
    photoUrl: String,
    accentColor: Color,
    tintColor: Color,
    onPhotoClick: () -> Unit,
    testTag: String
) {
    val context = LocalContext.current
    val initials = remember(name) {
        name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "A" }
    }
    val educationLines = remember(education) {
        education.split(Regex("\\r?\\n"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
    val safeFbUrl = remember(facebookLink) {
        AcademicScheduleLogic.safeHttpsUrlOrNull(facebookLink)
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (photoUrl.isNotBlank()) Modifier.clickable(onClick = onPhotoClick)
                        else Modifier
                    ),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tintColor,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(58.dp)
                        .testTag("${testTag}_photo")
                ) {
                    if (photoUrl.isNotBlank()) {
                        SubcomposeAsyncImage(
                            model = photoUrl,
                            contentDescription = name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp)),
                            error = {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 18.sp
                                        ),
                                        color = accentColor
                                    )
                                }
                            }
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                ),
                                color = accentColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = bilingualText(name),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp
                        ),
                        color = AcademicNavy
                    )

                    if (designation.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tintColor,
                            border = BorderStroke(0.6.dp, accentColor.copy(alpha = 0.22f))
                        ) {
                            Text(
                                text = bilingualText(designation),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (educationLines.isNotEmpty()) {
                        Column(
                            modifier = Modifier.padding(top = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            educationLines.forEach { line ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = AcademicTealDeep,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(13.dp)
                                    )
                                    Text(
                                        text = bilingualText(line),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp
                                        ),
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (mobile.isNotBlank() || safeFbUrl != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (mobile.isNotBlank()) {
                        Surface(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$mobile")).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = AcademicTealTint,
                            border = BorderStroke(0.8.dp, AcademicTealDeep.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = "কল করুন",
                                    tint = AcademicTealDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = mobile,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = AcademicNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (safeFbUrl != null) {
                        Surface(
                            onClick = { ExternalLinks.openHttpsUrl(context, safeFbUrl) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(0.8.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = "Facebook",
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Facebook",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color(0xFF1D4ED8),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ProfilePhotoPreview(
    val name: String,
    val designation: String,
    val photoUrl: String
)

/**
 * Clean mobile-friendly dialog showing the full teacher/staff portrait inside the viewport.
 */
@Composable
private fun ProfilePhotoPreviewDialog(
    preview: ProfilePhotoPreview,
    accentColor: Color,
    tintColor: Color,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val resolvedUrl = remember(preview.photoUrl) { ExternalLinks.resolveMediaUrl(preview.photoUrl) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 420.dp)
                .testTag("profile_photo_preview_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header row with name, designation, and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = bilingualText(preview.name),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = AcademicNavy,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (preview.designation.isNotBlank()) {
                            Text(
                                text = bilingualText(preview.designation),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("profile_photo_preview_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = AcademicNavy
                        )
                    }
                }

                // Full portrait area sized cleanly for mobile screens
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tintColor,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 420.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!resolvedUrl.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = resolvedUrl,
                                contentDescription = preview.name,
                                contentScale = ContentScale.Fit,
                                loading = {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                },
                                error = {
                                    Text(
                                        text = "ছবি লোড করা যায়নি",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont
                                        ),
                                        color = Color.White
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 240.dp, max = 420.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }
                }

                // Footer action: Download photo if URL is valid
                if (!resolvedUrl.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = {
                                ExternalLinks.downloadFileUserInitiated(
                                    context = context,
                                    rawUrl = resolvedUrl,
                                    title = preview.name.ifBlank { "profile_photo" },
                                    mimeType = "image/jpeg",
                                    defaultExtension = "jpg"
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = tintColor,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "ডাউনলোড করুন",
                                    tint = accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ছবি সংরক্ষণ",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
