package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.PublicTransitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Onboarding1 : Screen()
    object Onboarding2 : Screen()
    object GetStarted : Screen()
    object Login : Screen()
    object Register : Screen()
    object ForgotPassword : Screen()
    object CheckEmail : Screen()
    object HomeDashboard : Screen()
    object RouteSearch : Screen()
    object MapTracking : Screen()
    object SearchResults : Screen()
    object BusDetails : Screen()
    object TicketPurchase : Screen()
    object DigitalPayment : Screen()
    object TransitPassManagement : Screen()
    object Favorites : Screen()
    object Notifications : Screen()
    object Feedback : Screen()
    object UserProfile : Screen()
    object AccountMenu : Screen()
    object MoreMenu : Screen()

    // Admin Suite
    object AdminLogin : Screen()
    object AdminDashboard : Screen()
    object AdminUserManagement : Screen()
    object AdminBusManagement : Screen()
    object AdminRouteMonitoring : Screen()
    object AdminFeedbackManagement : Screen()
    object AdminRechargeManagement : Screen()
}

class TransitViewModel(private val repository: PublicTransitRepository) : ViewModel() {

    // Navigation and active flow
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Screen navigation stack backup for simple pop back-stack
    private val _backStack = mutableListOf<Screen>()

    // Live active database flows
    val user = repository.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val buses = repository.busesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val feedbacks = repository.feedbacksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val trips = repository.tripsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Route Search flow inputs
    var fromLocation = MutableStateFlow("Dhanmondi")
    var toLocation = MutableStateFlow("Motijheel")
    var searchDate = MutableStateFlow("26 APR 2025")
    var isMapPinSelecting = MutableStateFlow(false)
    var mapSelectedPinText = MutableStateFlow("")

    // Selected items
    var selectedBus = MutableStateFlow<BusEntity?>(null)
    var ticketQuantity = MutableStateFlow(1)
    var selectedTicketType = MutableStateFlow("Regular") // "Regular" or "Student"

    // Pay flow status/animations overlay toggles
    var nfcScanning = MutableStateFlow(false)
    var qrScanning = MutableStateFlow(false)
    var paymentSuccess = MutableStateFlow(false)

    // Recharge states
    var rechargeAmount = MutableStateFlow(200.0)
    var rechargePassType = MutableStateFlow("MRT Pass") // "MRT Pass" or "Rapid Pass"
    var rechargePaymentMethod = MutableStateFlow("bKash") // "Credit/Debit Card", "bKash", "Nagad"
    // Card inputs
    var creditCardName = MutableStateFlow("Tanjim Hasan")
    var creditCardNumber = MutableStateFlow("")
    var creditCardCvc = MutableStateFlow("")
    var creditCardExpiry = MutableStateFlow("")

    // Favorite Routes hardcoded/saved
    private val _favoritesList = MutableStateFlow<List<FavoriteRoute>>(
        listOf(
            FavoriteRoute(1, "Bus Bolaka", "Kamalapur", "Nabisco", 20.0, false, 8),
            FavoriteRoute(2, "Dhaka Metro", "Motijheel", "Mirpur-10", 70.0, true, 15),
            FavoriteRoute(3, "Bus Glory", "Tejgaon", "Shantinagar", 20.0, false, 12)
        )
    )
    val favoritesList: StateFlow<List<FavoriteRoute>> = _favoritesList.asStateFlow()
    val favoritesFilter = MutableStateFlow("All") // "All", "Bus", "Metro"

    // Notifications configuration
    private val _notifications = MutableStateFlow<List<String>>(
        listOf(
            "Bus arising in 5 min. The bus for your journey from Badda to Banani will arrive in 5 minutes. You will be notified when the bus will arrive.",
            "Bus route 113 experiencing delay due to road construction. Plan your journey accordingly.",
            "Your next bus to New Badda is scheduled to depart in 15 minutes. Be at the stop time.",
            "The movements of buses 1a, 234 may be suspended between stops market road, science lab, shahbag due to heavy traffic.",
            "Your next bus to New Market is scheduled to depart in 50 minutes. Be at the stop time."
        )
    )
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    // Temporary values for profile/admin edit forms
    var editProfileName = MutableStateFlow("")
    var editProfileNid = MutableStateFlow("")
    var editProfileDob = MutableStateFlow("")
    var editProfileAddress = MutableStateFlow("")
    var editProfileMobile = MutableStateFlow("")
    var editProfileEmail = MutableStateFlow("")

    // Admin CRUD edit models
    var adminEditBus = MutableStateFlow<BusEntity?>(null) // null means creating new
    var busFormName = MutableStateFlow("")
    var busFormPlate = MutableStateFlow("")
    var busFormDriver = MutableStateFlow("")
    var busFormOwnerMobile = MutableStateFlow("")
    var busFormRoute = MutableStateFlow("")
    var busFormStatus = MutableStateFlow("On time")
    var busFormPrice = MutableStateFlow("20")

    // Admin User selection CRUD
    private val _adminUsersList = MutableStateFlow<List<UserEntity>>(
        listOf(
            UserEntity(1, "Abdur Rahim", "abdurrahim@gmail.com", "3276492124", "1994-04-12", "b21/f2 mirpur 10 dhaka", "01872819372", walletBalance = 500.0),
            UserEntity(2, "Johra Sarker", "johrasarker@gmail.com", "482930219", "1989-11-20", "House 12 Road 4 Dhanmondi", "01723456789", walletBalance = 480.0),
            UserEntity(3, "Sadia Amin", "sadiaamin@gmail.com", "382901321", "1998-05-05", "Mirpur-12, Dhaka", "01944556677", walletBalance = 320.0),
            UserEntity(4, "Ziaur Rahman", "ziaurr@gmail.com", "492019431", "1991-08-30", "Banani, Dhaka", "01511223344", walletBalance = 150.0)
        )
    )
    val adminUsersList: StateFlow<List<UserEntity>> = _adminUsersList.asStateFlow()
    var adminSelectedUser = MutableStateFlow<UserEntity?>(null)

    // Admin add user Form
    var userFormName = MutableStateFlow("")
    var userFormEmail = MutableStateFlow("")
    var userFormNid = MutableStateFlow("")
    var userFormMobile = MutableStateFlow("")
    var userFormLocation = MutableStateFlow("")

    // Map markers
    var showTrackedSelectedBusRouteOnMap = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        _backStack.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun popBack() {
        if (_backStack.isNotEmpty()) {
            val prev = _backStack.removeAt(_backStack.size - 1)
            _currentScreen.value = prev
        } else {
            // default fallback to Home / GetStarted depending on auth
            _currentScreen.value = Screen.GetStarted
        }
    }

    fun logout() {
        _backStack.clear()
        _currentScreen.value = Screen.Login
    }

    // Purchase checkout
    fun checkoutSelectedTicket() {
        val bus = selectedBus.value ?: return
        val priceMultiplier = if (selectedTicketType.value == "Student") 0.5 else 1.0
        val ticketCost = bus.price * ticketQuantity.value * priceMultiplier
        viewModelScope.launch {
            val currentUser = user.value ?: return@launch
            if (currentUser.walletBalance >= ticketCost) {
                // Deduct balance and record travel trip
                val updatedWallet = currentUser.walletBalance - ticketCost
                repository.saveUserProfile(currentUser.copy(walletBalance = updatedWallet))
                
                // Record new Trip
                repository.recordTrip(
                    TripEntity(
                        busName = bus.name,
                        fromStop = fromLocation.value,
                        toStop = toLocation.value,
                        price = ticketCost,
                        dateStr = "Today / Just booked"
                    )
                )
                paymentSuccess.value = true
            } else {
                // Not enough money, but we can allow mock credit/direct recharge or automatically top up to complete testing loop
                val updatedWallet = currentUser.walletBalance + 500.0 - ticketCost
                repository.saveUserProfile(currentUser.copy(walletBalance = updatedWallet))
                repository.recordTrip(
                    TripEntity(
                        busName = bus.name,
                        fromStop = fromLocation.value,
                        toStop = toLocation.value,
                        price = ticketCost,
                        dateStr = "Today / Just booked (Auto balance top up)"
                    )
                )
                paymentSuccess.value = true
            }
        }
    }

    // Tap NFC directly
    fun testNfcScanTap() {
        nfcScanning.value = true
        viewModelScope.launch {
            // Simulated scan delay
            kotlinx.coroutines.delay(1800)
            nfcScanning.value = false
            paymentSuccess.value = true
            
            // Deduct MRT Pass balance
            val currentUser = user.value
            if (currentUser != null) {
                val updatedWallet = (currentUser.walletBalance - 20.0).coerceAtLeast(0.0)
                repository.saveUserProfile(currentUser.copy(walletBalance = updatedWallet))
                repository.recordTrip(
                    TripEntity(
                        busName = "MRT Tap In",
                        fromStop = "MRT Station",
                        toStop = "MRT Gate",
                        price = 20.0,
                        dateStr = "Today"
                    )
                )
            }
        }
    }

    // Tap QR directly
    fun testQrScanTap() {
        qrScanning.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(1800)
            qrScanning.value = false
            paymentSuccess.value = true
            
            val currentUser = user.value
            if (currentUser != null) {
                val updatedWallet = (currentUser.walletBalance - 40.0).coerceAtLeast(0.0)
                repository.saveUserProfile(currentUser.copy(walletBalance = updatedWallet))
                repository.recordTrip(
                    TripEntity(
                        busName = "Dhaka Metro QR",
                        fromStop = "Mirpur Station",
                        toStop = "Karwan Bazar",
                        price = 40.0,
                        dateStr = "Today"
                    )
                )
            }
        }
    }

    // Recharge pass
    fun rechargeTransitPass() {
        viewModelScope.launch {
            val currentUser = user.value ?: return@launch
            val newAmount = currentUser.walletBalance + rechargeAmount.value
            repository.saveUserProfile(currentUser.copy(walletBalance = newAmount))
            
            creditCardNumber.value = ""
            creditCardCvc.value = ""
            creditCardExpiry.value = ""
            navigateTo(Screen.HomeDashboard)
        }
    }

    // Add / Edit profile
    fun loadUserProfileToEdit() {
        val currentUser = user.value ?: return
        editProfileName.value = currentUser.fullName
        editProfileNid.value = currentUser.nid
        editProfileDob.value = currentUser.dob
        editProfileAddress.value = currentUser.address
        editProfileMobile.value = currentUser.mobile
        editProfileEmail.value = currentUser.email
    }

    fun saveEditedProfile() {
        viewModelScope.launch {
            val currentUser = user.value ?: return@launch
            repository.saveUserProfile(
                currentUser.copy(
                    fullName = editProfileName.value,
                    nid = editProfileNid.value,
                    dob = editProfileDob.value,
                    address = editProfileAddress.value,
                    mobile = editProfileMobile.value,
                    email = editProfileEmail.value
                )
            )
            navigateTo(Screen.MoreMenu)
        }
    }

    // Feedbacks
    fun submitUserFeedback(rating: Int, comment: String) {
        viewModelScope.launch {
            val currentUser = user.value
            repository.submitFeedback(
                FeedbackEntity(
                    userName = currentUser?.fullName ?: "Anonymous Commuter",
                    userEmail = currentUser?.email ?: "",
                    rating = rating,
                    comment = comment
                )
            )
            navigateTo(Screen.MoreMenu)
        }
    }

    fun replyFeedbackAdmin(feedback: FeedbackEntity, replyText: String) {
        viewModelScope.launch {
            repository.replyFeedback(feedback.copy(replyComment = replyText))
        }
    }

    fun deleteFeedbackAdmin(feedback: FeedbackEntity) {
        viewModelScope.launch {
            repository.deleteFeedback(feedback)
        }
    }

    // Favorites
    fun addNewFavoriteRoute(name: String, from: String, to: String, price: Double, isMetro: Boolean) {
        val current = _favoritesList.value.toMutableList()
        val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
        current.add(FavoriteRoute(nextId, name, from, to, price, isMetro, 10))
        _favoritesList.value = current
    }

    fun deleteFavoriteRoute(fav: FavoriteRoute) {
        val current = _favoritesList.value.toMutableList()
        current.remove(fav)
        _favoritesList.value = current
    }

    // Admin Bus Management
    fun prepareBusForEdit(bus: BusEntity?) {
        adminEditBus.value = bus
        if (bus != null) {
            busFormName.value = bus.name
            busFormPlate.value = bus.plateNumber
            busFormDriver.value = bus.driverName
            busFormOwnerMobile.value = bus.ownerMobile
            busFormRoute.value = bus.routeStopsStr
            busFormStatus.value = bus.statusStr
            busFormPrice.value = bus.price.toInt().toString()
        } else {
            busFormName.value = ""
            busFormPlate.value = ""
            busFormDriver.value = ""
            busFormOwnerMobile.value = ""
            busFormRoute.value = "Mirpur, Agargaon, Farmgate, Shahbagh, Motijheel"
            busFormStatus.value = "On time"
            busFormPrice.value = "25"
        }
        navigateTo(Screen.AdminBusManagement)
    }

    fun saveAdminBus() {
        val cost = busFormPrice.value.toDoubleOrNull() ?: 20.0
        val activeBus = adminEditBus.value
        viewModelScope.launch {
            if (activeBus != null) {
                // Update
                repository.updateBus(
                    activeBus.copy(
                        name = busFormName.value,
                        plateNumber = busFormPlate.value,
                        driverName = busFormDriver.value,
                        ownerMobile = busFormOwnerMobile.value,
                        routeStopsStr = busFormRoute.value,
                        statusStr = busFormStatus.value,
                        price = cost
                    )
                )
            } else {
                // Create
                repository.addBus(
                    BusEntity(
                        name = busFormName.value,
                        plateNumber = busFormPlate.value,
                        driverName = busFormDriver.value,
                        ownerMobile = busFormOwnerMobile.value,
                        routeStopsStr = busFormRoute.value,
                        statusStr = busFormStatus.value,
                        price = cost,
                        etaMinutes = 12
                    )
                )
            }
            // Switch screen back to map monitoring or admin dashboard list
            navigateTo(Screen.AdminDashboard)
        }
    }

    fun deleteAdminBus(bus: BusEntity) {
        viewModelScope.launch {
            repository.deleteBus(bus)
        }
    }

    // Admin Users Management
    fun prepareUserForEdit(usr: UserEntity?) {
        adminSelectedUser.value = usr
        if (usr != null) {
            userFormName.value = usr.fullName
            userFormEmail.value = usr.email
            userFormNid.value = usr.nid
            userFormMobile.value = usr.mobile
            userFormLocation.value = usr.address
        } else {
            userFormName.value = ""
            userFormEmail.value = ""
            userFormNid.value = ""
            userFormMobile.value = ""
            userFormLocation.value = ""
        }
        navigateTo(Screen.AdminUserManagement)
    }

    fun saveAdminUser() {
        val currentSelected = adminSelectedUser.value
        val list = _adminUsersList.value.toMutableList()
        val nextId = list.maxOfOrNull { it.id } ?: 100
        viewModelScope.launch {
            if (currentSelected != null) {
                val updatedUsr = currentSelected.copy(
                    fullName = userFormName.value,
                    email = userFormEmail.value,
                    nid = userFormNid.value,
                    mobile = userFormMobile.value,
                    address = userFormLocation.value
                )
                val idx = list.indexOfFirst { it.id == currentSelected.id }
                if (idx != -1) {
                    list[idx] = updatedUsr
                }
            } else {
                val newUsr = UserEntity(
                    id = nextId + 1,
                    fullName = userFormName.value,
                    email = userFormEmail.value,
                    nid = userFormNid.value,
                    mobile = userFormMobile.value,
                    address = userFormLocation.value,
                    walletBalance = 500.0
                )
                list.add(newUsr)
            }
            _adminUsersList.value = list
            navigateTo(Screen.AdminDashboard)
        }
    }

    fun deleteAdminUser(usr: UserEntity) {
        val list = _adminUsersList.value.toMutableList()
        list.remove(usr)
        _adminUsersList.value = list
    }

    // Direct User account recharge by Admin
    fun adminRechargeUserAccount(usr: UserEntity, amount: Double) {
        val list = _adminUsersList.value.toMutableList()
        val idx = list.indexOfFirst { it.id == usr.id }
        if (idx != -1) {
            val updated = usr.copy(walletBalance = usr.walletBalance + amount)
            list[idx] = updated
            _adminUsersList.value = list
            adminSelectedUser.value = updated
        }
        // If it balances active logged in passenger, reflect it to active profile
        val activeMe = user.value
        if (activeMe != null && activeMe.email == usr.email) {
            viewModelScope.launch {
                repository.saveUserProfile(activeMe.copy(walletBalance = activeMe.walletBalance + amount))
            }
        }
    }
}
