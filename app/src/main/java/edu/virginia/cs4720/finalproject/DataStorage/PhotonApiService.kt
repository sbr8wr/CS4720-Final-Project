package edu.virginia.cs4720.finalproject.DataStorage

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class PhotonResponse(
    val features: List<PhotonFeature>
)

data class PhotonFeature(
    val geometry: PhotonGeometry,
    val properties: PhotonProperties
)

data class PhotonGeometry(
    val coordinates: List<Double> // [longitude, latitude]
)

data class PhotonProperties(
    val name: String?,
    val osm_key: String?,   // e.g., "amenity"
    val osm_value: String?, // e.g., "restaurant", "cafe", "fast_food"
    val city: String?,
    val state: String?
)

interface PhotonApiService {
    @GET("api/")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("lat") lat: Double = 38.0336,      // Bias toward UVA / Charlottesville
        @Query("lon") lon: Double = -78.5080,
        @Query("limit") limit: Int = 10
    ): PhotonResponse

    companion object {
        private const val BASE_URL = "https://photon.komoot.io/"

        private val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "HoosHungryUVAApp/1.0 (StudentProject)")
                    .build()
                chain.proceed(request)
            }
            .build()

        val instance: PhotonApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PhotonApiService::class.java)
        }
    }
}