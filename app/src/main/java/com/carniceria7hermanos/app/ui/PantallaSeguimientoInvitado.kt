package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.ReferenciaPedidoInvitado

@Composable
internal fun PantallaSeguimientoInvitado(
    referencias: List<ReferenciaPedidoInvitado>,
    cargando: Boolean,
    error: String?,
    folioEsperandoCodigo: String?,
    onVolver: () -> Unit,
    onConsultar: (ReferenciaPedidoInvitado) -> Unit,
    onBuscarFolio: (String) -> Unit,
    onVerificarCorreo: (String, String) -> Unit,
    onOlvidar: (String) -> Unit
) {
    var folio by rememberSaveable { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var validacion by remember { mutableStateOf<String?>(null) }

    val folioLimpio = folio.trim().uppercase()
    val codigoSolicitado = folioLimpio.isNotBlank() && folioEsperandoCodigo == folioLimpio

    Column(Modifier.fillMaxSize().background(Fondo)) {
        Encabezado(
            titulo = "Mis pedidos",
            subtitulo = "Seguimiento de compras como invitado",
            onVolver = onVolver
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 17.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Vino),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Vino, VinoProfundo)))
                            .padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCircularPremium(
                            icono = R.drawable.mp_nav_carrito,
                            modifier = Modifier.size(54.dp),
                            fondo = Crema,
                            colorIcono = Vino,
                            paddingInterno = 12.dp
                        )
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Tus compras, a la mano",
                                fontSize = 18.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "Consulta el estado y los detalles de tu pedido.",
                                color = Crema,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Pedidos guardados",
                        fontWeight = FontWeight.ExtraBold,
                        color = Oscuro,
                        fontSize = 18.sp
                    )
                    Surface(color = Color(0xFFF6E5DA), shape = RoundedCornerShape(30.dp)) {
                        Text(
                            "${referencias.size}",
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp),
                            color = Vino,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            if (referencias.isEmpty()) {
                item {
                    CajaPremium7H {
                        Text(
                            "Todavía no tienes pedidos guardados en este teléfono.",
                            fontWeight = FontWeight.SemiBold,
                            color = Oscuro
                        )
                        Text(
                            "Cuando compres como invitado, podrás consultar aquí el pedido. También puedes recuperarlo con el folio y el correo de compra.",
                            color = Gris,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            items(referencias, key = { it.folio }) { referencia ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(19.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        Modifier.padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Text(
                            "PEDIDO GUARDADO",
                            color = Vino,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            referencia.folio,
                            color = Oscuro,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { onConsultar(referencia) },
                            enabled = !cargando,
                            modifier = Modifier.fillMaxWidth().height(49.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Vino)
                        ) {
                            Text("Ver estado y detalles  ›", fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = { onOlvidar(referencia.folio) },
                            enabled = !cargando,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Quitar acceso de este teléfono",
                                color = Gris,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Recuperar otro pedido",
                    color = Oscuro,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(17.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Busca tu compra por folio",
                            fontWeight = FontWeight.Bold,
                            color = Oscuro
                        )
                        OutlinedTextField(
                            value = folio,
                            onValueChange = {
                                folio = it.uppercase().take(40)
                                codigo = ""
                                validacion = null
                            },
                            label = { Text("Folio del pedido") },
                            placeholder = { Text("PED-APP-...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Vino,
                                unfocusedBorderColor = Borde
                            )
                        )
                        Text(
                            "Si lo compraste en otro teléfono, enviaremos un código al correo utilizado durante la compra.",
                            color = Gris,
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = {
                                validacion = if (folioLimpio.isBlank()) "Escribe el folio del pedido." else null
                                if (validacion == null) onBuscarFolio(folioLimpio)
                            },
                            enabled = !cargando,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Vino)
                        ) {
                            Text(
                                if (codigoSolicitado) "Enviar otro código" else "Buscar pedido",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (codigoSolicitado) {
                            HorizontalDivider(color = Borde)
                            Text("Verifica tu correo", fontWeight = FontWeight.Bold, color = Oscuro)
                            Text(
                                "Escribe el código de seis dígitos. Vence en 10 minutos.",
                                color = Gris,
                                fontSize = 12.sp
                            )
                            OutlinedTextField(
                                value = codigo,
                                onValueChange = {
                                    codigo = it.filter(Char::isDigit).take(6)
                                    validacion = null
                                },
                                label = { Text("Código recibido") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Vino)
                            )
                            OutlinedButton(
                                onClick = {
                                    validacion = if (codigo.length != 6) "Escribe los seis números del código." else null
                                    if (validacion == null) onVerificarCorreo(folioLimpio, codigo)
                                },
                                enabled = !cargando,
                                modifier = Modifier.fillMaxWidth().height(49.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    "Verificar y abrir pedido",
                                    color = Vino,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (validacion != null) Text(validacion.orEmpty(), color = Rojo)
                        if (error != null) Text(error, color = Rojo)
                        if (cargando) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Vino)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}
