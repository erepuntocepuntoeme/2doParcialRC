package com.example.a2doparcialrc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a2doparcialrc.model.Precios
import com.example.a2doparcialrc.model.TasasCambio
import com.example.a2doparcialrc.util.formatearBob
import com.example.a2doparcialrc.util.formatearEur
import com.example.a2doparcialrc.util.formatearTasa
import com.example.a2doparcialrc.util.formatearUsd

/** Precio compacto para tarjetas: USD grande y debajo BOB · EUR. */
@Composable
fun PreciosCompactos(precios: Precios, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            formatearUsd(precios.usd),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "${formatearBob(precios.bob)}  ·  ${formatearEur(precios.eur)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Tabla de precios para el detalle: una fila por moneda. */
@Composable
fun TablaPrecios(precios: Precios, fechaTasa: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Precio", style = MaterialTheme.typography.titleSmall)
            FilaPrecio("Dólares (USD) · original", formatearUsd(precios.usd))
            FilaPrecio("Bolivianos (BOB)", formatearBob(precios.bob))
            FilaPrecio("Euros (EUR)", formatearEur(precios.eur))
            Text(
                "Tipo de cambio del $fechaTasa (Frankfurter)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun FilaPrecio(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** Tarjeta con el tipo de cambio del dia (encabezado de la lista de productos). */
@Composable
fun TarjetaTasaCambio(tasas: TasasCambio, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                "1 USD = ${formatearTasa(tasas.bob)} BOB  ·  ${formatearTasa(tasas.eur)} EUR",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Tipo de cambio del ${tasas.fecha} · fuente: Frankfurter",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
