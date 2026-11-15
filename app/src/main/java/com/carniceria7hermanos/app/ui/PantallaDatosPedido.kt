
package com.carniceria7hermanos.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carniceria7hermanos.app.data.ClienteDto
import com.carniceria7hermanos.app.data.ClientePedidoRequest
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

// ========================================
// FORMULARIO DE PEDIDOS
// ========================================

@Composable
internal fun PantallaDatosPedido(
    cliente: ClienteDto?,
    total: Double,
    enviando: Boolean,
    error: String?,
    onVolver: () -> Unit,
    onEnviar: (ClientePedidoRequest, Boolean) -> Unit
) {

    val contexto = LocalContext.current

    // ====================================
    // DATOS DEL CLIENTE
    // ====================================

    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var telefono by rememberSaveable {
        mutableStateOf("")
    }

    var correo by rememberSaveable {
        mutableStateOf("")
    }

    var tipoEntrega by rememberSaveable {
        mutableStateOf("Recoger en tienda")
    }

    var direccion by rememberSaveable {
        mutableStateOf("")
    }

    var notas by rememberSaveable {
        mutableStateOf("")
    }

    var autorizaWhatsapp by rememberSaveable {
        mutableStateOf(false)
    }

    // Solo los registrados pueden elegir
    // si quieren pagar el anticipo.

    var pagarAnticipo by rememberSaveable {
        mutableStateOf(false)
    }

    var validacion by remember {
        mutableStateOf<String?>(null)
    }

    val nombreFinal = cliente?.nombre ?: nombre
    val telefonoFinal = cliente?.telefono ?: telefono
    val correoFinal = cliente?.correo ?: correo

    // ====================================
    // FECHA Y HORA AUTOMATICAS
    // ====================================

    val fechaHoraInicial = remember {
        LocalDateTime.now().plusMinutes(5)
    }

    var fecha by rememberSaveable {
        mutableStateOf(
            fechaHoraInicial.toLocalDate().toString()
        )
    }

    val formatoHora = remember {
        DateTimeFormatter.ofPattern("HH:mm")
    }

    var horario by rememberSaveable {
        mutableStateOf(
            fechaHoraInicial.format(formatoHora)
        )
    }

    val formatoFechaVisible = remember {
        DateTimeFormatter.ofPattern(
            "EEEE d 'de' MMMM 'de' yyyy",
            Locale("es", "MX")
        )
    }

    val formatoHoraVisible = remember {
        DateTimeFormatter.ofPattern(
            "hh:mm a",
            Locale("es", "MX")
        )
    }

    val fechaVisible = remember(fecha) {
        runCatching {
            LocalDate.parse(fecha)
                .format(formatoFechaVisible)
        }.getOrDefault(fecha)
    }

    val horaVisible = remember(horario) {
        runCatching {
            LocalTime.parse(horario)
                .format(formatoHoraVisible)
        }.getOrDefault(horario)
    }

    // Invitado: anticipo obligatorio.
    // Registrado: anticipo opcional.

    val requiereAnticipo =
        cliente == null || pagarAnticipo

    // ====================================
    // INTERFAZ
    // ====================================

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        Encabezado(
            titulo = "Confirmar pedido",
            subtitulo = if (cliente != null) {
                "Pedido con tu cuenta"
            } else {
                "Pedido como invitado"
            },
            onVolver = {
                if (!enviando) onVolver()
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // ====================================
            // CLIENTE
            // ====================================

            Text(
                text = "Datos del cliente",
                style =
                    MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )

            if (cliente != null) {

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Nombre: ${cliente.nombre}")

                        Text(
                            "Teléfono: ${cliente.telefono}"
                        )

                        Text("Correo: ${cliente.correo}")
                    }
                }

            } else {

                Campo(
                    valor = nombre,
                    etiqueta = "Nombre completo"
                ) {
                    nombre = it
                }

                Campo(
                    valor = telefono,
                    etiqueta = "Teléfono",
                    tipo = KeyboardType.Phone
                ) {
                    telefono = it
                }

                Campo(
                    valor = correo,
                    etiqueta = "Correo electrónico",
                    tipo = KeyboardType.Email
                ) {
                    correo = it
                }
            }

            HorizontalDivider()

            // ====================================
            // FORMA DE ENTREGA
            // ====================================

            Text(
                text = "Forma de entrega",
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                FilterChip(
                    selected =
                        tipoEntrega == "Recoger en tienda",
                    onClick = {
                        tipoEntrega = "Recoger en tienda"
                    },
                    label = {
                        Text("Recoger")
                    }
                )

                FilterChip(
                    selected =
                        tipoEntrega == "Entrega a domicilio",
                    onClick = {
                        tipoEntrega = "Entrega a domicilio"
                    },
                    label = {
                        Text("Domicilio")
                    }
                )
            }

            if (tipoEntrega == "Entrega a domicilio") {

                Campo(
                    valor = direccion,
                    etiqueta = "Dirección de entrega"
                ) {
                    direccion = it
                }
            }

            // ====================================
            // FECHA DE ENTREGA
            // ====================================

            Text(
                text = "Fecha de entrega",
                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            OutlinedButton(
                onClick = {

                    val hoy = LocalDate.now()

                    val seleccionada = runCatching {
                        LocalDate.parse(fecha)
                    }.getOrDefault(hoy)

                    val calendario = DatePickerDialog(
                        contexto,
                        { _, anio, mes, dia ->

                            val nuevaFecha = LocalDate.of(
                                anio,
                                mes + 1,
                                dia
                            )

                            val ahora = LocalDateTime.now()

                            if (
                                nuevaFecha.isBefore(
                                    ahora.toLocalDate()
                                )
                            ) {

                                validacion =
                                    "No puedes elegir una fecha pasada."

                            } else {

                                fecha = nuevaFecha.toString()

                                val horaSeleccionada =
                                    runCatching {
                                        LocalTime.parse(horario)
                                    }.getOrDefault(
                                        ahora.toLocalTime()
                                    )

                                if (
                                    !LocalDateTime.of(
                                        nuevaFecha,
                                        horaSeleccionada
                                    ).isAfter(ahora)
                                ) {

                                    val proxima =
                                        ahora.plusMinutes(5)

                                    fecha = proxima
                                        .toLocalDate()
                                        .toString()

                                    horario = proxima
                                        .format(formatoHora)
                                }

                                validacion = null
                            }
                        },
                        seleccionada.year,
                        seleccionada.monthValue - 1,
                        seleccionada.dayOfMonth
                    )

                    // Bloquear dias anteriores.

                    calendario.datePicker.minDate =
                        Calendar.getInstance().apply {

                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)

                        }.timeInMillis

                    calendario.show()
                },

                enabled = !enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = RoundedCornerShape(14.dp)
            ) {

                Text("📅")

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = fechaVisible
                        .replaceFirstChar {
                            it.uppercase()
                        },
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Cambiar",
                    color = Vino
                )
            }

            // ====================================
            // HORA DE ENTREGA
            // ====================================

            Text(
                text = "Hora de entrega",
                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            OutlinedButton(
                onClick = {

                    val ahora = LocalDateTime.now()

                    val seleccionada = runCatching {
                        LocalTime.parse(horario)
                    }.getOrDefault(
                        ahora.toLocalTime()
                    )

                    TimePickerDialog(
                        contexto,
                        { _, hora, minuto ->

                            val nuevaHora = LocalTime.of(
                                hora,
                                minuto
                            )

                            val fechaElegida = runCatching {
                                LocalDate.parse(fecha)
                            }.getOrDefault(
                                LocalDate.now()
                            )

                            val fechaHoraElegida =
                                LocalDateTime.of(
                                    fechaElegida,
                                    nuevaHora
                                )

                            if (
                                !fechaHoraElegida.isAfter(
                                    LocalDateTime.now()
                                )
                            ) {

                                validacion =
                                    "Selecciona una hora futura."

                            } else {

                                horario = nuevaHora
                                    .format(formatoHora)

                                validacion = null
                            }
                        },
                        seleccionada.hour,
                        seleccionada.minute,
                        false
                    ).show()
                },

                enabled = !enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = RoundedCornerShape(14.dp)
            ) {

                Text("🕒")

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = horaVisible,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Cambiar",
                    color = Vino
                )
            }

            Text(
                text = "Elige cuándo quieres recibir o "
                        + "recoger tu pedido. "
                        + "No se permiten horarios pasados.",
                color = Gris,
                style =
                    MaterialTheme.typography.bodySmall
            )

            // ====================================
            // NOTAS
            // ====================================

            OutlinedTextField(
                value = notas,
                onValueChange = {
                    notas = it.take(800)
                },
                label = {
                    Text("Notas generales")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            HorizontalDivider()

            // ====================================
            // AUTORIZACION WHATSAPP
            // ====================================

            Text(
                text = "Avisos por WhatsApp",
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = autorizaWhatsapp,
                        onCheckedChange = {
                            autorizaWhatsapp = it
                        },
                        enabled = !enviando,
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF237A3C)
                        )
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Autorizo recibir avisos de "
                                    + "este pedido por WhatsApp.",
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "Opcional. La carnicería "
                                    + "podrá enviarte avisos "
                                    + "sobre el estado del pedido.",
                            color = Gris,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            HorizontalDivider()

            // ====================================
            // TOTAL Y FORMA DE PAGO
            // ====================================

            Text(
                text = "Total estimado: ${
                    dinero(total)
                }",
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Forma de pago",
                fontWeight = FontWeight.Bold
            )

            // ====================================
            // INVITADO: PAGO OBLIGATORIO
            // ====================================

            if (cliente == null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Anticipo obligatorio del 30 %",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Para que la carnicería "
                                    + "reciba tu pedido, debes "
                                    + "pagar primero el anticipo "
                                    + "mediante Mercado Pago.",
                            color = Gris,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }

            } else {

                // =================================
                // REGISTRADO: PAGO OPCIONAL
                // =================================

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Pagar anticipo del 30 % ahora",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = if (pagarAnticipo) {
                                    "Pagarás con Mercado Pago."
                                } else {
                                    "Pagarás todo al recibir "+ "tu pedido."
                                },
                                color = Gris,
                                style =
                                    MaterialTheme.typography.bodySmall
                            )
                        }

                        Switch(
                            checked = pagarAnticipo,
                            onCheckedChange = {
                                pagarAnticipo = it
                            },
                            enabled = !enviando
                        )
                    }
                }
            }

            Text(
                text = "Anticipo del 30 %: ${
                    dinero(total * 0.30)
                }",
                color = Rojo,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (requiereAnticipo) {

                    "Restante después del anticipo: ${
                        dinero(total * 0.70)
                    }"

                } else {

                    "Total al recibir: ${dinero(total)}"
                },
                color = Gris
            )

            Text(
                text = if (requiereAnticipo) {

                    "Se abrirá Mercado Pago. "+ "Tu pedido se confirmará "+ "cuando se verifique el anticipo."

                } else {

                    "Tu pedido se registrará sin anticipo."
                },
                color = Gris,
                style =
                    MaterialTheme.typography.bodySmall
            )

            // ====================================
            // ERRORES
            // ====================================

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

            // ====================================
            // BOTON CONFIRMAR
            // ====================================

            Button(
                onClick = {

                    val fechaHoraValida = runCatching {

                        val fechaPedido =
                            LocalDate.parse(fecha)

                        val horaPedido =
                            LocalTime.parse(horario)

                        LocalDateTime.of(
                            fechaPedido,
                            horaPedido
                        ).isAfter(
                            LocalDateTime.now()
                        )

                    }.getOrDefault(false)

                    validacion = when {

                        nombreFinal.isBlank() ->
                            "Escribe tu nombre."

                        telefonoFinal.isBlank() ->
                            "Escribe tu teléfono."

                        !Patterns.EMAIL_ADDRESS
                            .matcher(correoFinal.trim())
                            .matches() ->
                            "Escribe un correo válido."

                        tipoEntrega == "Entrega a domicilio" &&
                                direccion.isBlank() ->
                            "Escribe la dirección de entrega."

                        !fechaHoraValida ->
                            "Selecciona una fecha y hora futuras."

                        else -> null
                    }

                    if (validacion == null) {

                        val datos = ClientePedidoRequest(

                            nombre = nombreFinal.trim(),

                            telefono =
                                telefonoFinal.trim(),

                            correo =
                                correoFinal.trim(),

                            direccion_entrega =
                                if (
                                    tipoEntrega ==
                                    "Entrega a domicilio"
                                ) {
                                    direccion.trim()
                                } else {
                                    null
                                },

                            tipo_entrega = tipoEntrega,

                            fecha_entrega = fecha,

                            horario_entrega = horario,

                            notas = notas
                                .trim()
                                .ifBlank {
                                    null
                                },

                            whatsapp_autorizado =
                                autorizaWhatsapp
                        )

                        onEnviar(
                            datos,
                            requiereAnticipo
                        )
                    }
                },

                enabled = !enviando,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Rojo
                )
            ) {

                if (enviando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = if (requiereAnticipo) {
                            "Continuar a Mercado Pago"
                        } else {
                            "Confirmar pedido"
                        }
                    )
                }
            }
        }
    }
}
