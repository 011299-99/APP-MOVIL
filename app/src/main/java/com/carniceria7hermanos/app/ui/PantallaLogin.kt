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
// INICIO DE SESION
// ========================================

@Composable
internal fun PantallaLogin(
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onRegistro: () -> Unit,
    onRecuperarContrasena: () -> Unit,
    onLogin: (String, String) -> Unit
) {

    var correo by rememberSaveable {
        mutableStateOf("")
    }

    var contrasena by rememberSaveable {
        mutableStateOf("")
    }

    var validacion by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Iniciar sesión",
            subtitulo = "Cuenta de cliente",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Bienvenido de nuevo",

                style =
                    MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            Text(
                text = "Ingresa con tu correo y contraseña.",
                color = Gris
            )

            Campo(
                valor = correo,
                etiqueta = "Correo electrónico",
                tipo = KeyboardType.Email
            ) {
                correo = it
                validacion = null
            }

            OutlinedTextField(
                value = contrasena,

                onValueChange = {
                    contrasena = it
                    validacion = null
                },

                label = {
                    Text("Contraseña")
                },

                visualTransformation =
                    PasswordVisualTransformation(),

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),

                singleLine = true,

                modifier = Modifier.fillMaxWidth()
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

                        !Patterns.EMAIL_ADDRESS
                            .matcher(correo.trim())
                            .matches() ->
                            "Escribe un correo válido."

                        contrasena.isBlank() ->
                            "Escribe tu contraseña."

                        else -> null
                    }

                    if (validacion == null) {

                        onLogin(
                            correo.trim(),
                            contrasena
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

                    Text("Iniciar sesión")
                }
            }

            TextButton(
                onClick = onRecuperarContrasena,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¿Olvidaste tu contraseña?", color = Vino)
            }

            HorizontalDivider()

            Text(
                text = "¿No tienes una cuenta?",
                color = Gris
            )

            OutlinedButton(
                onClick = onRegistro,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Registrarme",
                    color = Vino
                )
            }
        }
    }
}
