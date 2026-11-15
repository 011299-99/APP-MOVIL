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
// COMPONENTES COMPARTIDOS
// ========================================

@Composable
internal fun Encabezado(
    titulo: String,
    subtitulo: String,
    onVolver: (() -> Unit)? = null
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Vino, Oscuro)
                )
            )
            .padding(16.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        if (onVolver != null) {

            Text(
                text = "‹",
                color = Color.White,

                style =
                    MaterialTheme.typography.headlineLarge,

                modifier = Modifier
                    .clickable {
                        onVolver()
                    }
                    .padding(end = 18.dp)
            )
        }

        Column {

            Text(
                text = titulo,
                color = Color.White,
                fontWeight = FontWeight.Black,

                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                text = subtitulo,
                color = Dorado,

                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
internal fun Campo(
    valor: String,
    etiqueta: String,
    tipo: KeyboardType = KeyboardType.Text,
    onCambio: (String) -> Unit
) {

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,

        label = {
            Text(etiqueta)
        },

        keyboardOptions = KeyboardOptions(
            keyboardType = tipo
        ),

        singleLine = true,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
internal fun ImagenProducto(
    producto: ProductoDto,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF3E5DB)),

        contentAlignment = Alignment.Center
    ) {

        if (!producto.imagen_url.isNullOrBlank()) {

            AsyncImage(
                model = producto.imagen_url,
                contentDescription = producto.nombre,

                contentScale = ContentScale.Fit,

                modifier = Modifier.fillMaxSize()
            )

        } else {

            Text(
                text = "7H",
                color = Rojo,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
internal fun BarraCarrito(
    total: Double,
    cantidad: Int,
    texto: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {

    Surface(
        color = Oscuro,
        shadowElevation = 8.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "$cantidad productos",

                    color = Color.White,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = dinero(total),

                    color = Dorado,

                    fontWeight = FontWeight.Black
                )
            }

            Button(
                onClick = onClick,

                enabled = habilitado,

                colors = ButtonDefaults.buttonColors(
                    containerColor = Rojo
                )
            ) {

                Text(texto)
            }
        }
    }
}
