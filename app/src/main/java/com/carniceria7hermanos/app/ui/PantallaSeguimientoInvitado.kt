package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    var folio by rememberSaveable {
        mutableStateOf("")
    }

    // El codigo temporal no se guarda
    // permanentemente en Android.
    var codigo by remember {
        mutableStateOf("")
    }

    var validacion by remember {
        mutableStateOf<String?>(null)
    }

    val folioLimpio = folio.trim().uppercase()

    val codigoSolicitado =
        folioEsperandoCodigo == folioLimpio

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Seguimiento de invitado",
            subtitulo = "Busca tu pedido por su folio",
            onVolver = onVolver
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // =================================
            // PEDIDOS GUARDADOS
            // =================================

            item {
                Text(
                    "Pedidos guardados en este teléfono",
                    fontWeight = FontWeight.Bold,
                    color = Oscuro
                )
            }

            if (referencias.isEmpty()) {

                item {
                    Text(
                        "No hay pedidos guardados en este teléfono. " +
                                "Puedes recuperar tu pedido usando su folio " +
                                "y correo de compra.",
                        color = Gris
                    )
                }
            }

            items(
                referencias,
                key = { it.folio }
            ) { referencia ->

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            referencia.folio,
                            fontWeight = FontWeight.Bold
                        )

                        Button(
                            onClick = {
                                onConsultar(referencia)
                            },
                            enabled = !cargando,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Rojo
                            )
                        ) {
                            Text("Ver pedido y seguimiento")
                        }

                        TextButton(
                            onClick = {
                                onOlvidar(referencia.folio)
                            },
                            enabled = !cargando
                        ) {
                            Text("Quitar acceso de este teléfono")
                        }
                    }
                }
            }

            item {
                HorizontalDivider()
            }

            // =================================
            // BUSCAR PEDIDO POR FOLIO
            // =================================

            item {

                Text(
                    "Buscar un pedido por su folio",
                    fontWeight = FontWeight.Bold,
                    color = Oscuro
                )
            }

            item {

                OutlinedTextField(
                    value = folio,
                    onValueChange = {

                        folio = it.uppercase().take(40)

                        codigo = ""
                        validacion = null
                    },
                    label = {
                        Text("Número de pedido (folio)")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {

                Text(
                    "Si ya guardaste este pedido, se abrirá " +
                            "directamente. En otro teléfono recibirás " +
                            "un código en el correo que usaste al comprar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gris
                )
            }

            // =================================
            // BOTON BUSCAR PEDIDO
            // =================================

            item {

                Button(
                    onClick = {

                        validacion =
                            if (folioLimpio.isBlank()) {
                                "Escribe el número de pedido."
                            } else {
                                null
                            }

                        if (validacion == null) {
                            onBuscarFolio(folioLimpio)
                        }
                    },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rojo
                    )
                ) {

                    Text(
                        if (codigoSolicitado) {
                            "Enviar otro código"
                        } else {
                            "Buscar pedido"
                        }
                    )
                }
            }

            // =================================
            // VERIFICACION POR CORREO
            // =================================

            if (codigoSolicitado) {

                item {

                    Text(
                        "Revisa el correo registrado en tu pedido. " +
                                "Si existe el folio, recibirás un código " +
                                "válido por 10 minutos.",
                        color = Gris,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                item {

                    OutlinedTextField(
                        value = codigo,
                        onValueChange = { nuevo ->

                            codigo = nuevo
                                .filter(Char::isDigit)
                                .take(6)

                            validacion = null
                        },
                        label = {
                            Text("Código recibido por correo")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // =================================
                // VERIFICAR CODIGO
                // =================================

                item {

                    Button(
                        onClick = {

                            validacion =
                                if (codigo.length != 6) {

                                    "Escribe el código de seis números " +
                                            "que recibiste."

                                } else {
                                    null
                                }

                            if (validacion == null) {

                                onVerificarCorreo(
                                    folioLimpio,
                                    codigo
                                )
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Rojo
                        )
                    ) {

                        Text(
                            "Verificar correo y abrir pedido"
                        )
                    }
                }
            }

            // =================================
            // MOSTRAR ERRORES
            // =================================

            if (validacion != null) {

                item {

                    Text(
                        validacion.orEmpty(),
                        color = Rojo
                    )
                }
            }

            if (error != null) {

                item {

                    Text(
                        error,
                        color = Rojo
                    )
                }
            }

            // =================================
            // INDICADOR DE CARGA
            // =================================

            if (cargando) {

                item {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
