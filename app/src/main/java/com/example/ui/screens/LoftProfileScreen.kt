package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.entity.FancierAccountEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.TrophyAwardEntity
import com.example.data.location.OfflineLocationHelper
import com.example.data.preferences.DistanceUnit
import com.example.data.preferences.LoftProfile
import com.example.data.preferences.ThemeMode
import com.example.ui.LoftSummary
import com.example.ui.components.CoordinateMapPickerDialog
import com.example.ui.components.GlassCard
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DarkForestHeading
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeDotAlert
import com.example.ui.theme.SoftMintContainer
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LoftProfileScreen(
    loftProfile: LoftProfile,
    summary: LoftSummary,
    pigeons: List<PigeonEntity>,
    awards: List<TrophyAwardEntity>,
    accounts: List<FancierAccountEntity>,
    onSaveLoftProfile: (
        loftName: String,
        fancierName: String,
        clubName: String,
        homeLat: Double?,
        homeLng: Double?,
        distanceUnit: DistanceUnit,
        themeMode: ThemeMode,
        username: String?,
        cityAddress: String?,
        email: String?
    ) -> Unit,
    onOpenTrophyCabinet: () -> Unit,
    onOpenBackupSync: () -> Unit,
    onOpenOwnerProAdmin: () -> Unit,
    onRedeemProCode: (String) -> Unit,
    onRecordReferral: (String) -> Unit,
    onSwitchAccount: (FancierAccountEntity) -> Unit,
    onCreateAccount: (loftName: String, username: String, email: String, password: String, city: String) -> Unit,
    onSubmitBugReport: (title: String, category: String, description: String) -> Unit,
    onLogOut: () -> Unit,
    onSignBackIn: () -> Unit,
    onNotifySuccess: (String) -> Unit,
    onNotifyError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loftName by remember { mutableStateOf(loftProfile.loftName) }
    var username by remember { mutableStateOf(loftProfile.username) }
    var cityAddress by remember { mutableStateOf(loftProfile.cityAddress) }
    var latText by remember { mutableStateOf(loftProfile.homeLat?.let { String.format(Locale.US, "%.5f", it) } ?: "") }
    var lngText by remember { mutableStateOf(loftProfile.homeLng?.let { String.format(Locale.US, "%.5f", it) } ?: "") }
    var showManualCoords by remember { mutableStateOf(loftProfile.hasGps) }

    LaunchedEffect(loftProfile) {
        loftName = loftProfile.loftName
        username = loftProfile.username
        cityAddress = loftProfile.cityAddress
        latText = loftProfile.homeLat?.let { String.format(Locale.US, "%.5f", it) } ?: ""
        lngText = loftProfile.homeLng?.let { String.format(Locale.US, "%.5f", it) } ?: ""
    }

    var showMapPicker by remember { mutableStateOf(false) }
    var showProModal by remember { mutableStateOf(false) }
    var showInviteModal by remember { mutableStateOf(false) }
    var showShowcaseModal by remember { mutableStateOf(false) }
    var showPersonalInfoModal by remember { mutableStateOf(false) }
    var showSwitchAccountModal by remember { mutableStateOf(false) }
    var showBugReportModal by remember { mutableStateOf(false) }

    val parsedLat = latText.trim().toDoubleOrNull()
    val parsedLng = lngText.trim().toDoubleOrNull()
    val coordsBlank = latText.isBlank() && lngText.isBlank()
    val coordsValid = coordsBlank || (
        parsedLat != null && parsedLng != null &&
            parsedLat in -90.0..90.0 && parsedLng in -180.0..180.0
        )
    val canSave = loftName.isNotBlank() && username.isNotBlank() && coordsValid

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val coord = OfflineLocationHelper.getCurrentLocation(context)
                if (coord != null) {
                    latText = String.format(Locale.US, "%.5f", coord.latitude)
                    lngText = String.format(Locale.US, "%.5f", coord.longitude)
                    showManualCoords = true
                    onNotifySuccess("Auto GPS coordinates captured!")
                } else {
                    onNotifyError("GPS signal unavailable — try Pin on Map or Manual entry")
                }
            }
        } else {
            onNotifyError("Location permission denied")
        }
    }

    if (loftProfile.isLoggedOut) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.padding(24.dp).widthIn(max = 460.dp)) {
                Text("Signed Out", style = MaterialTheme.typography.headlineSmall, color = DarkForestHeading)
                Text(
                    text = "Your loft data (${summary.totalBirds} pigeons) is safely preserved offline on this device.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onSignBackIn,
                    modifier = Modifier.fillMaxWidth().testTag("sign_back_in_button")
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign In as ${loftProfile.loftName}")
                }
                OutlinedButton(
                    onClick = { showSwitchAccountModal = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Switch or Create Account")
                }
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Loft Profile",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = DarkForestHeading
                            )
                            Text(
                                text = "Manage your identity and details",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, GlassBorderColor)
                        ) {
                            IconButton(
                                onClick = { showSwitchAccountModal = true },
                                modifier = Modifier.size(48.dp).testTag("loft_switch_account_icon")
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch account", tint = ForestGreenPrimary)
                            }
                        }
                    }
                }

                // PRO FANCIER Card
                item {
                    GlassCard(
                        containerColor = if (loftProfile.isProActive) Color(0xFFE6F7EE) else MaterialTheme.colorScheme.surface,
                        borderColor = ForestGreenPrimary.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = ForestGreenPrimary)
                                Text(
                                    text = "PRO FANCIER",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DarkForestHeading
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (loftProfile.isProActive) ForestGreenPrimary else OrangeDotAlert
                            ) {
                                Text(
                                    text = if (loftProfile.isProActive) "ACTIVE" else "LOCKED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        ProActionRow(
                            icon = Icons.Rounded.Verified,
                            title = "Manage Pro Subscription",
                            onClick = { showProModal = true }
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        ProActionRow(
                            icon = Icons.Rounded.CardGiftcard,
                            title = "Invite Friends & Earn Cash Commissions",
                            onClick = { showInviteModal = true }
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        ProActionRow(
                            icon = Icons.Rounded.Public,
                            title = "View Public Fancier Showcase",
                            onClick = { showShowcaseModal = true }
                        )
                    }
                }

                // Identity Form
                item {
                    GlassCard {
                        Text(
                            text = "Loft Identity",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        OutlinedTextField(
                            value = loftName,
                            onValueChange = { loftName = it },
                            label = { Text("Loft Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("loft_name_input")
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.replace(" ", "").lowercase() },
                            label = { Text("Username *") },
                            prefix = { Text("tmp@", color = ForestGreenPrimary, fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("loft_username_input")
                        )
                        OutlinedTextField(
                            value = loftProfile.email,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("Email") },
                            trailingIcon = {
                                Surface(shape = RoundedCornerShape(8.dp), color = SoftMintContainer) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = ForestGreenPrimary)
                                        Text("LINKED ACCOUNT", style = MaterialTheme.typography.labelSmall, color = ForestGreenPrimary)
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityAddress,
                            onValueChange = { cityAddress = it },
                            label = { Text("Loft City / Address") },
                            placeholder = { Text("e.g. Malolos, Bulacan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("loft_city_input")
                        )
                    }
                }

                // Loft Coordinates Card
                item {
                    val hasValidCoords = parsedLat != null && parsedLng != null &&
                        parsedLat in -90.0..90.0 && parsedLng in -180.0..180.0
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Loft Coordinates",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DarkForestHeading
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (hasValidCoords) SoftMintContainer else Color(0xFFFFEFE0)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasValidCoords) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (hasValidCoords) EmeraldSuccess else OrangeDotAlert,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (hasValidCoords) "Set" else "Missing",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (hasValidCoords) EmeraldSuccess else OrangeDotAlert
                                    )
                                }
                            }
                        }

                        if (hasValidCoords) {
                            Text(
                                text = "Lat: ${String.format(Locale.US, "%.5f", parsedLat)}  •  Lng: ${String.format(Locale.US, "%.5f", parsedLng)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ForestGreenPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showMapPicker = true },
                                modifier = Modifier.weight(1f).testTag("pin_on_map_button")
                            ) {
                                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pin on Map")
                            }
                            OutlinedButton(
                                onClick = {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        scope.launch {
                                            val coord = OfflineLocationHelper.getCurrentLocation(context)
                                            if (coord != null) {
                                                latText = String.format(Locale.US, "%.5f", coord.latitude)
                                                lngText = String.format(Locale.US, "%.5f", coord.longitude)
                                                showManualCoords = true
                                                onNotifySuccess("Auto GPS coordinates captured!")
                                            } else {
                                                onNotifyError("GPS signal unavailable — enter manually or Pin on Map")
                                            }
                                        }
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("auto_gps_button")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Auto GPS")
                            }
                        }

                        OutlinedButton(
                            onClick = { showManualCoords = !showManualCoords },
                            modifier = Modifier.fillMaxWidth().testTag("manual_coords_toggle")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (showManualCoords) "Hide Manual Coordinates" else "Edit Coordinates Manually")
                        }

                        if (showManualCoords) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = latText,
                                    onValueChange = { latText = it },
                                    label = { Text("Latitude") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    isError = latText.isNotBlank() && (parsedLat == null || parsedLat !in -90.0..90.0),
                                    modifier = Modifier.weight(1f).testTag("loft_lat_input")
                                )
                                OutlinedTextField(
                                    value = lngText,
                                    onValueChange = { lngText = it },
                                    label = { Text("Longitude") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    isError = lngText.isNotBlank() && (parsedLng == null || parsedLng !in -180.0..180.0),
                                    modifier = Modifier.weight(1f).testTag("loft_lng_input")
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onSaveLoftProfile(
                                    loftName,
                                    loftProfile.fancierName,
                                    loftProfile.clubName,
                                    parsedLat,
                                    parsedLng,
                                    loftProfile.distanceUnit,
                                    loftProfile.themeMode,
                                    username,
                                    cityAddress,
                                    loftProfile.email
                                )
                            },
                            enabled = canSave,
                            modifier = Modifier.fillMaxWidth().testTag("save_loft_coords_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Loft & Coordinates")
                        }

                        Text(
                            text = "These details appear on your pedigrees and race reports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Settings & Account List
                item {
                    GlassCard {
                        Text(
                            text = "Settings & Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkForestHeading
                        )
                        SettingsRowItem(
                            icon = Icons.Rounded.EmojiEvents,
                            title = "Trophy Cabinet & Awards (${awards.size})",
                            onClick = onOpenTrophyCabinet
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        SettingsRowItem(
                            icon = Icons.Rounded.Person,
                            title = "Edit Personal Info & Password",
                            onClick = { showPersonalInfoModal = true }
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        SettingsRowItem(
                            icon = Icons.Rounded.SwapHoriz,
                            title = "Switch Account",
                            onClick = { showSwitchAccountModal = true }
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        SettingsRowItem(
                            icon = Icons.Rounded.BugReport,
                            title = "Report Bug & Feedback",
                            onClick = { showBugReportModal = true }
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        SettingsRowItem(
                            icon = Icons.Rounded.Backup,
                            title = "Backup/Restore & Cloud Sync",
                            onClick = onOpenBackupSync
                        )
                        HorizontalDivider(color = GlassBorderColor)
                        SettingsRowItem(
                            icon = Icons.Rounded.AdminPanelSettings,
                            title = "Owner PRO Code Manager",
                            onClick = onOpenOwnerProAdmin
                        )
                        Spacer(Modifier.size(4.dp))
                        Button(
                            onClick = onLogOut,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonError,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("loft_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Log Out")
                        }
                    }
                }

                // About Wing Stats & Founder Card
                item {
                    GlassCard(modifier = Modifier.testTag("about_wing_stats_card")) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.wing_stats_icon),
                                contentDescription = stringResource(id = R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DarkForestHeading
                                )
                                Text(
                                    text = stringResource(id = R.string.app_founder),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = ForestGreenPrimary
                                )
                            }
                        }
                        Text(
                            text = stringResource(id = R.string.app_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showMapPicker) {
        CoordinateMapPickerDialog(
            initialLat = parsedLat ?: loftProfile.homeLat,
            initialLng = parsedLng ?: loftProfile.homeLng,
            onDismiss = { showMapPicker = false },
            onConfirm = { lat, lng ->
                latText = String.format(Locale.US, "%.5f", lat)
                lngText = String.format(Locale.US, "%.5f", lng)
                showManualCoords = true
                showMapPicker = false
            }
        )
    }

    if (showProModal) {
        ProSubscriptionDialog(
            loftProfile = loftProfile,
            onRedeemCode = onRedeemProCode,
            onOpenOwnerAdmin = onOpenOwnerProAdmin,
            onDismiss = { showProModal = false }
        )
    }

    if (showInviteModal) {
        InviteEarnDialog(
            loftProfile = loftProfile,
            onRecordReferral = onRecordReferral,
            onDismiss = { showInviteModal = false }
        )
    }

    if (showShowcaseModal) {
        PublicShowcaseDialog(
            loftProfile = loftProfile,
            summary = summary,
            pigeons = pigeons,
            awards = awards,
            onDismiss = { showShowcaseModal = false }
        )
    }

    if (showPersonalInfoModal) {
        PersonalInfoAndPasswordDialog(
            loftProfile = loftProfile,
            onSave = { fancier, club, unit, theme ->
                onSaveLoftProfile(
                    loftName,
                    fancier,
                    club,
                    parsedLat,
                    parsedLng,
                    unit,
                    theme,
                    username,
                    cityAddress,
                    loftProfile.email
                )
            },
            onDismiss = { showPersonalInfoModal = false }
        )
    }

    if (showSwitchAccountModal) {
        SwitchAccountDialog(
            accounts = accounts,
            currentProfile = loftProfile,
            onSwitchAccount = onSwitchAccount,
            onCreateAccount = onCreateAccount,
            onDismiss = { showSwitchAccountModal = false }
        )
    }

    if (showBugReportModal) {
        BugReportDialog(
            onSubmit = onSubmitBugReport,
            onDismiss = { showBugReportModal = false }
        )
    }
}

@Composable
private fun ProActionRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ForestGreenPrimary)
    }
}

@Composable
private fun SettingsRowItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ForestGreenPrimary, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = DarkForestHeading, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
