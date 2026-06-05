package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PublicTransitRepository(private val database: AppDatabase) {

    val userFlow: Flow<UserEntity?> = database.userDao().getUserFlow()
    val busesFlow: Flow<List<BusEntity>> = database.busDao().getAllBusesFlow()
    val feedbacksFlow: Flow<List<FeedbackEntity>> = database.feedbackDao().getAllFeedbacksFlow()
    val tripsFlow: Flow<List<TripEntity>> = database.tripDao().getAllTripsFlow()

    suspend fun seedDatabaseIfEmpty() {
        // Seed standard active Passenger Profile
        val existingUser = database.userDao().getUserSync()
        if (existingUser == null) {
            database.userDao().insertUser(
                UserEntity(
                    id = 1,
                    fullName = "Tanjim Hasan",
                    email = "tanjimhasan44@gmail.com",
                    nid = "239291398719",
                    dob = "2003-02-14",
                    address = "B-69/F-1 AGB Colony, Motijheel, Dhaka",
                    mobile = "01705154620",
                    mrtPassId = "0798 014",
                    rapidPassId = "0823 487",
                    walletBalance = 480.0,
                    isRemebered = true
                )
            )
        }

        // Seed initial transit buses and metros
        val busesList = database.busDao().getAllBusesFlow().firstOrNull() ?: emptyList()
        if (busesList.isEmpty()) {
            val preseededBuses = listOf(
                BusEntity(
                    name = "Bus Bolaka",
                    plateNumber = "KADHK-1786",
                    driverName = "Kuddus Alam",
                    ownerMobile = "01777292727",
                    routeStopsStr = "Gazipur, Uttara, Airport, Banani, Tejgaon, Moghbazar, Shantinagar, Gulistan",
                    statusStr = "On time",
                    price = 20.0,
                    etaMinutes = 5,
                    destination = "Tejgaon"
                ),
                BusEntity(
                    name = "Dhaka Metro",
                    plateNumber = "MR-9921",
                    driverName = "Rahim Mia",
                    ownerMobile = "01822181818",
                    routeStopsStr = "Mirpur-11, Mirpur-10, Agargaon, Karwan Bazar, Shahbagh, Dhaka University, Motijheel",
                    statusStr = "On time",
                    price = 40.0,
                    etaMinutes = 10,
                    destination = "Motijheel"
                ),
                BusEntity(
                    name = "Bus Glory",
                    plateNumber = "GL-1234",
                    driverName = "Sufian Khan",
                    ownerMobile = "01933191919",
                    routeStopsStr = "Shahbagh, Banglamotor, Karwan Bazar, Farmgate, Tejgaon, Nabisco, Mohakhali, Banani",
                    statusStr = "Delayed",
                    price = 15.0,
                    etaMinutes = 15,
                    destination = "Banani"
                ),
                BusEntity(
                    name = "Bus BRTC",
                    plateNumber = "BR-7712",
                    driverName = "Anwar Hossain",
                    ownerMobile = "01544151515",
                    routeStopsStr = "Tejgaon, Farmgate, Shahbagh, Dhaka University, Gulistan, Motijheel, Kamalapur",
                    statusStr = "On time",
                    price = 25.0,
                    etaMinutes = 8,
                    destination = "Dhaka University"
                ),
                BusEntity(
                    name = "Victor",
                    plateNumber = "VC-5561",
                    driverName = "Faruk Sadek",
                    ownerMobile = "01711122233",
                    routeStopsStr = "Savar, Gabtoli, Kalyanpur, Shyamoli, Asad Gate, Science Lab, Shahbagh, Badda, Kuril",
                    statusStr = "On time",
                    price = 30.0,
                    etaMinutes = 12,
                    destination = "Kuril"
                ),
                BusEntity(
                    name = "Alif",
                    plateNumber = "AL-9876",
                    driverName = "Hasan Ali",
                    ownerMobile = "01788334455",
                    routeStopsStr = "Mirpur-1, Mirpur-10, Agargaon, Farmgate, Shahbagh, Paltan, Motijheel, Kamalapur",
                    statusStr = "On time",
                    price = 25.0,
                    etaMinutes = 9,
                    destination = "Kamalapur"
                ),
                BusEntity(
                    name = "Dewaan",
                    plateNumber = "DW-3210",
                    driverName = "Rashed Kabir",
                    ownerMobile = "01922334455",
                    routeStopsStr = "Gazipur, Board Bazar, Tongi, Airport, Khilkhet, Kuril, Badda, Rampura, Motijheel",
                    statusStr = "On time",
                    price = 35.0,
                    etaMinutes = 14,
                    destination = "Motijheel"
                ),
                BusEntity(
                    name = "Sabab",
                    plateNumber = "SB-4455",
                    driverName = "Liton Sheikh",
                    ownerMobile = "01622334455",
                    routeStopsStr = "Mirpur-12, Mirpur-10, Kazipara, Shewrapara, Agargaon, Karwan Bazar, Shahbagh, Gulistan",
                    statusStr = "On time",
                    price = 20.0,
                    etaMinutes = 7,
                    destination = "Gulistan"
                )
            )
            for (bus in preseededBuses) {
                database.busDao().insertBus(bus)
            }
        }

        // Seed initial recent trips history if empty
        val tripsList = database.tripDao().getAllTripsFlow().firstOrNull() ?: emptyList()
        if (tripsList.isEmpty()) {
            val preseededTrips = listOf(
                TripEntity(
                    busName = "Bus Bolaka",
                    fromStop = "Dhanmondi",
                    toStop = "Motijheel",
                    price = 20.0,
                    dateStr = "Today / 16:00"
                ),
                TripEntity(
                    busName = "Dhaka Metro",
                    fromStop = "Mirpur-11",
                    toStop = "Karwan Bazar",
                    price = 40.0,
                    dateStr = "Today / 16:15"
                ),
                TripEntity(
                    busName = "Bus Glory",
                    fromStop = "Shahbagh",
                    toStop = "Mirpur-10",
                    price = 15.0,
                    dateStr = "Yesterday"
                ),
                TripEntity(
                    busName = "Dhaka Metro",
                    fromStop = "Motijheel",
                    toStop = "Shahbagh",
                    price = 20.0,
                    dateStr = "Yesterday"
                )
            )
            for (trip in preseededTrips) {
                database.tripDao().insertTrip(trip)
            }
        }

        // Seed some initial Feedbacks if empty
        val feedbackList = database.feedbackDao().getAllFeedbacksFlow().firstOrNull() ?: emptyList()
        if (feedbackList.isEmpty()) {
            database.feedbackDao().insertFeedback(
                FeedbackEntity(
                    userName = "Johra Sarker",
                    userEmail = "johrasarker@gmail.com",
                    rating = 4,
                    comment = "I really appreciate a multiple methods for payments. It is very fast and responsive.",
                    replyComment = "Thank you Johra! We are constantly working on introducing even more dynamic cards."
                )
            )
            database.feedbackDao().insertFeedback(
                FeedbackEntity(
                    userName = "Sadia Amin",
                    userEmail = "sadiaamin@gmail.com",
                    rating = 5,
                    comment = "Brilliant tracking accuracy! I never have to guess when the next metro lines arrive at Mirpur station anymore.",
                    replyComment = ""
                )
            )
        }
    }

    // User Operations
    suspend fun saveUserProfile(user: UserEntity) {
        database.userDao().insertUser(user)
    }

    // Bus Operations
    suspend fun addBus(bus: BusEntity) {
        database.busDao().insertBus(bus)
    }

    suspend fun updateBus(bus: BusEntity) {
        database.busDao().updateBus(bus)
    }

    suspend fun deleteBus(bus: BusEntity) {
        database.busDao().deleteBus(bus)
    }

    // Feedback Operations
    suspend fun submitFeedback(feedback: FeedbackEntity) {
        database.feedbackDao().insertFeedback(feedback)
    }

    suspend fun replyFeedback(feedback: FeedbackEntity) {
        database.feedbackDao().updateFeedback(feedback)
    }

    suspend fun deleteFeedback(feedback: FeedbackEntity) {
        database.feedbackDao().deleteFeedback(feedback)
    }

    // Trip Operations
    suspend fun recordTrip(trip: TripEntity) {
        database.tripDao().insertTrip(trip)
    }
}
