package com.example.a2doparcialrc.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea UN servicio Retrofit por API (cada una tiene su propia URL base).
 * Es un `object` (singleton): las tres comparten el mismo cliente HTTP.
 */
object RetrofitClient {

    // Deben terminar en "/" para que Retrofit pueda concatenar las rutas relativas.
    private const val URL_DUMMY_JSON = "https://dummyjson.com/"
    private const val URL_FRANKFURTER = "https://api.frankfurter.dev/"
    private const val URL_JSON_PLACEHOLDER = "https://jsonplaceholder.typicode.com/"

    private val clienteHttp: OkHttpClient = OkHttpClient.Builder()
        // Muestra cada peticion en Logcat (filtrar por "OkHttp"): util para depurar y para clase.
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun crearRetrofit(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
            .build()

    val dummyJson: DummyJsonApiService by lazy {
        crearRetrofit(URL_DUMMY_JSON).create(DummyJsonApiService::class.java)
    }

    val frankfurter: FrankfurterApiService by lazy {
        crearRetrofit(URL_FRANKFURTER).create(FrankfurterApiService::class.java)
    }

    val jsonPlaceholder: JsonPlaceholderApiService by lazy {
        crearRetrofit(URL_JSON_PLACEHOLDER).create(JsonPlaceholderApiService::class.java)
    }
}
