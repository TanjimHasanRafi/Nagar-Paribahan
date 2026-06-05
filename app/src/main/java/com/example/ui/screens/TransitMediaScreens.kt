package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FeedbackEntity
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

private val bKashPink = Color(0xFFE2125A)
private val NagadOrange = Color(0xFFF15A22)

@Composable
fun DigitalPaymentScreen(viewModel: TransitViewModel) {
    val activeUser by viewModel.user.collectAsState()
    val isNfcScanning by viewModel.nfcScanning.collectAsState()
    val isQrScanning by viewModel.qrScanning.collectAsState()
    val paySuccess by viewModel.paymentSuccess.collectAsState()

    var paymentMode by remember { mutableStateOf("NFC") } // "NFC" or "QR"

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
            Text(text = "Digital payment", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (paySuccess) {
            PaymentSuccessView(onDone = {
                viewModel.paymentSuccess.value = false
                viewModel.navigateTo(Screen.HomeDashboard)
            })
        } else {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                // Wallet Balance review
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Your Wallet", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            Text(text = "BDT. ${activeUser?.walletBalance ?: 480.0}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }

                        Button(
                            onClick = { viewModel.navigateTo(Screen.TransitPassManagement) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Recharge", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Text(text = "Choose Payment type", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                // Pay Options Selector
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (paymentMode == "NFC") ForestGreen else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { paymentMode = "NFC" },
                        colors = CardDefaults.cardColors(containerColor = if (paymentMode == "NFC") LightGreenBg else Color(0xFFF9F9F9))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp).fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Contactless, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Use NFC", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, if (paymentMode == "QR") ForestGreen else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { paymentMode = "QR" },
                        colors = CardDefaults.cardColors(containerColor = if (paymentMode == "QR") LightGreenBg else Color(0xFFF9F9F9))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp).fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.QrCode, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Use QR code", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                // Interactive payments scans trigger
                if (paymentMode == "NFC") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Hold phone near MRT/Rapid Gate to scan transit card, or tap below to test scan sequence.", textAlign = TextAlign.Center, color = Color.Gray, fontSize = 12.sp)
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        // Radar ripple scanner trigger
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(LightGreenBg)
                                .clickable { viewModel.testNfcScanTap() }
                                .testTag("nfc_scan_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.TapAndPlay, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(64.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isNfcScanning) {
                            CircularProgressIndicator(color = ForestGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Scanning NFC Antenna...", color = ForestGreen, fontWeight = FontWeight.Bold)
                        } else {
                            Text(text = "TAP LOGO TO MOCK NFC WAVE", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                } else {
                    // QR Code visual scanning
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Aim camera at bus ticket QR Code, or tap target box to simulate rapid scan sequence.", textAlign = TextAlign.Center, color = Color.Gray, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .border(2.dp, ForestGreen, RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.05f))
                                .clickable { viewModel.testQrScanTap() }
                                .testTag("qr_scan_trigger"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(80.dp))
                            
                            // Mock scan grid horizontal laser line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Color.Red)
                                    .align(Alignment.Center)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isQrScanning) {
                            CircularProgressIndicator(color = ForestGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Decoding Matrix Code...", color = ForestGreen, fontWeight = FontWeight.Bold)
                        } else {
                            Text(text = "TAP TARGET TO MOCK SMART SCAN", color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentSuccessView(onDone: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(LightGreenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(56.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Payment Successful",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Your digital ticket has been issued! The pass has been recorded to recent trips successfully.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onDone,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pay_done_confirmation_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Done / Return Home", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransitPassManagementScreen(viewModel: TransitViewModel) {
    val activePassType by viewModel.rechargePassType.collectAsState()
    val paymentMethod by viewModel.rechargePaymentMethod.collectAsState()
    val activeAmount by viewModel.rechargeAmount.collectAsState()

    val ccNumber by viewModel.creditCardNumber.collectAsState()
    val ccExpiry by viewModel.creditCardExpiry.collectAsState()
    val ccCvc by viewModel.creditCardCvc.collectAsState()

    val amounts = listOf(50.0, 100.0, 200.0, 500.0, 1000.0)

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
            Text(text = "Recharge Pass", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown select Pass type
            item {
                Text(text = "Select Transit Card Pass Type", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activePassType == "MRT Pass") LightGreenBg else Color(0xFFF6F6F6))
                            .border(1.dp, if (activePassType == "MRT Pass") ForestGreen else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { viewModel.rechargePassType.value = "MRT Pass" }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MRT Dhaka Pass", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activePassType == "Rapid Pass") LightGreenBg else Color(0xFFF6F6F6))
                            .border(1.dp, if (activePassType == "Rapid Pass") ForestGreen else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { viewModel.rechargePassType.value = "Rapid Pass" }
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Dhaka Rapid Pass", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Payment method select Card vs bKash vs Nagad
            item {
                Text(text = "Payment Method Choice", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentMethod == "Card") LightGreenBg else Color(0xFFF9F9F9))
                            .border(1.dp, if (paymentMethod == "Card") ForestGreen else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { viewModel.rechargePaymentMethod.value = "Card" }
                            .padding(11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = ForestGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Card", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentMethod == "bKash") Color(0xFFFFF0F5) else Color(0xFFF9F9F9))
                            .border(1.dp, if (paymentMethod == "bKash") bKashPink else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { viewModel.rechargePaymentMethod.value = "bKash" }
                            .padding(11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("bKash", color = bKashPink, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentMethod == "Nagad") Color(0xFFFFF0E6) else Color(0xFFF9F9F9))
                            .border(1.dp, if (paymentMethod == "Nagad") NagadOrange else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { viewModel.rechargePaymentMethod.value = "Nagad" }
                            .padding(11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nagad", color = NagadOrange, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            // Pay inputs forms mapping selected method
            if (paymentMethod == "Card") {
                item {
                    Text(text = "Cardholder Name", color = Color.DarkGray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = "Tanjim Hasan",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth().testTag("cc_name_field"),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Credit Card Number", color = Color.DarkGray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = ccNumber,
                        onValueChange = { viewModel.creditCardNumber.value = it },
                        placeholder = { Text("1234 1234 1234 1234") },
                        modifier = Modifier.fillMaxWidth().testTag("cc_num_field"),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Expiry (MM/YY)", color = Color.DarkGray, fontSize = 12.sp)
                            OutlinedTextField(
                                value = ccExpiry,
                                onValueChange = { viewModel.creditCardExpiry.value = it },
                                placeholder = { Text("12/28") },
                                modifier = Modifier.fillMaxWidth().testTag("cc_expiry_field"),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Security CVC", color = Color.DarkGray, fontSize = 12.sp)
                            OutlinedTextField(
                                value = ccCvc,
                                onValueChange = { viewModel.creditCardCvc.value = it },
                                placeholder = { Text("123") },
                                modifier = Modifier.fillMaxWidth().testTag("cc_cvc_field"),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(text = "$paymentMethod Wallet Account No", color = Color.DarkGray, fontSize = 12.sp)
                    OutlinedTextField(
                        value = "01705154620",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            // Quick TopUp Recharge Amount Choice
            item {
                Text(text = "Choose Amount to Recharge (BDT)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (amount in amounts) {
                        val isSel = activeAmount == amount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) ForestGreen else LightGreenBg)
                                .clickable { viewModel.rechargeAmount.value = amount }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format("%.0f", amount),
                                color = if (isSel) Color.White else Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            // Main action trigger
            item {
                Button(
                    onClick = { viewModel.rechargeTransitPass() },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_recharge_pass_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Confirm & Pay BDT. ${activeAmount}", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(viewModel: TransitViewModel) {
    val favsList by viewModel.favoritesList.collectAsState()
    val currentFilter by viewModel.favoritesFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    // Form attributes for dialogue addition
    var addName by remember { mutableStateOf("") }
    var addFrom by remember { mutableStateOf("") }
    var addTo by remember { mutableStateOf("") }
    var addPrice by remember { mutableStateOf("25") }
    var addIsMetro by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // Top section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(text = "Favorite Passenger lines", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Horizontal filter tabs: All, Bus, Metro
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val filters = listOf("All", "Bus", "Metro")
            for (f in filters) {
                val isSel = currentFilter == f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) ForestGreen else LightGreenBg)
                        .clickable { viewModel.favoritesFilter.value = f }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = f,
                        color = if (isSel) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Active List filtered
        val filteredList = favsList.filter { fav ->
            when (currentFilter) {
                "Bus" -> !fav.isMetro
                "Metro" -> fav.isMetro
                else -> true
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .testTag("favorites_routes_list")
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Text(
                        text = "No saved favorite routes under this category.",
                        color = Color.Gray,
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(filteredList) { fav ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (fav.isMetro) Icons.Rounded.Train else Icons.Rounded.DirectionsBus,
                                    contentDescription = null,
                                    tint = ForestGreen
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = fav.name, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${fav.fromStop} -> ${fav.toStop}", color = Color.Gray, fontSize = 12.sp)
                                Text(text = "Next arrival in ${fav.etaMinutes} mins", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteFavoriteRoute(fav) },
                            modifier = Modifier.testTag("delete_favorite_btn_${fav.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .testTag("open_add_favorite_dialog_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = ForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Add new favorite Route", color = ForestGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Modal dialogue add new favorite route
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val cost = addPrice.toDoubleOrNull() ?: 25.0
                        viewModel.addNewFavoriteRoute(addName, addFrom, addTo, cost, addIsMetro)
                        showAddDialog = false
                        addName = ""
                        addFrom = ""
                        addTo = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.testTag("dialog_submit_favorite_btn")
                ) {
                    Text("Add Route")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = Color.DarkGray)
                }
            },
            title = { Text(text = "Add Favorite Route", color = ForestGreen, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Route Name")
                    OutlinedTextField(value = addName, onValueChange = { addName = it }, placeholder = { Text("e.g. Bus Glory") })
                    Text("From Stop")
                    OutlinedTextField(value = addFrom, onValueChange = { addFrom = it })
                    Text("To Stop")
                    OutlinedTextField(value = addTo, onValueChange = { addTo = it })
                    Text("Base Ticket Fare Price (BDT)")
                    OutlinedTextField(value = addPrice, onValueChange = { addPrice = it })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = addIsMetro, onCheckedChange = { addIsMetro = it })
                        Text("This is Metro train service")
                    }
                }
            }
        )
    }
}

@Composable
fun NotificationsScreen(viewModel: TransitViewModel) {
    val msgs by viewModel.notifications.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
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
            Text(text = "Notifications Alert Hub", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("notifications_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(msgs) { msg ->
                val titleWord = if (msg.contains("delay")) "Traffic Alert" else "Bus status update"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ForestGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Announcement, contentDescription = null, tint = ForestGreen)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = titleWord, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = msg, color = Color.DarkGray, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedbackScreen(viewModel: TransitViewModel) {
    var pickRate by remember { mutableStateOf(5) }
    var commentText by remember { mutableStateOf("") }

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
            Text(text = "Submit commute feedback", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "How would you rate us?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "pick a rate *",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Dynamic stars selector 1-5
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (sIdx in 1..5) {
                    val isActive = sIdx <= pickRate
                    IconButton(
                        onClick = { pickRate = sIdx },
                        modifier = Modifier.testTag("feedback_star_btn_$sIdx")
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Star $sIdx",
                            tint = if (isActive) Color(0xFFFFB03A) else Color.LightGray,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Tell us more about your experience",
                color = Color.DarkGray,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )

            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = { Text("Write here...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("feedback_comment_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = { viewModel.submitUserFeedback(pickRate, commentText) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_feedback_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Submit feedback", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
