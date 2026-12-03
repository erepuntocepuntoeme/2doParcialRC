package com.example.a2doparcialrc.data.remote.datasource

import com.example.a2doparcialrc.data.remote.FrankfurterApiService
import com.example.a2doparcialrc.data.remote.dto.TasaCambioDto

/** DataSource de Frankfurter: cuanto vale 1 USD en BOB y en EUR hoy. */
class TasasCambioRemoteDataSource(private val api: FrankfurterApiService) {

    suspend fun obtenerTasasUsd(): List<TasaCambioDto> =
        api.obtenerTasas(base = "USD", monedas = "EUR,BOB")
}
