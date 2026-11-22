package com.carniceria7hermanos.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.ProductoDto

@Composable
internal fun Encabezado(
    titulo: String,
    subtitulo: String,
    onVolver: (() -> Unit)? = null,
    onCuenta: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Vino, VinoProfundo)))
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onVolver != null) {
            Box(
                modifier = Modifier.size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onVolver),
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.width(7.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                titulo,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitulo.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitulo, color = Dorado, style = MaterialTheme.typography.bodySmall)
            }
        }

        Box(
            modifier = Modifier
                .size(42.dp)
                .then(if (onCuenta != null) Modifier.clickable(onClick = onCuenta) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            LogoCircular7H(
                modifier = Modifier.fillMaxSize(),
                paddingInterno = 8.dp,
                fondo = Color(0xFF8A1623)
            )
        }
    }
}

@Composable
internal fun LogoCircular7H(
    modifier: Modifier = Modifier,
    paddingInterno: Dp = 10.dp,
    fondo: Color = Crema
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_7h_bull),
            contentDescription = "Logo Carnicería 7 Hermanos",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
        )
    }
}

@Composable
internal fun IconoCircularPremium(
    @DrawableRes icono: Int,
    modifier: Modifier = Modifier,
    fondo: Color = Crema,
    colorIcono: Color = Vino,
    paddingInterno: Dp = 11.dp
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = icono),
            contentDescription = null,
            tint = colorIcono,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
        )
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
        label = { Text(etiqueta) },
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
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
}

@Composable
internal fun ImagenProducto(
    producto: ProductoDto,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(fotoProducto7H(producto)),
        contentDescription = producto.nombre,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(15.dp))
    )
}

@Composable
internal fun BarraCarrito(
    total: Double,
    cantidad: Int,
    texto: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 9.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (cantidad == 1) "1 producto" else "$cantidad productos",
                    color = Gris,
                    fontSize = 12.sp
                )
                Text(dinero(total), color = Vino, fontWeight = FontWeight.Black, fontSize = 21.sp)
            }
            Button(
                onClick = onClick,
                enabled = habilitado,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Vino)
            ) {
                Text(texto, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(7.dp))
                Text("›", fontSize = 22.sp)
            }
        }
    }
}

@Composable
internal fun TituloSeccion7H(titulo: String, detalle: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            titulo,
            fontWeight = FontWeight.ExtraBold,
            color = Oscuro,
            style = MaterialTheme.typography.titleMedium
        )
        if (!detalle.isNullOrBlank()) {
            Text(detalle, color = Gris, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun CajaPremium7H(contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
            content = contenido
        )
    }
}
