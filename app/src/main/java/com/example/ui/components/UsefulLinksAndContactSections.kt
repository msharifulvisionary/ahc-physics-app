package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AcademicCyan
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTeal
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PortalAmberTint
import com.example.ui.theme.PortalCyanInk
import com.example.ui.theme.PortalCyanTint
import com.example.ui.theme.PortalEmeraldTint
import com.example.ui.theme.PortalIndigoTint
import com.example.ui.theme.PortalSkyTint
import com.example.ui.theme.PortalTealTint
import com.example.ui.theme.PracticalIndigo
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.util.ExternalLinks
import kotlinx.coroutines.delay

// ---- Useful Links (100% static exact 6 portals) ----

private data class UsefulPortalItem(
    val id: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val url: String,
    val icon: ImageVector,
    val accent: Color,
    val tint: Color
)

private val usefulPortalItems: List<UsefulPortalItem> = listOf(
    UsefulPortalItem(
        id = "ahc_website",
        title = "সরকারি আজিজুল হক কলেজ অফিসিয়াল ওয়েবসাইট",
        badge = "অফিসিয়াল পোর্টাল",
        subtitle = "কলেজের কেন্দ্রীয় পোর্টাল, প্রশাসনিক নোটিশ ও তথ্য",
        url = "https://www.ahcollege.gov.bd/",
        icon = Icons.Rounded.AccountBalance,
        accent = AcademicTeal,
        tint = PortalTealTint
    ),
    UsefulPortalItem(
        id = "ahc_facebook",
        title = "সরকারি আজিজুল হক কলেজ ফেসবুক পেজ",
        badge = "সোশ্যাল মিডিয়া",
        subtitle = "কলেজের অফিসিয়াল ফেসবুক কমিউনিটি ও আপডেট",
        url = "https://www.facebook.com/share/1KN4XaswkH/",
        icon = Icons.Rounded.Public,
        accent = AcademicCyan,
        tint = PortalSkyTint
    ),
    UsefulPortalItem(
        id = "nu_portal",
        title = "জাতীয় বিশ্ববিদ্যালয় (NU) পোর্টাল",
        badge = "জাতীয় বিশ্ববিদ্যালয়",
        subtitle = "ভর্তি, নোটিশ ও কেন্দ্রীয় প্রজ্ঞাপন সংক্রান্ত পোর্টাল",
        url = "https://www.nu.ac.bd/",
        icon = Icons.Rounded.School,
        accent = PracticalIndigo,
        tint = PortalIndigoTint
    ),
    UsefulPortalItem(
        id = "nu_results",
        title = "জাতীয় বিশ্ববিদ্যালয় পরীক্ষা ও ফলাফল",
        badge = "পরীক্ষা ও রেজাল্ট",
        subtitle = "অনার্স ও মাস্টার্স পরীক্ষার ফলাফল ও এডমিট কার্ড",
        url = "http://results.nu.ac.bd/",
        icon = Icons.Rounded.TaskAlt,
        accent = SuccessEmerald,
        tint = PortalEmeraldTint
    ),
    UsefulPortalItem(
        id = "physics_club",
        title = "ফিজিক্স ক্লাব, আজিজুল হক কলেজ",
        badge = "বিভাগীয় ক্লাব",
        subtitle = "বিভাগীয় ফিজিক্স ক্লাবের বিজ্ঞান ও সাংস্কৃতিক কার্যক্রম",
        url = "https://www.facebook.com/share/1CVLtimcPt/",
        icon = Icons.Rounded.Science,
        accent = AmberWarm,
        tint = PortalAmberTint
    ),
    UsefulPortalItem(
        id = "physics_messenger",
        title = "ফিজিক্স ক্লাব মেসেঞ্জার গ্রুপ",
        badge = "কমিউনিটি চ্যাট",
        subtitle = "শিক্ষার্থীদের সরাসরি যুক্ত থাকার অফিসিয়াল গ্রুপ",
        url = "https://m.me/cm/Abb8y6rAXsmb4jpa/?send_source=cm%3Acopy_invite_link",
        icon = Icons.Rounded.Forum,
        accent = PortalCyanInk,
        tint = PortalCyanTint
    )
)

@Composable
fun UsefulLinksCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_useful_links_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CardSurface, CardSurfaceTinted.copy(alpha = 0.72f))
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PortalIndigoTint,
                    border = BorderStroke(1.dp, PracticalIndigo.copy(alpha = 0.25f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = "প্রয়োজনীয় লিংক",
                            tint = PracticalIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "গুরুত্বপূর্ণ ওয়েব লিংক • মোট ৬টি পোর্টাল",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = PracticalIndigo,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "প্রয়োজনীয় লিংক",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Responsive 2-column grid (3 rows x 2 columns)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                usefulPortalItems.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            UsefulPortalTile(
                                item = item,
                                onClick = { ExternalLinks.openWebUrl(context, item.url) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Footer
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সবগুলো লিংক নতুন ট্যাবে অফিসিয়াল ওয়েবসাইটে খোলে",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 10.sp
                    ),
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PortalIndigoTint.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "৬টি গুরুত্বপূর্ণ পোর্টাল",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp
                        ),
                        color = PracticalIndigo,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UsefulPortalTile(
    item: UsefulPortalItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color.White,
        border = BorderStroke(1.dp, item.accent.copy(alpha = 0.24f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag("useful_link_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = item.tint,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "লিংক খুলুন",
                    tint = item.accent.copy(alpha = 0.78f),
                    modifier = Modifier.size(14.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = item.tint.copy(alpha = 0.75f)
            ) {
                Text(
                    text = item.badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp
                    ),
                    color = item.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                ),
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 9.5.sp,
                    lineHeight = 13.sp
                ),
                color = InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---- Contact Us (100% static, 3 segmented tabs, NO contact form) ----

private enum class ContactTab(val key: String, val labelBn: String, val icon: ImageVector) {
    DEPT("dept", "বিভাগীয় অফিস", Icons.Rounded.Science),
    OFFICES("offices", "অন্যান্য অফিস", Icons.Rounded.Business),
    CODES("codes", "কোড ও পোর্টাল", Icons.Rounded.Badge)
}

private data class OtherOfficeItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val phoneDisplay: String
)

private data class CollegeCodeItem(
    val id: String,
    val label: String,
    val value: String
)

private val otherOfficeItems = listOf(
    OtherOfficeItem("principal", "অধ্যক্ষের কার্যালয়", "প্রধান প্রশাসনিক শাখা", "০২৫৮৮৮১৩৫৮৫"),
    OtherOfficeItem("vice_principal", "উপাধ্যক্ষের কার্যালয়", "শিক্ষা ও প্রাতিষ্ঠানিক প্রশাসন", "০৫১৬১৭৯২"),
    OtherOfficeItem("hsc", "উচ্চমাধ্যমিক ভবন", "এইচএসসি ক্যাম্পাস শাখা", "০২৫৮৯৯০২০৭৯")
)

private val collegeCodeItems = listOf(
    CollegeCodeItem("nu_code", "কলেজ কোড (জা.বি)", "২৭০১"),
    CollegeCodeItem("board_code", "বোর্ড কোড", "৪৪২৫"),
    CollegeCodeItem("eiin", "EIIN নম্বর", "১১৯২৪৬"),
    CollegeCodeItem("dept", "বিভাগ", "পদার্থবিজ্ঞান")
)

private const val DEPT_PHONE_DISPLAY = "০২৫৮৮৮১৩১৬১"
private const val DEPT_EMAIL = "physics.ahcbogra@gmail.com"
private const val COLLEGE_WEBSITE_URL = "https://www.ahcollege.gov.bd"
private const val COLLEGE_WEBSITE_LABEL = "www.ahcollege.gov.bd"

@Suppress("DEPRECATION")
@Composable
fun ContactUsCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableStateOf(ContactTab.DEPT) }
    var copiedKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedKey) {
        if (copiedKey != null) {
            delay(2000L)
            copiedKey = null
        }
    }

    fun copyValue(key: String, value: String) {
        clipboard.setText(AnnotatedString(value))
        copiedKey = key
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_contact_us_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(CardSurface, PortalSkyTint.copy(alpha = 0.42f), CardSurfaceTinted)
                    )
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PortalTealTint,
                    border = BorderStroke(1.dp, AcademicTeal.copy(alpha = 0.3f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = "আমাদের সাথে যোগাযোগ করুন",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "যোগাযোগ ও তথ্য সহায়তা",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp
                        ),
                        color = AcademicTealDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "আমাদের সাথে যোগাযোগ করুন",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AnekBanglaFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = AcademicNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Segmented tabs
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardSurfaceTinted,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ContactTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) AcademicNavy else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { activeTab = tab }
                                .testTag("contact_tab_${tab.key}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.labelBn,
                                    tint = if (isSelected) Color.White else AcademicNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = tab.labelBn,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = AnekBanglaFont,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isSelected) Color.White else AcademicNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Tab Body
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "contact_tab_transition"
            ) { tab ->
                when (tab) {
                    ContactTab.DEPT -> DepartmentOfficeContactTab(
                        isCopied = copiedKey == "dept_phone",
                        onCall = { ExternalLinks.dialPhoneNumber(context, DEPT_PHONE_DISPLAY) },
                        onCopy = { copyValue("dept_phone", ExternalLinks.toAsciiDigits(DEPT_PHONE_DISPLAY)) },
                        onEmail = { ExternalLinks.sendEmail(context, DEPT_EMAIL) },
                        onWebsite = { ExternalLinks.openWebUrl(context, COLLEGE_WEBSITE_URL) }
                    )

                    ContactTab.OFFICES -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        otherOfficeItems.forEach { office ->
                            OtherOfficeRowCard(
                                office = office,
                                isCopied = copiedKey == office.id,
                                onCall = { ExternalLinks.dialPhoneNumber(context, office.phoneDisplay) },
                                onCopy = { copyValue(office.id, ExternalLinks.toAsciiDigits(office.phoneDisplay)) }
                            )
                        }
                    }

                    ContactTab.CODES -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        collegeCodeItems.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { item ->
                                    CollegeCodeTile(
                                        item = item,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer bar
            HorizontalDivider(color = SlateBorder.copy(alpha = 0.7f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { ExternalLinks.openWebUrl(context, COLLEGE_WEBSITE_URL) }
                        .testTag("contact_footer_website")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = "ওয়েবসাইট",
                            tint = AcademicCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = COLLEGE_WEBSITE_LABEL,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = AcademicNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .weight(1.15f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { ExternalLinks.sendEmail(context, DEPT_EMAIL) }
                        .testTag("contact_footer_email")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = "ইমেইল",
                            tint = AcademicTealDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = DEPT_EMAIL,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = AcademicNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DepartmentOfficeContactTab(
    isCopied: Boolean,
    onCall: () -> Unit,
    onCopy: () -> Unit,
    onEmail: () -> Unit,
    onWebsite: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_dept_office_content")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "পদার্থবিজ্ঞান বিভাগ অফিস",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                color = AcademicNavy
            )
            Text(
                text = "সরকারি আজিজুল হক কলেজ, বগুড়া। ক্লাস, পরীক্ষা, ল্যাবরেটরি ও সেমিনার সংক্রান্ত তথ্যের জন্য সরাসরি যোগাযোগ করুন।",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                ),
                color = InkSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = AcademicTealDeep,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "অফিস সময়: রবি–বৃহস্পতি, সকাল ৯:০০ – বিকাল ৪:০০",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = InkPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = AcademicCyan,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "বিজ্ঞান ভবন, নিউ ক্যাম্পাস, কলেজ রোড, বগুড়া",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = InkPrimary
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Primary call + copy row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AcademicTealDeep,
                    modifier = Modifier
                        .weight(1.35f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCall)
                        .testTag("contact_dept_call_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "কল করুন",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = DEPT_PHONE_DISPLAY,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                CopyActionPill(
                    isCopied = isCopied,
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("contact_dept_copy_button")
                )
            }

            // Email & Website buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContactSecondaryButton(
                    icon = Icons.Rounded.Email,
                    label = "ইমেইল",
                    onClick = onEmail,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_dept_email_button")
                )
                ContactSecondaryButton(
                    icon = Icons.Rounded.Language,
                    label = "ওয়েবসাইট",
                    onClick = onWebsite,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_dept_website_button")
                )
            }
        }
    }
}

@Composable
private fun OtherOfficeRowCard(
    office: OtherOfficeItem,
    isCopied: Boolean,
    onCall: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contact_office_card_${office.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = office.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    ),
                    color = AcademicNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = office.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AnekBanglaFont,
                        fontSize = 10.sp
                    ),
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = office.phoneDisplay,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AnekBanglaFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = AcademicTealDeep
                )
            }

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = AcademicTealDeep,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onCall)
                    .testTag("contact_office_call_${office.id}")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "${office.name} কল করুন",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            CopyActionPill(
                isCopied = isCopied,
                onClick = onCopy,
                modifier = Modifier.testTag("contact_office_copy_${office.id}")
            )
        }
    }
}

@Composable
private fun CopyActionPill(
    isCopied: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isCopied) PortalEmeraldTint else CardSurfaceTinted,
        border = BorderStroke(1.dp, if (isCopied) SuccessEmerald else SlateBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = if (isCopied) "কপি হয়েছে" else "কপি",
                tint = if (isCopied) SuccessEmerald else AcademicNavy,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isCopied) "কপি হয়েছে" else "কপি",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = if (isCopied) SuccessEmerald else AcademicNavy,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ContactSecondaryButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CardSurfaceTinted,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AcademicNavy,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = AcademicNavy,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CollegeCodeTile(
    item: CollegeCodeItem,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier.testTag("contact_code_tile_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp
                ),
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                ),
                color = AcademicNavy,
                maxLines = 1
            )
        }
    }
}
