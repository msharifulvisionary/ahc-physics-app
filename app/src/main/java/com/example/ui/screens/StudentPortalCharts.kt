package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PaceStatus
import com.example.domain.model.StudentPortalAnalytics
import com.example.domain.model.SubjectProgressSummary
import com.example.ui.theme.AcademicCyan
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
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SyllabusDonutProgressCard(
    analytics: StudentPortalAnalytics,
    modifier: Modifier = Modifier
) {
    val completedFraction = if (analytics.totalTopics > 0) {
        analytics.completedTopics.toFloat() / analytics.totalTopics.toFloat()
    } else 0f
    val reviewFraction = if (analytics.totalTopics > 0) {
        analytics.reviewTopics.toFloat() / analytics.totalTopics.toFloat()
    } else 0f

    val animCompleted by animateFloatAsState(
        targetValue = completedFraction,
        animationSpec = tween(durationMillis = 650),
        label = "donut_completed"
    )
    val animReview by animateFloatAsState(
        targetValue = reviewFraction,
        animationSpec = tween(durationMillis = 650),
        label = "donut_review"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("portal_donut_progress_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealTint,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = "Syllabus analytics",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সামগ্রিক সিলেবাস অগ্রগতি",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "${analytics.totalSubjects}টি বিষয় • ${analytics.totalChapters}টি অধ্যায় • ${analytics.totalTopics}টি টপিক",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(116.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)

                        // Background track
                        drawArc(
                            color = SlateBorder.copy(alpha = 0.55f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        val completedSweep = (animCompleted.coerceIn(0f, 1f)) * 360f
                        val reviewSweep = (animReview.coerceIn(0f, 1f - animCompleted)) * 360f

                        if (reviewSweep > 0.5f) {
                            drawArc(
                                color = AmberWarm,
                                startAngle = -90f + completedSweep,
                                sweepAngle = reviewSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }

                        if (completedSweep > 0.5f) {
                            drawArc(
                                color = SuccessEmerald,
                                startAngle = -90f,
                                sweepAngle = completedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(analytics.overallPercent * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FrauncesFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = AcademicNavy
                        )
                        Text(
                            text = "সম্পন্ন",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.sp
                            ),
                            color = InkMuted
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProgressLegendMetricRow(
                        dotColor = SuccessEmerald,
                        label = "সম্পন্ন টপিক",
                        value = "${analytics.completedTopics}/${analytics.totalTopics}"
                    )
                    ProgressLegendMetricRow(
                        dotColor = AmberWarm,
                        label = "রিভিশন বাকি",
                        value = "${analytics.reviewTopics}টি"
                    )
                    ProgressLegendMetricRow(
                        dotColor = SlateBorder,
                        label = "অপঠিত টপিক",
                        value = "${analytics.pendingTopics}টি"
                    )
                    ProgressLegendMetricRow(
                        dotColor = AcademicNavy,
                        label = "অধ্যায় সম্পন্ন",
                        value = "${analytics.completedChapters}/${analytics.totalChapters}"
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressLegendMetricRow(
    dotColor: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = AnekBanglaFont,
                fontSize = 12.sp
            ),
            color = InkPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = AcademicNavy
        )
    }
}

@Composable
fun ExamCountdownPaceCard(
    analytics: StudentPortalAnalytics,
    examTitle: String,
    examDateIso: String,
    onOpenPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusLabel, statusBg, statusFg) = when (analytics.paceStatus) {
        PaceStatus.COMPLETED -> Triple("সিলেবাস সম্পন্ন", SuccessEmeraldTint, SuccessEmerald)
        PaceStatus.ON_TRACK -> Triple("সঠিক গতিতে", AcademicTealTint, AcademicTealDeep)
        PaceStatus.NEEDS_BOOST -> Triple("গতি বাড়ানো প্রয়োজন", AmberWarmTint, AmberWarm)
        PaceStatus.EXPIRED -> Triple("পরীক্ষার তারিখ অতিক্রান্ত", UrgentCrimsonTint, UrgentCrimson)
        PaceStatus.NO_EXAM_SET -> Triple("টার্গেট তারিখ সেট করুন", AcademicNavyTint, AcademicNavy)
    }

    val remaining = analytics.pendingTopics + analytics.reviewTopics
    val requiredPerDayCeil = if (analytics.requiredTopicsPerDay > 0.0) {
        ceil(analytics.requiredTopicsPerDay).toInt()
    } else 0

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("portal_exam_pace_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = "Exam target",
                            tint = AcademicNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = examTitle.ifBlank { "পরীক্ষা ও দৈনিক পেস টার্গেট" },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (examDateIso.isNotBlank()) "লক্ষ্য তারিখ: $examDateIso" else "পরীক্ষার তারিখ নির্বাচন করা হয়নি",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaceStatChip(
                    title = "বাকি দিন",
                    value = analytics.daysUntilExam?.let { "${it.coerceAtLeast(0)} দিন" } ?: "--",
                    modifier = Modifier.weight(1f)
                )
                PaceStatChip(
                    title = "বাকি টপিক",
                    value = "${remaining}টি",
                    modifier = Modifier.weight(1f)
                )
                PaceStatChip(
                    title = "দৈনিক প্রয়োজন",
                    value = if (analytics.daysUntilExam != null && analytics.daysUntilExam > 0) {
                        "${requiredPerDayCeil}টি/দিন"
                    } else {
                        "${analytics.dailyGoal}টি/দিন"
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                onClick = onOpenPlanner,
                shape = RoundedCornerShape(12.dp),
                color = CardSurfaceTinted,
                border = BorderStroke(0.9.dp, SlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("portal_open_target_planner_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = AcademicTealDeep,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "দৈনিক টার্গেট ও পরীক্ষার তারিখ পরিবর্তন করুন",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        color = AcademicNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PaceStatChip(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(0.8.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                ),
                color = AcademicNavy,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 10.5.sp
                ),
                color = InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WeeklyActivityBarChartCard(
    analytics: StudentPortalAnalytics,
    modifier: Modifier = Modifier
) {
    val points = analytics.weeklyActivity7Days
    val maxCount = max(
        analytics.dailyGoal.coerceAtLeast(1),
        points.maxOfOrNull { it.topicsCompleted } ?: 1
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("portal_weekly_activity_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberWarmTint,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Study streak",
                            tint = AmberWarm,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সাপ্তাহিক পাঠ ও স্ট্রিক",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "আজ সম্পন্ন: ${analytics.todayCompletedCount}/${analytics.dailyGoal} টপিক",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (analytics.currentStreakDays > 0) AmberWarmTint else CardSurfaceTinted,
                    border = BorderStroke(0.8.dp, if (analytics.currentStreakDays > 0) AmberWarm.copy(alpha = 0.4f) else SlateBorder)
                ) {
                    Text(
                        text = "${analytics.currentStreakDays} দিন স্ট্রিক",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (analytics.currentStreakDays > 0) AmberWarm else InkMuted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (points.isNotEmpty()) {
                val goalRatio = (analytics.dailyGoal.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val colCount = points.size
                    val slotWidth = size.width / colCount.toFloat()
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(28.dp.toPx())
                    val topPad = 10.dp.toPx()
                    val usableHeight = size.height - topPad - 4.dp.toPx()

                    // Subtle goal guideline
                    val goalY = size.height - 4.dp.toPx() - (goalRatio * usableHeight)
                    drawLine(
                        color = AcademicTeal.copy(alpha = 0.45f),
                        start = Offset(0f, goalY),
                        end = Offset(size.width, goalY),
                        strokeWidth = 1.2.dp.toPx()
                    )

                    points.forEachIndexed { idx, pt ->
                        val ratio = pt.topicsCompleted.toFloat() / maxCount.toFloat()
                        val barHeight = (ratio * usableHeight).coerceAtLeast(
                            if (pt.topicsCompleted > 0) 8.dp.toPx() else 3.dp.toPx()
                        )
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val y = size.height - 4.dp.toPx() - barHeight
                        val barColor = when {
                            pt.topicsCompleted >= analytics.dailyGoal -> SuccessEmerald
                            pt.topicsCompleted > 0 -> AcademicCyan
                            else -> SlateBorder.copy(alpha = 0.7f)
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEach { pt ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = pt.topicsCompleted.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                color = if (pt.topicsCompleted > 0) AcademicNavy else InkMuted
                            )
                            Text(
                                text = pt.dayShortBn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                ),
                                color = InkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectProgressBarListCard(
    summaries: List<SubjectProgressSummary>,
    onSelectSubject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("portal_subject_bars_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Subject breakdown",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "বিষয়ভিত্তিক অগ্রগতি চার্ট",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = AcademicNavy
                    )
                    Text(
                        text = "যেকোনো বিষয়ে ট্যাপ করে অধ্যায় ও টপিক খুলুন",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (summaries.isEmpty()) {
                Text(
                    text = "এই বর্ষের বিষয় সূচি এখনো লোড হয়নি। উপরে সিঙ্ক বাটনে ট্যাপ করুন।",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 12.5.sp
                    ),
                    color = InkMuted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summaries.forEachIndexed { idx, summary ->
                        val accentColor = when (idx % 4) {
                            0 -> AcademicTealDeep
                            1 -> AcademicCyan
                            2 -> PracticalIndigo
                            else -> SuccessEmerald
                        }
                        SubjectHorizontalBarRow(
                            summary = summary,
                            barColor = accentColor,
                            onClick = { onSelectSubject(summary.subjectId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectHorizontalBarRow(
    summary: SubjectProgressSummary,
    barColor: Color,
    onClick: () -> Unit
) {
    val pct = (summary.percent * 100f).roundToInt()
    val animatedFill by animateFloatAsState(
        targetValue = summary.percent.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "subj_bar"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(0.8.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_subject_bar_${summary.subjectId}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.subjectName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = barColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SlateBorder.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "অধ্যায়: ${summary.completedChapters}/${summary.totalChapters}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkMuted
                )
                Text(
                    text = "টপিক: ${summary.completedTopics}/${summary.totalTopics}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.sp
                    ),
                    color = InkMuted
                )
            }
        }
    }
}
