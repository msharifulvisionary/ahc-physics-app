package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PictureAsPdf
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
import com.example.R
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicNavyMid
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SkyHighlight
import com.example.ui.theme.SlateBorder
import com.example.util.DeepLinkContract

private data class MoreMenuOption(
    val route: String,
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val accentBg: Color
)

private val moreMenuOptions = listOf(
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_EXAM,
        titleEn = "Exam",
        titleBn = "পরীক্ষা",
        icon = Icons.Rounded.EventNote,
        accentBg = AcademicNavy
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_UPDATES,
        titleEn = "Updates",
        titleBn = "আপডেট",
        icon = Icons.Rounded.Newspaper,
        accentBg = AcademicTealDeep
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_MATERIALS,
        titleEn = "Materials",
        titleBn = "নোটস",
        icon = Icons.Rounded.Description,
        accentBg = PracticalIndigo
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SYLLABUS,
        titleEn = "Syllabus",
        titleBn = "সিলেবাস",
        icon = Icons.Rounded.MenuBook,
        accentBg = AcademicCyan
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_SUBJECT_INDEX,
        titleEn = "Subject Index",
        titleBn = "বিষয় সূচি",
        icon = Icons.Rounded.FormatListBulleted,
        accentBg = AcademicTeal
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_BOOKS,
        titleEn = "Books",
        titleBn = "বইসমূহ",
        icon = Icons.Rounded.LibraryBooks,
        accentBg = PracticalIndigo
    ),
    MoreMenuOption(
        route = DeepLinkContract.ROUTE_PDF_BOOKS,
        titleEn = "PDF Books",
        titleBn = "পিডিএফ বই",
        icon = Icons.Rounded.PictureAsPdf,
        accentBg = AcademicNavyMid
    )
)

/**
 * Floating popup grid anchored directly above the bottom navigation bar.
 * Displays all 7 academic study modules cleanly without nested cards.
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
                .background(NavyAbyss.copy(alpha = 0.42f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SlateBorder),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .testTag("more_floating_sheet")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Midnight Navy Gradient Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NavyAbyss, AcademicNavy, AcademicNavyMid)
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Study Portal",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FrauncesFont,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "অ্যাকাডেমিক মেনু • ৭টি বিভাগ",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                                    color = SkyHighlight
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("more_sheet_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                    tint = Color.White
                                )
                            }
                        }

                        // 3-column grid rows (3 + 3 + 1 balanced layout)
                        val rows = moreMenuOptions.chunked(3)
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AcademicTealTint else CardSurfaceTinted,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AcademicTeal else SlateBorder
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("more_tile_${option.route}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(option.accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = option.titleEn,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = option.titleEn,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FrauncesFont,
                    fontWeight = FontWeight.Bold
                ),
                color = AcademicNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = option.titleBn,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AnekBanglaFont),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
