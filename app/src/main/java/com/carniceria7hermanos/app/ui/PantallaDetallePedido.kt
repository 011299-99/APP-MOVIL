package com.carniceria7hermanos.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.PedidoHistorialDto
import com.carniceria7hermanos.app.data.ProductoDetallePedidoDto
import java.text.Normalizer
import java.util.Locale

/**
 * Detalle del pedido consultado desde Laravel/MySQL.
 * Mantiene la misma firma utilizada por AplicacionCarniceria.kt.
 * Las fotografías usan los recursos locales que ya tiene MeatPoint.
 */
@Composable
internal fun PantallaDetallePedido(
    pedido: PedidoHistorialDto?,
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onActualizar: () -> Unit,
    onPagarAnticipo: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Encabezado(
            titulo = "Detalle del pedido",
            subtitulo = pedido?.folio ?: "Seguimiento de tu compra",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            OutlinedButton(
                onClick = onActualizar,
                enabled = !cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(49.dp),
                shape = RoundedCornerShape(15.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Borde),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
            ) {
                Text("↻  Actualizar estado", color = Vino, fontWeight = FontWeight.Bold)
            }

            if (cargando) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Vino,
                    trackColor = Borde
                )
            }

            if (!error.isNullOrBlank()) {
                Surface(
                    color = Color(0xFFFFE9E7),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(14.dp),
                        color = Rojo
                    )
                }
            }

            if (pedido == null) {
                if (!cargando && error.isNullOrBlank()) {
                    CajaPremium7H {
                        Text("No hay información disponible para este pedido.", color = Gris)
                    }
                }
            } else {
                val estado = pedido.estado_pedido.orEmpty().ifBlank { "Sin estado" }
                val estadoNormalizado = normalizarEstado7H(estado)
                val cancelado = estadoNormalizado == "cancelado"
                val entregado = estadoNormalizado == "entregado"
                val pendientePago = estadoNormalizado == "pendiente de pago"
                val domicilio = normalizarEstado7H(pedido.tipo_entrega.orEmpty())
                    .contains("domicilio")
                val colorEstado = when {
                    cancelado -> Rojo
                    entregado -> VerdeExito
                    pendientePago -> Color(0xFF986009)
                    else -> Vino
                }

                // ================================
                // TARJETA PRINCIPAL DEL PEDIDO
                // ================================
                Card(
                    shape = RoundedCornerShape(23.dp),
                    colors = CardDefaults.cardColors(containerColor = Vino),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Vino, VinoProfundo)))
                            .padding(19.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(51.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(Crema),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.mp_nav_pedidos),
                                    contentDescription = null,
                                    tint = Vino,
                                    modifier = Modifier.size(27.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "PEDIDO #${pedido.id_pedido_app}",
                                    color = Dorado,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "Tu compra en 7 Hermanos",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        Text(
                            pedido.folio,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            maxLines = 2
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(30.dp)
                            ) {
                                Text(
                                    estado,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                            Text(
                                dinero(pedido.total),
                                color = Dorado,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // ================================
                // SEGUIMIENTO VISUAL
                // ================================
                Card(
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Seguimiento del pedido",
                                modifier = Modifier.weight(1f),
                                color = Oscuro,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text("●", color = colorEstado, fontSize = 13.sp)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                estado,
                                color = colorEstado,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        when {
                            cancelado -> {
                                MensajeEstadoPedido7H(
                                    titulo = "Pedido cancelado",
                                    descripcion = "Esta compra fue cancelada. No se puede continuar el pago ni la preparación de este pedido.",
                                    fondo = Color(0xFFFFEAE9),
                                    textoColor = Rojo,
                                    simbolo = "×"
                                )
                            }
                            pendientePago -> {
                                MensajeEstadoPedido7H(
                                    titulo = "Pendiente de anticipo",
                                    descripcion = "El pedido está pendiente de la verificación del pago. Consulta su estado antes de intentar pagar otra vez.",
                                    fondo = Color(0xFFFFF1DE),
                                    textoColor = Color(0xFF8A540A),
                                    simbolo = "!"
                                )
                            }
                            else -> {
                                LineaSeguimiento7H(estadoNormalizado, domicilio)
                                if (entregado) {
                                    MensajeEstadoPedido7H(
                                        titulo = "¡Pedido entregado!",
                                        descripcion = "Tu compra aparece como entregada en el sistema.",
                                        fondo = Color(0xFFE9F6EC),
                                        textoColor = VerdeExito,
                                        simbolo = "✓"
                                    )
                                } else {
                                    MensajeEstadoPedido7H(
                                        titulo = estado,
                                        descripcion = mensajePedido7H(estadoNormalizado, domicilio),
                                        fondo = Color(0xFFFFF0E8),
                                        textoColor = Vino,
                                        simbolo = "✓"
                                    )
                                }
                            }
                        }

                        if (!pedido.fecha_actualizacion_estado.isNullOrBlank()) {
                            Text(
                                "Actualizado: ${formatearFechaPedido7H(pedido.fecha_actualizacion_estado)}",
                                color = Gris,
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            "Pago: ${pedido.estado_pago ?: "Sin información"}",
                            color = Gris,
                            fontSize = 12.sp
                        )
                    }
                }

                // Retomar pago: únicamente si Laravel lo permite.
                // Nunca mostrar un botón de pago para un pedido cancelado.
                if (pendientePago && onPagarAnticipo != null) {
                    Button(
                        onClick = onPagarAnticipo,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)
                    ) {
                        Text("Consultar o retomar anticipo", fontWeight = FontWeight.Bold)
                    }
                }

                // ================================
                // PRODUCTOS REALES DEL PEDIDO
                // ================================
                Card(
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val productos = pedido.productos.orEmpty()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Productos de tu compra",
                                modifier = Modifier.weight(1f),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Oscuro
                            )
                            Text(
                                "${pedido.cantidad_productos ?: productos.size}",
                                color = Vino,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (productos.isEmpty()) {
                            Text("No hay productos disponibles para mostrar.", color = Gris)
                        } else {
                            productos.forEachIndexed { index, producto ->
                                if (index > 0) HorizontalDivider(color = Borde)
                                ProductoDelPedidoPremium7H(producto)
                            }
                        }
                    }
                }

                // ================================
                // RESUMEN DE PAGO
                // ================================
                Card(
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Resumen de pago",
                            color = Oscuro,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        FilaImporte7H("Subtotal", pedido.subtotal)
                        FilaImporte7H("Anticipo solicitado", pedido.anticipo)
                        FilaImporte7H("Anticipo pagado", pedido.anticipo_pagado,
                            valorColor = VerdeExito)
                        FilaImporte7H("Saldo pendiente", pedido.saldo_pendiente)
                        HorizontalDivider(color = Borde)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFFEFD9)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Total de la compra",
                                    modifier = Modifier.weight(1f),
                                    color = Oscuro,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    dinero(pedido.total),
                                    color = Vino,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }
                        }
                        if (cancelado) {
                            Text(
                                "El saldo mostrado corresponde al registro original del pedido cancelado.",
                                color = Gris,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // ================================
                // ENTREGA Y FECHAS
                // ================================
                Card(
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Información de entrega",
                            color = Oscuro,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        FilaDatoPedido7H("Tipo de entrega", pedido.tipo_entrega)
                        FilaDatoPedido7H("Fecha de compra", formatearFechaPedido7H(pedido.fecha_pedido))
                        FilaDatoPedido7H("Fecha solicitada", formatearFechaPedido7H(pedido.fecha_entrega))
                        FilaDatoPedido7H("Horario", pedido.horario_entrega)
                        if (!pedido.direccion_entrega.isNullOrBlank()) {
                            FilaDatoPedido7H("Dirección", pedido.direccion_entrega)
                        }
                        if (!pedido.notas_cliente.isNullOrBlank()) {
                            HorizontalDivider(color = Borde)
                            Text(
                                "Notas del pedido",
                                fontWeight = FontWeight.Bold,
                                color = Oscuro
                            )
                            Text(pedido.notas_cliente, color = Gris, fontSize = 13.sp)
                        }
                    }
                }

                Text(
                    "Los datos y estados se consultan directamente desde Carnicería 7 Hermanos.",
                    modifier = Modifier.fillMaxWidth(),
                    color = Gris,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun MensajeEstadoPedido7H(
    titulo: String,
    descripcion: String,
    fondo: Color,
    textoColor: Color,
    simbolo: String
) {
    Surface(shape = RoundedCornerShape(14.dp), color = fondo) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(textoColor.copy(alpha = 0.13f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(simbolo, color = textoColor, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, color = textoColor, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(3.dp))
                Text(descripcion, color = Oscuro, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LineaSeguimiento7H(estado: String, domicilio: Boolean) {
    val pasoActual = when (estado) {
        "recibido", "confirmado" -> 0
        "preparando", "en preparacion" -> 1
        "listo para recoger", "listo para entregar", "enviado" -> 2
        "entregado" -> 3
        else -> 0
    }
    val etapas = listOf("Recibido", "Preparando", if (domicilio) "Enviado" else "Listo", "Entregado")

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        etapas.indices.forEach { i ->
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(if (i <= pasoActual) Vino else Borde, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (i < pasoActual) "✓" else "${i + 1}",
                    color = if (i <= pasoActual) Color.White else Gris,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (i != etapas.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(
                            if (i < pasoActual) Vino else Borde,
                            RoundedCornerShape(3.dp)
                        )
                )
            }
        }
    }

    Row(Modifier.fillMaxWidth()) {
        etapas.forEach { titulo ->
            Text(
                titulo,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = Gris,
                fontSize = 10.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ProductoDelPedidoPremium7H(producto: ProductoDetallePedidoDto) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(imagenPedidoPorId7H(producto.id_producto)),
            contentDescription = producto.nombre_producto ?: "Producto",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(79.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Crema)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                producto.nombre_producto ?: "Producto",
                color = Oscuro,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "Cantidad: ${cantidadFormateada7H(producto.cantidad_kg)}",
                color = Gris,
                fontSize = 12.sp
            )
            Text(
                "Precio: ${dinero(producto.precio_unitario)}",
                color = Gris,
                fontSize = 12.sp
            )
            Text(
                dinero(producto.subtotal),
                color = Vino,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (!producto.observaciones.isNullOrBlank()) {
                Text("Notas: ${producto.observaciones}", color = Gris, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FilaImporte7H(
    etiqueta: String,
    importe: Double,
    valorColor: Color = Oscuro
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, color = Gris, fontSize = 13.sp)
        Spacer(Modifier.width(10.dp))
        Text(dinero(importe), color = valorColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun FilaDatoPedido7H(etiqueta: String, valor: String?) {
    if (!valor.isNullOrBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(etiqueta, color = Gris, fontSize = 11.sp)
            Text(valor, color = Oscuro, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

private fun mensajePedido7H(estado: String, domicilio: Boolean): String = when (estado) {
    "recibido" -> "Recibimos tu solicitud y está registrada en el sistema."
    "confirmado" -> "La carnicería confirmó tu pedido."
    "preparando", "en preparacion" -> "Estamos preparando los productos de tu pedido."
    "listo para recoger", "listo para entregar" -> "Tu pedido está listo para recoger en tienda."
    "enviado" -> "Tu pedido fue marcado como enviado para entrega."
    else -> if (domicilio) "Consulta aquí las actualizaciones de tu entrega." else "Consulta aquí las actualizaciones de tu compra."
}

private fun normalizarEstado7H(texto: String): String = Normalizer
    .normalize(texto.trim(), Normalizer.Form.NFD)
    .replace("\\p{M}+".toRegex(), "")
    .lowercase(Locale.ROOT)

/** Muestra fechas más claras sin modificar los valores originales del backend. */
private fun formatearFechaPedido7H(fecha: String?): String? {
    if (fecha.isNullOrBlank()) return null
    val valor = fecha.trim().replace('T', ' ')
    if (valor.length < 10) return valor
    val partes = valor.substring(0, 10).split('-')
    if (partes.size != 3) return valor
    val dia = "${partes[2]}/${partes[1]}/${partes[0]}"
    val hora = valor.drop(10).trim()
    return if (hora.isBlank() || hora.startsWith("00:00")) dia
    else "$dia · ${hora.take(5)}"
}

private fun cantidadFormateada7H(cantidad: Double): String {
    return if (cantidad == cantidad.toLong().toDouble()) {
        cantidad.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", cantidad).trimEnd('0').trimEnd('.')
    }
}

/** Las mismas 26 fotos locales del catálogo. No depende de URLs de Laravel. */
@DrawableRes
private fun imagenPedidoPorId7H(id: Int): Int = when (id) {
    1 -> R.drawable.mp_bistec_de_res
    2 -> R.drawable.mp_carne_molida_de_res
    3 -> R.drawable.mp_diezmillo_de_res
    4 -> R.drawable.mp_arrachera_marinada
    5 -> R.drawable.mp_rib_eye
    6 -> R.drawable.mp_new_york_steak
    7 -> R.drawable.mp_chuleta_de_cerdo
    8 -> R.drawable.mp_costilla_de_cerdo
    9 -> R.drawable.mp_pierna_de_cerdo
    10 -> R.drawable.mp_lomo_de_cerdo
    11 -> R.drawable.mp_pechuga_de_pollo
    12 -> R.drawable.mp_pierna_y_muslo_de_pollo
    13 -> R.drawable.mp_pollo_entero
    14 -> R.drawable.mp_chorizo
    15 -> R.drawable.mp_tocino
    16 -> R.drawable.mp_salchicha_para_asar
    17 -> R.drawable.mp_alitas_marinadas
    18 -> R.drawable.mp_costilla_adobada
    19 -> R.drawable.mp_higado_de_res
    20 -> R.drawable.mp_molleja_de_pollo
    21 -> R.drawable.mp_hamburguesa_congelada
    22 -> R.drawable.mp_nuggets_de_pollo
    23 -> R.drawable.mp_paquete_parrillero_familiar
    24 -> R.drawable.mp_paquete_economico_semanal
    25 -> R.drawable.mp_carbon_para_asador
    26 -> R.drawable.mp_salsa_para_carne_asada
    else -> R.drawable.mp_producto_generico
}
