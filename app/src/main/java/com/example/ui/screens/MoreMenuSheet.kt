package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonSoft
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NewsViolet
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.util.DeepLinkContract

private data class MoreMenuOption(
    val route: String,
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val accentBg: Color,
    val tintBg: Color
)

private val moreMenuOptions = listOf(
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_EXAM,
        titleEn = "Exam",
        titleBn = "পরীক্ষা",
        icon = Icons.Rounded.EventNote,
        accentBg = AcademicNavy,
        tintBg = Color(0xFFEFF4FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_UPDATES,
        titleEn = "News",
        titleBn = "নিউজ",
        icon = Icons.Rounded.Newspaper,
        accentBg = AcademicTealDeep,
        tintBg = Color(0xFFE6F7F7)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_MATERIALS,
        titleEn = "Materials",
        titleBn = "নোটস",
        icon = Icons.Rounded.Description,
        accentBg = PracticalIndigo,
        tintBg = Color(0xFFEEF2FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SYLLABUS,
        titleEn = "Syllabus",
        titleBn = "সিলেবাস",
        icon = Icons.Rounded.MenuBook,
        accentBg = AcademicCyan,
        tintBg = Color(0xFFECFEFF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SUBJECT_INDEX,
        titleEn = "Index",
        titleBn = "বিষয় সূচি",
        icon = Icons.Rounded.FormatListBulleted,
        accentBg = AcademicTeal,
        tintBg = Color(0xFFECFDF5)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_BOOKS,
        titleEn = "Book List",
        titleBn = "বুক লিস্ট",
        icon = Icons.Rounded.LibraryBooks,
        accentBg = NewsViolet,
        tintBg = Color(0xFFF5F3FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_PDF_BOOKS,
        titleEn = "PDF Books",
        titleBn = "পিডিএফ বই",
        icon = Icons.Rounded.PictureAsPdf,
        accentBg = AcademicNavyMid,
        tintBg = Color(0xFFF1F5F9)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_PRACTICAL_INFO,
        titleEn = "Practical",
        titleBn = "প্র্যাকটিক্যাল",
        icon = Icons.Rounded.Science,
        accentBg = PracticalIndigo,
        tintBg = Color(0xFFEEF2FF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_QUESTION_PAPERS,
        titleEn = "Questions",
        titleBn = "প্রশ্নপত্র",
        icon = Icons.Rounded.Quiz,
        accentBg = AcademicCyan,
        tintBg = Color(0xFFECFEFF)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_TEACHERS,
        titleEn = "Teachers",
        titleBn = "শিক্ষক",
        icon = Icons.Rounded.Groups,
        accentBg = SuccessEmerald,
        tintBg = Color(0xFFECFDF5)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_STAFF,
        titleEn = "Staff",
        titleBn = "কর্মচারী",
        icon = Icons.Rounded.Badge,
        accentBg = AmberWarm,
        tintBg = Color(0xFFFFF7ED)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_BLOOD_SEARCH,
        titleEn = "Blood Search",
        titleBn = "ব্লাড সার্চ",
        icon = Icons.Rounded.Bloodtype,
        accentBg = BloodCrimson,
        tintBg = BloodCrimsonSoft
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_OFFLINE_DOWNLOADS,
        titleEn = "Offline",
        titleBn = "অফলাইন ফাইল",
        icon = Icons.Rounded.DownloadDone,
        accentBg = AcademicTealDeep,
        tintBg = Color(0xFFE6F7F7)
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SEARCH,
        titleEn = "Search",
        titleBn = "দ্রুত সার্চ",
        icon = Icons.Rounded.Search,
        accentBg = AcademicNavy,
        tintBg = Color(0xFFEFF4FF)
    )
)

/**
 * Floating popup grid anchored cleanly above the bottom navigation bar.
 * Balanced 4x3 grid covering all 12 academic & department modules.
 */
@Composable
fun MoreMenuFloatingOverlay(
    visible: Boolean,
    activeRoute: String?,
    onSelectRoute: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NavyAbyss.copy(alpha = 0.46f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f)
                ) { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .testTag("more_floating_sheet")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Midnight Navy Gradient Header with subtle grab bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                                    )
                                )
                                .padding(top = 8.dp, bottom = 12.dp, start = 16.dp, end = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.28f))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = AcademicTeal.copy(alpha = 0.24f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f)),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.GridView,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Study Portal",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FrauncesFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.5.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "অ্যাকাডেমিক ও বিভাগীয় মেনু • ১২টি বিভাগ",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = AnekBanglaFont,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 11.5.sp
                                        ),
                                        color = SkyHighlight
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("more_sheet_close_button")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_close),
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Scrollable 3-column grid (12 items)
                        val rows = moreMenuOptions.chunked(3)
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    rowItems.forEach { option ->
                                        MoreGridTile(
                                            option = option,
                                            selected = activeRoute == option.route,
                                            onClick = { onSelectRoute(option.route) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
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

@Composable
private fun MoreGridTile(
    option: MoreMenuOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = if (selected) AcademicTealTint else CardSurfaceTinted,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 0.9.dp,
            color = if (selected) AcademicTeal else SlateBorder
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("more_tile_${option.route}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) option.accentBg else option.tintBg,
                border = BorderStroke(0.8.dp, option.accentBg.copy(alpha = 0.2f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.titleEn,
                        tint = if (selected) Color.White else option.accentBg,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = option.titleBn,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = AcademicNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = option.titleEn,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
