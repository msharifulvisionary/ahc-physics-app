package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.Notice
import com.example.domain.model.NoticeCategory
import com.example.util.DeepLinkContract

class NoticeWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 160.dp),
            DpSize(320.dp, 220.dp)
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
        val size = LocalSize.current
        val maxNotices = when {
            size.height >= 200.dp -> 3
            size.height >= 145.dp -> 2
            else -> 1
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.surfaceBg)
                .cornerRadius(22.dp)
        ) {
            WidgetBrandHeader(
                title = "Notices • নোটিশ বোর্ড",
                subtitle = if (snapshot.syncMetadata.lastSuccessEpochMs > 0L) {
                    AcademicScheduleLogic.formatSyncTimestamp(snapshot.syncMetadata.lastSuccessEpochMs)
                } else {
                    "ahcphysics.pro.bd"
                },
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_NOTICES)
            )

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (snapshot.notices.isEmpty()) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(WidgetPalette.cardBg)
                            .cornerRadius(14.dp)
                            .padding(10.dp)
                            .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_NOTICES)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (!snapshot.isBackendConfigured) {
                                "Supabase not connected yet"
                            } else {
                                "No published notices yet"
                            },
                            style = TextStyle(
                                color = WidgetPalette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = if (!snapshot.isBackendConfigured) {
                                "নোটিশ লোড করতে সুপাবেজ সংযুক্ত করুন"
                            } else {
                                "বর্তমানে কোনো প্রকাশিত নোটিশ নেই"
                            },
                            style = TextStyle(
                                color = WidgetPalette.textSecondary,
                                fontSize = 10.sp
                            )
                        )
                    }
                } else {
                    snapshot.notices.take(maxNotices).forEach { notice ->
                        NoticeWidgetItem(context, notice)
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun NoticeWidgetItem(context: Context, notice: Notice) {
        val isImportant = notice.category == NoticeCategory.IMPORTANT
        val bg = if (isImportant) WidgetPalette.urgentCardBg else WidgetPalette.cardBg
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(bg)
                .cornerRadius(14.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .clickable(
                    WidgetDataLoader.openRouteAction(
                        context,
                        DeepLinkContract.noticeDetailRoute(notice.id)
                    )
                )
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .background(if (isImportant) WidgetPalette.urgentBadgeBg else WidgetPalette.liveBadgeBg)
                        .cornerRadius(5.dp)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (isImportant) "URGENT • জরুরি" else "NOTICE • নোটিশ",
                        style = TextStyle(
                            color = WidgetPalette.onHeader,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = AcademicScheduleLogic.formatDisplayDate(notice.publishedAt),
                    style = TextStyle(
                        color = WidgetPalette.textSecondary,
                        fontSize = 9.sp
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = notice.title,
                style = TextStyle(
                    color = WidgetPalette.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )
        }
    }
}

class NoticeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NoticeWidget()
}
