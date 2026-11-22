package com.carniceria7hermanos.app.ui

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PantallaLogin(
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onRegistro: () -> Unit,
    onRecuperarContrasena: () -> Unit,
    onLogin: (String, String) -> Unit
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var mostrarClave by rememberSaveable { mutableStateOf(false) }
    var validacion by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(Fondo)) {
        Encabezado("Iniciar sesión", "Vuelve a tus pedidos favoritos", onVolver)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 17.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Card(
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = Vino),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Vino, VinoProfundo)))
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoCircular7H(
                        modifier = Modifier.size(68.dp),
                        paddingInterno = 10.dp,
                        fondo = Crema
                    )
                    Spacer(Modifier.width(15.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "¡Qué gusto verte!",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tu carnicería, ahora más cerca",
                            color = Dorado,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(21.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Text(
                        "Accede a tu cuenta",
                        color = Oscuro,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "Ingresa tus datos para consultar tus pedidos.",
                        color = Gris,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it; validacion = null },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Vino,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = { contrasena = it; validacion = null },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { mostrarClave = !mostrarClave }) {
                                Text(
                                    if (mostrarClave) "Ocultar" else "Ver",
                                    color = Vino,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Vino,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                    TextButton(
                        onClick = onRecuperarContrasena,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            "¿Olvidaste tu contraseña?",
                            color = Vino,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!validacion.isNullOrBlank()) Text(validacion.orEmpty(), color = Rojo)
                    if (!error.isNullOrBlank()) Text(error, color = Rojo)

                    Button(
                        onClick = {
                            validacion = when {
                                !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ->
                                    "Escribe un correo válido."
                                contrasena.isBlank() -> "Escribe tu contraseña."
                                else -> null
                            }
                            if (validacion == null) onLogin(correo.trim(), contrasena)
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                Modifier.size(21.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Iniciar sesión",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDDA))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "¿Eres nuevo aquí?",
                            fontWeight = FontWeight.ExtraBold,
                            color = Oscuro
                        )
                        Text(
                            "Crea tu cuenta para guardar tus pedidos.",
                            color = Gris,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = onRegistro) {
                        Text("Crear cuenta  ›", color = Vino, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
