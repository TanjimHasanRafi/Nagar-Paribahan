package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserEntity
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

@Composable
fun AccountMenuScreen(viewModel: TransitViewModel) {
    val activeUser by viewModel.user.collectAsState()
    val name = activeUser?.fullName ?: "Tanjim Hasan"

    // Profile Modals states
    var showQrDialog by remember { mutableStateOf(false) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    var showChangePwdDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // Top profile hero banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(top = 24.dp, bottom = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(72.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = activeUser?.email ?: "tanjimhasan44@gmail.com", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }

        // Action Options List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(text = "General Account Info", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // View Profile edit screen trigger
            item {
                MenuRowItem(
                    label = "View Profile details",
                    icon = Icons.Rounded.Badge,
                    onClick = {
                        viewModel.loadUserProfileToEdit()
                        viewModel.navigateTo(Screen.UserProfile)
                    },
                    testTag = "menu_view_profile"
                )
            }

            // My Commuter QR popup trigger
            item {
                MenuRowItem(
                    label = "My Dynamic QR Pass",
                    icon = Icons.Rounded.QrCode,
                    onClick = { showQrDialog = true },
                    testTag = "menu_my_qr"
                )
            }

            // Emergency helpline list dialog
            item {
                MenuRowItem(
                    label = "Emergency contacts & Support",
                    icon = Icons.Rounded.EmergencyShare,
                    onClick = { showEmergencyDialog = true },
                    testTag = "menu_emergency_contacts"
                )
            }

            // Recharge transit card pass direct link
            item {
                MenuRowItem(
                    label = "Recharge Pass Panel",
                    icon = Icons.Rounded.CreditCard,
                    onClick = { viewModel.navigateTo(Screen.TransitPassManagement) },
                    testTag = "menu_recharge_pass"
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "System Settings", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Mock lock change
            item {
                MenuRowItem(
                    label = "Change Profile Password",
                    icon = Icons.Rounded.Lock,
                    onClick = { showChangePwdDialog = true },
                    testTag = "menu_change_password"
                )
            }

            // Authentication options toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(LightGreenBg)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = ForestGreen)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = "Enable Biometric authentication", color = Color.Black, fontSize = 14.sp)
                    }
                    var biometricEnabled by remember { mutableStateOf(true) }
                    Switch(
                        checked = biometricEnabled,
                        onCheckedChange = { biometricEnabled = it },
                        colors = SwitchDefaults.colors(checkedIconColor = ForestGreen, checkedTrackColor = LightGreenBg)
                    )
                }
            }
        }
    }

    // Modal Qr dialog popup
    if (showQrDialog) {
        Dialog(onDismissRequest = { showQrDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(text = "MRT Dhaka Pass QR", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Present this QR code to the station gate readers to tap-in", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)

                    Spacer(modifier = Modifier.height(20.dp))

                    // Draw a detailed commuter pass QR Code on Canvas
                    Canvas(modifier = Modifier.size(160.dp).testTag("popup_qr_code")) {
                        val side = size.width
                        // Draw QR surrounding brackets
                        drawRect(Color.Black, size = size, style = Stroke(width = 2.dp.toPx()))
                        // Outer targets
                        drawRect(ForestGreen, topLeft = androidx.compose.ui.geometry.Offset(8.dp.toPx(), 8.dp.toPx()), size = androidx.compose.ui.geometry.Size(32.dp.toPx(), 32.dp.toPx()))
                        drawRect(ForestGreen, topLeft = androidx.compose.ui.geometry.Offset(side - 40.dp.toPx(), 8.dp.toPx()), size = androidx.compose.ui.geometry.Size(32.dp.toPx(), 32.dp.toPx()))
                        drawRect(ForestGreen, topLeft = androidx.compose.ui.geometry.Offset(8.dp.toPx(), side - 40.dp.toPx()), size = androidx.compose.ui.geometry.Size(32.dp.toPx(), 32.dp.toPx()))
                        
                        // Fake barcode squares
                        val square = 14.dp.toPx()
                        drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(x = side / 2f - square / 2f, y = side / 2f - square / 2f), size = androidx.compose.ui.geometry.Size(square, square))
                        drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(x = side / 2f + square, y = side / 2f - square * 2f), size = androidx.compose.ui.geometry.Size(square, square))
                        drawRect(Color.Black, topLeft = androidx.compose.ui.geometry.Offset(x = side / 2f - square * 2f, y = side / 2f + square), size = androidx.compose.ui.geometry.Size(square, square))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = activeUser?.fullName ?: "Tanjim Hasan", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(text = "Pass registration: 0798 014", color = Color.Gray, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showQrDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth().testTag("close_qr_dialog_btn")
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }

    // Modal Emergency contact dialog
    if (showEmergencyDialog) {
        Dialog(onDismissRequest = { showEmergencyDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Emergency helpline", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    val emLines = listOf(
                        "National Emergency Services" to "999 (Free Call)",
                        "Metro Rail Help Desk" to "16111",
                        "Nagar Paribahan Supervisor" to "+880 1711223344",
                        "Dhaka transport head terminal" to "+880 2 9876543"
                    )

                    for ((label, valPhone) in emLines) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = label, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 13.sp)
                                Text(text = valPhone, color = Color.Gray, fontSize = 12.sp)
                            }
                            IconButton(onClick = {}) {
                                Icon(Icons.Rounded.Phone, contentDescription = "Call", tint = ForestGreen)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showEmergencyDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Dismiss")
                    }
                }
            }
        }
    }

    // Change Password Mock Dialogue
    if (showChangePwdDialog) {
        Dialog(onDismissRequest = { showChangePwdDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Change Passcode", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    
                    Text("Current password", fontSize = 12.sp)
                    OutlinedTextField(value = "", onValueChange = {}, shape = RoundedCornerShape(8.dp))
                    
                    Text("New passcode", fontSize = 12.sp)
                    OutlinedTextField(value = "", onValueChange = {}, shape = RoundedCornerShape(8.dp))

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showChangePwdDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Confirm Change")
                    }
                }
            }
        }
    }
}

@Composable
fun UserProfileScreen(viewModel: TransitViewModel) {
    val fn by viewModel.editProfileName.collectAsState()
    val nd by viewModel.editProfileNid.collectAsState()
    val db by viewModel.editProfileDob.collectAsState()
    val ad by viewModel.editProfileAddress.collectAsState()
    val mb by viewModel.editProfileMobile.collectAsState()
    val em by viewModel.editProfileEmail.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.popBack() }) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(text = "Edit Profile Details", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(text = "Passenger Name", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = fn,
                    onValueChange = { viewModel.editProfileName.value = it },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Text(text = "National Identity Card (NID)", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = nd,
                    onValueChange = { viewModel.editProfileNid.value = it },
                    modifier = Modifier.fillMaxWidth().testTag("profile_nid_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Text(text = "Date of Birth", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = db,
                    onValueChange = { viewModel.editProfileDob.value = it },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_dob_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Text(text = "Home Residence Address", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = ad,
                    onValueChange = { viewModel.editProfileAddress.value = it },
                    modifier = Modifier.fillMaxWidth().testTag("profile_addr_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Text(text = "Mobile Contact Number", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = mb,
                    onValueChange = { viewModel.editProfileMobile.value = it },
                    modifier = Modifier.fillMaxWidth().testTag("profile_mobile_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Text(text = "Email Account", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = em,
                    onValueChange = { viewModel.editProfileEmail.value = it },
                    modifier = Modifier.fillMaxWidth().testTag("profile_email_field"),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            item {
                Button(
                    onClick = { viewModel.saveEditedProfile() },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_edit_profile_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MoreMenuScreen(viewModel: TransitViewModel) {
    var showLangDialog by remember { mutableStateOf(false) }
    var expandedFaqIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "More", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Language selection
            item {
                MenuRowItem(
                    label = "Language (English / বাংলা)",
                    icon = Icons.Rounded.Language,
                    onClick = { showLangDialog = true },
                    testTag = "menu_language"
                )
            }

            // Refund Policy accordions
            item {
                var showRefundPolicy by remember { mutableStateOf(false) }
                Card(
                     modifier = Modifier.fillMaxWidth().clickable { showRefundPolicy = !showRefundPolicy },
                     colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = ForestGreen)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Refund Policy Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Icon(
                                imageVector = if (showRefundPolicy) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = ForestGreen
                            )
                        }

                        if (showRefundPolicy) {
                            Text(
                                text = "1. Single trip tickets are non-refundable unless a bus or metro is canceled.\n2. Lost MRT Dhaka Pass cards are subject to a BDT 200 replacement fee.\n3. Wallet balance is fully refundable after verifying identity at any Nagar branch office.",
                                color = Color.DarkGray,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            // Privacy Policy FAQs
            item {
                var showPrivacy by remember { mutableStateOf(false) }
                Card(
                     modifier = Modifier.fillMaxWidth().clickable { showPrivacy = !showPrivacy },
                     colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = ForestGreen)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Privacy Policy guidelines", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Icon(
                                imageVector = if (showPrivacy) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = ForestGreen
                            )
                        }

                        if (showPrivacy) {
                            Text(
                                text = "We handle your location services and NID credentials securely under standard Bangladeshi digital protection laws. Your real-time position details are only shared with live transit trackers to monitor ETAs and tickets.",
                                color = Color.DarkGray,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            // Interactive Accordion accordion FAQs list
            item {
                Text(text = "Frequently Asked Questions", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
                val faqs = listOf(
                    "Can I use one MRT Pass for multiple passengers?" to "No, each commuter must have their own registered MRT or Rapid Pass to tap into gates.",
                    "How do I scan NFC correctly?" to "Ensure NFC is active on your phone settings, then hold the back of your device against the station gate scanner pad.",
                    "What should I do if my bus gets delayed?" to "You can view the delay status under Stops timeline, and present your digital ticket to get a transfer to any other running bus on route."
                )

                for (idx in faqs.indices) {
                    val isExpanded = expandedFaqIndex == idx
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { expandedFaqIndex = if (isExpanded) -1 else idx },
                        colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = faqs[idx].first, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = ForestGreen
                                )
                            }
                            if (isExpanded) {
                                Text(
                                    text = faqs[idx].second,
                                    color = Color.DarkGray,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // About us summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "About Nagar Paribahan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ForestGreen)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nagar Paribahan is a smart public transport services initiative designed to facilitate cashless, effortless urban transit for urban commuters in Bangladesh.",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Support contact
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(text = "Support desk: support@nagarparibahan.gov.bd", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Logout Call
            item {
                Button(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92D20)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("logout_app_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Logout, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Language Selector dialog
    if (showLangDialog) {
        Dialog(onDismissRequest = { showLangDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select App Language", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 16.sp)
                    HorizontalDivider(color = Color.LightGray)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLangDialog = false }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("English (Default)", fontWeight = FontWeight.Bold)
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ForestGreen)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLangDialog = false }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("বাংলা (Bangla Mock-active)", color = Color.DarkGray)
                        Icon(Icons.Rounded.Circle, contentDescription = null, tint = Color.LightGray)
                    }
                }
            }
        }
    }
}

@Composable
fun MenuRowItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = LightGreenBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = ForestGreen)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = label, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ForestGreen)
        }
    }
}
