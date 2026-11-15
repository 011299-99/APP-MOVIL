package com.carniceria7hermanos.app.ui

import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
// CATALOGO
// ========================================

@Composable
internal fun PantallaCatalogo(
    productos: List<ProductoDto>,
    categorias: List<CategoriaDto>,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    categoriaSeleccionada: Int?,
    onCategoria: (Int?) -> Unit,
    cliente: ClienteDto?,
    cargando: Boolean,
    error: String?,
    cantidadesEnCarrito: Map<Int, Double>,
    onRecargar: () -> Unit,
    onCuenta: () -> Unit,
    onDetalle: (ProductoDto) -> Unit,
    onAgregar: (ProductoDto, Double) -> Unit
) {

    // Producto cuyo selector de cantidad esta abierto.
    var productoParaAgregar by remember {
        mutableStateOf<ProductoDto?>(null)
    }

    val filtrados = productos.filter { producto ->

        val coincideNombre =
            producto.nombre.contains(
                busqueda.trim(),
                ignoreCase = true
            )

        val coincideCategoria =
            categoriaSeleccionada == null ||
                    producto.id_categoria ==
                    categoriaSeleccionada

        coincideNombre && coincideCategoria
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Carnicería 7 Hermanos",
            subtitulo = "Nuestro catálogo"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onCuenta
            ) {

                Text(
                    text = if (cliente != null) {
                        "Mi perfil"
                    } else {
                        "Iniciar sesión"
                    },

                    color = Vino
                )
            }

            TextButton(
                onClick = onRecargar
            ) {

                Text(
                    text = "Actualizar",
                    color = Vino
                )
            }
        }

        if (cargando) {

            Box(
                modifier = Modifier.fillMaxSize(),

                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = Rojo
                )
            }

        } else if (error != null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),

                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = error,
                        color = Rojo
                    )

                    Button(
                        onClick = onRecargar
                    ) {

                        Text("Reintentar")
                    }
                }
            }

        } else {

            OutlinedTextField(
                value = busqueda,

                onValueChange = onBusqueda,

                label = {
                    Text("Buscar productos")
                },

                placeholder = {
                    Text("Ej. bistec, pollo, arrachera")
                },

                singleLine = true,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                shape = RoundedCornerShape(14.dp)
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            LazyRow(
                contentPadding =
                    PaddingValues(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                item {

                    FilterChip(
                        selected =
                            categoriaSeleccionada == null,

                        onClick = {
                            onCategoria(null)
                        },

                        label = {
                            Text("Todos")
                        }
                    )
                }

                items(
                    categorias,
                    key = { it.id_categoria }
                ) { categoria ->

                    FilterChip(
                        selected =
                            categoriaSeleccionada ==
                                    categoria.id_categoria,

                        onClick = {
                            onCategoria(
                                categoria.id_categoria
                            )
                        },

                        label = {
                            Text(categoria.nombre)
                        }
                    )
                }
            }

            Text(
                text = "${filtrados.size} productos",

                modifier = Modifier.padding(16.dp),

                color = Gris
            )

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                items(
                    filtrados,
                    key = { it.id_producto }
                ) { producto ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDetalle(producto)
                            },

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            ImagenProducto(
                                producto = producto,

                                modifier = Modifier.size(95.dp)
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(4.dp)
                            ) {

                                Text(
                                    text = producto.categoria,

                                    color = Gris,

                                    style =
                                        MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text = producto.nombre,

                                    fontWeight = FontWeight.Black,

                                    color = Oscuro
                                )

                                Text(
                                    text = "${dinero(producto.precio)} / ${producto.unidad_medida}",

                                    fontWeight = FontWeight.Bold,

                                    color = Rojo
                                )

                                Text(
                                    text = "Disponible: ${cantidadTexto(producto.stock)} ${producto.unidad_medida}",

                                    style =
                                        MaterialTheme.typography.bodySmall,

                                    color = Gris
                                )

                                val disponible =
                                    producto.stock -
                                            (
                                                    cantidadesEnCarrito[
                                                        producto.id_producto
                                                    ] ?: 0.0
                                                    )

                                val permiteAgregar = if (
                                    esUnidadEntera(producto)
                                ) {
                                    disponible >= 1.0
                                } else {
                                    disponible >= 0.01
                                }

                                Button(
                                    onClick = {
                                        // Abrir selector; no agregar aun.
                                        productoParaAgregar = producto
                                    },

                                    enabled = permiteAgregar,

                                    colors =
                                        ButtonDefaults.buttonColors(
                                            containerColor = Rojo
                                        )
                                ) {

                                    Text("Agregar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Mini pantalla que permite seleccionar la cantidad
    // antes de agregar el producto al carrito.
    productoParaAgregar?.let { producto ->
        DialogoAgregarAlCarrito(
            producto = producto,
            cantidadEnCarrito =
                cantidadesEnCarrito[producto.id_producto] ?: 0.0,
            onCancelar = {
                productoParaAgregar = null
            },
            onConfirmar = { cantidad ->
                onAgregar(producto, cantidad)
                productoParaAgregar = null
            }
        )
    }
}
