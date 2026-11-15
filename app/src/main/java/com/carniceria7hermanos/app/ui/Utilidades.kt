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
// FORMATO, CANTIDADES Y ERRORES
// ========================================

internal fun dinero(valor: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale("es", "MX")
    ).format(valor)
}

internal fun cantidadTexto(valor: Double): String {
    return "%.3f".format(
        Locale.US,
        valor
    ).trimEnd('0').trimEnd('.')
}

internal fun cantidadNumero(texto: String): Double? {
    return texto.trim()
        .replace(",", ".")
        .toDoubleOrNull()
}

internal fun cantidadRedondeada(valor: Double): Double {
    return (valor * 1000.0).roundToLong() / 1000.0
}

internal fun esUnidadEntera(producto: ProductoDto): Boolean {

    val unidad = producto.unidad_medida
        .trim()
        .lowercase(Locale.ROOT)

    return !(
            unidad == "kg" ||
                    unidad == "g" ||
                    unidad == "l" ||
                    unidad == "ml" ||
                    unidad.startsWith("kilo") ||
                    unidad.startsWith("gram") ||
                    unidad.startsWith("litro") ||
                    unidad.startsWith("mililit")
            )
}

internal fun pasoProducto(producto: ProductoDto): Double {

    if (esUnidadEntera(producto)) return 1.0

    return when (
        producto.unidad_medida.lowercase(Locale.ROOT)
    ) {
        "g", "ml" -> 250.0
        else -> 0.25
    }
}

internal fun validarCantidad(
    producto: ProductoDto,
    cantidad: Double
): String? {

    if (!cantidad.isFinite() || cantidad < 0.01) {
        return "Escribe una cantidad mayor a cero."
    }

    if (
        abs(
            cantidad * 1000.0 -
                    (cantidad * 1000.0).roundToLong()
        ) > 0.00001
    ) {
        return "Utiliza máximo tres decimales."
    }

    if (
        esUnidadEntera(producto) &&
        cantidad % 1.0 != 0.0
    ) {
        return "Este producto se vende por unidades enteras."
    }

    if (cantidad > producto.stock + 0.000001) {
        return "No hay suficiente producto disponible."
    }

    return null
}

internal fun errorServidor(e: Exception): String {

    if (e is HttpException) {

        val contenido = try {
            e.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        val mensaje = try {

            val json = JSONObject(contenido ?: "{}")

            json.optString("mensaje")
                .ifBlank {
                    json.optString("message")
                }

        } catch (_: Exception) {
            ""
        }

        if (mensaje.isNotBlank()) return mensaje

        return when (e.code()) {

            401 -> "La sesión no es válida o los datos son incorrectos."

            403 -> "No tienes permiso para realizar esta acción."

            409 -> "Este correo ya tiene una cuenta registrada."

            422 -> "Revisa la información que escribiste."

            429 -> "Demasiados intentos. Intenta más tarde."

            else -> "Error del servidor (${e.code()})."
        }
    }

    return "No se pudo completar la conexión con Laravel."
}
