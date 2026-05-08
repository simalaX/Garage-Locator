package com.garagelocator

import androidx.compose.ui.graphics.Color

// ── Navigation Routes ─────────────────────────────────────────────────────────
object Routes {
    const val SPLASH      = "splash"
    const val ONBOARDING  = "onboarding"
    const val LOGIN       = "login"
    const val REGISTER    = "register"
    const val HOME        = "home"
    const val MAP         = "map"
    const val SEARCH      = "search"
    const val GARAGE_DETAIL = "garage_detail/{garageId}"
    const val BOOKING     = "booking/{garageId}"
    const val CHAT        = "chat/{chatId}"
    const val PROFILE     = "profile"
    const val MECHANIC_DASHBOARD = "mechanic_dashboard"
    const val NOTIFICATIONS = "notifications"
    const val BOOKING_HISTORY = "booking_history"
    const val SETTINGS    = "settings"
    const val REGISTER_GARAGE = "register_garage"

    fun garageDetail(id: String) = "garage_detail/$id"
    fun booking(id: String)      = "booking/$id"
    fun chat(id: String)         = "chat/$id"
}

// ── Domain Models ─────────────────────────────────────────────────────────────
data class Garage(
    val id: String,
    val name: String,
    val ownerName: String,
    val address: String,
    val distance: Float,          // km
    val rating: Float,
    val reviewCount: Int,
    val isOpen: Boolean,
    val isVerified: Boolean,
    val specialties: List<String>,
    val priceRange: PriceRange,
    val estimatedWait: Int,       // minutes
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val imageUrl: String = ""
)

data class PriceRange(val min: Int, val max: Int, val currency: String = "KSH")

data class BookingSlot(
    val id: String,
    val time: String,
    val isAvailable: Boolean
)

data class Booking(
    val id: String,
    val garageId: String,
    val garageName: String,
    val date: String,
    val time: String,
    val status: BookingStatus,
    val service: String,
    val amount: Int
)

enum class BookingStatus(val label: String, val color: androidx.compose.ui.graphics.Color) {
    PENDING("Pending", Color(0xFFFFB700)),
    CONFIRMED("Confirmed", Color(0xFF2EC4B6)),
    IN_PROGRESS("In Progress", Color(0xFF1B3A6B)),
    COMPLETED("Completed", Color(0xFF4CAF50)),
    CANCELLED("Cancelled", Color(0xFFE63946))
}

data class ChatMessage(
    val id: String,
    val text: String,
    val isMine: Boolean,
    val time: String
)

data class Notification(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val isRead: Boolean,
    val type: NotificationType
)

enum class NotificationType { BOOKING, MESSAGE, ALERT, SYSTEM }

data class ServiceCategory(
    val id: String,
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val iconRes: Int? = null
)

// ── Mock Data ─────────────────────────────────────────────────────────────────
object MockData {

    val garages = listOf(
        Garage(
            id = "1", name = "Kariuki Auto Works",
            ownerName = "James Kariuki",
            address = "Westlands, Nairobi",
            distance = 0.8f, rating = 4.8f, reviewCount = 142,
            isOpen = true, isVerified = true,
            specialties = listOf("Engine", "Transmission", "Brakes"),
            priceRange = PriceRange(1500, 8000),
            estimatedWait = 20,
            latitude = -1.2641, longitude = 36.8060,
            phone = "+254712345678"
        ),
        Garage(
            id = "2", name = "Nairobi Speed Garage",
            ownerName = "Peter Njoroge",
            address = "Industrial Area, Nairobi",
            distance = 1.4f, rating = 4.5f, reviewCount = 89,
            isOpen = true, isVerified = true,
            specialties = listOf("Electrical", "AC", "Diagnostics"),
            priceRange = PriceRange(2000, 12000),
            estimatedWait = 35,
            latitude = -1.3017, longitude = 36.8316,
            phone = "+254723456789"
        ),
        Garage(
            id = "3", name = "Safari Motors",
            ownerName = "Lucy Wanjiku",
            address = "Karen, Nairobi",
            distance = 2.1f, rating = 4.9f, reviewCount = 210,
            isOpen = false, isVerified = true,
            specialties = listOf("Body Work", "Paint", "Welding"),
            priceRange = PriceRange(5000, 50000),
            estimatedWait = 0,
            latitude = -1.3384, longitude = 36.7108,
            phone = "+254734567890"
        ),
        Garage(
            id = "4", name = "Mombasa Road Auto",
            ownerName = "Brian Otieno",
            address = "Mombasa Rd, Nairobi",
            distance = 3.3f, rating = 4.2f, reviewCount = 56,
            isOpen = true, isVerified = false,
            specialties = listOf("Tyres", "Wheel Alignment", "Suspension"),
            priceRange = PriceRange(800, 6000),
            estimatedWait = 15,
            latitude = -1.3200, longitude = 36.8600,
            phone = "+254745678901"
        ),
        Garage(
            id = "5", name = "Prestige Car Care",
            ownerName = "Sarah Kamau",
            address = "Lavington, Nairobi",
            distance = 4.0f, rating = 4.7f, reviewCount = 178,
            isOpen = true, isVerified = true,
            specialties = listOf("Luxury Cars", "Engine Overhaul", "Transmission"),
            priceRange = PriceRange(5000, 80000),
            estimatedWait = 45,
            latitude = -1.2800, longitude = 36.7700,
            phone = "+254756789012"
        )
    )

    val bookings = listOf(
        Booking("b1", "1", "Kariuki Auto Works", "Mon, 14 Oct 2025", "10:00 AM",
            BookingStatus.CONFIRMED, "Engine Diagnostics", 3500),
        Booking("b2", "2", "Nairobi Speed Garage", "Fri, 18 Oct 2025", "2:30 PM",
            BookingStatus.PENDING, "AC Repair", 6000),
        Booking("b3", "3", "Safari Motors", "Sat, 5 Oct 2025", "9:00 AM",
            BookingStatus.COMPLETED, "Body Work & Paint", 35000),
    )

    val notifications = listOf(
        Notification("n1", "Booking Confirmed!", "Your booking at Kariuki Auto Works is confirmed for 10:00 AM.", "2 min ago", false, NotificationType.BOOKING),
        Notification("n2", "New Message", "James Kariuki: Your car is ready for pickup.", "1 hr ago", false, NotificationType.MESSAGE),
        Notification("n3", "Garage Verified", "Nairobi Speed Garage has been verified by our team.", "3 hrs ago", true, NotificationType.ALERT),
        Notification("n4", "Booking Reminder", "You have a booking tomorrow at 10:00 AM.", "Yesterday", true, NotificationType.SYSTEM),
    )

    val bookingSlots = listOf(
        BookingSlot("s1", "8:00 AM", true),
        BookingSlot("s2", "9:00 AM", false),
        BookingSlot("s3", "10:00 AM", true),
        BookingSlot("s4", "11:00 AM", true),
        BookingSlot("s5", "12:00 PM", false),
        BookingSlot("s6", "2:00 PM", true),
        BookingSlot("s7", "3:00 PM", true),
        BookingSlot("s8", "4:00 PM", false),
    )

    val chatMessages = listOf(
        ChatMessage("m1", "Hello! I need help with my car engine.", false, "10:00 AM"),
        ChatMessage("m2", "Sure! What seems to be the problem?", true, "10:01 AM"),
        ChatMessage("m3", "It's making a strange knocking sound when I accelerate.", false, "10:02 AM"),
        ChatMessage("m4", "That could be a piston or rod bearing issue. Can you come in today?", true, "10:03 AM"),
        ChatMessage("m5", "Yes, I can be there by 2 PM.", false, "10:04 AM"),
        ChatMessage("m6", "Perfect! We'll have a mechanic ready for you.", true, "10:05 AM"),
    )
}
