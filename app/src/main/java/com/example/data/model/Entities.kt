package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Tanjim Hasan",
    val email: String = "tanjimhasan44@gmail.com",
    val nid: String = "239291398719",
    val dob: String = "2003-02-14",
    val address: String = "B-69/F-1 AGB Colony, Motijheel, Dhaka",
    val mobile: String = "01705154620",
    val mrtPassId: String = "0798 014",
    val rapidPassId: String = "0823 487",
    val walletBalance: Double = 480.0,
    val isRemebered: Boolean = true
)

@Entity(tableName = "buses")
data class BusEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val plateNumber: String,
    val driverName: String,
    val ownerMobile: String,
    val routeStopsStr: String, // e.g. "Gazipur, Uttara, Airport, Banani, Tejgaon, Moghbazar, Shantinagar, Gulistan"
    val statusStr: String, // "On time", "Delayed", "Canceled"
    val price: Double,
    val etaMinutes: Int,
    val destination: String = "Gulistan"
)

@Entity(tableName = "feedbacks")
data class FeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val userEmail: String,
    val rating: Int,
    val comment: String,
    val replyComment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val busName: String,
    val fromStop: String,
    val toStop: String,
    val price: Double,
    val dateStr: String, // e.g. "Today / 16:00"
    val timestamp: Long = System.currentTimeMillis()
)

data class FavoriteRoute(
    val id: Int,
    val name: String,
    val fromStop: String,
    val toStop: String,
    val price: Double,
    val isMetro: Boolean,
    val etaMinutes: Int
)
