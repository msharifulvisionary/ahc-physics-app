package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.remote.AppEndpoints
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.AcademicYear
import com.example.domain.model.ClassRoutine
import com.example.domain.model.ClassType
import com.example.domain.model.HolidayScheduleLogic
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyAcademicStateCard
import com.example.ui.components.MidnightHeaderBanner
import com.example.ui.components.RoutineClassCard
import com.example.ui.components.SyncStatusChip
import com.example.ui.components.TeacherClassDetailDialog
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyTint
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCanvas
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import com.example.ui.theme.bilingualText
import com.example.ui.viewmodel.AppUiState
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun RoutineScreen(
    uiState: AppUiState,
    onPreviewYear: (AcademicYear) -> Unit,
    onSaveDefaultYear: (AcademicYear) -> Unit,
    onTogglePracticalSeparately: (Boolean) -> Unit,
    onToggleTeacherAndRoom: (Boolean) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSelectDay: (DayOfWeek) -> Unit,
    onSyncNow: () -> Unit,
    onOpenInAppLink: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var typeFilter by rememberSaveable { mutableStateOf("all") }
    var selectedRoutineDetail by remember { mutableStateOf<Pair<ClassRoutine, Int>?>(null) }
    var showRoutineSettingsDialog by rememberSaveable { mutableStateOf(false) }

    val todayDate = LocalDate.now()
    val today = todayDate.dayOfWeek
    val selectedDate = uiState.selectedDate
    val isViewingToday = selectedDate == todayDate
    val holidayStatus = uiState.selectedDateHolidayStatus

    val rawDayRoutines = uiState.routineScreenRoutines.filter { it.dayOfWeek == selectedDate.dayOfWeek.value }
    val dayHighlight = AcademicScheduleLogic.resolveTodayHighlight(rawDayRoutines)
    val orderedDayRoutines = dayHighlight.orderedToday

    val filtered = when (typeFilter) {
        "theory" -> orderedDayRoutines.filter { it.classType == ClassType.THEORY }
        "practical" -> orderedDayRoutines.filter { it.classType == ClassType.PRACTICAL }
        else -> orderedDayRoutines
    }
    val highlight = if (isViewingToday) dayHighlight else null

    val theoryList = filtered.filter { it.classType == ClassType.THEORY }
    val practicalList = filtered.filter { it.classType == ClassType.PRACTICAL }

    selectedRoutineDetail?.let { (routine, periodNo) ->
        TeacherClassDetailDialog(
            routine = routine,
            periodNumber = periodNo,
            onDismiss = { selectedRoutineDetail = null }
        )
    }

    if (showRoutineSettingsDialog) {
        RoutineSettingsDialog(
            currentDefaultYear = uiState.preferences.academicYear,
            showPracticalSeparately = uiState.preferences.showPracticalSeparately,
            showTeacherAndRoom = uiState.preferences.showTeacherAndRoom,
            onSaveDefaultYear = onSaveDefaultYear,
            onTogglePracticalSeparately = onTogglePracticalSeparately,
            onToggleTeacherAndRoom = onToggleTeacherAndRoom,
            onDismiss = { showRoutineSettingsDialog = false }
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
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            item {
                MidnightHeaderBanner(
                    titleEn = "Class Routine",
                    titleBn = "ক্লাস রুটিন • ${uiState.routineBrowsingYear.labelBn}",
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                IconButton(
                                    onClick = { showRoutineSettingsDialog = true },
                                    modifier = Modifier.testTag("routine_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Routine Settings",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            SyncStatusChip(
                                metadata = uiState.syncMetadata,
                                isSyncing = uiState.isSyncing,
                                onClick = onSyncNow,
                                onDarkBanner = true
                            )
                        }
                    },
                    footerContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ডিফল্ট বর্ষ: ${uiState.preferences.academicYear.labelBn}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.sp
                                ),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Surface(
                                onClick = { showRoutineSettingsDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                color = AcademicTeal.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, SkyHighlight.copy(alpha = 0.3f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "পরিবর্তন",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                )
            }

            // 1. Segmented Academic Year Container (Default Year marked with golden dot)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AcademicYear.entries.forEach { year ->
                            val selected = uiState.routineBrowsingYear == year
                            val isSavedDefault = uiState.preferences.academicYear == year
                            Surface(
                                onClick = { onPreviewYear(year) },
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) AcademicTealDeep else Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("routine_year_chip_${year.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = year.labelBn,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontSize = 11.5.sp
                                        ),
                                        color = if (selected) Color.White else AcademicNavy,
                                        maxLines = 1
                                    )
                                    if (isSavedDefault) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFACC15))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick "Save as Default" bar when browsing a non-default year
            if (uiState.routineBrowsingYear != uiState.preferences.academicYear) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AcademicTealTint.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${uiState.routineBrowsingYear.labelBn} প্রিভিউ • ডিফল্ট: ${uiState.preferences.academicYear.labelBn}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = AcademicNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onSaveDefaultYear(uiState.routineBrowsingYear) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("routine_save_default_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdded,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ডিফল্ট সেভ",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Centered Day & Bengali Date Stepper (< | বুধবার [আজ] / ৩০ ডিসেম্বর, ২০২৬ | >)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardSurface,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = { onSelectDate(selectedDate.minusDays(1)) },
                            modifier = Modifier.testTag("routine_prev_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous day",
                                tint = AcademicNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = AcademicScheduleLogic.dayOnlyBn(selectedDate.dayOfWeek),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.5.sp
                                ),
                                color = AcademicNavy
                            )
                            if (isViewingToday) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFACC15),
                                    modifier = Modifier.clickable { onSelectDate(todayDate) }
                                ) {
                                    Text(
                                        text = "আজ",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 9.5.sp
                                        ),
                                        color = AcademicNavy,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { onSelectDate(todayDate) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = AcademicTealTint,
                                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.3f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "আজকে ফিরুন",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 9.5.sp
                                        ),
                                        color = AcademicTealDeep,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = AcademicScheduleLogic.formatBengaliFullDate(selectedDate),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardSurface,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        IconButton(
                            onClick = { onSelectDate(selectedDate.plusDays(1)) },
                            modifier = Modifier.testTag("routine_next_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next day",
                                tint = AcademicNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 3. Evenly Spaced 7-Day Selector Container
            item {
                val weekDisplayOrder = listOf(
                    DayOfWeek.SATURDAY,
                    DayOfWeek.SUNDAY,
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        weekDisplayOrder.forEach { day ->
                            val selected = day == selectedDate.dayOfWeek
                            val isTodayDay = day == today
                            val bgColor = when {
                                selected -> AcademicTealDeep
                                isTodayDay -> Color(0xFFFEF08A)
                                else -> Color.Transparent
                            }
                            Surface(
                                onClick = { onSelectDay(day) },
                                shape = RoundedCornerShape(9.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("routine_day_chip_${day.value}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = AcademicScheduleLogic.dayShortBn(day),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected || isTodayDay) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (selected) Color.White else AcademicNavy,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Holiday / Weekend Priority Check (Matching Screenshot 1!)
            when {
                holidayStatus.fullDayReasons.isNotEmpty() -> {
                    item {
                        FullDayHolidayCard(
                            date = selectedDate,
                            reasons = holidayStatus.fullDayReasons
                        )
                    }
                }
                holidayStatus.isWeekend -> {
                    item {
                        WeeklyOffDayCard(dayOfWeek = selectedDate.dayOfWeek)
                    }
                }
                else -> {
                    // Theory / Practical filter chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("all", "সব ক্লাস • All", null),
                                Triple("theory", "তত্ত্বীয় • Theory", null),
                                Triple("practical", "ব্যবহারিক • Practical", Icons.Rounded.Science)
                            ).forEach { (key, label, icon) ->
                                val selected = typeFilter == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { typeFilter = key },
                                    leadingIcon = icon?.let {
                                        {
                                            Icon(
                                                imageVector = it,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AcademicTealTint,
                                        selectedLabelColor = AcademicTealDeep,
                                        containerColor = CardSurface
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = SlateBorder,
                                        selectedBorderColor = AcademicTeal
                                    ),
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = AnekBanglaFont)
                                        )
                                    },
                                    modifier = Modifier.testTag("routine_type_filter_$key")
                                )
                            }
                        }
                    }

                    // Optional Holiday info note if applicable
                    holidayStatus.optionalHolidayNote?.let { note ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AmberWarmTint,
                                border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    // Partial-Day Suspension Alert Banner if partial holidays exist for selected date
                    if (holidayStatus.partialHolidays.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = UrgentCrimsonTint,
                                border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "আংশিক ক্লাস বন্ধের বিজ্ঞপ্তি",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = UrgentCrimson
                                    )
                                    holidayStatus.partialHolidays.forEach { partial ->
                                        val timeWindow = listOfNotNull(
                                            partial.startTime.takeIf { it.isNotBlank() },
                                            partial.endTime.takeIf { it.isNotBlank() }
                                        ).joinToString(" – ")
                                        Text(
                                            text = if (timeWindow.isNotBlank()) {
                                                "• ${partial.title} ($timeWindow)"
                                            } else {
                                                "• ${partial.title}"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                            color = AcademicNavy
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Class Routine Cards with Period Badges + Teacher Profile Avatars + Partial Holiday Checks
                    if (filtered.isEmpty()) {
                        item {
                            EmptyAcademicStateCard(
                                icon = Icons.Rounded.CalendarToday,
                                titleEn = "No Scheduled Classes",
                                titleBn = "এই দিনে কোনো ক্লাস নির্ধারিত নেই",
                                actionLabel = "ওয়েবসাইটে রুটিন দেখুন",
                                onActionClick = {
                                    onOpenInAppLink(
                                        AppEndpoints.routineUrlForYear(uiState.routineBrowsingYear.code),
                                        "Class Routine"
                                    )
                                }
                            )
                        }
                    } else if (typeFilter == "all" && uiState.preferences.showPracticalSeparately && practicalList.isNotEmpty()) {
                        val theoryCount = theoryList.size
                        if (theoryList.isNotEmpty()) {
                            item {
                                BilingualSectionHeader(
                                    titleEn = "Theoretical Classes ($theoryCount)",
                                    titleBn = "তত্ত্বীয় ক্লাস"
                                )
                            }
                            itemsIndexed(
                                items = theoryList,
                                key = { index, item -> "routine_theory_${index}_${item.id}" }
                            ) { index, routine ->
                                val periodNo = index + 1
                                val partialMatch = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                    routine,
                                    holidayStatus.partialHolidays
                                )
                                RoutineClassCard(
                                    routine = routine,
                                    isCurrent = routine.id == highlight?.currentClass?.id,
                                    isNext = highlight?.currentClass == null && routine.id == highlight?.nextClass?.id,
                                    showTeacherAndRoom = uiState.preferences.showTeacherAndRoom,
                                    periodNumber = periodNo,
                                    cancelledReason = partialMatch?.title,
                                    onClick = { selectedRoutineDetail = routine to periodNo }
                                )
                            }
                        }
                        item {
                            BilingualSectionHeader(
                                titleEn = "Practical Classes (${practicalList.size})",
                                titleBn = "ব্যবহারিক ক্লাস"
                            )
                        }
                        itemsIndexed(
                            items = practicalList,
                            key = { index, item -> "routine_practical_${index}_${item.id}" }
                        ) { index, routine ->
                            val periodNo = theoryCount + index + 1
                            val partialMatch = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                routine,
                                holidayStatus.partialHolidays
                            )
                            RoutineClassCard(
                                routine = routine,
                                isCurrent = routine.id == highlight?.currentClass?.id,
                                isNext = highlight?.currentClass == null && routine.id == highlight?.nextClass?.id,
                                showTeacherAndRoom = uiState.preferences.showTeacherAndRoom,
                                periodNumber = periodNo,
                                cancelledReason = partialMatch?.title,
                                onClick = { selectedRoutineDetail = routine to periodNo }
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = filtered,
                            key = { index, item -> "routine_all_${index}_${item.id}" }
                        ) { index, routine ->
                            val periodNo = index + 1
                            val partialMatch = HolidayScheduleLogic.findOverlappingPartialHoliday(
                                routine,
                                holidayStatus.partialHolidays
                            )
                            RoutineClassCard(
                                routine = routine,
                                isCurrent = routine.id == highlight?.currentClass?.id,
                                isNext = highlight?.currentClass == null && routine.id == highlight?.nextClass?.id,
                                showTeacherAndRoom = uiState.preferences.showTeacherAndRoom,
                                periodNumber = periodNo,
                                cancelledReason = partialMatch?.title,
                                onClick = { selectedRoutineDetail = routine to periodNo }
                            )
                        }
                    }
                }
            }

            // Bottom Date & Year Summary Strip (matching Screenshot 1 footer bar)
            item {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = CardSurfaceTinted,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${uiState.routineBrowsingYear.labelBn} • ${
                                AcademicScheduleLogic.dayOnlyBn(selectedDate.dayOfWeek)
                            }, ${AcademicScheduleLogic.formatBengaliFullDate(selectedDate)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = AcademicNavy
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun FullDayHolidayCard(
    date: LocalDate,
    reasons: List<String>
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_holiday_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UrgentCrimsonTint,
                border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.22f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = UrgentCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${AcademicScheduleLogic.formatBengaliFullDate(date)} • ${
                    AcademicScheduleLogic.dayOnlyBn(date.dayOfWeek)
                }",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = UrgentCrimson,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "ছুটির দিন",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                ),
                color = UrgentCrimson,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            reasons.forEach { reason ->
                Text(
                    text = reason,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = AcademicNavy,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "এই তারিখে বিভাগীয় ও একাডেমিক সকল ক্লাস বন্ধ থাকবে।",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WeeklyOffDayCard(dayOfWeek: DayOfWeek) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_weekend_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AcademicTealTint,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EventBusy,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "সাপ্তাহিক ছুটি",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = AcademicNavy,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${AcademicScheduleLogic.dayOnlyBn(dayOfWeek)}-এ কোনো নির্ধারিত ক্লাস নেই।",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoutineSettingsDialog(
    currentDefaultYear: AcademicYear,
    showPracticalSeparately: Boolean,
    showTeacherAndRoom: Boolean,
    onSaveDefaultYear: (AcademicYear) -> Unit,
    onTogglePracticalSeparately: (Boolean) -> Unit,
    onToggleTeacherAndRoom: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var pickedYear by remember(currentDefaultYear) { mutableStateOf(currentDefaultYear) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("routine_settings_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AcademicTealTint
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = AcademicTealDeep,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "রুটিন ও ডিফল্ট বর্ষ সেটিংস",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = "হোম পেজ, রুটিন এবং উইজেটের ডিফল্ট বর্ষ বেছে নিন",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SlateBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ডিফল্ট বর্ষ নির্বাচন করুন",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AcademicNavy
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcademicYear.entries.forEach { year ->
                        val isSelected = pickedYear == year
                        Surface(
                            onClick = { pickedYear = year },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) AcademicTealTint else CardSurfaceTinted,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) AcademicTeal else SlateBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("routine_default_year_option_${year.code}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { pickedYear = year },
                                    colors = RadioButtonDefaults.colors(selectedColor = AcademicTealDeep)
                                )
                                Text(
                                    text = "${year.labelBn} (${year.labelEn})",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = AcademicNavy,
                                    modifier = Modifier.weight(1f)
                                )
                                if (year == currentDefaultYear) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Saved",
                                        tint = AcademicTealDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = SlateBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ব্যবহারিক ক্লাস আলাদা দেখান",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                        color = AcademicNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = showPracticalSeparately,
                        onCheckedChange = onTogglePracticalSeparately,
                        colors = SwitchDefaults.colors(checkedTrackColor = AcademicTealDeep)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "শিক্ষক ও রুম প্রদর্শন করুন",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AnekBanglaFont),
                        color = AcademicNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = showTeacherAndRoom,
                        onCheckedChange = onToggleTeacherAndRoom,
                        colors = SwitchDefaults.colors(checkedTrackColor = AcademicTealDeep)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "বাতিল",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AnekBanglaFont)
                        )
                    }
                    Button(
                        onClick = {
                            onSaveDefaultYear(pickedYear)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicTealDeep),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("routine_settings_save_button")
                    ) {
                        Text(
                            text = "সেভ করুন",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
