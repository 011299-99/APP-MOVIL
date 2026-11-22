package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.PedidoHistorialDto
import java.text.Normalizer
import java.util.Locale

/**
 * Lista de compras del cliente registrado.
 * Al tocar una compra, onDetalle abre PantallaDetallePedido.kt.
 * Conserva los parámetros y las llamadas actuales a Laravel.
 */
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
    var filtro by remember { mutableStateOf("Todos") }
    val opciones = listOf("Todos", "En proceso", "Finalizados")

    val visibles = pedidos.filter { pedido ->
        val estado = normalizarEstadoLista7H(pedido.estado_pedido.orEmpty())
        val finalizado = estado == "entregado" || estado == "cancelado"
        when (filtro) {
            "En proceso" -> !finalizado
            "Finalizados" -> finalizado
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Encabezado(
            titulo = "Mis pedidos",
            subtitulo = "Tus compras y seguimiento",
            onVolver = onVolver
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(containerColor = Vino),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Surface(
                            color = Crema,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.mp_nav_carrito),
                                    contentDescription = "Carrito de compras",
                                    tint = Vino,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Tus compras, siempre a la mano",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Consulta y actualiza el estado de tus pedidos.",
                                color = Crema,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    opciones.forEach { opcion ->
                        FilterChip(
                            selected = filtro == opcion,
                            onClick = { filtro = opcion },
                            label = { Text(opcion, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Vino,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = Oscuro
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Historial de pedidos",
                            color = Oscuro,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "${visibles.size} ${if (visibles.size == 1) "pedido" else "pedidos"}",
                            color = Gris,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = onActualizar, enabled = !cargando) {
                        Text("↻  Actualizar", color = Vino, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                item {
                    Surface(color = Color(0xFFFFEAE9), shape = RoundedCornerShape(13.dp)) {
                        Text(
                            error,
                            color = Rojo,
                            modifier = Modifier.fillMaxWidth().padding(13.dp)
                        )
                    }
                }
            }

            if (cargando && pedidos.isEmpty()) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Vino) }
            }

            if (visibles.isEmpty() && !cargando && error.isNullOrBlank()) {
                item {
                    CajaPremium7H {
                        Text("Sin pedidos en esta sección", color = Oscuro, fontWeight = FontWeight.Bold)
                        Text(
                            "Cuando realices una compra, podrás revisar su seguimiento aquí.",
                            color = Gris,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            items(visibles, key = { it.id_pedido_app }) { pedido ->
                TarjetaPedidoListaPremium7H(
                    pedido = pedido,
                    onClick = { onDetalle(pedido.id_pedido_app) }
                )
            }

            if (hayMas) {
                item {
                    Button(
                        onClick = onCargarMas,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)
                    ) {
                        Text("Cargar más pedidos", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (cargando && pedidos.isNotEmpty()) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Vino) }
            }
        }
    }
}

@Composable
private fun TarjetaPedidoListaPremium7H(
    pedido: PedidoHistorialDto,
    onClick: () -> Unit
) {
    val estado = pedido.estado_pedido.orEmpty().ifBlank { "Sin estado" }
    val normalizado = normalizarEstadoLista7H(estado)
    val cancelado = normalizado == "cancelado"
    val entregado = normalizado == "entregado"
    val finalizado = cancelado || entregado
    val colorEstado = when {
        cancelado -> Rojo
        entregado -> VerdeExito
        normalizado == "pendiente de pago" -> Color(0xFF95630D)
        else -> Vino
    }
    val fondoEstado = when {
        cancelado -> Color(0xFFFFEFEE)
        entregado -> Color(0xFFE9F6EC)
        else -> Color(0xFFFFF2E9)
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Pedido #${pedido.id_pedido_app}",
                        color = Oscuro,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        pedido.folio,
                        color = Gris,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(9.dp))
                Text(
                    dinero(pedido.total),
                    color = Vino,
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp
                )
            }

            HorizontalDivider(color = Borde)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Fecha de compra", color = Gris, fontSize = 11.sp)
                    Text(
                        fechaCortaLista7H(pedido.fecha_pedido),
                        color = Oscuro,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    pedido.tipo_entrega.orEmpty().ifBlank { "Entrega por confirmar" },
                    color = Gris,
                    fontSize = 11.sp,
                    maxLines = 2
                )
            }

            if (!finalizado && normalizado != "pendiente de pago") {
                val progreso = progresoLista7H(normalizado)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(4) { paso ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .background(
                                    if (paso <= progreso) Vino else Borde,
                                    RoundedCornerShape(5.dp)
                                )
                        )
                    }
                }
            }

            Surface(color = fondoEstado, shape = RoundedCornerShape(13.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(23.dp)
                            .background(colorEstado.copy(alpha = .12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (cancelado) "×" else if (entregado) "✓" else "•",
                            color = colorEstado,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    Text(
                        estado,
                        modifier = Modifier.weight(1f),
                        color = colorEstado,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text("Ver detalle ›", color = colorEstado, fontSize = 12.sp)
                }
            }

            if (pedido.anticipo_pagado > 0.0) {
                Text(
                    "Anticipo pagado: ${dinero(pedido.anticipo_pagado)}",
                    color = Gris,
                    fontSize = 12.sp
                )
            }
        }
    }
}

private fun normalizarEstadoLista7H(valor: String): String = Normalizer
    .normalize(valor.trim(), Normalizer.Form.NFD)
    .replace("\\p{M}+".toRegex(), "")
    .lowercase(Locale.ROOT)

private fun progresoLista7H(estado: String): Int = when (estado) {
    "recibido", "confirmado" -> 0
    "preparando", "en preparacion" -> 1
    "listo para recoger", "listo para entregar", "enviado" -> 2
    "entregado" -> 3
    else -> 0
}

private fun fechaCortaLista7H(valor: String?): String {
    if (valor.isNullOrBlank()) return "Por definir"
    val fecha = valor.replace('T', ' ').trim()
    if (fecha.length < 10) return fecha
    val partes = fecha.take(10).split('-')
    if (partes.size != 3) return fecha
    val hora = fecha.drop(10).trim()
    return "${partes[2]}/${partes[1]}/${partes[0]}" +
            if (hora.isBlank()) "" else " · ${hora.take(5)}"
}
