package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AcademicYear
import com.example.domain.model.ChapterProgressSummary
import com.example.domain.model.ExamInfo
import com.example.domain.model.StudentProfile
import com.example.domain.model.StudyTargetPlan
import com.example.domain.model.SubjectProgressSummary
import com.example.domain.model.TopicProgressStatus
import com.example.domain.model.TrackedTopicItem
import com.example.domain.model.UserPreferences
import com.example.ui.components.AcademicDialogActionRow
import com.example.ui.components.AcademicStyledDialog
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun StudentSyllabusTrackerContent(
    subjectSummaries: List<SubjectProgressSummary>,
    focusedSubjectId: String?,
    onSetTopicStatus: (topicKey: String, subjectId: String, chapterIndex: Int, topicIndex: Int, status: TopicProgressStatus) -> Unit,
    onBulkSetChapterCompleted: (subjectId: String, chapterIndex: Int, topicKeys: List<String>, markCompleted: Boolean) -> Unit,
    onSaveChapterNote: (chapterKey: String, noteText: String) -> Unit,
    onSyncSyllabus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterStatusCode by rememberSaveable { mutableStateOf("ALL") }
    var expandedSubjectIds by remember(focusedSubjectId, subjectSummaries) {
        mutableStateOf(
            when {
                focusedSubjectId != null -> setOf(focusedSubjectId)
                subjectSummaries.isNotEmpty() -> setOf(subjectSummaries.first().subjectId)
                else -> emptySet()
            }
        )
    }
    var expandedChapterKeys by remember(focusedSubjectId) {
        mutableStateOf<Set<String>>(emptySet())
    }
    var editingNoteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    editingNoteTarget?.let { (chapterKey, existingNote) ->
        ChapterNoteEditorDialog(
            initialNote = existingNote,
            onDismiss = { editingNoteTarget = null },
            onSave = { newText ->
                onSaveChapterNote(chapterKey, newText)
                editingNoteTarget = null
            }
        )
    }

    val filteredSubjects = remember(subjectSummaries, searchQuery, filterStatusCode) {
        val q = searchQuery.trim().lowercase()
        subjectSummaries.mapNotNull { subj ->
            val subjectMatches = q.isEmpty() ||
                subj.subjectName.lowercase().contains(q) ||
                subj.subjectCode.lowercase().contains(q)

            val filteredChapters = subj.chapters.mapNotNull { ch ->
                val chapterMatches = q.isEmpty() || ch.title.lowercase().contains(q)
                val matchingTopics = ch.topics.filter { tp ->
                    val statusMatch = when (filterStatusCode) {
                        TopicProgressStatus.PENDING.code -> tp.status == TopicProgressStatus.PENDING
                        TopicProgressStatus.REVIEW.code -> tp.status == TopicProgressStatus.REVIEW
                        TopicProgressStatus.COMPLETED.code -> tp.status == TopicProgressStatus.COMPLETED
                        else -> true
                    }
                    val textMatch = subjectMatches || chapterMatches || tp.title.lowercase().contains(q)
                    statusMatch && textMatch
                }
                if (matchingTopics.isEmpty() && (q.isNotEmpty() || filterStatusCode != "ALL")) {
                    null
                } else {
                    ch.copy(topics = matchingTopics)
                }
            }
            if (filteredChapters.isEmpty()) null else subj.copy(chapters = filteredChapters)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (subjectSummaries.isEmpty()) {
            EmptyAcademicStateCard(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                titleEn = "No Syllabus Subjects",
                titleBn = "এই বর্ষের বিষয় সূচি পাওয়া যায়নি",
                actionLabel = "সিলেবাস সিঙ্ক করুন",
                onActionClick = onSyncSyllabus
            )
            return
        }

        // Search + Filter Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "বিষয়, অধ্যায় বা টপিক খুঁজুন...",
                            fontFamily = AnekBanglaFont,
                            fontSize = 12.5.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = AcademicTealDeep)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    colors = portalFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_syllabus_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val filters = listOf(
                        "ALL" to "সব",
                        TopicProgressStatus.PENDING.code to "বাকি",
                        TopicProgressStatus.REVIEW.code to "রিভিশন",
                        TopicProgressStatus.COMPLETED.code to "সম্পন্ন"
                    )
                    filters.forEach { (code, label) ->
                        FilterChip(
                            selected = filterStatusCode == code,
                            onClick = { filterStatusCode = code },
                            label = {
                                Text(label, fontFamily = AnekBanglaFont, fontSize = 12.sp)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicNavy,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurfaceTinted,
                                labelColor = InkPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("portal_filter_chip_$code")
                        )
                    }
                }
            }
        }

        if (filteredSubjects.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ফিল্টার অনুযায়ী কোনো টপিক পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                    color = InkMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            filteredSubjects.forEach { subject ->
                val isSubjectExpanded = subject.subjectId in expandedSubjectIds ||
                    searchQuery.isNotBlank() ||
                    filterStatusCode != "ALL"

                SubjectTrackerCard(
                    subject = subject,
                    expanded = isSubjectExpanded,
                    expandedChapterKeys = expandedChapterKeys,
                    forceExpandChapters = searchQuery.isNotBlank() || filterStatusCode != "ALL",
                    onToggleSubject = {
                        expandedSubjectIds = if (subject.subjectId in expandedSubjectIds) {
                            expandedSubjectIds - subject.subjectId
                        } else {
                            expandedSubjectIds + subject.subjectId
                        }
                    },
                    onToggleChapter = { chKey ->
                        expandedChapterKeys = if (chKey in expandedChapterKeys) {
                            expandedChapterKeys - chKey
                        } else {
                            expandedChapterKeys + chKey
                        }
                    },
                    onSetTopicStatus = onSetTopicStatus,
                    onBulkSetChapterCompleted = onBulkSetChapterCompleted,
                    onOpenNoteEditor = { chKey, existing ->
                        editingNoteTarget = chKey to existing
                    }
                )
            }
        }
    }
}

@Composable
private fun SubjectTrackerCard(
    subject: SubjectProgressSummary,
    expanded: Boolean,
    expandedChapterKeys: Set<String>,
    forceExpandChapters: Boolean,
    onToggleSubject: () -> Unit,
    onToggleChapter: (String) -> Unit,
    onSetTopicStatus: (String, String, Int, Int, TopicProgressStatus) -> Unit,
    onBulkSetChapterCompleted: (String, Int, List<String>, Boolean) -> Unit,
    onOpenNoteEditor: (String, String) -> Unit
) {
    val pct = (subject.percent * 100f).roundToInt()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (expanded) AcademicTealDeep.copy(alpha = 0.55f) else SlateBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_subject_card_${subject.subjectId}")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleSubject)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (subject.subjectCode.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AcademicNavyTint
                            ) {
                                Text(
                                    text = subject.subjectCode,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (pct >= 100) SuccessEmeraldTint else AcademicTealTint
                        ) {
                            Text(
                                text = "$pct% সম্পন্ন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = if (pct >= 100) SuccessEmerald else AcademicTealDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subject.subjectName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "অধ্যায় ${subject.completedChapters}/${subject.totalChapters} • টপিক ${subject.completedTopics}/${subject.totalTopics}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = AcademicNavy
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subject.chapters.forEach { chapter ->
                        val chExpanded = forceExpandChapters || chapter.chapterKey in expandedChapterKeys
                        ChapterTrackerAccordion(
                            chapter = chapter,
                            expanded = chExpanded,
                            onToggle = { onToggleChapter(chapter.chapterKey) },
                            onSetTopicStatus = onSetTopicStatus,
                            onBulkToggle = { markDone ->
                                onBulkSetChapterCompleted(
                                    chapter.subjectId,
                                    chapter.chapterIndex,
                                    chapter.topics.map { it.topicKey },
                                    markDone
                                )
                            },
                            onOpenNote = { onOpenNoteEditor(chapter.chapterKey, chapter.noteText) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterTrackerAccordion(
    chapter: ChapterProgressSummary,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSetTopicStatus: (String, String, Int, Int, TopicProgressStatus) -> Unit,
    onBulkToggle: (Boolean) -> Unit,
    onOpenNote: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(0.8.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_chapter_${chapter.chapterKey}")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "${chapter.completedTopics}/${chapter.totalTopics} টপিক সম্পন্ন" +
                            if (chapter.noteText.isNotBlank()) " • নোট সংরক্ষিত" else "",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.sp
                        ),
                        color = if (chapter.isCompleted) SuccessEmerald else InkMuted
                    )
                }
                IconButton(onClick = onOpenNote) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "Edit chapter note",
                        tint = if (chapter.noteText.isNotBlank()) AcademicTealDeep else InkMuted
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = InkMuted
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val allDone = chapter.isCompleted
                        TextButton(
                            onClick = { onBulkToggle(!allDone) },
                            modifier = Modifier.testTag("portal_bulk_chapter_${chapter.chapterKey}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = AcademicTealDeep
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (allDone) "সব আনচেক করুন" else "অধ্যায়ের সব টপিক সম্পন্ন",
                                fontFamily = AnekBanglaFont,
                                fontSize = 12.sp,
                                color = AcademicTealDeep
                            )
                        }
                    }

                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))

                    chapter.topics.forEach { topic ->
                        TopicChecklistRow(
                            topic = topic,
                            onCheckboxToggle = { checked ->
                                val next = if (checked) TopicProgressStatus.COMPLETED else TopicProgressStatus.PENDING
                                onSetTopicStatus(
                                    topic.topicKey,
                                    topic.subjectId,
                                    topic.chapterIndex,
                                    topic.topicIndex,
                                    next
                                )
                            },
                            onCycleStatus = {
                                onSetTopicStatus(
                                    topic.topicKey,
                                    topic.subjectId,
                                    topic.chapterIndex,
                                    topic.topicIndex,
                                    topic.status.nextStatus()
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopicChecklistRow(
    topic: TrackedTopicItem,
    onCheckboxToggle: (Boolean) -> Unit,
    onCycleStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDone = topic.status == TopicProgressStatus.COMPLETED
    val (chipBg, chipFg) = when (topic.status) {
        TopicProgressStatus.COMPLETED -> SuccessEmeraldTint to SuccessEmerald
        TopicProgressStatus.REVIEW -> AmberWarmTint to AmberWarm
        TopicProgressStatus.PENDING -> Color.White to InkMuted
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isDone,
            onCheckedChange = onCheckboxToggle,
            colors = CheckboxDefaults.colors(
                checkedColor = SuccessEmerald,
                uncheckedColor = InkMuted
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("portal_topic_checkbox_${topic.topicKey}")
        )
        Text(
            text = topic.title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = AnekBanglaFont,
                fontSize = 12.5.sp,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = if (isDone) InkMuted else InkPrimary,
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp)
        )
        Surface(
            onClick = onCycleStatus,
            shape = RoundedCornerShape(50),
            color = chipBg,
            border = BorderStroke(0.8.dp, if (topic.status == TopicProgressStatus.PENDING) SlateBorder else chipFg.copy(alpha = 0.4f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("portal_topic_status_pill_${topic.topicKey}")
        ) {
            Text(
                text = topic.status.labelBn,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp
                ),
                color = chipFg,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun ChapterNoteEditorDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var noteText by remember { mutableStateOf(initialNote) }
    AcademicStyledDialog(
        onDismissRequest = onDismiss,
        title = "অধ্যায়ের ব্যক্তিগত নোট",
        icon = Icons.Rounded.EditNote,
        footer = {
            AcademicDialogActionRow(
                primaryText = "সংরক্ষণ",
                onPrimaryClick = { onSave(noteText) },
                secondaryText = "বাতিল",
                onSecondaryClick = onDismiss
            )
        }
    ) {
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = {
                Text("সূত্র, গুরুত্বপূর্ণ প্রশ্ন বা রিভিশন নোট লিখুন...", fontFamily = AnekBanglaFont, fontSize = 12.5.sp)
            },
            minLines = 3,
            maxLines = 6,
            colors = portalFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("portal_chapter_note_input")
        )
    }
}

@Composable
fun StudentTargetAndProfileContent(
    profile: StudentProfile,
    targetPlan: StudyTargetPlan,
    upcomingExams: List<ExamInfo>,
    onSaveTarget: (StudyTargetPlan) -> Unit,
    onUpdateProfile: (fullName: String, session: String, year: AcademicYear, roll: String, regNo: String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var examTitle by remember(targetPlan) { mutableStateOf(targetPlan.targetExamTitle) }
    var examDateIso by remember(targetPlan) { mutableStateOf(targetPlan.targetExamDateIso) }
    var dailyGoal by remember(targetPlan) { mutableIntStateOf(targetPlan.dailyTopicGoal.coerceIn(1, 30)) }
    var weeklyGoal by remember(targetPlan) { mutableIntStateOf(targetPlan.weeklyChapterGoal.coerceIn(1, 20)) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    if (showEditProfileDialog) {
        EditStudentProfileDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, session, year, roll, regNo ->
                onUpdateProfile(name, session, year, roll, regNo)
                showEditProfileDialog = false
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AcademicStyledDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = "লগআউট নিশ্চিত করুন",
            icon = Icons.AutoMirrored.Rounded.Logout,
            footer = {
                AcademicDialogActionRow(
                    primaryText = "লগআউট",
                    onPrimaryClick = {
                        showLogoutConfirmDialog = false
                        onLogout()
                    },
                    primaryColor = UrgentCrimson,
                    secondaryText = "থাকুন",
                    onSecondaryClick = { showLogoutConfirmDialog = false }
                )
            }
        ) {
            Text(
                text = "আপনার সংরক্ষিত প্রোফাইল ও সিলেবাস অগ্রগতি নিরাপদ থাকবে। পরবর্তীতে পুনরায় লগইন করে দেখতে পারবেন।",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                color = InkPrimary
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Target Planner Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("portal_target_planner_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AcademicTealTint,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "স্টাডি টার্গেট ও পরীক্ষার পরিকল্পনা",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = "দৈনিক লক্ষ্য ও পরীক্ষার তারিখ নির্ধারণ করুন",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            ),
                            color = InkMuted
                        )
                    }
                }

                if (upcomingExams.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "আসন্ন পরীক্ষা থেকে নির্বাচন করুন",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = AcademicNavy
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            upcomingExams.take(4).forEach { exam ->
                                FilterChip(
                                    selected = examDateIso == exam.examDateIso && examTitle == exam.title,
                                    onClick = {
                                        examTitle = exam.title
                                        examDateIso = exam.examDateIso
                                    },
                                    label = {
                                        Text(
                                            text = "${exam.title} (${exam.examDateIso})",
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.5.sp
                                        )
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = examTitle,
                    onValueChange = { examTitle = it },
                    label = { Text("টার্গেট পরীক্ষার নাম", fontFamily = AnekBanglaFont, fontSize = 12.5.sp) },
                    placeholder = { Text("যেমন: ২য় বর্ষ ফাইনাল পরীক্ষা", fontFamily = AnekBanglaFont, fontSize = 12.sp) },
                    singleLine = true,
                    colors = portalFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_exam_title_input")
                )

                // Exam Date Picker Trigger + Quick Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            val initDate = runCatching { LocalDate.parse(examDateIso) }
                                .getOrDefault(LocalDate.now().plusDays(30))
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    examDateIso = LocalDate.of(y, m + 1, d).toString()
                                },
                                initDate.year,
                                initDate.monthValue - 1,
                                initDate.dayOfMonth
                            ).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = CardSurfaceTinted,
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("portal_pick_exam_date_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = AcademicTealDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (examDateIso.isNotBlank()) "তারিখ: $examDateIso" else "পরীক্ষার তারিখ বাছুন",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = AcademicNavy
                            )
                        }
                    }

                    if (examDateIso.isNotBlank()) {
                        IconButton(
                            onClick = { examDateIso = "" },
                            modifier = Modifier.testTag("portal_clear_exam_date_button")
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear exam date", tint = InkMuted)
                        }
                    }
                }

                // Daily & Weekly Goal Steppers
                GoalStepperRow(
                    title = "দৈনিক টপিক টার্গেট",
                    subtitle = "প্রতিদিন কতটি টপিক শেষ করতে চান",
                    value = dailyGoal,
                    unitLabel = "টপিক",
                    onDecrement = { if (dailyGoal > 1) dailyGoal-- },
                    onIncrement = { if (dailyGoal < 30) dailyGoal++ },
                    tagPrefix = "daily_goal"
                )

                GoalStepperRow(
                    title = "সাপ্তাহিক অধ্যায় টার্গেট",
                    subtitle = "প্রতি সপ্তাহে কতটি অধ্যায় শেষ করতে চান",
                    value = weeklyGoal,
                    unitLabel = "অধ্যায়",
                    onDecrement = { if (weeklyGoal > 1) weeklyGoal-- },
                    onIncrement = { if (weeklyGoal < 20) weeklyGoal++ },
                    tagPrefix = "weekly_goal"
                )

                Button(
                    onClick = {
                        onSaveTarget(
                            targetPlan.copy(
                                targetExamDateIso = examDateIso,
                                targetExamTitle = examTitle,
                                dailyTopicGoal = dailyGoal,
                                weeklyChapterGoal = weeklyGoal
                            )
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcademicTealDeep,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_save_target_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "টার্গেট সংরক্ষণ করুন",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }

        // 2. Student Profile Info Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("portal_profile_details_card")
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
                        color = AcademicNavyTint,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = AcademicNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "শিক্ষার্থী প্রোফাইল তথ্য",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = AcademicNavy
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (profile.isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (profile.isCloudSynced) SuccessEmerald else InkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (profile.isCloudSynced) "ক্লাউড সিঙ্ক সক্রিয়" else "অফলাইন লোকাল প্রোফাইল",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp
                                ),
                                color = if (profile.isCloudSynced) SuccessEmerald else InkMuted
                            )
                        }
                    }
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("portal_edit_profile_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = AcademicTealDeep)
                    }
                }

                HorizontalDivider(color = SlateBorder)

                ProfileDetailRow("পূর্ণ নাম", profile.fullName)
                ProfileDetailRow("ইউজারনেম", profile.username)
                ProfileDetailRow("বর্ষ (Year)", profile.academicYear.labelBn)
                ProfileDetailRow("সেশন", profile.academicSession)
                ProfileDetailRow("রোল নম্বর", profile.rollNumber)
                ProfileDetailRow("রেজিস্ট্রেশন নম্বর", profile.registrationNumber)

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = { showLogoutConfirmDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UrgentCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "অ্যাকাউন্ট থেকে লগআউট",
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalStepperRow(
    title: String,
    subtitle: String,
    value: Int,
    unitLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(0.8.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = AcademicNavy
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkMuted
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.testTag("${tagPrefix}_decrement")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = AcademicNavy)
                }
                Text(
                    text = "$value $unitLabel",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = AcademicTealDeep,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag("${tagPrefix}_increment")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = AcademicNavy)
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
            text = value.ifBlank { "--" },
            style = MaterialTheme.typography.labelLarge.copy(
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
private fun EditStudentProfileDialog(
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
                colors = portalFieldColors(),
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
                    colors = portalFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = regNo,
                    onValueChange = { regNo = it },
                    label = { Text("রেজিস্ট্রেশন", fontFamily = AnekBanglaFont, fontSize = 12.sp) },
                    singleLine = true,
                    colors = portalFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
