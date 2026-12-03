package com.example.a2doparcialrc.data.remote.dto

/**
 * GET https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB
 *
 * OJO: la v2 de Frankfurter responde un ARREGLO (no un objeto con "rates"):
 * [{"date":"2026-12-03","base":"USD","quote":"BOB","rate":11.9447}, {...,"quote":"EUR",...}]
 * Por eso el servicio devuelve List<TasaCambioDto>.
 */
data class TasaCambioDto(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)
