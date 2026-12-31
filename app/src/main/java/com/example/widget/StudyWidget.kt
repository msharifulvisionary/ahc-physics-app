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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.util.DeepLinkContract

class StudyWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 160.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val revision = currentState<Preferences>()[WidgetDataLoader.REVISION_KEY]
            StudyWidgetContent(context, snapshot)
        }
    }

    @Composable
    private fun StudyWidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val size = LocalSize.current
        val showUpdate = size.height >= 145.dp

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetPalette.surfaceBg)
                .cornerRadius(22.dp)
                .clickable(WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_STUDY))
        ) {
            WidgetBrandHeader(
                title = "Exams & Study • পরীক্ষা",
                subtitle = "${snapshot.prefs.academicYear.shortLabel} • ${snapshot.prefs.academicSession}",
                onHeaderClick = WidgetDataLoader.openRouteAction(context, DeepLinkContract.ROUTE_STUDY)
            )

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val exam = snapshot.nextExam
                if (exam != null) {
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(WidgetPalette.cardBg)
                            .cornerRadius(14.dp)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = "UPCOMING EXAM • আসন্ন পরীক্ষা",
                                style = TextStyle(
                                    color = WidgetPalette.accentCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = exam.exam.title,
                                style = TextStyle(
                                    color = WidgetPalette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = exam.formattedDate,
                                style = TextStyle(
                                    color = WidgetPalette.textSecondary,
                                    fontSize = 10.sp
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Column(
                            modifier = GlanceModifier
                                .background(WidgetPalette.navyBadgeBg)
                                .cornerRadius(10.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${exam.daysRemaining}d",
                                style = TextStyle(
                                    color = WidgetPalette.onHeader,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "${exam.hoursRemaining}h left",
                                style = TextStyle(
                                    color = WidgetPalette.onHeaderMuted,
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(WidgetPalette.cardBg)
                            .cornerRadius(14.dp)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (!snapshot.isBackendConfigured) {
                                "Connect Supabase for exam countdown"
                            } else {
                                "No upcoming exams published"
                            },
                            style = TextStyle(
                                color = WidgetPalette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = if (!snapshot.isBackendConfigured) {
                                "পরীক্ষার কাউন্টডাউন দেখতে সংযুক্ত করুন"
                            } else {
                                "আসন্ন পরীক্ষার তথ্য এখনো প্রকাশিত হয়নি"
                            },
                            style = TextStyle(
                                color = WidgetPalette.textSecondary,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                if (showUpdate) {
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    val latestStudy = snapshot.latestStudyUpdates.firstOrNull()
                    if (latestStudy != null) {
                        Column(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(WidgetPalette.cardBg)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "${latestStudy.category.labelEn} • ${latestStudy.category.labelBn}",
                                style = TextStyle(
                                    color = WidgetPalette.accentCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = latestStudy.title,
                                style = TextStyle(
                                    color = WidgetPalette.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = "Tap to browse syllabus, PDF books & notes",
                            style = TextStyle(
                                color = WidgetPalette.textSecondary,
                                fontSize = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

class StudyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudyWidget()
}
