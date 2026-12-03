package com.example.a2doparcialrc.util

import java.util.Locale

// Formato boliviano: coma decimal y punto de miles (1.234,50).
private val LOCALE_BOLIVIA: Locale = Locale.forLanguageTag("es-BO")

private fun dosDecimales(valor: Double): String = String.format(LOCALE_BOLIVIA, "%,.2f", valor)

fun formatearUsd(valor: Double): String = "US$ ${dosDecimales(valor)}"
fun formatearBob(valor: Double): String = "Bs ${dosDecimales(valor)}"
fun formatearEur(valor: Double): String = "€ ${dosDecimales(valor)}"

/** Tasa con 4 decimales: 11.9447 -> "11,9447" */
fun formatearTasa(valor: Double): String = String.format(LOCALE_BOLIVIA, "%.4f", valor)

/** "home-decoration" -> "Home decoration" */
fun capitalizar(texto: String): String =
    texto.replace('-', ' ').replaceFirstChar { it.uppercase() }
