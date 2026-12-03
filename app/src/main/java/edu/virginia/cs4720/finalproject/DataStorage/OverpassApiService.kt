package edu.virginia.cs4720.finalproject.DataStorage

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class OverpassResponse(
    val elements: List<RestaurantElement>
)

data class RestaurantElement(
    val id: Long,
    val lat: Double?,
    val lon: Double?,
    val tags: Map<String, String>?
)

interface OverpassApiService {
    @GET("interpreter")
    suspend fun getCharlottesvilleRestaurants(
        // Optimized query with explicit script timeout and lightweight node targeting
        @Query("data") query: String = """
            [out:json][timeout:25];
            node["amenity"~"restaurant|cafe|fast_food"](37.99,-78.53,38.07,-78.44);
            out body;
        """.trimIndent()
    ): OverpassResponse

    companion object {
        private const val BASE_URL = "https://overpass-api.de/api/"

        // Custom OkHttpClient with explicit 30-second timeouts
        private val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "HoosHungryUVAApp/1.0 (StudentProject)")
                    .build()
                chain.proceed(request)
            }
            .build()

        val instance: OverpassApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OverpassApiService::class.java)
        }
    }
}