package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.CartItemEntity
import com.example.data.model.DeliveryAddressEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.SavedCardEntity
import com.example.data.repository.FoodRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FoodRepository

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")

    val restaurants: StateFlow<List<Restaurant>>
    val filteredRestaurants: StateFlow<List<Restaurant>>

    val cartItems: StateFlow<List<CartItemEntity>>
    val orders: StateFlow<List<OrderEntity>>
    val savedCards: StateFlow<List<SavedCardEntity>>
    val deliveryAddresses: StateFlow<List<DeliveryAddressEntity>>

    private val _selectedRestaurantId = MutableStateFlow<String?>(null)
    val selectedRestaurantId = _selectedRestaurantId.asStateFlow()

    private val _menuItems = MutableStateFlow<List<MenuItemEntity>>(emptyList())
    val menuItems = _menuItems.asStateFlow()

    private val _activeOrderId = MutableStateFlow<String?>(null)
    val activeOrderId = _activeOrderId.asStateFlow()

    val activeOrder: StateFlow<OrderEntity?>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FoodRepository(database.foodDao())

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        restaurants = repository.restaurants.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        filteredRestaurants = combine(restaurants, searchQuery, selectedCategory) { list, query, cat ->
            list.filter { r ->
                val matchesCat = if (cat == "All") true else r.category.equals(cat, ignoreCase = true)
                val matchesQuery = if (query.isBlank()) true else {
                    r.name.contains(query, ignoreCase = true) || r.category.contains(query, ignoreCase = true)
                }
                matchesCat && matchesQuery
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        cartItems = repository.cartItems.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orders = repository.orders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        savedCards = repository.savedCards.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        deliveryAddresses = repository.deliveryAddresses.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        activeOrder = combine(orders, _activeOrderId) { orderList, id ->
            if (id != null) {
                orderList.find { it.orderId == id }
            } else {
                orderList.firstOrNull { !it.isCompleted }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun selectRestaurant(restaurantId: String) {
        _selectedRestaurantId.value = restaurantId
        viewModelScope.launch {
            repository.getMenuItems(restaurantId).collect {
                _menuItems.value = it
            }
        }
    }

    fun addToCart(menuItem: MenuItemEntity, restaurantName: String, quantity: Int = 1, note: String = "") {
        viewModelScope.launch {
            repository.addToCart(menuItem, restaurantName, quantity, note)
        }
    }

    fun updateCartQuantity(cartItemId: Long, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun setActiveOrder(orderId: String) {
        _activeOrderId.value = orderId
    }

    suspend fun placeOrder(
        paymentMethod: String,
        cardLast4: String?,
        deliveryAddress: String,
        instruction: String
    ): String {
        val currentCart = cartItems.value
        if (currentCart.isEmpty()) return ""

        val restaurantName = currentCart.first().restaurantName
        val restaurantId = currentCart.first().restaurantId

        val subtotal = currentCart.sumOf { it.price * it.quantity }
        val deliveryFee = 1.99
        val serviceFee = 1.50
        val totalAmount = subtotal + deliveryFee + serviceFee

        val itemsSummary = currentCart.joinToString(", ") { "${it.quantity}x ${it.name}" }
        val orderId = "ORD-" + UUID.randomUUID().toString().take(8).uppercase()
        val orderNumber = "#" + (1000..9999).random()

        val newOrder = OrderEntity(
            orderId = orderId,
            orderNumber = orderNumber,
            timestamp = System.currentTimeMillis(),
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            itemsSummary = itemsSummary,
            itemCount = currentCart.sumOf { it.quantity },
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            serviceFee = serviceFee,
            totalAmount = totalAmount,
            paymentMethod = paymentMethod,
            paymentCardLast4 = cardLast4,
            deliveryAddress = deliveryAddress,
            deliveryInstruction = instruction,
            status = OrderStatus.PLACED,
            currentStageIndex = 0,
            estimatedMinutesRemaining = 25
        )

        repository.placeOrder(newOrder)
        _activeOrderId.value = orderId

        // Start live tracking simulation loop in background
        startOrderSimulation(orderId)

        return orderId
    }

    fun startOrderSimulation(orderId: String) {
        viewModelScope.launch {
            var currentOrder = repository.getOrderById(orderId).first() ?: return@launch

            // Stage 0 -> Stage 1 (Preparing Food) after 5 seconds
            delay(5000)
            currentOrder = currentOrder.copy(
                status = OrderStatus.PREPARING,
                currentStageIndex = 1,
                estimatedMinutesRemaining = 20
            )
            repository.updateOrder(currentOrder)

            // Stage 1 -> Stage 2 (On the way) after 8 seconds
            delay(8000)
            currentOrder = currentOrder.copy(
                status = OrderStatus.ON_THE_WAY,
                currentStageIndex = 2,
                estimatedMinutesRemaining = 12
            )
            repository.updateOrder(currentOrder)

            // Stage 2 -> Stage 3 (Delivered) after 15 seconds
            delay(15000)
            currentOrder = currentOrder.copy(
                status = OrderStatus.DELIVERED,
                currentStageIndex = 3,
                estimatedMinutesRemaining = 0,
                isCompleted = true
            )
            repository.updateOrder(currentOrder)
        }
    }

    fun forceAdvanceTrackingStage(orderId: String) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId).first() ?: return@launch
            val nextStage = (order.currentStageIndex + 1).coerceAtMost(3)
            val nextStatus = when (nextStage) {
                0 -> OrderStatus.PLACED
                1 -> OrderStatus.PREPARING
                2 -> OrderStatus.ON_THE_WAY
                else -> OrderStatus.DELIVERED
            }
            val remaining = when (nextStage) {
                0 -> 25
                1 -> 20
                2 -> 10
                else -> 0
            }
            val updated = order.copy(
                currentStageIndex = nextStage,
                status = nextStatus,
                estimatedMinutesRemaining = remaining,
                isCompleted = nextStage == 3
            )
            repository.updateOrder(updated)
        }
    }

    fun addSavedCard(cardHolder: String, cardNumber: String, expiryDate: String, brand: String) {
        viewModelScope.launch {
            val cardLast4 = if (cardNumber.length >= 4) cardNumber.takeLast(4) else "1234"
            val newCard = SavedCardEntity(
                cardHolder = cardHolder,
                cardNumberLast4 = cardLast4,
                brand = brand,
                expiryDate = expiryDate,
                isDefault = savedCards.value.isEmpty()
            )
            repository.addSavedCard(newCard)
        }
    }

    fun addDeliveryAddress(label: String, addressLine: String, note: String) {
        viewModelScope.launch {
            val newAddr = DeliveryAddressEntity(
                label = label,
                addressLine = addressLine,
                note = note,
                isDefault = deliveryAddresses.value.isEmpty()
            )
            repository.addAddress(newAddr)
        }
    }
}
