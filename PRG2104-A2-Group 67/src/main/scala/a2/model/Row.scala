package a2.model

/**
 * Represents a single restaurant order from the NYC dataset.
 */
case class Row(
                orderId: String,
                customerId: String,
                restaurantName: String,
                cuisineType: String,
                costOfTheOrder: Double,
                dayOfTheWeek: String,
                rating: String,
                foodPreparationTime: Double,
                deliveryTime: Double
              )