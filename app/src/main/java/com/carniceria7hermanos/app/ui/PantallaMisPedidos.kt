
package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carniceria7hermanos.app.data.PedidoHistorialDto

@Composable
internal fun PantallaMisPedidos(
    pedidos: List<PedidoHistorialDto>,
    cargando: Boolean,
    error: String?,
    hayMas: Boolean,
    onVolver: () -> Unit,
    onActualizar: () -> Unit,
    onCargarMas: () -> Unit,
    onDetalle: (Int) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Mis pedidos",
            subtitulo = "Compras de mi cuenta",
            onVolver = onVolver
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            item {
                OutlinedButton(
                    onClick = onActualizar,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Actualizar historial")
                }
            }

            if (error != null) {
                item {
                    Text(
                        text = error,
                        color = Rojo
                    )
                }
            }

            if (cargando && pedidos.isEmpty()) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else if (
                pedidos.isEmpty() && error == null
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Todavía no tienes pedidos registrados.",
                            modifier = Modifier.padding(20.dp),
                            color = Gris
                        )
                    }
                }
            }

            items(
                items = pedidos,
                key = { it.id_pedido_app }
            ) { pedido ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDetalle(pedido.id_pedido_app)
                        },

                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),

                    shape = RoundedCornerShape(14.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(7.dp)
                    ) {

                        Text(
                            text = pedido.folio,
                            fontWeight = FontWeight.Bold,
                            color = Oscuro
                        )

                        Text(
                            text = "Estado: ${
                                pedido.estado_pedido
                                    ?: "Sin información"
                            }",
                            color = Vino,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (
                            !pedido.fecha_pedido.isNullOrBlank()
                        ) {
                            Text(
                                text = "Fecha: ${pedido.fecha_pedido}",
                                color = Gris
                            )
                        }

                        Text(
                            "Total: ${dinero(pedido.total)}"
                        )

                        Text(
                            "Anticipo pagado: ${
                                dinero(pedido.anticipo_pagado)
                            }"
                        )

                        Text(
                            "Saldo pendiente: ${
                                dinero(pedido.saldo_pendiente)
                            }"
                        )

                        Text(
                            text = "Ver detalles y seguimiento ›",
                            color = Vino
                        )
                    }
                }
            }

            if (hayMas) {
                item {
                    Button(
                        onClick = onCargarMas,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Rojo
                        )
                    ) {
                        Text("Cargar más pedidos")
                    }
                }
            }

            if (cargando && pedidos.isNotEmpty()) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
