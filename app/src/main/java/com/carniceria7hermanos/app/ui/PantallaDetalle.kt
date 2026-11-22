package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.ProductoDto
import java.text.Normalizer
import java.util.Locale

// ====================================================
// DETALLE DEL PRODUCTO - CARNICERIA 7 HERMANOS
// Imagenes locales ya incluidas en drawable-nodpi.
// Conserva las llamadas y validaciones del carrito.
// ====================================================

@Composable
internal fun PantallaDetalle(
    producto: ProductoDto,
    cantidadCarrito: Double,
    onVolver: () -> Unit,
    onAgregar: (Double) -> Unit,
    onCarrito: () -> Unit
) {
    val fondoDetalle = Fondo
    val fondoTarjeta = Color.White
    val bordeSuave = Borde

    var cantidad by remember(producto.id_producto) {
        mutableStateOf(cantidadTexto(pasoProducto(producto)))
    }
    var aviso by remember(producto.id_producto) {
        mutableStateOf<String?>(null)
    }

    val cantidadActual = cantidadNumero(cantidad)
    val disponible = (producto.stock - cantidadCarrito).coerceAtLeast(0.0)
    val validacion = if (cantidadActual == null) {
        "Escribe una cantidad válida."
    } else {
        validarCantidad(producto, cantidadActual + cantidadCarrito)
    }
    val subtotal = producto.precio * (cantidadActual ?: 0.0)
    val puedeAgregar = validacion == null && cantidadActual != null
    val unidad = producto.unidad_medida
    val opciones = if (esUnidadEntera(producto)) {
        listOf(1.0, 2.0, 3.0, 4.0)
    } else if (unidad.lowercase(Locale.ROOT) in listOf("g", "ml")) {
        listOf(250.0, 500.0, 750.0, 1000.0)
    } else {
        listOf(0.25, 0.5, 0.75, 1.0)
    }
    val foto = remember(producto.id_producto, producto.nombre) {
        fotoProducto7H(producto)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoDetalle)
    ) {
        Encabezado(
            titulo = "Detalle del producto",
            subtitulo = "Elige la cantidad que necesitas",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Fotografia grande, sin depender de internet.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFEBDDD0))
            ) {
                Image(
                    painter = painterResource(id = foto),
                    contentDescription = "Fotografía de ${producto.nombre}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = producto.categoria,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        color = Vino,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Informacion principal del producto.
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = fondoTarjeta,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Oscuro
                    )
                    Text(
                        text = "${dinero(producto.precio)} / $unidad",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        color = Rojo
                    )

                    if (!producto.descripcion.isNullOrBlank()) {
                        Text(
                            text = producto.descripcion.orEmpty(),
                            color = Gris,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    HorizontalDivider(color = bordeSuave)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFF4EDE7),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Disponible", color = Gris, fontSize = 12.sp)
                                Text(
                                    "${cantidadTexto(producto.stock)} $unidad",
                                    color = Oscuro,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFF4EDE7),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Ya en carrito", color = Gris, fontSize = 12.sp)
                                Text(
                                    "${cantidadTexto(cantidadCarrito)} $unidad",
                                    color = Oscuro,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Selector con opciones rapidas y cantidad manual.
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = fondoTarjeta,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "¿Cuánto quieres agregar?",
                        color = Oscuro,
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Disponible para agregar: ${cantidadTexto(disponible)} $unidad",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )

                    // Opciones para kilos, gramos o piezas.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        opciones.forEach { opcion ->
                            FilterChip(
                                modifier = Modifier.weight(1f),
                                selected = cantidad == cantidadTexto(opcion),
                                enabled = opcion <= disponible + 0.000001,
                                onClick = {
                                    cantidad = cantidadTexto(opcion)
                                    aviso = null
                                },
                                label = {
                                    Text(
                                        cantidadTexto(opcion),
                                        maxLines = 1,
                                        fontSize = 12.sp
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val actual = cantidadNumero(cantidad) ?: 0.0
                                val minimo = if (esUnidadEntera(producto)) 1.0 else 0.01
                                cantidad = cantidadTexto(
                                    cantidadRedondeada(
                                        (actual - pasoProducto(producto)).coerceAtLeast(minimo)
                                    )
                                )
                                aviso = null
                            },
                            modifier = Modifier.size(52.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = CircleShape,
                            enabled = (cantidadActual ?: 0.0) >
                                    (if (esUnidadEntera(producto)) 1.0 else 0.01)
                        ) {
                            Text("−", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = cantidad,
                            onValueChange = { texto ->
                                cantidad = texto.take(12).filter {
                                    it.isDigit() || it == '.' || it == ','
                                }
                                aviso = null
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Cantidad ($unidad)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedButton(
                            onClick = {
                                val actual = cantidadNumero(cantidad) ?: 0.0
                                val siguiente = cantidadRedondeada(
                                    (actual + pasoProducto(producto)).coerceAtMost(disponible)
                                )
                                cantidad = cantidadTexto(siguiente)
                                aviso = null
                            },
                            modifier = Modifier.size(52.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = CircleShape,
                            enabled = (cantidadActual ?: 0.0) + pasoProducto(producto) <=
                                    disponible + 0.000001
                        ) {
                            Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (validacion != null) {
                        Text(
                            text = validacion,
                            color = Rojo,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (!aviso.isNullOrBlank()) {
                        Text(
                            text = aviso.orEmpty(),
                            color = Color(0xFF287A47),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Resumen siempre visible en la parte inferior.
        Surface(
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Subtotal estimado", color = Gris)
                    Text(
                        dinero(if (puedeAgregar) subtotal else 0.0),
                        color = Rojo,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp
                    )
                }

                Button(
                    onClick = {
                        val nuevaCantidad = cantidadNumero(cantidad)
                        if (nuevaCantidad != null && validacion == null) {
                            onAgregar(nuevaCantidad)
                            aviso = "Producto agregado al carrito."
                        }
                    },
                    enabled = puedeAgregar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                ) {
                    Text("Agregar al carrito", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onCarrito,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Ver carrito", color = Vino, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
