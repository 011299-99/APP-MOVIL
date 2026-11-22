package com.carniceria7hermanos.app.ui

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.carniceria7hermanos.app.data.ApiClient
import com.carniceria7hermanos.app.data.RestablecerContrasenaClienteRequest
import com.carniceria7hermanos.app.data.SolicitarRecuperacionClienteRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Nueva pantalla. Se conecta con Laravel mediante ApiService.kt.
// Desde AplicacionCarniceria.kt se mostrará al elegir
// «¿Olvidaste tu contraseña?» en el inicio de sesión.
@Composable
internal fun PantallaRecuperarContrasena(
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var correo by rememberSaveable { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }

    // 0: solicitar código; 1: restablecer; 2: terminado.
    var paso by rememberSaveable { mutableIntStateOf(0) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Recuperar contraseña",
            subtitulo = "Carnicería 7 Hermanos",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (paso) {
                0 -> {
                    Text(
                        "Recupera el acceso a tu cuenta",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Oscuro
                    )
                    Text(
                        "Escribe el correo con el que te registraste. " +
                                "Si existe una cuenta, te enviaremos un código de seis dígitos.",
                        color = Gris
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it.trim().take(140)
                            error = null
                        },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        enabled = !cargando,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                                error = "Escribe un correo electrónico válido."
                                return@Button
                            }
                            cargando = true
                            error = null
                            mensaje = null
                            scope.launch {
                                try {
                                    val respuesta = ApiClient.api.solicitarRecuperacionCliente(
                                        SolicitarRecuperacionClienteRequest(correo.lowercase())
                                    )
                                    if (respuesta.ok) {
                                        mensaje = respuesta.mensaje
                                        paso = 1
                                    } else {
                                        error = respuesta.mensaje
                                    }
                                } catch (e: Exception) {
                                    error = mensajeErrorRecuperacion(e)
                                } finally {
                                    cargando = false
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                    ) {
                        Text("Enviar código por correo")
                    }
                }

                1 -> {
                    Text(
                        "Verifica tu correo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Oscuro
                    )
                    Text(
                        "Si tu cuenta existe, recibirás un código válido por 10 minutos. " +
                                "Revisa también Correo no deseado.",
                        color = Gris
                    )
                    Text("Correo: $correo", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = codigo,
                        onValueChange = {
                            codigo = it.filter(Char::isDigit).take(6)
                            error = null
                        },
                        label = { Text("Código de seis dígitos") },
                        singleLine = true,
                        enabled = !cargando,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = {
                            contrasena = it.take(72)
                            error = null
                        },
                        label = { Text("Nueva contraseña") },
                        singleLine = true,
                        enabled = !cargando,
                        visualTransformation = if (verContrasena) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { verContrasena = !verContrasena }) {
                                Text(if (verContrasena) "Ocultar" else "Ver")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmarContrasena,
                        onValueChange = {
                            confirmarContrasena = it.take(72)
                            error = null
                        },
                        label = { Text("Confirmar nueva contraseña") },
                        singleLine = true,
                        enabled = !cargando,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            error = when {
                                codigo.length != 6 -> "Escribe el código de seis dígitos."
                                contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
                                contrasena != confirmarContrasena -> "Las contraseñas no coinciden."
                                else -> null
                            }
                            if (error != null) return@Button

                            cargando = true
                            mensaje = null
                            scope.launch {
                                try {
                                    val respuesta = ApiClient.api.restablecerContrasenaCliente(
                                        RestablecerContrasenaClienteRequest(
                                            correo = correo.lowercase(),
                                            codigo = codigo,
                                            contrasena = contrasena,
                                            contrasena_confirmation = confirmarContrasena
                                        )
                                    )
                                    if (respuesta.ok) {
                                        codigo = ""
                                        contrasena = ""
                                        confirmarContrasena = ""
                                        mensaje = respuesta.mensaje
                                        paso = 2
                                    } else {
                                        error = respuesta.mensaje
                                    }
                                } catch (e: Exception) {
                                    error = mensajeErrorRecuperacion(e)
                                } finally {
                                    cargando = false
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                    ) {
                        Text("Cambiar contraseña")
                    }
                    OutlinedButton(
                        onClick = {
                            codigo = ""
                            contrasena = ""
                            confirmarContrasena = ""
                            mensaje = null
                            error = null
                            paso = 0
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Solicitar otro código")
                    }
                }

                else -> {
                    Text(
                        "Contraseña actualizada",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Oscuro
                    )
                    Text("Ya puedes iniciar sesión con tu nueva contraseña.", color = Gris)
                    Button(
                        onClick = onVolver,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                    ) {
                        Text("Volver a iniciar sesión")
                    }
                }
            }

            if (cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (mensaje != null) {
                Text(mensaje.orEmpty(), color = Oscuro)
            }
            if (error != null) {
                Text(error.orEmpty(), color = Rojo)
            }
        }
    }
}

private fun mensajeErrorRecuperacion(e: Exception): String {
    return when (e) {
        is HttpException -> when (e.code()) {
            422 -> "Código incorrecto o vencido, o datos inválidos. Revisa e intenta nuevamente."
            429 -> "Demasiados intentos. Intenta más tarde."
            else -> "No se pudo completar la solicitud (HTTP ${e.code()})."
        }
        else -> "No fue posible conectar con Laravel. Revisa la conexión e intenta otra vez."
    }
}
