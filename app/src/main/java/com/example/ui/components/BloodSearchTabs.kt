package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.domain.model.AcademicScheduleLogic
import com.example.domain.model.BloodCampaignItem
import com.example.domain.model.BloodDonationItem
import com.example.domain.model.BloodDonorItem
import com.example.domain.model.BloodLeaderboardEntry
import com.example.domain.model.BloodSearchLogic
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AmberWarmTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.BloodBronzeBg
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBorder
import com.example.ui.theme.BloodCrimsonDeep
import com.example.ui.theme.BloodCrimsonSoft
import com.example.ui.theme.BloodCrimsonTint
import com.example.ui.theme.BloodGoldBg
import com.example.ui.theme.BloodGoldInk
import com.example.ui.theme.BloodSilverBg
import com.example.ui.theme.BloodSilverInk
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.SuccessEmeraldTint
import com.example.util.ExternalLinks

// ---- Tab 2: Leaderboard & Campaigns ----

@Composable
fun BloodLeaderboardTabContent(
    donors: List<BloodDonorItem>,
    campaigns: List<BloodCampaignItem>,
    donations: List<BloodDonationItem>,
    onPreviewPrizeImage: (String, String) -> Unit
) {
    val activeCampaign = remember(campaigns) { campaigns.firstOrNull { it.isActive } }
    val pastCampaigns = remember(campaigns) { campaigns.filter { !it.isActive } }
    val campaignLeaderboard = remember(donors, donations, activeCampaign?.id) {
        if (activeCampaign != null) {
            BloodSearchLogic.buildLeaderboard(donors, donations, activeCampaign.id)
        } else {
            emptyList()
        }
    }
    val overallLeaderboard = remember(donors, donations) {
        BloodSearchLogic.buildLeaderboard(donors, donations, campaignId = null)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blood_leaderboard_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (activeCampaign != null) {
            // Active Campaign Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BloodCrimsonDeep,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(BloodCrimsonDeep, BloodCrimson))
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80))
                            )
                            Text(
                                text = "চলমান ক্যাম্পেইন",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = activeCampaign.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${BloodSearchLogic.formatDateBn(activeCampaign.startDate)} – ${BloodSearchLogic.formatDateBn(activeCampaign.endDate)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White.copy(alpha = 0.95f)
                        )
                    }
                    if (activeCampaign.description.isNotBlank()) {
                        Text(
                            text = activeCampaign.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Prize images grid
            if (activeCampaign.prizes.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ক্যাম্পেইন পুরস্কারসমূহ",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = AcademicNavy
                        )
                        activeCampaign.prizes.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { prize ->
                                    val resolved = ExternalLinks.resolveMediaUrl(prize.imageUrl)
                                    Surface(
                                        shape = RoundedCornerShape(11.dp),
                                        color = CardSurfaceTinted,
                                        border = BorderStroke(1.dp, SlateBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(11.dp))
                                            .clickable(enabled = !resolved.isNullOrBlank()) {
                                                if (!resolved.isNullOrBlank()) {
                                                    onPreviewPrizeImage(resolved, prize.title)
                                                }
                                            }
                                    ) {
                                        Column {
                                            if (!resolved.isNullOrBlank()) {
                                                SubcomposeAsyncImage(
                                                    model = ImageRequest.Builder(LocalContext.current)
                                                        .data(resolved)
                                                        .crossfade(true)
                                                        .build(),
                                                    contentDescription = prize.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(4f / 3f)
                                                )
                                            }
                                            Text(
                                                text = prize.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = InkPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Live campaign leaderboard
            LeaderboardListCard(
                title = "লাইভ ক্যাম্পেইন লিডারবোর্ড",
                entries = campaignLeaderboard,
                emptyText = "এখনো কোনো রক্তদান অনুমোদিত হয়নি"
            )
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BloodCrimsonSoft,
                border = BorderStroke(1.dp, BloodCrimsonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "কোনো ক্যাম্পেইন চলমান নেই",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = BloodCrimsonDeep
                    )
                }
            }
        }

        // All-time overall leaderboard
        LeaderboardListCard(
            title = "সর্বকালীন শীর্ষ রক্তদাতা",
            entries = overallLeaderboard,
            emptyText = "এখনো কোনো অনুমোদিত রক্তদানের রেকর্ড নেই"
        )

        // Past campaigns
        if (pastCampaigns.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "পূর্ববর্তী ক্যাম্পেইনসমূহ",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AcademicNavy
                        )
                    }
                    pastCampaigns.forEach { camp ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CardSurfaceTinted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = camp.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${BloodSearchLogic.formatDateBn(camp.startDate)} – ${BloodSearchLogic.formatDateBn(camp.endDate)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 10.5.sp
                                    ),
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardListCard(
    title: String,
    entries: List<BloodLeaderboardEntry>,
    emptyText: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = AmberWarm,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = AcademicNavy
                )
            }

            if (entries.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.5.sp
                    ),
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
            } else {
                entries.take(15).forEachIndexed { index, entry ->
                    val rank = index + 1
                    val rankBg = when (rank) {
                        1 -> BloodGoldBg
                        2 -> BloodSilverBg
                        3 -> BloodBronzeBg
                        else -> CardSurfaceTinted
                    }
                    val rankInk = when (rank) {
                        1 -> BloodGoldInk
                        2 -> BloodSilverInk
                        3 -> Color.White
                        else -> AcademicNavy
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (rank <= 3) rankBg.copy(alpha = 0.14f) else CardSurfaceTinted)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = rankBg,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = AcademicScheduleLogic.toBengaliDigits(rank.toString()),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = rankInk
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOfNotNull(
                                    entry.bloodGroup.takeIf(String::isNotBlank),
                                    entry.session.takeIf(String::isNotBlank)?.let { "সেশন $it" }
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 10.5.sp
                                ),
                                color = InkSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BloodCrimsonTint
                        ) {
                            Text(
                                text = "${AcademicScheduleLogic.toBengaliDigits(entry.count.toString())} বার",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = BloodCrimsonDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---- Tab 3: Guidelines & Blood Compatibility Calculator ----

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BloodGuidelinesTabContent() {
    val context = LocalContext.current
    var selectedGroup by remember { mutableStateOf("O+") }
    val compatibility = remember(selectedGroup) { BloodSearchLogic.compatibilityFor(selectedGroup) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("blood_guidelines_tab_content"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Blood Compatibility Calculator
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, BloodCrimsonBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("blood_compatibility_calculator")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "রক্ত সামঞ্জস্যতা ক্যালকুলেটর",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = BloodCrimsonDeep
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BloodSearchLogic.ALL_BLOOD_GROUPS.forEach { bg ->
                        val isSelected = selectedGroup == bg
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) BloodCrimson else BloodCrimsonSoft,
                            border = BorderStroke(1.dp, if (isSelected) BloodCrimson else BloodCrimsonBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { selectedGroup = bg }
                                .testTag("compat_group_$bg")
                        ) {
                            Text(
                                text = bg,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = if (isSelected) Color.White else BloodCrimsonDeep,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                compatibility.specialBanner?.let { banner ->
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = AmberWarmTint,
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = banner,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = InkPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                CompatibilityResultBox(
                    title = "$selectedGroup রক্ত দিতে পারেন",
                    groups = compatibility.canGiveTo,
                    note = compatibility.giveNote,
                    accent = SuccessEmerald,
                    tint = SuccessEmeraldTint
                )
                CompatibilityResultBox(
                    title = "$selectedGroup রক্ত নিতে পারেন",
                    groups = compatibility.canReceiveFrom,
                    note = compatibility.receiveNote,
                    accent = AcademicTealDeep,
                    tint = CardSurfaceTinted
                )
            }
        }

        // 2. Eligibility
        GuidelineBulletCard(
            title = "কারা রক্ত দিতে পারবেন? (যোগ্যতার শর্তাবলি)",
            icon = Icons.Rounded.CheckCircle,
            accent = SuccessEmerald,
            bullets = BloodSearchLogic.eligibilityRules
        )

        // 3. Disqualification
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "কারা রক্ত দিতে পারবেন না? (অযোগ্যতার কারণ)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = BloodCrimsonDeep
                    )
                }
                Text(
                    text = "স্থায়ীভাবে অক্ষম:",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = InkPrimary
                )
                BloodSearchLogic.disqualificationPermanent.forEach {
                    Text(
                        text = "• $it",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkSecondary
                    )
                }
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                Text(
                    text = "সাময়িকভাবে স্থগিত:",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = InkPrimary
                )
                BloodSearchLogic.disqualificationTemporary.forEach {
                    Text(
                        text = "• $it",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 11.5.sp
                        ),
                        color = InkSecondary
                    )
                }
            }
        }

        // 4. Health benefits
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "রক্তদানের চমৎকার স্বাস্থ্যগত উপকারিতা",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = AcademicNavy
                    )
                }
                BloodSearchLogic.healthBenefits.forEach { benefit ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BloodCrimsonSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = benefit.title,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = BloodCrimsonDeep
                            )
                            Text(
                                text = benefit.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp,
                                    lineHeight = 15.5.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }

        // 5. Before & After Care
        GuidelineBulletCard(
            title = "রক্তদানের পূর্বে করণীয়",
            icon = Icons.Rounded.Schedule,
            accent = AcademicTealDeep,
            bullets = BloodSearchLogic.beforeDonationTips
        )
        GuidelineBulletCard(
            title = "রক্তদানের পরবর্তী যত্ন",
            icon = Icons.Rounded.HealthAndSafety,
            accent = SuccessEmerald,
            bullets = BloodSearchLogic.afterDonationTips
        )

        // 6. Myths vs Facts
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = AmberWarm,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "কুসংস্কার ও ভ্রান্ত ধারণা বনাম সঠিক বৈজ্ঞানিক তথ্য",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = AcademicNavy
                    )
                }
                BloodSearchLogic.mythsVsFacts.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardSurfaceTinted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = BloodCrimson,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(14.dp)
                                )
                                Text(
                                    text = "ভ্রান্ত ধারণা: ${item.myth}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = BloodCrimsonDeep
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = SuccessEmerald,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(14.dp)
                                )
                                Text(
                                    text = "সঠিক তথ্য: ${item.fact}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontSize = 11.sp,
                                        lineHeight = 15.5.sp
                                    ),
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Emergency Blood Banks & Hotlines
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BloodCrimsonSoft,
            border = BorderStroke(1.dp, BloodCrimsonBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("blood_emergency_banks_card")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = BloodCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "জরুরি ব্লাড ব্যাংক ও হটলাইন যোগাযোগ",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = BloodCrimsonDeep
                    )
                }
                BloodSearchLogic.emergencyBanks.forEach { bank ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, BloodCrimsonBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = bank.name,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = InkPrimary
                            )
                            Text(
                                text = bank.contactLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.sp
                                ),
                                color = InkSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                bank.dialNumbers.forEach { (display, ascii) ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BloodCrimson,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { ExternalLinks.dialPhoneNumber(context, ascii) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = "কল $display",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = display,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = AnekBanglaFont,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompatibilityResultBox(
    title: String,
    groups: List<String>,
    note: String,
    accent: Color,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = tint,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = accent
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                groups.forEach { bg ->
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = bg,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                ),
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun GuidelineBulletCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bullets: List<String>
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = AcademicNavy
                )
            }
            bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = InkSecondary
                )
            }
        }
    }
}
