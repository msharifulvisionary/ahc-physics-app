package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Notice
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.SuccessEmerald
import com.example.ui.viewmodel.AppUiState
import com.example.util.DeepLinkContract
import com.example.util.OfflineDownloadEntry
import com.example.util.OfflineDownloadRepository
import java.util.Locale

enum class SearchScope(val key: String, val labelBn: String) {
    ALL("all", "সব"),
    NOTICES("notices", "নোটিশ"),
    TEACHERS("teachers", "শিক্ষক"),
    ROUTINE("routine", "রুটিন"),
    QUESTIONS("questions", "প্রশ্নপত্র"),
    SYLLABUS("syllabus", "সিলেবাস"),
    BOOKS("books", "বই ও নোট"),
    OFFLINE("offline", "অফলাইন")
}

data class UniversalSearchResult(
    val id: String,
    val scope: SearchScope,
    val title: String,
    val subtitle: String,
    val badge: String,
    val route: String? = null,
    val notice: Notice? = null,
    val offlineEntry: OfflineDownloadEntry? = null
)

fun buildUniversalSearchResults(
    uiState: AppUiState,
    offlineEntries: List<OfflineDownloadEntry>,
    rawQuery: String,
    scope: SearchScope
): List<UniversalSearchResult> {
    val q = rawQuery.trim().lowercase(Locale.US)
    if (q.isEmpty()) return emptyList()

    val results = mutableListOf<UniversalSearchResult>()

    if (scope == SearchScope.ALL || scope == SearchScope.NOTICES) {
        uiState.notices.forEach { n ->
            if (n.title.lowercase(Locale.US).contains(q) ||
                n.summary.lowercase(Locale.US).contains(q) ||
                n.body.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "notice_${n.id}",
                    scope = SearchScope.NOTICES,
                    title = n.title,
                    subtitle = n.publishedAt.ifBlank { n.summary },
                    badge = n.category.labelBn,
                    route = DeepLinkContract.noticeDetailRoute(n.id),
                    notice = n
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.TEACHERS) {
        uiState.teachers.forEach { t ->
            if (t.name.lowercase(Locale.US).contains(q) ||
                t.designation.lowercase(Locale.US).contains(q) ||
                t.phone.lowercase(Locale.US).contains(q) ||
                t.email.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "teacher_${t.id}",
                    scope = SearchScope.TEACHERS,
                    title = t.name,
                    subtitle = t.designation,
                    badge = "শিক্ষক",
                    route = DeepLinkContract.ROUTE_TEACHERS
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.ROUTINE) {
        val uniqueRoutines = (uiState.routines + uiState.routineScreenRoutines).distinctBy { it.id }
        uniqueRoutines.forEach { r ->
            if (r.subjectName.lowercase(Locale.US).contains(q) ||
                r.subjectCode.lowercase(Locale.US).contains(q) ||
                r.teacherName.lowercase(Locale.US).contains(q) ||
                r.roomNumber.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "routine_${r.id}",
                    scope = SearchScope.ROUTINE,
                    title = r.subjectName,
                    subtitle = "${r.startTime} - ${r.endTime} · ${r.teacherName}".trimEnd(' ', '·'),
                    badge = "রুটিন",
                    route = DeepLinkContract.ROUTE_ROUTINE
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.QUESTIONS) {
        uiState.questionPapers.forEach { qp ->
            if (qp.subjectName.lowercase(Locale.US).contains(q) ||
                qp.subjectCode.lowercase(Locale.US).contains(q) ||
                qp.examType.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "qp_${qp.id}",
                    scope = SearchScope.QUESTIONS,
                    title = qp.subjectName,
                    subtitle = "${qp.subjectCode} · ${qp.examDate}".trim(' ', '·'),
                    badge = "প্রশ্নপত্র",
                    route = DeepLinkContract.ROUTE_QUESTION_PAPERS
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.SYLLABUS) {
        uiState.syllabusSubjects.forEach { s ->
            if (s.subjectName.lowercase(Locale.US).contains(q) ||
                s.subjectCode.lowercase(Locale.US).contains(q) ||
                s.yearGroupLabel.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "syl_${s.id}",
                    scope = SearchScope.SYLLABUS,
                    title = s.subjectName,
                    subtitle = "${s.subjectCode} · ${s.yearGroupLabel}".trim(' ', '·'),
                    badge = "সিলেবাস",
                    route = DeepLinkContract.ROUTE_SYLLABUS
                )
            }
        }
        uiState.bookListSubjects.forEach { b ->
            if (b.subjectName.lowercase(Locale.US).contains(q) ||
                b.subjectCode.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "booklist_${b.id}",
                    scope = SearchScope.SYLLABUS,
                    title = b.subjectName,
                    subtitle = "${b.subjectCode} · ${b.yearGroupLabel}".trim(' ', '·'),
                    badge = "বুক লিস্ট",
                    route = DeepLinkContract.ROUTE_BOOKS
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.BOOKS) {
        uiState.studyNotes.forEach { note ->
            if (note.title.lowercase(Locale.US).contains(q) ||
                note.description.lowercase(Locale.US).contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "note_${note.id}",
                    scope = SearchScope.BOOKS,
                    title = note.title,
                    subtitle = note.date.ifBlank { note.description },
                    badge = "নোটস",
                    route = DeepLinkContract.ROUTE_MATERIALS
                )
            }
        }
    }

    if (scope == SearchScope.ALL || scope == SearchScope.OFFLINE) {
        offlineEntries.forEach { entry ->
            if (entry.title.lowercase(Locale.US).contains(q) ||
                entry.category.labelBn.contains(q)
            ) {
                results += UniversalSearchResult(
                    id = "offline_${entry.id}",
                    scope = SearchScope.OFFLINE,
                    title = entry.title,
                    subtitle = "${entry.category.labelBn} · ${OfflineDownloadRepository.formatBytes(entry.sizeBytes)}",
                    badge = "অফলাইন",
                    offlineEntry = entry
                )
            }
        }
    }

    return results.take(80)
}

@Composable
fun UniversalSearchScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onNavigateNotice: (Notice) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    var query by rememberSaveable { mutableStateOf("") }
    var selectedScope by rememberSaveable { mutableStateOf(SearchScope.ALL) }
    val offlineEntries = remember { OfflineDownloadRepository.listDownloads(context) }

    val results = remember(uiState, offlineEntries, query, selectedScope) {
        buildUniversalSearchResults(uiState, offlineEntries, query, selectedScope)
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
                .testTag("universal_search_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "header") {
                MidnightHeaderBanner(
                    titleEn = "Quick Search",
                    titleBn = "নোটিশ, শিক্ষক, রুটিন, প্রশ্নপত্র ও বই খুঁজুন",
                    leading = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                )
            }

            item(key = "search_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(19.dp))
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "বিষয়, কোড, শিক্ষক বা নোটিশ লিখুন...",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("universal_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SearchScope.entries.forEach { scope ->
                            val selected = selectedScope == scope
                            FilterChip(
                                selected = selected,
                                onClick = { selectedScope = scope },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcademicNavy,
                                    selectedLabelColor = Color.White,
                                    containerColor = CardSurface
                                ),
                                label = {
                                    Text(
                                        text = scope.labelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("search_scope_${scope.key}")
                            )
                        }
                    }
                }
            }

            if (query.isBlank()) {
                item(key = "quick_hint") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Search,
                        titleEn = "Quick Search",
                        titleBn = "দ্রুত সার্চ করুন",
                        description = "একটি শব্দ বা বিষয় কোড লিখলেই নোটিশ, শিক্ষক, রুটিন, প্রশ্নপত্র, সিলেবাস, বই ও অফলাইন ফাইল দেখা যাবে।"
                    )
                }
            } else if (results.isEmpty()) {
                item(key = "no_match") {
                    EmptyAcademicStateCard(
                        icon = Icons.Rounded.Search,
                        titleEn = "No Results",
                        titleBn = "কোনো ফলাফল পাওয়া যায়নি",
                        description = "\"$query\" এর সাথে মিলে এমন কিছু পাওয়া যায়নি। অন্য শব্দ বা ফিল্টার চেষ্টা করুন।"
                    )
                }
            } else {
                items(results, key = { it.id }) { item ->
                    val (icon, bg) = scopeVisual(item.scope)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    item.offlineEntry != null ->
                                        OfflineDownloadRepository.openEntry(context, item.offlineEntry)
                                    item.notice != null ->
                                        onNavigateNotice(item.notice)
                                    item.route != null ->
                                        onNavigateRoute(item.route)
                                }
                            }
                            .testTag("search_result_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AcademicNavy,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 10.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = bg.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = bg,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun scopeVisual(scope: SearchScope): Pair<ImageVector, Color> = when (scope) {
    SearchScope.NOTICES -> Icons.Rounded.Campaign to AcademicTealDeep
    SearchScope.TEACHERS -> Icons.Rounded.Groups to SuccessEmerald
    SearchScope.ROUTINE -> Icons.Rounded.CalendarMonth to AcademicNavy
    SearchScope.QUESTIONS -> Icons.Rounded.Quiz to AcademicCyan
    SearchScope.SYLLABUS -> Icons.AutoMirrored.Rounded.MenuBook to PracticalIndigo
    SearchScope.BOOKS -> Icons.Rounded.Description to AcademicNavy
    SearchScope.OFFLINE -> Icons.Rounded.DownloadDone to AcademicTealDeep
    SearchScope.ALL -> Icons.Rounded.Search to AcademicNavy
}
