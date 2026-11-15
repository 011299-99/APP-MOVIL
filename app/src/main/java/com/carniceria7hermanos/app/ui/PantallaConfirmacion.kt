
package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carniceria7hermanos.app.data.PedidoData

// ========================================
// CONFIRMACION Y ESTADO DEL PAGO
// ========================================

@Composable
internal fun PantallaConfirmacion(
    pedido: PedidoData?,
    cargandoPago: Boolean,
    errorPago: String?,
    consultandoEstado: Boolean,
    errorConsulta: String?,
    onPagar: () -> Unit,
    onConsultarEstado: () -> Unit,
    onContinuar: () -> Unit
) {

    val requierePago =
        pedido?.estado_pedido == "Pendiente de pago"

    val cancelado =
        pedido?.estado_pedido == "Cancelado"

    val anticipoPagado =
        pedido?.anticipo_pagado ?: 0.0

    val saldo =
        pedido?.saldo_pendiente
            ?: pedido?.total
            ?: 0.0

    // Abrir Mercado Pago una vez cuando
    // se registra una nueva solicitud.
    LaunchedEffect(pedido?.id_pedido_app) {

        if (requierePago && pedido != null) {
            onPagar()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Vino, Oscuro)
                )
            )
            .padding(20.dp),

        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(22.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp),

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = when {
                        cancelado -> "Pedido cancelado"
                        requierePago -> "Anticipo pendiente"
                        else -> "Pedido recibido"
                    },
                    style =
                        MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = when {
                        cancelado ->
                            "Esta solicitud ya no está activa."

                        requierePago ->
                            "Tu pedido se registró de forma provisional. " +
                                    "Para confirmarlo, paga el anticipo."

                        else ->
                            "Tu pedido fue recibido correctamente."
                    }
                )

                Text(
                    text = pedido?.folio ?: "Sin folio",
                    color = Rojo,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Total: ${
                        dinero(pedido?.total ?: 0.0)
                    }"
                )

                if (requierePago) {

                    Text(
                        text = "Anticipo por pagar: ${
                            dinero(pedido?.anticipo ?: 0.0)
                        }",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Restante después del anticipo: ${
                            dinero(pedido?.restante ?: 0.0)
                        }"
                    )

                    Text(
                        text = "El pedido se confirmará " +
                                "cuando Laravel verifique el pago.",
                        color = Gris,
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    if (!errorPago.isNullOrBlank()) {
                        Text(
                            text = errorPago,
                            color = Rojo
                        )
                    }

                    Button(
                        onClick = onPagar,
                        enabled =
                            !cargandoPago && !consultandoEstado,

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Rojo
                        )
                    ) {

                        if (cargandoPago) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Pagar anticipo con Mercado Pago"
                            )
                        }
                    }

                    // ====================================
                    // VERIFICAR EL PAGO
                    // ====================================

                    OutlinedButton(
                        onClick = onConsultarEstado,
                        enabled =
                            !consultandoEstado && !cargandoPago,

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        if (consultandoEstado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Comprobar si ya se acreditó"
                            )
                        }
                    }

                    if (!errorConsulta.isNullOrBlank()) {
                        Text(
                            text = errorConsulta,
                            color = Rojo,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = "Al regresar de Mercado Pago " +
                                "se consultará el estado del pedido. " +
                                "Si todavía está pendiente, " +
                                "puedes comprobarlo nuevamente.",
                        color = Gris,
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                } else {

                    if (anticipoPagado > 0) {
                        Text(
                            text = "Anticipo registrado: ${
                                dinero(anticipoPagado)
                            }"
                        )
                    }

                    Text(
                        text = "Pendiente al entregar: ${
                            dinero(saldo)
                        }"
                    )

                    Text(
                        text = "Estado del pedido: ${
                            pedido?.estado_pedido
                                ?: "Sin información"
                        }",
                        color = Gris
                    )
                }

                OutlinedButton(
                    onClick = onContinuar,

                    enabled =
                        !cargandoPago && !consultandoEstado,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (requierePago) {
                            "Salir sin pagar"
                        } else {
                            "Volver al catálogo"
                        }
                    )
                }
            }
        }
    }
}
