
package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Mi perfil",
            subtitulo = "Información de mi cuenta",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Vino),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = cliente.nombre
                        .take(1)
                        .uppercase(),

                    color = Color.White,

                    style =
                        MaterialTheme.typography.displayMedium
                )
            }

            Text(
                text = cliente.nombre,

                fontWeight = FontWeight.Black,

                style =
                    MaterialTheme.typography.headlineSmall
            )

            Card(
                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Mis datos",
                        fontWeight = FontWeight.Black,

                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Nombre: ${cliente.nombre}"
                    )

                    HorizontalDivider()

                    Text(
                        text = "Teléfono: ${cliente.telefono}"
                    )

                    HorizontalDivider()

                    Text(
                        text = "Correo: ${cliente.correo}"
                    )

                    HorizontalDivider()

                    Text(
                        text = "Cliente #${cliente.id_cliente_app}"
                    )
                }
            }

            if (error != null) {
                Text(
                    text = error,
                    color = Rojo
                )
            }

            // ====================================
            // MIS PEDIDOS
            // ====================================

            Button(
                onClick = onMisPedidos,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Vino
                )
            ) {
                Text("Mis pedidos")
            }

            // ====================================
            // VOLVER AL CATALOGO
            // ====================================

            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Rojo
                )
            ) {
                Text("Ir al catálogo")
            }

            // ====================================
            // CERRAR SESION
            // ====================================

            OutlinedButton(
                onClick = onCerrarSesion,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {

                if (cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Cerrar sesión",
                        color = Rojo
                    )
                }
            }
        }
    }
}
