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
// VENTANA RAPIDA DE CANTIDAD
// ========================================

@Composable
internal fun DialogoAgregarAlCarrito(
    producto: ProductoDto,
    cantidadEnCarrito: Double,
    onCancelar: () -> Unit,
    onConfirmar: (Double) -> Unit
) {
    val disponible =
        (producto.stock - cantidadEnCarrito).coerceAtLeast(0.0)

    val paso = pasoProducto(producto)
    val minimo = if (esUnidadEntera(producto)) 1.0 else 0.01

    // Valor inicial sugerido, pero sin agregar nada al carrito.
    var cantidad by remember(producto.id_producto) {
        mutableStateOf(cantidadTexto(minOf(paso, disponible)))
    }

    val numero = cantidadNumero(cantidad)

    val error = when {
        numero == null -> "Escribe una cantidad valida."
        !numero.isFinite() || numero < minimo ->
            "La cantidad minima es ${cantidadTexto(minimo)} ${producto.unidad_medida}."
        numero > disponible + 0.000001 ->
            "Solo puedes agregar ${cantidadTexto(disponible)} ${producto.unidad_medida}."
        else -> validarCantidad(
            producto,
            cantidadRedondeada(cantidadEnCarrito + numero)
        )
    }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = {
            Text(
                text = "Elegir cantidad",
                fontWeight = FontWeight.Black,
                color = Oscuro
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ImagenProducto(
                        producto = producto,
                        modifier = Modifier.size(74.dp)
                    )
                    Column {
                        Text(
                            text = producto.nombre,
                            fontWeight = FontWeight.Bold,
                            color = Oscuro
                        )
                        Text(
                            text = "${dinero(producto.precio)} / ${producto.unidad_medida}",
                            color = Rojo,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Disponible para agregar: ${cantidadTexto(disponible)} ${producto.unidad_medida}",
                    color = Gris,
                    style = MaterialTheme.typography.bodySmall
                )

                if (cantidadEnCarrito > 0.0) {
                    Text(
                        text = "Ya tienes ${cantidadTexto(cantidadEnCarrito)} ${producto.unidad_medida} en el carrito.",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val valor = numero ?: return@OutlinedButton
                            val siguiente = cantidadRedondeada(valor - paso)
                            if (siguiente >= minimo) {
                                cantidad = cantidadTexto(siguiente)
                            }
                        },
                        enabled = numero != null &&
                                numero.isFinite() &&
                                numero - paso >= minimo - 0.000001,
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("−")
                    }

                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it.take(12) },
                        label = { Text(producto.unidad_medida) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (esUnidadEntera(producto)) {
                                KeyboardType.Number
                            } else {
                                KeyboardType.Decimal
                            }
                        ),
                        singleLine = true,
                        isError = error != null,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = {
                            val valor = numero ?: return@OutlinedButton
                            val siguiente = cantidadRedondeada(valor + paso)
                            if (siguiente <= disponible + 0.000001) {
                                cantidad = cantidadTexto(siguiente)
                            }
                        },
                        enabled = numero != null &&
                                numero.isFinite() &&
                                numero + paso <= disponible + 0.000001,
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("+")
                    }
                }

                if (error != null) {
                    Text(
                        text = error,
                        color = Rojo,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Subtotal: ${dinero(producto.precio * (numero?.takeIf { it.isFinite() && it > 0 } ?: 0.0))}",
                    fontWeight = FontWeight.Black,
                    color = Rojo
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (error == null && numero != null) {
                        onConfirmar(numero)
                    }
                },
                enabled = error == null,
                colors = ButtonDefaults.buttonColors(containerColor = Rojo)
            ) {
                Text("Agregar al carrito")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = Gris)
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White
    )
}
