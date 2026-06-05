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
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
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
import com.example.data.model.BusEntity
import com.example.data.model.TripEntity
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.theme.MidGreen
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

@Composable
fun HomeDashboardScreen(viewModel: TransitViewModel) {
    val activeUser by viewModel.user.collectAsState()
    val tripHistory by viewModel.trips.collectAsState()

    val userName = activeUser?.fullName ?: "Tanjim"
    val balanceStr = String.format("BDT. %.0f", activeUser?.walletBalance ?: 480.0)
    val passNo = activeUser?.mrtPassId ?: "0798 014"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp) // Leave space for bottom bar
    ) {
        // Top profile greeting
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(LightGreenBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(36.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Hello Commuter!", color = Color.Gray, fontSize = 12.sp)
                    Text(text = "Hey, $userName", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            IconButton(
                onClick = { viewModel.navigateTo(Screen.Notifications) },
                modifier = Modifier.testTag("dashboard_notifications_btn")
            ) {
                BadgedBox(
                    badge = { Badge(containerColor = Color.Red) { Text("2") } }
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = ForestGreen)
                }
            }
        }

        // MRT Pass Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ForestGreen)
                .padding(20.dp)
                .testTag("mrt_pass_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Nagar Paribahan", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Icon(Icons.Rounded.DirectionsBus, contentDescription = null, tint = Color.White)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(text = "MRT / Rapid Pass", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(text = "BALANCE", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        Text(text = balanceStr, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "PASS NO / ID", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        Text(text = passNo, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick pass add helper text
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { viewModel.navigateTo(Screen.TransitPassManagement) }
                    .testTag("recharge_pass_quick_btn")
            ) {
                Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Recharge Pass", color = ForestGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Category Menu Actions Header
        Text(
            text = "Quick Utilities",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        // Category Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val itemsList = listOf(
                Triple("Search", Icons.Rounded.Search, Screen.RouteSearch),
                Triple("Pay Gate", Icons.Rounded.CreditCard, Screen.DigitalPayment),
                Triple("Fav Station", Icons.Rounded.Favorite, Screen.Favorites),
                Triple("Feedback", Icons.Rounded.Feedback, Screen.Feedback)
            )

            for ((label, icon, scr) in itemsList) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .clickable { viewModel.navigateTo(scr) },
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = label, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Recent Trips Section
        Text(
            text = "Your Recent Trips",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp)
                .testTag("recent_trips_list")
        ) {
            items(tripHistory) { trip ->
                TripRowItem(trip)
            }
        }
    }
}

@Composable
fun TripRowItem(trip: TripEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreenBg),
        shape = RoundedCornerShape(10.dp)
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ForestGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (trip.busName.contains("Metro")) Icons.Rounded.Train else Icons.Rounded.DirectionsBus,
                        contentDescription = null,
                        tint = ForestGreen
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = trip.busName, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "From ${trip.fromStop} -> To ${trip.toStop}", color = Color.Gray, fontSize = 11.sp)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(text = String.format("BDT %.0f", trip.price), color = ForestGreen, fontSize = 14.sp, fontWeight = FontWeight.Black)
                Text(text = trip.dateStr, color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun RouteSearchScreen(viewModel: TransitViewModel) {
    val fromLoc by viewModel.fromLocation.collectAsState()
    val toLoc by viewModel.toLocation.collectAsState()
    val dateSelected by viewModel.searchDate.collectAsState()

    val dates = listOf("26\nFRI", "27\nSAT", "28\nSUN", "29\nMON", "30\nTUE")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 60.dp)
    ) {
        // Top title bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreen)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Where would you like to go?",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // From
            Text(text = "From Location", color = Color.DarkGray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = fromLoc,
                onValueChange = { viewModel.fromLocation.value = it },
                placeholder = { Text("Starting bus stop") },
                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("search_from_input"),
                shape = RoundedCornerShape(10.dp)
            )

            // Swap locations btn
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = {
                        val temp = fromLoc
                        viewModel.fromLocation.value = toLoc
                        viewModel.toLocation.value = temp
                    }
                ) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = "Swap Locations", tint = ForestGreen, modifier = Modifier.size(28.dp))
                }
            }

            // To
            Text(text = "To Location", color = Color.DarkGray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = toLoc,
                onValueChange = { viewModel.toLocation.value = it },
                placeholder = { Text("Destination bus stop") },
                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ForestGreen) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("search_to_input"),
                shape = RoundedCornerShape(10.dp)
            )

            // Choose on map link
            OutlinedButton(
                onClick = {
                    viewModel.isMapPinSelecting.value = true
                    viewModel.navigateTo(Screen.MapTracking)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("choose_map_location_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Map, contentDescription = null, tint = ForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Choose On Map", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            }

            // Date Selector
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Departure Date (APR 2025)", color = Color.DarkGray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (d in dates) {
                    val parts = d.split("\n")
                    val isSelected = dateSelected.contains(parts[0])
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ForestGreen else LightGreenBg)
                            .clickable { viewModel.searchDate.value = "${parts[0]} APR 2025" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = parts[0], color = if (isSelected) Color.White else Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Black)
                            Text(text = parts[1], color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Search Trigger CTA
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = { viewModel.navigateTo(Screen.SearchResults) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("search_buses_submit_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Search Bus Services", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Recent Searches Header
            Text(text = "Recent Searches", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Column {
                val searches = listOf(
                    "Motijheel" to "Banani",
                    "Shadarghat" to "Link Road",
                    "New Badda" to "Mirpur 10",
                    "Azimpur" to "Uttara Center"
                )
                for ((f, t) in searches) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.fromLocation.value = f
                                viewModel.toLocation.value = t
                                viewModel.navigateTo(Screen.SearchResults)
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = Color.LightGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "$f -> $t", color = Color.DarkGray, fontSize = 14.sp)
                        }
                        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = Color.LightGray)
                    }
                    HorizontalDivider(color = Color(0xFFF1F1F1))
                }
            }
        }
    }
}

@Composable
fun SearchResultsScreen(viewModel: TransitViewModel) {
    val busList by viewModel.buses.collectAsState()
    val fromLoc by viewModel.fromLocation.collectAsState()
    val toLoc by viewModel.toLocation.collectAsState()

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
            Text(
                text = "Available Buses: $fromLoc -> $toLoc",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Select a bus service below to book tickets or track on-route position",
            color = Color.Gray,
            fontSize = 13.sp,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .testTag("bus_results_list")
        ) {
            items(busList) { bus ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = LightGreenBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                    Icon(Icons.Rounded.DirectionsBus, contentDescription = null, tint = ForestGreen)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = bus.name, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Plate: ${bus.plateNumber}", color = Color.Gray, fontSize = 11.sp)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (bus.statusStr == "Delayed") Color(0xFFFFECEB) else Color(0xFFECFDF3))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = bus.statusStr,
                                    color = if (bus.statusStr == "Delayed") Color(0xFFD92D20) else Color(0xFF039855),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "NEXT ARRIVAL", color = Color.Gray, fontSize = 10.sp)
                                Text(text = "In ${bus.etaMinutes} Mins", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            Column {
                                Text(text = "TICKET PRICE", color = Color.Gray, fontSize = 10.sp)
                                Text(text = String.format("BDT %.0f", bus.price), color = ForestGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.selectedBus.value = bus
                                    viewModel.navigateTo(Screen.BusDetails)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("select_bus_${bus.name.replace(" ", "_")}")
                            ) {
                                Text(text = "Details", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BusDetailsScreen(viewModel: TransitViewModel) {
    val bus by viewModel.selectedBus.collectAsState()
    val activeBus = bus ?: return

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
            Text(
                text = activeBus.name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Stops Timeline list vs Live Tracking map tabs
        var activeTab by remember { mutableStateOf("Timeline") } // "Timeline" or "Live Map"

        TabRow(
            selectedTabIndex = if (activeTab == "Timeline") 0 else 1,
            containerColor = LightGreenBg,
            contentColor = ForestGreen
        ) {
            Tab(
                selected = activeTab == "Timeline",
                onClick = { activeTab = "Timeline" }
            ) {
                Text("Stops Schedule", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
            Tab(
                selected = activeTab == "Live Map",
                onClick = { activeTab = "Live Map" }
            ) {
                Text("Real-Time Tracking Map", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
        }

        if (activeTab == "Timeline") {
            // Stops List timeline
            Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "DRIVER: ${activeBus.driverName}", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Owner Emergency Mobile: ${activeBus.ownerMobile}", color = Color.Gray, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeBus.statusStr == "Delayed") Color(0xFFFFECEB) else Color(0xFFECFDF3))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activeBus.statusStr,
                            color = if (activeBus.statusStr == "Delayed") Color(0xFFD92D20) else Color(0xFF039855),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = Color.LightGray)

                Spacer(modifier = Modifier.height(10.dp))

                // Stops Timeline drawing
                val stops = activeBus.routeStopsStr.split(", ")
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(stops.size) { index ->
                        val stop = stops[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (index == 3) ForestGreen else Color.LightGray)
                                )
                                if (index < stops.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(36.dp)
                                            .background(Color.LightGray)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = stop,
                                    color = Color.Black,
                                    fontWeight = if (index == 3) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                val scheduledTime = String.format("Next scheduled: Today / 16:%02d", index * 10)
                                Text(text = scheduledTime, color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // CTA to Purchase Ticket
                Button(
                    onClick = { viewModel.navigateTo(Screen.TicketPurchase) },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("details_buy_ticket_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Proceed to Buy Tickets", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Live map tracking view
            Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    MockInteractiveMap(busName = activeBus.name)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Buy Ticket direct
                Button(
                    onClick = { viewModel.navigateTo(Screen.TicketPurchase) },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Proceed to Buy Tickets", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TicketPurchaseScreen(viewModel: TransitViewModel) {
    val bus by viewModel.selectedBus.collectAsState()
    val qty by viewModel.ticketQuantity.collectAsState()
    val ticketType by viewModel.selectedTicketType.collectAsState()
    val fromLoc by viewModel.fromLocation.collectAsState()
    val toLoc by viewModel.toLocation.collectAsState()

    val activeBus = bus ?: return

    val discountMultInput = if (ticketType == "Student") 0.5 else 1.0
    val singlePriceFiltered = activeBus.price * discountMultInput
    val totalPrice = singlePriceFiltered * qty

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
            Text(
                text = "Select Tickets",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Bus summary badge card
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = activeBus.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Plate registration: ${activeBus.plateNumber}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "FROM", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                            Text(text = fromLoc, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "TO", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                            Text(text = toLoc, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Ticket type custom select
            Text(text = "Choose Ticket Class Type", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (ticketType == "Regular") LightGreenBg else Color(0xFFF6F6F6))
                        .border(1.dp, if (ticketType == "Regular") ForestGreen else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { viewModel.selectedTicketType.value = "Regular" }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Regular Class", color = Color.Black, fontWeight = FontWeight.Bold)
                        Text(text = "Full Base Fare price", color = Color.Gray, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (ticketType == "Student") LightGreenBg else Color(0xFFF6F6F6))
                        .border(1.dp, if (ticketType == "Student") ForestGreen else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { viewModel.selectedTicketType.value = "Student" }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Student Pass", color = Color.Black, fontWeight = FontWeight.Bold)
                        Text(text = "50% Discount applied", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // Quantity selector
            Text(text = "Select Quantity of Tickets", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "${ticketType} ticket cost (each): BDT $singlePriceFiltered", color = Color.DarkGray, fontSize = 14.sp)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (qty > 1) viewModel.ticketQuantity.value = qty - 1 },
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.dp, Color.Gray, CircleShape)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = Color.Black)
                    }

                    Text(
                        text = qty.toString(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    IconButton(
                        onClick = { if (qty < 10) viewModel.ticketQuantity.value = qty + 1 },
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.dp, Color.Gray, CircleShape)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = Color.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.LightGray)
            Spacer(modifier = Modifier.height(16.dp))

            // Fare breakdown price total
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Regular Class 1 x BDT ${activeBus.price}", color = Color.Gray, fontSize = 14.sp)
                Text(text = String.format("BDT %.0f", activeBus.price), color = Color.DarkGray, fontSize = 14.sp)
            }
            if (ticketType == "Student") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Student 50% discount", color = Color.Red, fontSize = 14.sp)
                    Text(text = "-50%", color = Color.Red, fontSize = 14.sp)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total Payable Amount", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = String.format("BDT. %.0f", totalPrice), color = ForestGreen, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }

            // Pay Trigger checkout
            Button(
                onClick = {
                    viewModel.checkoutSelectedTicket()
                    viewModel.navigateTo(Screen.DigitalPayment)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pay_ticket_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Pay BDT. $totalPrice Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MockInteractiveMap(busName: String) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreenBg)
    ) {
        val w = size.width
        val h = size.height

        // Draw Dhaka map schematic streets
        val strokeWidth = 8.dp.toPx()
        
        // Vert road representing VIP Airport road
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, 0f),
            end = androidx.compose.ui.geometry.Offset(w * 0.5f, h),
            strokeWidth = strokeWidth
        )

        // Horizontal road representing Mirpur Link
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(0f, h * 0.40f),
            end = androidx.compose.ui.geometry.Offset(w, h * 0.40f),
            strokeWidth = strokeWidth
        )

        // Diagonal bypass
        drawLine(
            color = Color.White,
            start = androidx.compose.ui.geometry.Offset(0f, h * 0.1f),
            end = androidx.compose.ui.geometry.Offset(w, h * 0.9f),
            strokeWidth = strokeWidth
        )

        // Circle stations
        drawCircle(
            color = ForestGreen,
            radius = 6.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.40f)
        )
        drawCircle(
            color = ForestGreen,
            radius = 6.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.30f)
        )
        drawCircle(
            color = ForestGreen,
            radius = 6.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.70f)
        )

        // Drawing user live location peg
        drawCircle(
            color = Color(0xFF2F80ED),
            radius = 10.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.55f),
            style = Stroke(3.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF2F80ED),
            radius = 4.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.55f)
        )

        // Drawing Bus live positioning peg on the map
        drawRoundRect(
            color = Color(0xFFD92D20),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.47f, h * 0.25f),
            size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
    }
}
