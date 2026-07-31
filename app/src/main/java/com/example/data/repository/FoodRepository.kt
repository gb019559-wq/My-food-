package com.example.data.repository

import com.example.data.db.FoodDao
import com.example.data.model.CartItemEntity
import com.example.data.model.DeliveryAddressEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.Restaurant
import com.example.data.model.SavedCardEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FoodRepository(private val foodDao: FoodDao) {

    val restaurants: Flow<List<Restaurant>> = foodDao.getAllRestaurants()
    val cartItems: Flow<List<CartItemEntity>> = foodDao.getCartItems()
    val orders: Flow<List<OrderEntity>> = foodDao.getAllOrders()
    val savedCards: Flow<List<SavedCardEntity>> = foodDao.getSavedCards()
    val deliveryAddresses: Flow<List<DeliveryAddressEntity>> = foodDao.getDeliveryAddresses()

    suspend fun seedInitialDataIfEmpty() {
        val existing = foodDao.getAllRestaurants().first()
        if (existing.isNotEmpty()) return

        val initialRestaurants = listOf(
            Restaurant(
                id = "rest_1",
                name = "Burger Bistro & Co.",
                rating = 4.8,
                reviewCount = 1240,
                deliveryTimeMinutes = 20,
                deliveryFee = 1.99,
                minOrder = 10.0,
                category = "Burgers",
                bannerDrawableName = "img_burger_place_1785499003778",
                address = "742 Evergreen Terrace, Downtown",
                isFeatured = true,
                isPromo = true,
                promoText = "20% OFF above $15"
            ),
            Restaurant(
                id = "rest_2",
                name = "Napoli Wood-Fired Pizza",
                rating = 4.9,
                reviewCount = 2100,
                deliveryTimeMinutes = 25,
                deliveryFee = 2.49,
                minOrder = 12.0,
                category = "Pizza",
                bannerDrawableName = "img_pizza_place_1785499016413",
                address = "108 Ocean Drive, Westside",
                isFeatured = true,
                isPromo = false
            ),
            Restaurant(
                id = "rest_3",
                name = "Tokyo Express Sushi",
                rating = 4.7,
                reviewCount = 890,
                deliveryTimeMinutes = 30,
                deliveryFee = 0.0,
                minOrder = 20.0,
                category = "Asian",
                bannerDrawableName = "img_hero_promo_1785498990849",
                address = "45 Sakura Way, Financial District",
                isFeatured = false,
                isPromo = true,
                promoText = "Free Delivery"
            ),
            Restaurant(
                id = "rest_4",
                name = "Taco Fiesta & Grill",
                rating = 4.6,
                reviewCount = 670,
                deliveryTimeMinutes = 15,
                deliveryFee = 1.49,
                minOrder = 8.0,
                category = "Fast Food",
                bannerDrawableName = "img_burger_place_1785499003778",
                address = "332 Fiesta Street, Midtown",
                isFeatured = false,
                isPromo = false
            )
        )
        foodDao.insertRestaurants(initialRestaurants)

        val menuItems = listOf(
            // Burger Bistro
            MenuItemEntity(
                id = "menu_1",
                restaurantId = "rest_1",
                name = "Double Bacon Cheeseburger",
                description = "Angus beef patty, crispy bacon, melted cheddar, caramelized onions, secret house sauce",
                price = 12.99,
                category = "Popular",
                imageDrawableName = "img_burger_place_1785499003778",
                isPopular = true,
                calories = 850
            ),
            MenuItemEntity(
                id = "menu_2",
                restaurantId = "rest_1",
                name = "Crispy Truffle Fries",
                description = "Hand-cut fries tossed in white truffle oil, parmesan cheese, and rosemary",
                price = 5.99,
                category = "Sides",
                imageDrawableName = "img_hero_promo_1785498990849",
                isVegetarian = true,
                isPopular = true,
                calories = 420
            ),
            MenuItemEntity(
                id = "menu_3",
                restaurantId = "rest_1",
                name = "Spicy Jalapeno Burger",
                description = "Double beef patty, grilled jalapenos, pepper jack cheese, spicy chipotle mayo",
                price = 13.49,
                category = "Popular",
                imageDrawableName = "img_burger_place_1785499003778",
                isSpicy = true,
                calories = 890
            ),
            MenuItemEntity(
                id = "menu_4",
                restaurantId = "rest_1",
                name = "Craft Vanilla Milkshake",
                description = "Hand-spun Madagascar vanilla bean ice cream with whipped cream",
                price = 4.99,
                category = "Drinks",
                calories = 510
            ),

            // Napoli Pizza
            MenuItemEntity(
                id = "menu_5",
                restaurantId = "rest_2",
                name = "Classic Pepperoni Pizza",
                description = "San Marzano tomato sauce, fresh mozzarella, spicy pepperoni slices, fresh basil",
                price = 16.99,
                category = "Popular",
                imageDrawableName = "img_pizza_place_1785499016413",
                isPopular = true,
                calories = 1120
            ),
            MenuItemEntity(
                id = "menu_6",
                restaurantId = "rest_2",
                name = "Margherita Suprema",
                description = "San Marzano tomatoes, fresh buffalo mozzarella, extra virgin olive oil, basil",
                price = 14.99,
                category = "Pizzas",
                imageDrawableName = "img_pizza_place_1785499016413",
                isVegetarian = true,
                calories = 980
            ),
            MenuItemEntity(
                id = "menu_7",
                restaurantId = "rest_2",
                name = "Garlic Knots (6 pcs)",
                description = "Warm baked dough knots tossed in garlic butter, parsley, served with marinara sauce",
                price = 4.49,
                category = "Sides",
                isVegetarian = true,
                calories = 360
            )
        )
        foodDao.insertMenuItems(menuItems)

        val defaultCards = listOf(
            SavedCardEntity(
                cardHolder = "Alex Morgan",
                cardNumberLast4 = "4242",
                brand = "Visa",
                expiryDate = "12/28",
                isDefault = true
            ),
            SavedCardEntity(
                cardHolder = "Alex Morgan",
                cardNumberLast4 = "8888",
                brand = "Mastercard",
                expiryDate = "09/27",
                isDefault = false
            )
        )
        defaultCards.forEach { foodDao.insertSavedCard(it) }

        val defaultAddresses = listOf(
            DeliveryAddressEntity(
                label = "Home",
                addressLine = "742 Evergreen Terrace, Apt 4B",
                note = "Ring doorbell twice",
                isDefault = true
            ),
            DeliveryAddressEntity(
                label = "Work",
                addressLine = "100 Tech Plaza, Floor 8",
                note = "Leave at lobby reception",
                isDefault = false
            )
        )
        defaultAddresses.forEach { foodDao.insertAddress(it) }
    }

    fun getMenuItems(restaurantId: String): Flow<List<MenuItemEntity>> =
        foodDao.getMenuItemsForRestaurant(restaurantId)

    suspend fun addToCart(
        menuItem: MenuItemEntity,
        restaurantName: String,
        quantity: Int = 1,
        specialNote: String = ""
    ) {
        val existing = foodDao.getCartItems().first().find { it.menuItemId == menuItem.id }
        if (existing != null) {
            foodDao.updateCartQuantity(existing.id, existing.quantity + quantity)
        } else {
            val cartItem = CartItemEntity(
                menuItemId = menuItem.id,
                restaurantId = menuItem.restaurantId,
                restaurantName = restaurantName,
                name = menuItem.name,
                price = menuItem.price,
                quantity = quantity,
                specialNote = specialNote,
                imageDrawableName = menuItem.imageDrawableName
            )
            foodDao.insertCartItem(cartItem)
        }
    }

    suspend fun updateCartQuantity(cartItemId: Long, quantity: Int) {
        if (quantity <= 0) {
            foodDao.deleteCartItem(cartItemId)
        } else {
            foodDao.updateCartQuantity(cartItemId, quantity)
        }
    }

    suspend fun clearCart() = foodDao.clearCart()

    suspend fun placeOrder(order: OrderEntity) {
        foodDao.insertOrder(order)
        foodDao.clearCart()
    }

    fun getOrderById(orderId: String): Flow<OrderEntity?> = foodDao.getOrderById(orderId)

    suspend fun updateOrder(order: OrderEntity) = foodDao.updateOrder(order)

    suspend fun addSavedCard(card: SavedCardEntity) = foodDao.insertSavedCard(card)

    suspend fun addAddress(address: DeliveryAddressEntity) = foodDao.insertAddress(address)
}
