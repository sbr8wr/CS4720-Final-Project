package edu.virginia.cs4720.finalproject.DataStorage

data class Post(
    val id: String = "",
    val restaurantName: String = "",
    val reviewText: String = "",
    val author: String = "",
    val likes: Int = 0,
    val dislikes: Int = 0,
    val category: String = "",
    val rating: Double = 0.0,
) {
    // Calculate Like / Dislike Ratio
    val LikeRatio: Double
        get() {
            val totalVotes = likes + dislikes
            if (totalVotes == 0) {
                return 0.0
            }
            else {
                return (likes.toDouble() / totalVotes) * 100
            }
        }
}