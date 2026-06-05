package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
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
import com.example.data.model.BusEntity
import com.example.data.model.FeedbackEntity
import com.example.data.model.UserEntity
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

@Composable
fun AdminDashboardScreen(viewModel: TransitViewModel) {
    val usersList by viewModel.adminUsersList.collectAsState()
    val busesList by viewModel.buses.collectAsState()
    val reviewsList by viewModel.feedbacks.collectAsState()

    var activeAdminTab by remember { mutableStateOf("Stats") } // "Stats", "Users", "Buses", "Feedback", "Direct Charge"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // App header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(vertical = 16.dp, horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Executive Hub", color = Color.White.copy(alpha = 0.70f), fontSize = 11.sp)
                    Text(text = "Nagar Admin Control", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.testTag("admin_logout_btn")
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = Color.White)
                }
            }
        }

        // Sub horizontal navigation tabs for admin panels
        ScrollableTabRow(
            selectedTabIndex = when (activeAdminTab) {
                "Stats" -> 0
                "Users" -> 1
                "Buses" -> 2
                "Feedback" -> 3
                else -> 4
            },
            containerColor = LightGreenBg,
            contentColor = ForestGreen,
            edgePadding = 12.dp
        ) {
            Tab(selected = activeAdminTab == "Stats", onClick = { activeAdminTab = "Stats" }) {
                Text("Analytics Stats", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeAdminTab == "Users", onClick = { activeAdminTab = "Users" }) {
                Text("Manage Users", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeAdminTab == "Buses", onClick = { activeAdminTab = "Buses" }) {
                Text("Manage Buses", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeAdminTab == "Feedback", onClick = { activeAdminTab = "Feedback" }) {
                Text("Reviews Reply", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeAdminTab == "Direct Charge", onClick = { activeAdminTab = "Direct Charge" }) {
                Text("Direct Topup", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Routing contents
        when (activeAdminTab) {
            "Stats" -> AdminStatsPanel(usersCount = usersList.size, busesCount = busesList.size, feedbacksCount = reviewsList.size)
            "Users" -> AdminUserManagement(viewModel)
            "Buses" -> AdminBusManagement(viewModel)
            "Feedback" -> AdminFeedbackManagement(viewModel)
            "Direct Charge" -> AdminRechargeManagement(viewModel)
        }
    }
}

@Composable
fun AdminStatsPanel(usersCount: Int, busesCount: Int, feedbacksCount: Int) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // KPI summary widgets grid
        item {
            Text(text = "System KPIs", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(label = "Active Passengers", value = usersCount.toString(), desc = "Registered", icon = Icons.Rounded.People, modifier = Modifier.weight(1f))
                    KpiCard(label = "Active Fleet", value = busesCount.toString(), desc = "On route databases", icon = Icons.Rounded.DirectionsBus, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(label = "Commuter Feedbacks", value = feedbacksCount.toString(), desc = "Comment flags", icon = Icons.Rounded.Feedback, modifier = Modifier.weight(1f))
                    KpiCard(label = "Total Fare Collected", value = "BDT. 48,200", desc = "Cashless revenue", icon = Icons.Rounded.AccountBalanceWallet, modifier = Modifier.weight(1f))
                }
            }
        }

        // Dynamic Chart drawing monthly incomes
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("revenue_chart"),
                colors = CardDefaults.cardColors(containerColor = LightGreenBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Total Monthly Revenue Collection (BDT x1000)", fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val w = size.width
                        val h = size.height

                        // Grid axis lines
                        drawLine(Color.LightGray, start = androidx.compose.ui.geometry.Offset(0f, h), end = androidx.compose.ui.geometry.Offset(w, h), strokeWidth = 1.dp.toPx())
                        drawLine(Color.LightGray, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(0f, h), strokeWidth = 1.dp.toPx())

                        // Curve line representation
                        val points = listOf(
                            androidx.compose.ui.geometry.Offset(0f, h * 0.8f),
                            androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.65f),
                            androidx.compose.ui.geometry.Offset(w * 0.4f, h * 0.5f),
                            androidx.compose.ui.geometry.Offset(w * 0.6f, h * 0.35f),
                            androidx.compose.ui.geometry.Offset(w * 0.8f, h * 0.45f),
                            androidx.compose.ui.geometry.Offset(w, h * 0.15f)
                        )

                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = ForestGreen,
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 3.dp.toPx()
                            )
                            drawCircle(
                                color = Color.Black,
                                radius = 4.dp.toPx(),
                                center = points[i]
                            )
                        }
                        drawCircle(
                            color = Color.Black,
                            radius = 4.dp.toPx(),
                            center = points.last()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val labels = listOf("Nov", "Dec", "Jan", "Feb", "Mar", "Apr")
                        for (l in labels) {
                            Text(text = l, color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Sub Device Traffic Sign-ins Bar chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Commuter Login Devices (Android vs iOS)", fontWeight = FontWeight.Bold, color = Color.DarkGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // iOS
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .fillMaxHeight(0.40f)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Color.Gray)
                            )
                            Text(text = "40% iOS", color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }

                        // Android
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .fillMaxHeight(0.72f)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(ForestGreen)
                            )
                            Text(text = "60% Android", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(label: String, value: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = LightGreenBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.Black)
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
            Text(text = desc, fontSize = 9.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AdminUserManagement(viewModel: TransitViewModel) {
    val users by viewModel.adminUsersList.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedUserForEdit by remember { mutableStateOf<UserEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Dialog fields
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editBalance by remember { mutableStateOf("480") }
    var editNid by remember { mutableStateOf("") }

    val filteredList = users.filter {
        it.fullName.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search passenger profiles...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
                modifier = Modifier.fillMaxWidth().testTag("admin_user_search"),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f).testTag("admin_users_list")) {
                items(filteredList) { u ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = u.fullName, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 14.sp)
                                Text(text = u.email, color = Color.Gray, fontSize = 11.sp)
                                Text(text = "MRT: ${u.mrtPassId} | BDT ${u.walletBalance}", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        selectedUserForEdit = u
                                        editName = u.fullName
                                        editEmail = u.email
                                        editBalance = String.format("%.0f", u.walletBalance)
                                        editNid = u.nid
                                        showDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_user_btn_${u.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ForestGreen)
                                }

                                IconButton(
                                    onClick = { viewModel.deleteAdminUser(u) },
                                    modifier = Modifier.testTag("delete_user_btn_${u.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Floating Action Button FAB
        FloatingActionButton(
            onClick = {
                selectedUserForEdit = null
                editName = ""
                editEmail = ""
                editBalance = "200"
                editNid = ""
                showDialog = true
            },
            containerColor = ForestGreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("admin_add_user_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add User", tint = Color.White)
        }
    }

    // Modal Edit/Add dialog
    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (selectedUserForEdit == null) "Add User Profile" else "Edit User Details",
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text("Full Name")
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, placeholder = { Text("Tanjim Hasan") }, shape = RoundedCornerShape(8.dp))

                    Text("Email Address")
                    OutlinedTextField(value = editEmail, onValueChange = { editEmail = it }, placeholder = { Text("tanjim@gmail.com") }, shape = RoundedCornerShape(8.dp))

                    Text("NID Number")
                    OutlinedTextField(value = editNid, onValueChange = { editNid = it }, shape = RoundedCornerShape(8.dp))

                    Text("Wallet Pass Balance (BDT)")
                    OutlinedTextField(value = editBalance, onValueChange = { editBalance = it }, shape = RoundedCornerShape(8.dp))

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = { showDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel", color = Color.Gray)
                        }

                        Button(
                            onClick = {
                                val bal = editBalance.toDoubleOrNull() ?: 200.0
                                viewModel.userFormName.value = editName
                                viewModel.userFormEmail.value = editEmail
                                viewModel.userFormNid.value = editNid
                                viewModel.adminSelectedUser.value = selectedUserForEdit
                                viewModel.saveAdminUser()
                                showDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier.weight(1f).testTag("dialog_save_user_submit_btn")
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBusManagement(viewModel: TransitViewModel) {
    val buses by viewModel.buses.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedBusForEdit by remember { mutableStateOf<BusEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Dialog form attributes
    var editName by remember { mutableStateOf("") }
    var editPlate by remember { mutableStateOf("") }
    var editDriver by remember { mutableStateOf("") }
    var editMobile by remember { mutableStateOf("") }
    var editStops by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("20") }
    var editStatus by remember { mutableStateOf("On-Time") }

    val filteredList = buses.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.plateNumber.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search bus registrations...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
                modifier = Modifier.fillMaxWidth().testTag("admin_bus_search"),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f).testTag("admin_buses_list")) {
                items(filteredList) { b ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = b.name, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 14.sp)
                                Text(text = "Plate: ${b.plateNumber} | Driver: ${b.driverName}", color = Color.Gray, fontSize = 11.sp)
                                Text(text = "Stops: ${b.routeStopsStr}", color = Color.DarkGray, fontSize = 11.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "Fare: BDT ${b.price} | ", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = b.statusStr,
                                        color = if (b.statusStr == "Delayed") Color.Red else Color(0xFF039855),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        selectedBusForEdit = b
                                        editName = b.name
                                        editPlate = b.plateNumber
                                        editDriver = b.driverName
                                        editMobile = b.ownerMobile
                                        editStops = b.routeStopsStr
                                        editPrice = String.format("%.0f", b.price)
                                        editStatus = b.statusStr
                                        showDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_bus_btn_${b.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = ForestGreen)
                                }

                                IconButton(
                                    onClick = { viewModel.deleteAdminBus(b) },
                                    modifier = Modifier.testTag("delete_bus_btn_${b.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Floating Action Button FAB
        FloatingActionButton(
            onClick = {
                selectedBusForEdit = null
                editName = ""
                editPlate = ""
                editDriver = ""
                editMobile = "+880 17"
                editStops = "Tejgaon, Shahbagh, Gulistan"
                editPrice = "20"
                editStatus = "On-Time"
                showDialog = true
            },
            containerColor = ForestGreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("admin_add_bus_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Bus", tint = Color.White)
        }
    }

    // Modal dialogue
    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (selectedBusForEdit == null) "Add Fleet Bus" else "Edit Fleet Details",
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text("Bus Fleet Name")
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, shape = RoundedCornerShape(6.dp))

                    Text("Plate Registration Number")
                    OutlinedTextField(value = editPlate, onValueChange = { editPlate = it }, shape = RoundedCornerShape(6.dp))

                    Text("Driver assigned Name")
                    OutlinedTextField(value = editDriver, onValueChange = { editDriver = it }, shape = RoundedCornerShape(6.dp))

                    Text("Emergency Contact Mobile")
                    OutlinedTextField(value = editMobile, onValueChange = { editMobile = it }, shape = RoundedCornerShape(6.dp))

                    Text("Route stops timeline (Comma-separated)")
                    OutlinedTextField(value = editStops, onValueChange = { editStops = it }, shape = RoundedCornerShape(6.dp))

                    Text("Ticket Base Price (BDT)")
                    OutlinedTextField(value = editPrice, onValueChange = { editPrice = it }, shape = RoundedCornerShape(6.dp))

                    Text("Status (On-Time / Delayed)")
                    Row {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (editStatus == "On-Time") LightGreenBg else Color(0xFFF6F6F6))
                                .clickable { editStatus = "On-Time" }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("On-Time") }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (editStatus == "Delayed") Color(0xFFFFECEB) else Color(0xFFF6F6F6))
                                .clickable { editStatus = "Delayed" }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Delayed", color = if (editStatus == "Delayed") Color.Red else Color.Black) }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(onClick = { showDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel", color = Color.Gray)
                        }

                        Button(
                            onClick = {
                                viewModel.busFormName.value = editName
                                viewModel.busFormPlate.value = editPlate
                                viewModel.busFormDriver.value = editDriver
                                viewModel.busFormOwnerMobile.value = editMobile
                                viewModel.busFormRoute.value = editStops
                                viewModel.busFormPrice.value = editPrice
                                viewModel.busFormStatus.value = editStatus
                                viewModel.adminEditBus.value = selectedBusForEdit
                                viewModel.saveAdminBus()
                                showDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            modifier = Modifier.weight(1f).testTag("dialog_save_bus_submit_btn")
                        ) {
                            Text("Save Fleet")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminFeedbackManagement(viewModel: TransitViewModel) {
    val feedbacks by viewModel.feedbacks.collectAsState()

    var replyingFeedbackId by remember { mutableStateOf<Int?>(null) }
    var replyText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Customer Feedbacks Desk", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.fillMaxSize().testTag("admin_feedbacks_reply_list")) {
            items(feedbacks) { f ->
                val isReplying = replyingFeedbackId == f.id
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg)
                ) {
                    Column(modifier = Modifier.padding(14.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = f.userEmail, fontWeight = FontWeight.Bold, color = ForestGreen, fontSize = 13.sp)
                            
                            Row {
                                repeat(f.rating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFB03A), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "\"${f.comment}\"", color = Color.DarkGray, fontSize = 12.sp)

                        if (f.replyComment.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .padding(8.dp)
                            ) {
                                Text(text = "ADMIN REPLY: ${f.replyComment}", color = ForestGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isReplying) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("Write reply alert message...") },
                                modifier = Modifier.fillMaxWidth().height(80.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { replyingFeedbackId = null }) {
                                    Text("Cancel", color = Color.Gray)
                                }
                                Button(
                                    onClick = {
                                        viewModel.replyFeedbackAdmin(f, replyText)
                                        replyingFeedbackId = null
                                        replyText = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                    modifier = Modifier.testTag("submit_feedback_reply_btn_${f.id}")
                                ) {
                                    Text("Send reply Notification")
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(
                                    onClick = {
                                        replyingFeedbackId = f.id
                                        replyText = ""
                                    },
                                    modifier = Modifier.testTag("admin_reply_trigger_${f.id}")
                                ) {
                                    Text("Reply Desk Alert", color = ForestGreen, fontWeight = FontWeight.Bold)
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
fun AdminRechargeManagement(viewModel: TransitViewModel) {
    val usersList by viewModel.adminUsersList.collectAsState()

    var selectedUserId by remember { mutableStateOf<Int?>(null) }
    var topupAmount by remember { mutableStateOf("100") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Manual direct commuter Balance Recharger", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
        Text(text = "Directly specify a commuter pass profile and increment their wallet balance instantly.", color = Color.Gray, fontSize = 12.sp)

        HorizontalDivider(color = Color.LightGray)

        Text(text = "Choose Commuter target profile", color = Color.DarkGray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

        LazyColumn(modifier = Modifier.weight(1f).testTag("admin_recharge_users_list")) {
            items(usersList) { u ->
                val isSelected = selectedUserId == u.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, if (isSelected) ForestGreen else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { selectedUserId = u.id },
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) LightGreenBg else Color(0xFFFAFAFA))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = u.fullName, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 13.sp)
                            Text(text = "Pass card ID: ${u.mrtPassId}", color = Color.Gray, fontSize = 11.sp)
                        }

                        Text(text = "Current: BDT ${u.walletBalance}", fontWeight = FontWeight.Black, color = ForestGreen, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "Manual topup money amount (BDT)", color = Color.DarkGray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = topupAmount,
            onValueChange = { topupAmount = it },
            placeholder = { Text("e.g. 100") },
            modifier = Modifier.fillMaxWidth().testTag("admin_charge_balance_input"),
            shape = RoundedCornerShape(10.dp)
        )

        Button(
            onClick = {
                val trgId = selectedUserId
                if (trgId != null) {
                    val incremental = topupAmount.toDoubleOrNull() ?: 100.0
                    val targetUser = usersList.firstOrNull { it.id == trgId }
                    if (targetUser != null) {
                        viewModel.adminRechargeUserAccount(targetUser, incremental)
                    }
                    selectedUserId = null
                    topupAmount = "100"
                }
            },
            enabled = selectedUserId != null,
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("admin_direct_recharge_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Confirm & Increment Commuter Wallet balance", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
