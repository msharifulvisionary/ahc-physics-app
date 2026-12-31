package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.R
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.util.DeepLinkContract
import com.example.util.ExternalLinks
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class NoticeWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(160.dp, 110.dp), // 2x2
            DpSize(260.dp, 72.dp),  // 4x1
            DpSize(260.dp, 155.dp), // 4x2
            DpSize(320.dp, 240.dp)  // 4x3
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            NoticeWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun NoticeWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val colors = snapshot.colors
        val size = LocalSize.current
        val tier = WidgetSizeTier.resolve(size)

        val maxNotices = when {
            tier == WidgetSizeTier.COMPACT_4X1 -> 1
            tier == WidgetSizeTier.COMPACT_2X2 -> 1
            snapshot.prefs.compactWidgetMode -> 1
            tier == WidgetSizeTier.MEDIUM_4X2 -> 2
            else -> 2
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(colors.cp(colors.outerBg))
                .cornerRadius(24.dp)
                .padding(14.dp)
        ) {
            WidgetUnifiedHeader(
                context = context,
                subtitle = "Notice Board",
                colors = colors,
                isOffline = snapshot.isOffline,
                cacheAgeLabel = snapshot.cacheAgeLabel,
                compact = tier == WidgetSizeTier.COMPACT_4X1 || tier == WidgetSizeTier.COMPACT_2X2,
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_NOTICES)
            ) {
                if (snapshot.totalRecentNoticeCount > 0) {
                    WidgetPillBadge(
                        text = "${snapshot.totalRecentNoticeCount} NEW",
                        bgColor = colors.brandTealTint,
                        textColor = colors.brandTealText,
                        fontSp = 9
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (snapshot.notices.isEmpty()) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(colors.cp(colors.cardBg))
                        .cornerRadius(14.dp)
                        .padding(12.dp)
                        .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_NOTICES)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WidgetCustomText(
                        context = context,
                        text = if (!snapshot.isBackendConfigured) "Sync notices to view" else "No notices published",
                        fontSp = 12f,
                        color = colors.textPrimary,
                        bold = true,
                        maxWidthDp = 220
                    )
                }
            } else {
                val visible = snapshot.notices.take(maxNotices)
                visible.forEachIndexed { idx, notice ->
                    NoticeBoardCard(
                        context = context,
                        notice = notice,
                        serialNumber = idx + 1,
                        compact = tier == WidgetSizeTier.COMPACT_4X1 || tier == WidgetSizeTier.COMPACT_2X2,
                        showSummary = tier != WidgetSizeTier.COMPACT_4X1 && tier != WidgetSizeTier.COMPACT_2X2,
                        colors = colors
                    )
                    if (idx < visible.lastIndex) {
                        Spacer(modifier = GlanceModifier.height(8.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun NoticeBoardCard(
        context: Context,
        notice: Notice,
        serialNumber: Int,
        compact: Boolean,
        showSummary: Boolean,
        colors: ResolvedWidgetColors
    ) {
        val isImportant = notice.category == NoticeCategory.IMPORTANT
        val isPdf = ExternalLinks.isPdfUrl(notice.attachmentUrl)
        val hasAttachment = ExternalLinks.resolveMediaUrl(notice.attachmentUrl) != null
        val isBengali = AcademicScheduleLogic.containsBengaliScript(notice.title)
        val railColor = if (isImportant) colors.urgentAccent else colors.brandTeal

        val attachmentLabel = when {
            isPdf -> "PDF"
            hasAttachment -> "IMAGE"
            isImportant -> if (isBengali) "জরুরি" else "URGENT"
            else -> if (isBengali) "নোটিশ" else "NOTICE"
        }

        val dateLabel = if (isBengali) {
            AcademicScheduleLogic.formatBengaliDate(notice.publishedAt)
        } else {
            AcademicScheduleLogic.parseInstant(notice.publishedAt)
                ?.atZone(ZoneId.systemDefault())?.toLocalDate()
                ?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))
                ?: AcademicScheduleLogic.formatDisplayDate(notice.publishedAt)
        }

        val serialLabel = if (isBengali) {
            "#${AcademicScheduleLogic.toBengaliDigits(serialNumber.toString())}"
        } else {
            "#$serialNumber"
        }

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.cp(colors.cardBg))
                .cornerRadius(14.dp)
                .padding(top = 8.dp, bottom = 8.dp, end = 10.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.noticeDetailRoute(notice.id))),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left vertical 3.5dp category rail
            Box(
                modifier = GlanceModifier
                    .width(3.5.dp)
                    .height(if (compact) 46.dp else 72.dp)
                    .background(colors.cp(railColor))
                    .cornerRadius(2.dp)
            ) {}

            Spacer(modifier = GlanceModifier.width(9.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                // Top metadata row: #serial + attachment pill + date
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WidgetPillBadge(
                        text = serialLabel,
                        bgColor = colors.pillBg,
                        textColor = colors.textSecondary,
                        fontSp = 8,
                        horizontalPadDp = 5,
                        verticalPadDp = 2
                    )
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    WidgetPillBadge(
                        text = attachmentLabel,
                        bgColor = if (isPdf) colors.noticePdfBg else colors.urgentBadgeBg,
                        textColor = if (isPdf) colors.noticePdfText else colors.urgentBadgeText,
                        fontSp = 8,
                        horizontalPadDp = 6,
                        verticalPadDp = 2
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = dateLabel,
                        style = TextStyle(
                            color = colors.cp(colors.textMuted),
                            fontSize = 9.sp
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.height(4.dp))

                // Title in custom font (Fraunces / Anek Bangla matching script)
                WidgetCustomText(
                    context = context,
                    text = notice.title,
                    fontSp = if (compact) 11f else 12f,
                    color = colors.textPrimary,
                    bold = true,
                    maxWidthDp = if (compact) 180 else 245,
                    maxLines = if (compact) 1 else 2
                )

                if (showSummary && notice.summary.isNotBlank()) {
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = notice.summary,
                        style = TextStyle(
                            color = colors.cp(colors.textSecondary),
                            fontSize = 9.5.sp
                        ),
                        maxLines = 1
                    )
                }

                if (!compact) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    // Action buttons row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val viewText = when {
                            isPdf && isBengali -> "পিডিএফ দেখুন"
                            isPdf -> "View PDF"
                            isBengali -> "দেখুন"
                            else -> "View"
                        }
                        NoticeActionChip(
                            iconRes = if (isPdf) R.drawable.ic_widget_pdf else R.drawable.ic_widget_eye,
                            label = viewText,
                            colors = colors,
                            onClick = WidgetDataLoader.openNoticeAttachmentAction(context, notice)
                        )
                        if (hasAttachment) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            NoticeActionChip(
                                iconRes = R.drawable.ic_widget_download,
                                label = if (isBengali) "ডাউনলোড" else "Download",
                                colors = colors,
                                onClick = WidgetDataLoader.downloadAction(
                                    context = context,
                                    url = notice.attachmentUrl,
                                    title = notice.title
                                )
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        NoticeActionChip(
                            iconRes = R.drawable.ic_widget_share,
                            label = if (isBengali) "শেয়ার" else "Share",
                            colors = colors,
                            onClick = WidgetDataLoader.shareAction(
                                context = context,
                                title = notice.title,
                                body = notice.summary.ifBlank { notice.body },
                                url = notice.websiteUrl.ifBlank { notice.attachmentUrl }
                            )
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun NoticeActionChip(
        iconRes: Int,
        label: String,
        colors: ResolvedWidgetColors,
        onClick: Action
    ) {
        Row(
            modifier = GlanceModifier
                .background(colors.cp(colors.subtleSurface))
                .cornerRadius(7.dp)
                .padding(horizontal = 7.dp, vertical = 3.dp)
                .clickable(onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                provider = ImageProvider(iconRes),
                contentDescription = label,
                colorFilter = ColorFilter.tint(colors.cp(colors.textSecondary)),
                modifier = GlanceModifier.size(11.dp)
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
            Text(
                text = label,
                style = TextStyle(
                    color = colors.cp(colors.textPrimary),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
        }
    }
}

class NoticeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoticeWidget()
}
