package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carniceria7hermanos.app.data.PedidoHistorialDto

/** Consulta el detalle oficial de un pedido en Laravel/MySQL. */
@Composable
internal fun PantallaDetallePedido(
    pedido: PedidoHistorialDto?,
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onActualizar: () -> Unit,
    onPagarAnticipo: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Detalle del pedido",
            subtitulo = pedido?.folio ?: "Seguimiento",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onActualizar,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actualizar estado del pedido")
            }
            if (cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (error != null) {
                Text(error, color = Rojo)
            }

            if (pedido == null && !cargando && error == null) {
                Text("No hay información de este pedido.", color = Gris)
            }

            if (pedido != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Folio: ${pedido.folio}", fontWeight = FontWeight.Bold)
                        Text(
                            "Estado: ${pedido.estado_pedido ?: "Sin información"}",
                            color = Vino,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Pago: ${pedido.estado_pago ?: "Sin información"}")
                        if (!pedido.fecha_actualizacion_estado.isNullOrBlank()) {
                            Text("Última actualización: ${pedido.fecha_actualizacion_estado}", color = Gris)
                        }
                        if (pedido.estado_pedido == "Pendiente de pago") {
                            Text(
                                "El pedido todavía no está confirmado. " +
                                        "Espera la verificación del anticipo.",
                                color = Rojo
                            )
                        }
                        if (onPagarAnticipo != null &&
                            pedido.estado_pedido == "Pendiente de pago"
                        ) {
                            Button(
                                onClick = onPagarAnticipo,
                                enabled = !cargando,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                            ) {
                                Text("Retomar anticipo en Mercado Pago")
                            }
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Entrega", fontWeight = FontWeight.Bold)
                        Text("Tipo: ${pedido.tipo_entrega ?: "Sin información"}")
                        pedido.fecha_pedido?.let { Text("Fecha de compra: $it") }
                        pedido.fecha_entrega?.let { Text("Fecha de entrega: $it") }
                        pedido.horario_entrega?.let { Text("Horario: $it") }
                        if (!pedido.direccion_entrega.isNullOrBlank()) {
                            Text("Dirección: ${pedido.direccion_entrega}")
                        }
                        if (!pedido.notas_cliente.isNullOrBlank()) {
                            Text("Notas: ${pedido.notas_cliente}")
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Resumen de pago", fontWeight = FontWeight.Bold)
                        Text("Total: ${dinero(pedido.total)}")
                        Text("Anticipo solicitado: ${dinero(pedido.anticipo)}")
                        Text("Anticipo pagado: ${dinero(pedido.anticipo_pagado)}")
                        Text("Saldo pendiente: ${dinero(pedido.saldo_pendiente)}")
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Productos del pedido", fontWeight = FontWeight.Bold)
                        val productos = pedido.productos.orEmpty()
                        if (productos.isEmpty()) {
                            Text("Sin productos disponibles para mostrar.", color = Gris)
                        } else {
                            productos.forEachIndexed { index, producto ->
                                if (index != 0) HorizontalDivider()
                                Text(
                                    text = producto.nombre_producto ?: "Producto",
                                    fontWeight = FontWeight.Medium
                                )
                                Text("Cantidad: ${producto.cantidad_kg}")
                                Text("Precio unitario: ${dinero(producto.precio_unitario)}")
                                Text("Importe: ${dinero(producto.subtotal)}")
                                if (!producto.observaciones.isNullOrBlank()) {
                                    Text("Observaciones: ${producto.observaciones}", color = Gris)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
