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
// BIENVENIDA
// ========================================

@Composable
internal fun PantallaBienvenida(
    cliente: ClienteDto?,
    onCatalogo: () -> Unit,
    onLogin: () -> Unit,
    onRegistro: () -> Unit,
    onSeguimientoInvitado: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Oscuro, Vino, Rojo)
                )
            )
            .padding(24.dp),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(105.dp)
                    .clip(CircleShape)
                    .background(Color.White),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "7H",
                    color = Vino,

                    style =
                        MaterialTheme.typography.displayLarge,

                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Carnicería 7 Hermanos",

                color = Color.White,

                style =
                    MaterialTheme.typography.headlineMedium,

                fontWeight = FontWeight.Black
            )

            Text(
                text = "Calidad y servicio en tus manos",

                color = Dorado
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = if (cliente != null) {
                    "Bienvenido, ${cliente.nombre}"
                } else {
                    "Realiza tus pedidos desde la aplicación."
                },

                color = Color.White
            )

            if (cliente == null) {

                Button(
                    onClick = onCatalogo,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Vino
                    )
                ) {

                    Text("Continuar como invitado")
                }

                Button(
                    onClick = onLogin,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE33A43)
                    )
                ) {

                    Text("Iniciar sesión")
                }

                OutlinedButton(
                    onClick = onRegistro,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {

                    Text("Crear cuenta")
                }

            } else {

                Button(
                    onClick = onCatalogo,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Vino
                    )
                ) {

                    Text("Ver catálogo")
                }
            }

            OutlinedButton(
                onClick = onSeguimientoInvitado,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {
                Text("Consultar pedido de invitado")
            }
        }
    }
}
