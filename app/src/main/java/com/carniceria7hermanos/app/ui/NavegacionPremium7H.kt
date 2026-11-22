package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carniceria7hermanos.app.R

// Barra real: navega a pantallas existentes y muestra cantidad actual del carrito.
@Composable
internal fun NavegacionPremium7H(
    pantalla: Pantalla,
    catalogoConPortada: Boolean,
    cantidadCarrito: Int,
    onInicio: () -> Unit,
    onCatalogo: () -> Unit,
    onCarrito: () -> Unit,
    onPedidos: () -> Unit,
    onCuenta: () -> Unit
) {
    Surface(color = Color(0xFFFFFBF7), shadowElevation = 12.dp) {
        Column {
            HorizontalDivider(color = Borde)
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                ItemPremium7H("Inicio", R.drawable.mp_nav_inicio,
                    pantalla == Pantalla.CATALOGO && catalogoConPortada,
                    onInicio, Modifier.weight(1f))
                ItemPremium7H("Catálogo", R.drawable.mp_nav_catalogo,
                    pantalla == Pantalla.CATALOGO && !catalogoConPortada,
                    onCatalogo, Modifier.weight(1f))
                ItemPremium7H("Carrito", R.drawable.mp_nav_carrito,
                    pantalla == Pantalla.CARRITO,
                    onCarrito, Modifier.weight(1f), cantidadCarrito)
                ItemPremium7H("Pedidos", R.drawable.mp_nav_pedidos,
                    pantalla == Pantalla.MIS_PEDIDOS ||
                            pantalla == Pantalla.SEGUIMIENTO_INVITADO ||
                            pantalla == Pantalla.DETALLE_PEDIDO,
                    onPedidos, Modifier.weight(1f))
                ItemPremium7H("Mi cuenta", R.drawable.mp_nav_cuenta,
                    pantalla == Pantalla.PERFIL ||
                            pantalla == Pantalla.LOGIN ||
                            pantalla == Pantalla.REGISTRO ||
                            pantalla == Pantalla.RECUPERAR_CONTRASENA,
                    onCuenta, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ItemPremium7H(
    etiqueta: String,
    icono: Int,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    contador: Int = 0
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .background(if (activo) Color(0xFFF9ECE5) else Color.Transparent)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                painter = painterResource(icono),
                contentDescription = etiqueta,
                tint = if (activo) Vino else Color(0xFF766B67),
                modifier = Modifier.size(23.dp)
            )
            if (contador > 0) {
                Box(
                    modifier = Modifier.offset(x = 9.dp, y = (-5).dp)
                        .background(Rojo, RoundedCornerShape(99.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (contador > 9) "9+" else contador.toString(),
                        color = Color.White, fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold, lineHeight = 10.sp)
                }
            }
        }
        Text(
            etiqueta,
            color = if (activo) Vino else Color(0xFF766B67),
            fontSize = 10.sp,
            maxLines = 1,
            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium
        )
    }
}
