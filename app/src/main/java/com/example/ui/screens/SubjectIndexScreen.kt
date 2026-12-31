package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicYear
import com.example.domain.model.SyllabusSubjectItem
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.FullScreenImageViewerDialog
import com.example.ui.components.MoreModuleTopBar
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealInk
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import com.example.util.ExternalLinks

@Composable
fun SubjectIndexScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYear by rememberSaveable { mutableStateOf("all") }
    var query by rememberSaveable { mutableStateOf("") }
    var previewImage by remember { mutableStateOf<Pair<String, String>?>(null) }

    val filtered = remember(uiState.syllabusSubjects, selectedYear, query) {
        uiState.syllabusSubjects.filter { subj ->
            val matchesYear = selectedYear == "all" || subj.academicYear.equals(selectedYear, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                subj.subjectName.contains(query, ignoreCase = true) ||
                subj.subjectCode.contains(query, ignoreCase = true) ||
                subj.chapters.any { ch ->
                    ch.title.contains(query, ignoreCase = true) ||
                        ch.topics.any { t -> t.contains(query, ignoreCase = true) }
                }
            matchesYear && matchesQuery
        }
    }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas)
    ) {
        MoreModuleTopBar(
            titleEn = "Subject Index",
            titleBn = "বিষয় সূচি ও অধ্যায়",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onSyncNow,
                    modifier = Modifier.testTag("subject_index_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_sync_now),
                        tint = SkyHighlight
                    )
                }
                IconButton(
                    onClick = { onOpenAttachment(AppEndpoints.WEBSITE_SUBJECT_INDEX_BASE, "Subject Index") },
                    modifier = Modifier.testTag("subject_index_website_button")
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
                        .testTag("subject_index_search_input"),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AcademicNavy) },
                    placeholder = {
                        Text(
                            text = bilingualText("Search subjects or chapters • বিষয় খুঁজুন"),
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
                    val allSelected = selectedYear == "all"
                    FilterChip(
                        selected = allSelected,
                        onClick = { selectedYear = "all" },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AcademicNavy,
                            selectedLabelColor = Color.White,
                            containerColor = CardSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = allSelected,
                            borderColor = SlateBorder
                        ),
                        label = { Text("All • সব", style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)) }
                    )
                    AcademicYear.entries.forEach { year ->
                        val selected = selectedYear == year.code
                        FilterChip(
                            selected = selected,
                            onClick = { selectedYear = year.code },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicNavy,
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
                                    text = year.shortLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                )
                            }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.FormatListBulleted,
                        titleEn = "No Subject Index Found",
                        titleBn = "বিষয় সূচি পাওয়া যায়নি",
                        actionLabel = "View Index Portal",
                        onActionClick = { onOpenAttachment(AppEndpoints.WEBSITE_SUBJECT_INDEX_BASE, "Subject Index") }
                    )
                }
            } else {
                itemsIndexed(
                    items = filtered,
                    key = { index, item -> "subj_idx_${index}_${item.id}" }
                ) { _, subject ->
                    SubjectIndexCard(
                        subject = subject,
                        onViewImage = {
                            previewImage = subject.syllabusImageUrl to subject.subjectName
                        },
                        onDownloadImage = {
                            ExternalLinks.downloadFileUserInitiated(
                                context = context,
                                rawUrl = subject.syllabusImageUrl,
                                title = "${subject.subjectCode}_${subject.subjectName}",
                                mimeType = "image/jpeg"
                            )
                        },
                        onOpenIndexLink = {
                            onOpenAttachment(subject.indexLink, subject.subjectName)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun SubjectIndexCard(
    subject: SyllabusSubjectItem,
    onViewImage: () -> Unit,
    onDownloadImage: () -> Unit,
    onOpenIndexLink: () -> Unit
) {
    var expanded by rememberSaveable(subject.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = subject.chapters.isNotEmpty()) { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (subject.yearGroupLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AcademicTealTint
                        ) {
                            Text(
                                text = subject.yearGroupLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = AcademicTealInk,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (subject.subjectCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AcademicNavyTint
                        ) {
                            Text(
                                text = subject.subjectCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = AcademicNavy,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (subject.chapters.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${subject.chapters.size} chapters",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bilingualText(subject.subjectName),
                style = MaterialTheme.typography.titleMedium,
                color = AcademicNavy
            )

            if (expanded && subject.chapters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = SlateBorder)
                Spacer(modifier = Modifier.height(8.dp))
                subject.chapters.forEachIndexed { idx, chapter ->
                    Text(
                        text = bilingualText(chapter.title),
                        style = MaterialTheme.typography.titleSmall,
                        color = AcademicTealDeep
                    )
                    chapter.topics.forEach { topic ->
                        Text(
                            text = bilingualText("- $topic"),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 10.dp, top = 2.dp)
                        )
                    }
                    if (idx < subject.chapters.lastIndex) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            if (subject.syllabusImageUrl.isNotBlank() || subject.indexLink.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (subject.syllabusImageUrl.isNotBlank()) {
                        Button(
                            onClick = onViewImage,
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("View Sheet")
                        }
                        OutlinedButton(onClick = onDownloadImage, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                    }
                    if (subject.indexLink.isNotBlank()) {
                        Button(
                            onClick = onOpenIndexLink,
                            colors = ButtonDefaults.buttonColors(containerColor = AcademicNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Index")
                        }
                    }
                }
            }
        }
    }
}
