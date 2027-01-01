package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.UrgentCrimson
import com.example.util.OfflineDocCategory
import com.example.util.OfflineDownloadEntry
import com.example.util.OfflineDownloadRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineDownloadsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    var allEntries by remember { mutableStateOf(OfflineDownloadRepository.listDownloads(context)) }
    var selectedCategory by remember { mutableStateOf<OfflineDocCategory?>(null) }
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<OfflineDownloadEntry?>(null) }

    val filtered = remember(allEntries, selectedCategory, query) {
        val q = query.trim().lowercase(Locale.US)
        allEntries.filter { entry ->
            val matchCat = selectedCategory == null || entry.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                entry.title.lowercase(Locale.US).contains(q) ||
                entry.category.labelBn.contains(q)
            matchCat && matchQuery
        }
    }

    val totalBytes = remember(allEntries) { allEntries.sumOf { it.sizeBytes } }
    val dateFmt = remember { SimpleDateFormat("d MMM yyyy", Locale.US) }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = {
                Text(
                    text = "ফাইল মুছবেন?",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AnekBanglaFont)
                )
            },
            text = {
                Text(
                    text = "\"${entry.title}\" অফলাইন স্টোরেজ থেকে মুছে ফেলা হবে।",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        OfflineDownloadRepository.deleteEntry(context, entry)
                        allEntries = OfflineDownloadRepository.listDownloads(context)
                        pendingDelete = null
                    }
                ) {
                    Text("মুছে ফেলুন", color = UrgentCrimson, fontFamily = AnekBanglaFont)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("বাতিল", fontFamily = AnekBanglaFont)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("offline_downloads_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                MidnightHeaderBanner(
                    titleEn = "Offline Downloads",
                    titleBn = "অফলাইন পিডিএফ, প্রশ্নপত্র ও নোটস",
                    leading = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    trailing = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = OfflineDownloadRepository.formatBytes(totalBytes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FrauncesFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                )
            }

            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        placeholder = {
                            Text(
                                text = "সেভ করা ফাইল খুঁজুন...",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_downloads_search")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicNavy,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface
                            ),
                            label = {
                                Text("সব (${allEntries.size})", style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont))
                            }
                        )
                        OfflineDocCategory.entries.forEach { cat ->
                            val count = allEntries.count { it.category == cat }
                            if (count > 0 || cat != OfflineDocCategory.OTHER) {
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcademicTealDeep,
                                        selectedLabelColor = Color.White,
                                        containerColor = CardSurface
                                    ),
                                    label = {
                                        Text("${cat.labelBn} ($count)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = AnekBanglaFont))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.DownloadDone,
                        titleEn = if (allEntries.isEmpty()) "No Offline Files" else "No Matches",
                        titleBn = if (allEntries.isEmpty()) "কোনো অফলাইন ফাইল নেই" else "মিল পাওয়া যায়নি",
                        description = if (allEntries.isEmpty()) {
                            "PDF বই, প্রশ্নপত্র বা নোটস ডাউনলোড করলে অফলাইনে পড়ার জন্য এখানে জমা থাকবে।"
                        } else {
                            "অন্য শব্দ বা ক্যাটাগরি দিয়ে চেষ্টা করুন।"
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    val (catIcon, catBg) = when (entry.category) {
                        OfflineDocCategory.BOOK -> Icons.Rounded.PictureAsPdf to AcademicNavy
                        OfflineDocCategory.QUESTION -> Icons.Rounded.Quiz to AcademicCyan
                        OfflineDocCategory.NOTE -> Icons.Rounded.Description to PracticalIndigo
                        OfflineDocCategory.OTHER -> Icons.Rounded.FolderOpen to AcademicTealDeep
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_entry_${entry.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(catBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(catIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AcademicNavy,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.category.labelBn} · ${OfflineDownloadRepository.formatBytes(entry.sizeBytes)} · ${dateFmt.format(Date(entry.savedAtEpochMs))}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = { OfflineDownloadRepository.openEntry(context, entry) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = AcademicTealTint,
                                        contentColor = AcademicTealDeep
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("খুলুন", fontFamily = AnekBanglaFont, fontSize = 12.sp)
                                }
                                IconButton(onClick = { OfflineDownloadRepository.shareEntry(context, entry) }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share", tint = AcademicNavy)
                                }
                                IconButton(onClick = { pendingDelete = entry }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = UrgentCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
