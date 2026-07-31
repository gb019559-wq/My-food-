package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey val id: String,
    val name: String,
    val rating: Double,
    val reviewCount: Int,
    val deliveryTimeMinutes: Int,
    val deliveryFee: Double,
    val minOrder: Double,
    val category: String,
    val bannerDrawableName: String,
    val address: String,
    val isFeatured: Boolean = false,
    val isPromo: Boolean = false,
    val promoText: String? = null
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageDrawableName: String? = null,
    val isVegetarian: Boolean = false,
    val isSpicy: Boolean = false,
    val isPopular: Boolean = false,
    val calories: Int? = null
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val menuItemId: String,
    val restaurantId: String,
    val restaurantName: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val specialNote: String = "",
    val imageDrawableName: String? = null
)

enum class OrderStatus(val title: String, val description: String) {
    PLACED("Order Confirmed", "Restaurant received your order"),
    PREPARING("Preparing Food", "Chef is cooking your fresh meal"),
    ON_THE_WAY("Out for Delivery", "Courier picked up your food"),
    DELIVERED("Delivered", "Enjoy your delicious meal!")
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val orderNumber: String,
    val timestamp: Long,
    val restaurantId: String,
    val restaurantName: String,
    val itemsSummary: String,
    val itemCount: Int,
    val subtotal: Double,
    val deliveryFee: Double,
    val serviceFee: Double,
    val totalAmount: Double,
    val paymentMethod: String,
    val paymentCardLast4: String?,
    val deliveryAddress: String,
    val deliveryInstruction: String = "",
    val status: OrderStatus,
    val currentStageIndex: Int = 0, // 0 to 3
    val driverName: String = "Alex Rivera",
    val driverPhone: String = "+1 (555) 234-5678",
    val driverRating: Double = 4.9,
    val driverVehicle: String = "Honda PCX • AB-1234",
    val driverPhotoDrawableName: String = "img_driver_avatar_1785499030328",
    val estimatedMinutesRemaining: Int = 20,
    val isCompleted: Boolean = false
)

@Entity(tableName = "saved_cards")
data class SavedCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardHolder: String,
    val cardNumberLast4: String,
    val brand: String, // Visa, Mastercard, Amex
    val expiryDate: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "delivery_addresses")
data class DeliveryAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String, // Home, Work, Gym
    val addressLine: String,
    val note: String = "",
    val isDefault: Boolean = false
)
