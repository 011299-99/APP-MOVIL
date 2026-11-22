package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PantallaCarrito(
    productos: List<ProductoCarrito>,
    onVolver: () -> Unit,
    onCantidad: (Int, Double) -> Unit,
    onObservaciones: (Int, String) -> Unit,
    onEliminar: (Int) -> Unit
) {
    val total = productos.sumOf { it.producto.precio * it.cantidad }
    Column(modifier = Modifier.fillMaxSize().background(Fondo)) {
        Encabezado("Mi carrito", "Revisa tus productos antes de confirmar", onVolver)
        if (productos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                CajaPremium7H {
                    Text("Tu carrito está vacío", fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleLarge, color = Vino)
                    Text("Explora el catálogo y agrega tus cortes favoritos.", color = Gris)
                    Button(onClick = onVolver, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)) {
                        Text("Explorar productos")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(color = Crema, shape = RoundedCornerShape(17.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("◈", color = Vino, fontSize = 25.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Estás a un paso de tu pedido", color = Oscuro,
                                    fontWeight = FontWeight.Black)
                                Text("Revisa las cantidades antes de confirmar.",
                                    color = Gris, fontSize = 12.sp)
                            }
                        }
                    }
                }
                items(productos, key = { it.producto.id_producto }) { item ->
                    val producto = item.producto
                    val id = producto.id_producto
                    var cantidadTextoEditada by remember(id) {
                        mutableStateOf(cantidadTexto(item.cantidad))
                    }
                    LaunchedEffect(item.cantidad) {
                        cantidadTextoEditada = cantidadTexto(item.cantidad)
                    }
                    val cantidadNueva = cantidadNumero(cantidadTextoEditada)
                    val errorCantidad = if (cantidadNueva == null) {
                        "Cantidad inválida"
                    } else validarCantidad(producto, cantidadNueva)

                    Card(shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
                        Column(modifier = Modifier.padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ImagenProducto(producto, Modifier.size(90.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(producto.nombre, fontWeight = FontWeight.ExtraBold, color = Oscuro,
                                        style = MaterialTheme.typography.titleSmall)
                                    Text("${dinero(producto.precio)} / ${producto.unidad_medida}",
                                        color = Rojo, fontWeight = FontWeight.Bold)
                                    Text("Subtotal: ${dinero(producto.precio * item.cantidad)}",
                                        color = Vino, fontWeight = FontWeight.Black)
                                }
                                TextButton(onClick = { onEliminar(id) }) {
                                    Text("Quitar", color = Rojo, fontSize = 12.sp)
                                }
                            }
                            HorizontalDivider(color = Borde)
                            Text("Cantidad (${producto.unidad_medida})", color = Gris, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val nueva = cantidadRedondeada(item.cantidad - pasoProducto(producto))
                                        if (validarCantidad(producto, nueva) == null) onCantidad(id, nueva)
                                    }, modifier = Modifier.size(42.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    enabled = validarCantidad(producto,
                                        cantidadRedondeada(item.cantidad - pasoProducto(producto))) == null
                                ) { Text("−", fontSize = 21.sp) }
                                OutlinedTextField(
                                    value = cantidadTextoEditada,
                                    onValueChange = { cantidadTextoEditada = it.take(12) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val nueva = cantidadRedondeada(item.cantidad + pasoProducto(producto))
                                        if (validarCantidad(producto, nueva) == null) onCantidad(id, nueva)
                                    }, modifier = Modifier.size(42.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    enabled = validarCantidad(producto,
                                        cantidadRedondeada(item.cantidad + pasoProducto(producto))) == null
                                ) { Text("+", fontSize = 20.sp) }
                                TextButton(onClick = {
                                    if (cantidadNueva != null && errorCantidad == null) {
                                        onCantidad(id, cantidadNueva)
                                    }
                                }, enabled = cantidadNueva != null && errorCantidad == null) {
                                    Text("Guardar", fontSize = 11.sp, color = Vino)
                                }
                            }
                            if (errorCantidad != null) Text(errorCantidad, color = Rojo, fontSize = 11.sp)
                            OutlinedTextField(
                                value = item.observaciones,
                                onValueChange = { onObservaciones(id, it.take(400)) },
                                label = { Text("Notas para este producto (opcional)") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 1, maxLines = 2,
                                shape = RoundedCornerShape(13.dp)
                            )
                        }
                    }
                }
                item {
                    TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                        Text("＋  Agregar más productos", color = Vino, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    CajaPremium7H {
                        TituloSeccion7H("Resumen del carrito")
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Productos (${productos.size})", color = Gris)
                            Text(dinero(total), color = Oscuro)
                        }
                        HorizontalDivider(color = Borde)
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total estimado", fontWeight = FontWeight.Bold)
                            Text(dinero(total), color = Vino, fontSize = 23.sp,
                                fontWeight = FontWeight.Black)
                        }
                        Text("Podrás elegir la entrega y el anticipo en el siguiente paso.",
                            color = Gris, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
