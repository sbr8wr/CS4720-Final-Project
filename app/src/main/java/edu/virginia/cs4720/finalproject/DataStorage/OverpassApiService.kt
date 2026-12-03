package edu.virginia.cs4720.finalproject.DataStorage

import okhttp3.Dns
import java.net.Inet4Address
import java.net.InetAddress
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Field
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
    @FormUrlEncoded
    @POST("interpreter") // Assumes baseUrl is "https://overpass-api.de"
    suspend fun getCharlottesvilleRestaurants(
        @Field("data") query: String = """
        [out:json][timeout:25];
        (
            nwr["amenity"="restaurant"](37.99,-78.53,38.07,-78.44);
            nwr["amenity"="cafe"](37.99,-78.53,38.07,-78.44);
            nwr["amenity"="fast_food"](37.99,-78.53,38.07,-78.44);
        );
        out center;
    """.trimIndent()
    ): OverpassResponse

    companion object {
        private const val BASE_URL =
            "https://overpass.private.coffee/api/" // Or keep overpass-api.de once IPv4 is attached

        val ipv4OnlyDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                return Dns.SYSTEM.lookup(hostname).filterIsInstance<Inet4Address>()
            }
        }

        private val okHttpClient = OkHttpClient.Builder()
            .dns(ipv4OnlyDns)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "HoosHungryUVAApp/1.0 (StudentProject)")
                    .header("Accept", "application/json")
                    .build()
                val response = chain.proceed(request)

                // Log status + first 200 chars in Logcat to see the exact HTML error
                val preview = response.peekBody(200).string()
                android.util.Log.e("OverpassDebug", "URL: ${request.url()} | HTTP ${response.code()}: $preview")

                response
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