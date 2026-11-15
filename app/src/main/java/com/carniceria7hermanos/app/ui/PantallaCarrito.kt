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
// CARRITO
// ========================================

@Composable
internal fun PantallaCarrito(
    productos: List<ProductoCarrito>,
    onVolver: () -> Unit,
    onCantidad: (Int, Double) -> Unit,
    onObservaciones: (Int, String) -> Unit,
    onEliminar: (Int) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Mi carrito",
            subtitulo = "Revisa tu pedido",
            onVolver = onVolver
        )

        if (productos.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),

                contentAlignment = Alignment.Center
            ) {

                Text("Tu carrito está vacío.")
            }

        } else {

            LazyColumn(
                contentPadding = PaddingValues(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                items(
                    productos,
                    key = { it.producto.id_producto }
                ) { item ->

                    var cantidadEditada by remember(
                        item.producto.id_producto
                    ) {

                        mutableStateOf(
                            cantidadTexto(item.cantidad)
                        )
                    }

                    LaunchedEffect(item.cantidad) {

                        cantidadEditada =
                            cantidadTexto(item.cantidad)
                    }

                    val nuevaCantidad =
                        cantidadNumero(cantidadEditada)

                    val errorCantidad =
                        if (nuevaCantidad == null) {

                            "Cantidad incorrecta."

                        } else {

                            validarCantidad(
                                item.producto,
                                nuevaCantidad
                            )
                        }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = item.producto.nombre,

                                        fontWeight = FontWeight.Black
                                    )

                                    Text(
                                        text = "${dinero(item.producto.precio)} / ${item.producto.unidad_medida}",

                                        color = Rojo
                                    )
                                }

                                TextButton(
                                    onClick = {

                                        onEliminar(
                                            item.producto.id_producto
                                        )
                                    }
                                ) {

                                    Text(
                                        "Eliminar",
                                        color = Rojo
                                    )
                                }
                            }

                            Campo(
                                valor = cantidadEditada,

                                etiqueta =
                                    "Cantidad (${item.producto.unidad_medida})",

                                tipo = KeyboardType.Decimal
                            ) {

                                cantidadEditada = it
                            }

                            if (errorCantidad != null) {

                                Text(
                                    text = errorCantidad,
                                    color = Rojo
                                )
                            }

                            Button(
                                onClick = {

                                    if (
                                        nuevaCantidad != null &&
                                        errorCantidad == null
                                    ) {

                                        onCantidad(
                                            item.producto.id_producto,
                                            nuevaCantidad
                                        )
                                    }
                                },

                                enabled =
                                    errorCantidad == null,

                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = Vino
                                    )
                            ) {

                                Text("Actualizar cantidad")
                            }

                            OutlinedTextField(
                                value = item.observaciones,

                                onValueChange = {

                                    if (it.length <= 400) {

                                        onObservaciones(
                                            item.producto.id_producto,
                                            it
                                        )
                                    }
                                },

                                label = {
                                    Text("Observaciones")
                                },

                                placeholder = {
                                    Text(
                                        "Ej. cortar en bisteces delgados"
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                minLines = 2,

                                maxLines = 4
                            )

                            Text(
                                text = "Subtotal: ${
                                    dinero(
                                        item.producto.precio *
                                                item.cantidad
                                    )
                                }",

                                color = Rojo,

                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
