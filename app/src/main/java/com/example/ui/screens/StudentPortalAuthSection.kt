package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AcademicYear
import com.example.domain.model.UserPreferences
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.AcademicTealDeep
import com.example.ui.theme.AcademicTealTint
import com.example.ui.theme.AnekBanglaFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceTinted
import com.example.ui.theme.FrauncesFont
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentCrimson
import com.example.ui.theme.UrgentCrimsonTint

@Composable
fun StudentPortalAuthSection(
    defaultYear: AcademicYear,
    defaultSession: String,
    isLoading: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (identifier: String, password: String) -> Unit,
    onRegister: (
        fullName: String,
        academicSession: String,
        academicYear: AcademicYear,
        rollNumber: String,
        registrationNumber: String,
        username: String,
        password: String,
        confirmPassword: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var authTabIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = Login, 1 = Register

    // Login state
    var loginIdentifier by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var loginPasswordVisible by rememberSaveable { mutableStateOf(false) }

    // Registration state
    var regFullName by rememberSaveable { mutableStateOf("") }
    var regSession by rememberSaveable {
        mutableStateOf(
            defaultSession.takeIf { it.isNotBlank() && !it.equals("All", ignoreCase = true) }
                ?: UserPreferences.DEFAULT_SESSION
        )
    }
    var regYearCode by rememberSaveable { mutableStateOf(defaultYear.code) }
    var regRoll by rememberSaveable { mutableStateOf("") }
    var regRegNo by rememberSaveable { mutableStateOf("") }
    var regUsername by rememberSaveable { mutableStateOf("") }
    var regPassword by rememberSaveable { mutableStateOf("") }
    var regConfirmPassword by rememberSaveable { mutableStateOf("") }
    var regPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var regConfirmVisible by rememberSaveable { mutableStateOf(false) }

    val selectedRegYear = AcademicYear.fromCode(regYearCode)
    val sessionChoices = UserPreferences.AVAILABLE_SESSIONS.filter { !it.equals("All", ignoreCase = true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mode Switcher Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AuthModePill(
                        label = "লগইন",
                        selected = authTabIndex == 0,
                        onClick = {
                            authTabIndex = 0
                            onClearError()
                        },
                        testTag = "portal_auth_tab_login",
                        modifier = Modifier.weight(1f)
                    )
                    AuthModePill(
                        label = "নতুন রেজিস্ট্রেশন",
                        selected = authTabIndex == 1,
                        onClick = {
                            authTabIndex = 1
                            onClearError()
                        },
                        testTag = "portal_auth_tab_register",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = UrgentCrimsonTint,
                    border = BorderStroke(1.dp, UrgentCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_auth_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "Error",
                            tint = UrgentCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = AnekBanglaFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp
                            ),
                            color = UrgentCrimson
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SlateBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = AcademicTealTint,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (authTabIndex == 0) Icons.Rounded.Lock else Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = AcademicTealDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (authTabIndex == 0) "স্টুডেন্ট লগইন" else "স্টুডেন্ট অ্যাকাউন্ট তৈরি",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = AcademicNavy
                            )
                            Text(
                                text = if (authTabIndex == 0) {
                                    "ইউজারনেম অথবা রোল নম্বর দিয়ে প্রবেশ করুন"
                                } else {
                                    "সিলেবাস অগ্রগতি ও স্টাডি ড্যাশবোর্ড সংরক্ষণ করুন"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 11.5.sp
                                ),
                                color = InkMuted
                            )
                        }
                    }

                    if (authTabIndex == 0) {
                        OutlinedTextField(
                            value = loginIdentifier,
                            onValueChange = {
                                loginIdentifier = it
                                onClearError()
                            },
                            label = {
                                Text(
                                    "ইউজারনেম অথবা রোল নম্বর",
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = AcademicTealDeep)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_identifier_input")
                        )

                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = {
                                loginPassword = it
                                onClearError()
                            },
                            label = {
                                Text(
                                    "পাসওয়ার্ড",
                                    fontFamily = AnekBanglaFont,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = AcademicTealDeep)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { loginPasswordVisible = !loginPasswordVisible },
                                    modifier = Modifier.testTag("login_password_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (loginPasswordVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = if (loginPasswordVisible) "Hide password" else "Show password",
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (loginPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        Button(
                            onClick = { onLogin(loginIdentifier, loginPassword) },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcademicNavy,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_login_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "লগইন করুন",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }
                    } else {
                        // Registration Fields
                        OutlinedTextField(
                            value = regFullName,
                            onValueChange = {
                                regFullName = it
                                onClearError()
                            },
                            label = { Text("শিক্ষার্থীর পূর্ণ নাম", fontFamily = AnekBanglaFont, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = AcademicTealDeep) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_fullname_input")
                        )

                        // Academic Year Chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "কোন বর্ষ (Academic Year)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = AcademicNavy
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AcademicYear.entries.forEach { year ->
                                    val selected = year == selectedRegYear
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            regYearCode = year.code
                                            onClearError()
                                        },
                                        label = {
                                            Text(
                                                text = year.labelBn,
                                                fontFamily = AnekBanglaFont,
                                                fontSize = 12.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AcademicNavy,
                                            selectedLabelColor = Color.White,
                                            containerColor = CardSurfaceTinted,
                                            labelColor = InkPrimary
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("reg_year_chip_${year.code}")
                                    )
                                }
                            }
                        }

                        // Session Chips + Custom Editable Option
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "সেশন (Session)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = AcademicNavy
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                sessionChoices.forEach { sessionOpt ->
                                    val selected = regSession == sessionOpt
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            regSession = sessionOpt
                                            onClearError()
                                        },
                                        label = {
                                            Text(
                                                text = sessionOpt,
                                                fontFamily = FrauncesFont,
                                                fontSize = 12.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AcademicTealDeep,
                                            selectedLabelColor = Color.White,
                                            containerColor = CardSurfaceTinted,
                                            labelColor = InkPrimary
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("reg_session_chip_$sessionOpt")
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = regRoll,
                                onValueChange = {
                                    regRoll = it
                                    onClearError()
                                },
                                label = { Text("রোল নম্বর", fontFamily = AnekBanglaFont, fontSize = 12.5.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                colors = portalFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_roll_input")
                            )
                            OutlinedTextField(
                                value = regRegNo,
                                onValueChange = {
                                    regRegNo = it
                                    onClearError()
                                },
                                label = { Text("রেজিস্ট্রেশন নং", fontFamily = AnekBanglaFont, fontSize = 12.5.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                colors = portalFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .testTag("reg_registration_input")
                            )
                        }

                        OutlinedTextField(
                            value = regUsername,
                            onValueChange = {
                                regUsername = it
                                onClearError()
                            },
                            label = { Text("ইউজারনেম (লগইনের জন্য)", fontFamily = AnekBanglaFont, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = AcademicTealDeep) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_username_input")
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = {
                                regPassword = it
                                onClearError()
                            },
                            label = { Text("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)", fontFamily = AnekBanglaFont, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = AcademicTealDeep) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { regPasswordVisible = !regPasswordVisible },
                                    modifier = Modifier.testTag("reg_password_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (regPasswordVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = if (regPasswordVisible) "Hide password" else "Show password",
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (regPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_password_input")
                        )

                        OutlinedTextField(
                            value = regConfirmPassword,
                            onValueChange = {
                                regConfirmPassword = it
                                onClearError()
                            },
                            label = { Text("কনফার্ম পাসওয়ার্ড", fontFamily = AnekBanglaFont, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = AcademicTealDeep) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { regConfirmVisible = !regConfirmVisible },
                                    modifier = Modifier.testTag("reg_confirm_password_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (regConfirmVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = if (regConfirmVisible) "Hide confirm password" else "Show confirm password",
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (regConfirmVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            colors = portalFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_confirm_password_input")
                        )

                        if (regConfirmPassword.isNotEmpty()) {
                            val matches = regPassword == regConfirmPassword
                            Text(
                                text = if (matches) "পাসওয়ার্ড মিলেছে" else "পাসওয়ার্ড মিলছে না",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = if (matches) SuccessEmerald else UrgentCrimson
                            )
                        }

                        Button(
                            onClick = {
                                onRegister(
                                    regFullName,
                                    regSession,
                                    selectedRegYear,
                                    regRoll,
                                    regRegNo,
                                    regUsername,
                                    regPassword,
                                    regConfirmPassword
                                )
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcademicTealDeep,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_register_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "রেজিস্ট্রেশন সম্পন্ন করুন",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = AnekBanglaFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AcademicNavy else Color.Transparent,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = AnekBanglaFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = if (selected) Color.White else InkMuted
            )
        }
    }
}

@Composable
fun portalFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AcademicTealDeep,
    unfocusedBorderColor = SlateBorder,
    focusedLabelColor = AcademicTealDeep,
    unfocusedLabelColor = InkMuted,
    focusedTextColor = InkPrimary,
    unfocusedTextColor = InkPrimary,
    cursorColor = AcademicTealDeep
)
