package com.example.a2doparcialrc.util

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Ejecuta una llamada de red y traduce las excepciones en un [Resultado] con un mensaje
 * entendible. La usan los dos repositorios (asi el manejo de errores no se repite).
 */
suspend fun <T> llamarApiSeguro(llamada: suspend () -> T): Resultado<T> =
    try {
        Resultado.Exito(llamada())
    } catch (e: CancellationException) {
        // Si la corrutina se cancela (p. ej. el usuario sale de la pantalla) NO es un error.
        throw e
    } catch (e: HttpException) {
        Resultado.Error("El servidor respondió con un error (código ${e.code()}). Inténtalo más tarde.")
    } catch (e: IOException) {
        Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
    } catch (e: Exception) {
        Resultado.Error("Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}")
    }
