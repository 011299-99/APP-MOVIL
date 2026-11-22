package com.carniceria7hermanos.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.ClienteDto

@Composable
internal fun PantallaPerfil(
    cliente: ClienteDto,
    cargando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onMisPedidos: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Fondo)) {
        Encabezado(
            titulo = "Mi cuenta",
            subtitulo = "Carnicería 7 Hermanos · MeatPoint",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaIdentidad7H(
                nombre = cliente.nombre,
                correo = cliente.correo,
                detalle = "Tel. ${cliente.telefono}"
            )

            Text(
                "TU ESPACIO",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Vino,
                letterSpacing = 1.3.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    OpcionCuentaPremium7H(
                        iconoRes = R.drawable.mp_nav_carrito,
                        titulo = "Mis pedidos",
                        descripcion = "Consulta tus compras y su seguimiento",
                        onClick = onMisPedidos
                    )
                    HorizontalDivider(color = Borde)
                    OpcionCuentaPremium7H(
                        iconoRes = R.drawable.mp_nav_cuenta,
                        titulo = "Mis datos",
                        descripcion = "${cliente.nombre} · ${cliente.telefono}",
                        onClick = null
                    )
                    HorizontalDivider(color = Borde)
                    OpcionCuentaPremium7H(
                        iconoRes = R.drawable.mp_nav_inicio,
                        titulo = "Correo registrado",
                        descripcion = cliente.correo,
                        onClick = null
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(17.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0DC))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoCuadradoPremium(R.drawable.mp_nav_carrito)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Tus compras, siempre a la mano",
                            fontWeight = FontWeight.Bold,
                            color = Oscuro
                        )
                        Text(
                            "Los pedidos se actualizan desde Carnicería 7 Hermanos.",
                            fontSize = 12.sp,
                            color = Gris
                        )
                    }
                }
            }

            if (!error.isNullOrBlank()) {
                Text(error, color = Rojo, style = MaterialTheme.typography.bodyMedium)
            }

            OutlinedButton(
                onClick = onCerrarSesion,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Borde),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
            ) {
                if (cargando) {
                    CircularProgressIndicator(
                        Modifier.size(19.dp),
                        color = Vino,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Cerrar sesión", color = Vino, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
internal fun PantallaCuentaInvitado(
    onVolver: () -> Unit,
    onIniciarSesion: () -> Unit,
    onCrearCuenta: () -> Unit,
    onSeguimiento: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Fondo)) {
        Encabezado(
            titulo = "Mi cuenta",
            subtitulo = "Una experiencia más personal",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            TarjetaIdentidad7H(
                nombre = "¡Bienvenido a MeatPoint!",
                correo = "Calidad y frescura en cada pedido",
                detalle = "Explora como invitado o entra a tu cuenta"
            )

            Text(
                "TU EXPERIENCIA MEATPOINT",
                color = Vino,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Text(
                        "Entra a tu cuenta",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Oscuro
                    )
                    Text(
                        "Accede a tu historial, revisa tus compras y continúa tus pedidos desde tu cuenta.",
                        color = Gris,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = onIniciarSesion,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Vino)
                    ) {
                        Text("Iniciar sesión", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    OutlinedButton(
                        onClick = onCrearCuenta,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(15.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Borde),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                    ) {
                        Text("Crear cuenta", color = Vino, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEDDA)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadradoPremium(R.drawable.mp_nav_carrito)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Tus compras",
                            color = Oscuro,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        "Puedes ver el estado de tu pedido guardado o recuperarlo con el folio y el código enviado a tu correo.",
                        color = Gris,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = onSeguimiento) {
                        Text(
                            "Consultar mis pedidos de invitado  ›",
                            color = Vino,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                "Carnicería 7 Hermanos · Pedidos fáciles y seguros",
                color = Gris,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TarjetaIdentidad7H(
    nombre: String,
    correo: String,
    detalle: String
) {
    Card(
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = Vino),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Vino, VinoProfundo)))
                .padding(horizontal = 18.dp, vertical = 25.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoCircular7H(
                modifier = Modifier.size(70.dp),
                paddingInterno = 10.dp,
                fondo = Crema
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    nombre,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    correo,
                    color = Crema,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(detalle, color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun OpcionCuentaPremium7H(
    @DrawableRes iconoRes: Int,
    titulo: String,
    descripcion: String,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCuadradoPremium(iconoRes)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, color = Oscuro, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                descripcion,
                color = Gris,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onClick != null) Text("›", color = Vino, fontSize = 28.sp)
    }
}

@Composable
private fun IconoCuadradoPremium(@DrawableRes iconoRes: Int) {
    Box(
        modifier = Modifier
            .size(43.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFFF8EAE2)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconoRes),
            contentDescription = null,
            tint = Vino,
            modifier = Modifier.size(21.dp)
        )
    }
}
