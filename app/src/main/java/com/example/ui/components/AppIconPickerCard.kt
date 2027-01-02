package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.SlateBorder
import com.example.util.AppIconStyle

@Composable
fun AppIconPickerContent(
    activeStyle: AppIconStyle,
    onApplyIcon: (AppIconStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStyle by remember { mutableStateOf(activeStyle) }
    LaunchedEffect(activeStyle) {
        selectedStyle = activeStyle
    }
    val hasPendingChange = selectedStyle != activeStyle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_app_icon_card")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppIconStyle.entries.forEach { style ->
                val isSelected = selectedStyle == style
                val isActive = activeStyle == style
                val borderColor = when {
                    isSelected -> AcademicTealDeep
                    isActive -> AcademicNavy.copy(alpha = 0.55f)
                    else -> SlateBorder
                }
                val containerColor = when {
                    isSelected -> AcademicTealTint.copy(alpha = 0.65f)
                    else -> Color(0xFFF8FAFC)
                }

                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .width(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(containerColor)
                        .clickable { selectedStyle = style }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("app_icon_option_${style.code}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(style.badgeColorHex),
                            border = BorderStroke(
                                width = if (isSelected) 2.2.dp else 1.dp,
                                color = borderColor
                            ),
                            shadowElevation = if (isSelected) 2.dp else 0.dp
                        ) {
                            Image(
                                painter = painterResource(id = style.previewRes),
                                contentDescription = style.labelEn,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.5.dp)
                            )
                        }

                        if (isSelected || isActive) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) AcademicTealDeep else AcademicNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = style.labelBn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = AnekBanglaFont,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            lineHeight = 13.sp
                        ),
                        color = if (isSelected) AcademicTealDeep else AcademicNavy,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = style.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FrauncesFont,
                            fontSize = 9.sp,
                            lineHeight = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onApplyIcon(selectedStyle) },
            enabled = hasPendingChange,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AcademicTealDeep,
                contentColor = Color.White,
                disabledContainerColor = AcademicTealTint,
                disabledContentColor = AcademicTealDeep
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("apply_app_icon_button")
        ) {
            Icon(
                imageVector = if (hasPendingChange) Icons.Rounded.Check else Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (hasPendingChange) {
                    "আইকন সেভ করুন • ${selectedStyle.labelBn}"
                } else {
                    "বর্তমান আইকন: ${activeStyle.labelBn}"
                },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = AnekBanglaFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
