package com.carniceria7hermanos.app.ui

import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.carniceria7hermanos.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

// ========================================
// CONFIRMACION Y OPCION DE PAGAR ANTICIPO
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
    onContinuar: () -> Unit,
    onCopiarAccesoInvitado: () -> Unit
) {
    val requierePago = pedido?.pago_requerido == true ||
            pedido?.estado_pedido == "Pendiente de pago"
    val cancelado = pedido?.estado_pedido == "Cancelado"
    val anticipoPagado = pedido?.anticipo_pagado ?: 0.0
    val saldo = pedido?.saldo_pendiente ?: pedido?.total ?: 0.0

    // Solo se abre al entrar con una nueva solicitud provisional.
    // Volver del navegador NO vuelve a abrir Mercado Pago.
    LaunchedEffect(pedido?.id_pedido_app) {
        if (requierePago && pedido != null) {
            onPagar()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Vino, Oscuro)))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().heightIn(max = maxHeight),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = when {
                        cancelado -> "Pedido cancelado"
                        requierePago -> "Anticipo pendiente"
                        else -> "Pedido recibido"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = when {
                        cancelado -> "La solicitud ya no está activa."
                        requierePago ->
                            "Tu pedido se registró. Para confirmarlo, completa el anticipo en Mercado Pago."
                        else -> "Tu pedido fue registrado correctamente."
                    }
                )
                Text(
                    text = pedido?.folio ?: "Sin folio",
                    color = Rojo,
                    fontWeight = FontWeight.Black
                )
                Text("Total: ${dinero(pedido?.total ?: 0.0)}")

                if (requierePago) {
                    Text("Anticipo por pagar: ${dinero(pedido?.anticipo ?: 0.0)}")
                    Text("Saldo después del anticipo: ${dinero(pedido?.restante ?: 0.0)}")
                    Text(
                        "El pago solo se confirma cuando Laravel recibe la verificación de Mercado Pago.",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (errorPago != null) {
                        Text(errorPago, color = Rojo)
                    }
                    Button(
                        onClick = onPagar,
                        enabled = !cargandoPago,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                    ) {
                        if (cargandoPago) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Pagar anticipo con Mercado Pago")
                        }
                    }

                    OutlinedButton(
                        onClick = onConsultarEstado,
                        enabled = !consultandoEstado && !cargandoPago,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (consultandoEstado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Comprobar si ya se acreditó")
                        }
                    }
                    if (!errorConsulta.isNullOrBlank()) {
                        Text(errorConsulta, color = Rojo,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Al volver de Mercado Pago consultaremos el estado " +
                                "en Laravel. Si aún no aparece, usa el botón de comprobar.",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    if (anticipoPagado > 0) {
                        Text("Anticipo registrado: ${dinero(anticipoPagado)}")
                    }
                    Text("Pendiente al entregar: ${dinero(saldo)}")
                    Text(
                        "Estado del pedido: ${pedido?.estado_pedido ?: "Sin información"}",
                        color = Gris
                    )
                }

                // Guardar el acceso por si cambia o reinstala el teléfono.
                // Solo se copia a petición del cliente.
                if (pedido?.tipo_cliente == "Invitado" &&
                    !pedido.token_seguimiento.isNullOrBlank()
                ) {
                    Text(
                        "Tu seguimiento se guardó en este teléfono. " +
                                "Puedes guardar también el código privado para recuperarlo después.",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = onCopiarAccesoInvitado) {
                        Text("Copiar folio y código privado")
                    }
                }

                OutlinedButton(
                    onClick = onContinuar,
                    enabled = !cargandoPago && !consultandoEstado,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (requierePago) "Salir sin pagar" else "Volver al catálogo")
                }
            }
        }
    }
}
