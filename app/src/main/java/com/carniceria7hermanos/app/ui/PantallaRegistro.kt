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
// REGISTRO
// ========================================

@Composable
internal fun PantallaRegistro(
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onRegistrar: (RegistroRequest) -> Unit
) {

    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var telefono by rememberSaveable {
        mutableStateOf("")
    }

    var correo by rememberSaveable {
        mutableStateOf("")
    }

    var contrasena by rememberSaveable {
        mutableStateOf("")
    }

    var confirmacion by rememberSaveable {
        mutableStateOf("")
    }

    var validacion by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Crear cuenta",
            subtitulo = "Registro de clientes",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Regístrate en 7 Hermanos",

                style =
                    MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            Campo(
                valor = nombre,
                etiqueta = "Nombre completo"
            ) {
                nombre = it
            }

            Campo(
                valor = telefono,
                etiqueta = "Teléfono",
                tipo = KeyboardType.Phone
            ) {
                telefono = it
            }

            Campo(
                valor = correo,
                etiqueta = "Correo electrónico",
                tipo = KeyboardType.Email
            ) {
                correo = it
            }

            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    contrasena = it
                },

                label = {
                    Text("Contraseña")
                },

                visualTransformation =
                    PasswordVisualTransformation(),

                singleLine = true,

                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = confirmacion,
                onValueChange = {
                    confirmacion = it
                },

                label = {
                    Text("Confirmar contraseña")
                },

                visualTransformation =
                    PasswordVisualTransformation(),

                singleLine = true,

                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Utiliza mínimo 8 caracteres, incluyendo letras y números.",

                color = Gris,

                style =
                    MaterialTheme.typography.bodySmall
            )

            if (validacion != null) {

                Text(
                    text = validacion ?: "",
                    color = Rojo
                )
            }

            if (error != null) {

                Text(
                    text = error,
                    color = Rojo
                )
            }

            Button(
                onClick = {

                    validacion = when {

                        nombre.isBlank() ->
                            "Escribe tu nombre."

                        telefono.isBlank() ->
                            "Escribe tu teléfono."

                        !Patterns.EMAIL_ADDRESS
                            .matcher(correo.trim())
                            .matches() ->
                            "Escribe un correo válido."

                        contrasena.length < 8 ->
                            "La contraseña debe tener mínimo 8 caracteres."

                        !contrasena.any { it.isLetter() } ->
                            "La contraseña necesita letras."

                        !contrasena.any { it.isDigit() } ->
                            "La contraseña necesita números."

                        contrasena != confirmacion ->
                            "Las contraseñas no coinciden."

                        else -> null
                    }

                    if (validacion == null) {

                        onRegistrar(
                            RegistroRequest(
                                nombre = nombre.trim(),
                                telefono = telefono.trim(),
                                correo = correo.trim(),
                                contrasena = contrasena,
                                contrasena_confirmation =
                                    confirmacion
                            )
                        )
                    }
                },

                enabled = !cargando,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Rojo
                )
            ) {

                if (cargando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text("Crear mi cuenta")
                }
            }
        }
    }
}
