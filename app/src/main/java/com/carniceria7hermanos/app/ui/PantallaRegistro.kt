package com.carniceria7hermanos.app.ui

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.data.RegistroRequest

@Composable
internal fun PantallaRegistro(
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onRegistrar: (RegistroRequest) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }
    var validacion by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(Fondo)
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
                .padding(horizontal = 17.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Regístrate en 7 Hermanos",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Guarda tus pedidos y compra más rápido.",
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
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Text(
                        text = "Crea tu cuenta MeatPoint",
                        color = Oscuro,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Completa tus datos para guardar pedidos, consultar tu historial y realizar compras más fácilmente.",
                        color = Gris,
                        fontSize = 13.sp
                    )

                    Campo(
                        valor = nombre,
                        etiqueta = "Nombre completo"
                    ) {
                        nombre = it
                        validacion = null
                    }

                    Campo(
                        valor = telefono,
                        etiqueta = "Teléfono",
                        tipo = KeyboardType.Phone
                    ) {
                        telefono = it
                        validacion = null
                    }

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
                        label = { Text("Contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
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
                        value = confirmacion,
                        onValueChange = {
                            confirmacion = it
                            validacion = null
                        },
                        label = { Text("Confirmar contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Vino,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    Surface(
                        color = Color(0xFFFFF4E9),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                "Tu contraseña debe incluir:",
                                color = Oscuro,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text("• Mínimo 8 caracteres", color = Gris, fontSize = 12.sp)
                            Text("• Letras y números", color = Gris, fontSize = 12.sp)
                        }
                    }

                    if (!validacion.isNullOrBlank()) {
                        Text(text = validacion.orEmpty(), color = Rojo)
                    }

                    if (!error.isNullOrBlank()) {
                        Text(text = error, color = Rojo)
                    }

                    Button(
                        onClick = {
                            validacion = when {
                                nombre.isBlank() -> "Escribe tu nombre."
                                telefono.isBlank() -> "Escribe tu teléfono."
                                !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ->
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
                                        contrasena_confirmation = confirmacion
                                    )
                                )
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Crear mi cuenta", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
