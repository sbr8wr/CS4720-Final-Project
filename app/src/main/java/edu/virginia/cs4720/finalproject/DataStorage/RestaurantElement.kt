package edu.virginia.cs4720.finalproject.DataStorage

data class RestaurantElement(
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val tags: Map<String, String>?
)