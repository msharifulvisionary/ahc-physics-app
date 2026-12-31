package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.StudyNote
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

@Composable
fun MaterialsNotesScreen(
    uiState: AppUiState,
    onOpenAttachment: (String, String) -> Unit,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf("all") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    previewImage?.let { (url, title) ->
        FullScreenImageViewerDialog(
            imageUrl = url,
            title = title,
            onDismiss = { previewImage = null },
            onDownload = {
                ExternalLinks.downloadFileUserInitiated(
                    context = context,
                    rawUrl = url,
                    title = title,
                    mimeType = "image/jpeg"
                )
            }
        )
    }

    val filtered = uiState.studyNotes.filter { note ->
        val isPdf = ExternalLinks.isPdfUrl(note.downloadLink)
        val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(note.downloadLink)
        val matchesType = when (selectedType) {
            "pdf" -> isPdf
            "image" -> isImage
            else -> true
        }
        val matchesQuery = query.isBlank() ||
            note.title.contains(query, ignoreCase = true) ||
            note.description.contains(query, ignoreCase = true)
        matchesType && matchesQuery
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Study Notes",
            titleBn = "লেকচার নোটস ও হ্যান্ডআউট",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("materials_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight
                    )
                }
                IconButton(
                    onClick = { onOpenAttachment(AppEndpoints.WEBSITE_NOTES_URL, "Study Materials") },
                    modifier = Modifier.testTag("materials_website_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Website",
                        tint = Color.White
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("materials_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AcademicNavy) },
                    placeholder = {
                        Text(
                            text = bilingualText("Search notes • নোট খুঁজুন"),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = AcademicNavy,
                        unfocusedBorderColor = SlateBorder
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all" to "সব নোট • All",
                        "pdf" to "পিডিএফ • PDF",
                        "image" to "ছবি • Image"
                    ).forEach { (key, label) ->
                        val selected = selectedType == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedType = key },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicTealDeep,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SlateBorder
                            ),
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                )
                            },
                            modifier = Modifier.testTag("notes_type_filter_$key")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Description,
                        titleEn = "No Study Notes Available",
                        titleBn = "কোনো নোটস পাওয়া যায়নি",
                        actionLabel = "ওয়েব পোর্টাল দেখুন",
                        onActionClick = { onOpenAttachment(AppEndpoints.WEBSITE_NOTES_URL, "Study Materials") }
                    )
                }
            } else {
                itemsIndexed(
                    items = filtered,
                    key = { index, item -> "note_row_${index}_${item.id}" }
                ) { index, note ->
                    val notePageUrl = AppEndpoints.noteDetailUrl(note.slug.ifBlank { note.id })
                    val targetUrl = note.downloadLink
                        .takeIf { it.startsWith("https://", ignoreCase = true) }
                        ?: notePageUrl
                    val isPdf = ExternalLinks.isPdfUrl(note.downloadLink)
                    val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(note.downloadLink)

                    StudyNoteCard(
                        note = note,
                        indexNumber = index + 1,
                        onViewInApp = {
                            if (isImage) {
                                previewImage = note.downloadLink to note.title
                            } else {
                                onOpenAttachment(targetUrl, note.title)
                            }
                        },
                        onDownload = {
                            ExternalLinks.downloadFileUserInitiated(
                                context = context,
                                rawUrl = note.downloadLink,
                                title = note.title,
                                mimeType = when {
                                    isPdf -> "application/pdf"
                                    isImage -> "image/jpeg"
                                    else -> "*/*"
                                }
                            )
                        },
                        onShare = {
                            ExternalLinks.shareContent(
                                context = context,
                                title = note.title,
                                body = note.description,
                                url = note.downloadLink.ifBlank { notePageUrl }
                            )
                        },
                        onOpenWebInApp = {
                            onOpenAttachment(notePageUrl, note.title)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun StudyNoteCard(
    note: StudyNote,
    indexNumber: Int,
    onViewInApp: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onOpenWebInApp: () -> Unit
) {
    val hasDirectHttpsLink = note.downloadLink.startsWith("https://", ignoreCase = true)
    val isPdf = ExternalLinks.isPdfUrl(note.downloadLink)
    val isImage = !isPdf && ExternalLinks.isLikelyImageUrl(note.downloadLink)
    val isDriveOrDocument = hasDirectHttpsLink && !isImage

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AcademicTealTint,
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.35f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = AcademicScheduleLogic.toBengaliDigits(indexNumber.toString()),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicTealDeep
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bilingualText(note.title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 24.sp
                        ),
                        color = AcademicNavy
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    val badgeBg = when {
                        isImage -> AcademicTealTint
                        isPdf || isDriveOrDocument -> UrgentCrimsonTint
                        else -> AcademicNavyTint
                    }
                    val badgeFg = when {
                        isImage -> AcademicTealDeep
                        isPdf || isDriveOrDocument -> UrgentCrimson
                        else -> AcademicNavy
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    isImage -> Icons.Rounded.Image
                                    isPdf || isDriveOrDocument -> Icons.Rounded.PictureAsPdf
                                    else -> Icons.Rounded.Description
                                },
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isImage -> "ছবি"
                                    isPdf || isDriveOrDocument -> "পিডিএফ"
                                    else -> "নোট"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = badgeFg
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = AcademicScheduleLogic.formatBengaliDate(note.date.ifBlank { note.createdAt }),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (note.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = bilingualText(note.description),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = AnekBanglaFont,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(12.dp))

            if (hasDirectHttpsLink) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onViewInApp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_view_button_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isImage -> "ছবি দেখুন"
                                isPdf || isDriveOrDocument -> "পিডিএফ দেখুন"
                                else -> "নোট দেখুন"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onDownload,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_download_button_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ডাউনলোড",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("note_share_button_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share note",
                                tint = AcademicNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AcademicNavyTint,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = onOpenWebInApp,
                            modifier = Modifier.testTag("note_web_button_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open note page",
                                tint = AcademicNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onViewInApp,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_view_button_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "নোট দেখুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("note_share_button_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share note",
                                tint = AcademicNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AcademicNavyTint,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = onOpenWebInApp,
                            modifier = Modifier.testTag("note_web_button_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open note page",
                                tint = AcademicNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
