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
// DETALLES DEL PRODUCTO
// ========================================

@Composable
internal fun PantallaDetalle(
    producto: ProductoDto,
    cantidadCarrito: Double,
    onVolver: () -> Unit,
    onAgregar: (Double) -> Unit,
    onCarrito: () -> Unit
) {

    var cantidad by remember(producto.id_producto) {

        mutableStateOf(
            cantidadTexto(pasoProducto(producto))
        )
    }

    var aviso by remember {
        mutableStateOf<String?>(null)
    }

    val cantidadActual =
        cantidadNumero(cantidad)

    val cantidadTotal =
        (cantidadActual ?: 0.0) + cantidadCarrito

    val validacion = if (cantidadActual == null) {

        "Escribe una cantidad válida."

    } else {

        validarCantidad(
            producto,
            cantidadTotal
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Detalle del producto",
            subtitulo = producto.nombre,
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            ImagenProducto(
                producto = producto,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Text(
                text = producto.nombre,

                style =
                    MaterialTheme.typography.headlineMedium,

                fontWeight = FontWeight.Black,

                color = Oscuro
            )

            Text(
                text = "${dinero(producto.precio)} / ${producto.unidad_medida}",

                style =
                    MaterialTheme.typography.titleLarge,

                color = Rojo,

                fontWeight = FontWeight.Black
            )

            Text(
                text = producto.descripcion
                    ?: "Sin descripción.",

                color = Gris
            )

            Text(
                text = "Existencias: ${cantidadTexto(producto.stock)} ${producto.unidad_medida}"
            )

            Text(
                text = "En carrito: ${cantidadTexto(cantidadCarrito)} ${producto.unidad_medida}"
            )

            HorizontalDivider()

            Text(
                text = "Cantidad que deseas agregar",

                fontWeight = FontWeight.Bold
            )

            if (!esUnidadEntera(producto)) {

                LazyRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    val opciones = if (
                        producto.unidad_medida.lowercase(
                            Locale.ROOT
                        ) in listOf("g", "ml")
                    ) {
                        listOf(
                            250.0, 500.0, 750.0, 1000.0
                        )
                    } else {
                        listOf(
                            0.25, 0.5, 0.75, 1.0
                        )
                    }

                    items(opciones) { opcion ->

                        FilterChip(
                            selected =
                                cantidad ==
                                        cantidadTexto(opcion),

                            onClick = {

                                cantidad =
                                    cantidadTexto(opcion)

                                aviso = null
                            },

                            label = {

                                Text(
                                    "${cantidadTexto(opcion)} ${producto.unidad_medida}"
                                )
                            }
                        )
                    }
                }
            }

            Campo(
                valor = cantidad,

                etiqueta =
                    "Cantidad (${producto.unidad_medida})",

                tipo = KeyboardType.Decimal
            ) {

                cantidad = it
                aviso = null
            }

            if (validacion != null) {

                Text(
                    text = validacion,
                    color = Rojo
                )
            }

            if (
                cantidadActual != null &&
                validacion == null
            ) {

                Text(
                    text = "Subtotal: ${
                        dinero(
                            producto.precio *
                                    cantidadActual
                        )
                    }",

                    fontWeight = FontWeight.Bold,

                    color = Rojo
                )
            }

            if (aviso != null) {

                Text(
                    text = aviso ?: "",
                    color = Color(0xFF237A3C)
                )
            }

            Button(
                onClick = {

                    if (
                        cantidadActual != null &&
                        validacion == null
                    ) {

                        onAgregar(cantidadActual)

                        aviso = "Agregado al carrito."
                    }
                },

                enabled = validacion == null,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Rojo
                )
            ) {

                Text("Agregar al carrito")
            }

            OutlinedButton(
                onClick = onCarrito,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Ver carrito")
            }
        }
    }
}
