package com.carniceria7hermanos.app.ui

import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.carniceria7hermanos.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

// ========================================
// FORMULARIO DE PEDIDO: FECHA, HORA, WHATSAPP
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

    // Se sugiere automáticamente la fecha y la hora del
    // dispositivo, adelantadas cinco minutos para que
    // el horario nunca comience en el pasado.
    val fechaHoraInicial = remember {
        LocalDateTime.now().plusMinutes(5)
    }

    var fecha by rememberSaveable {
        mutableStateOf(fechaHoraInicial.toLocalDate().toString())
    }

    var horario by rememberSaveable {
        mutableStateOf(
            fechaHoraInicial.format(
                DateTimeFormatter.ofPattern("HH:mm")
            )
        )
    }

    var notas by rememberSaveable {
        mutableStateOf("")
    }

    // Invitados: 30 % obligatorio. Registrados: anticipo opcional.
    var elegirAnticipo by rememberSaveable(cliente?.id_cliente_app) {
        mutableStateOf(cliente == null)
    }
    val pagarAnticipo = cliente == null || elegirAnticipo


    // La autorización se solicita de forma opcional
    // para cada pedido (invitados y registrados).
    var autorizaWhatsapp by rememberSaveable {
        mutableStateOf(false)
    }

    var validacion by remember {
        mutableStateOf<String?>(null)
    }

    val nombreFinal = cliente?.nombre ?: nombre
    val telefonoFinal = cliente?.telefono ?: telefono
    val correoFinal = cliente?.correo ?: correo

    val contextoSelector = LocalContext.current
    val formatoHora = remember {
        DateTimeFormatter.ofPattern("HH:mm")
    }
    val formatoFechaVisible = remember {
        DateTimeFormatter.ofPattern(
            "EEEE d 'de' MMMM 'de' yyyy",
            Locale("es", "MX")
        )
    }
    val formatoHoraVisible = remember {
        DateTimeFormatter.ofPattern("hh:mm a", Locale("es", "MX"))
    }

    val fechaVisible = remember(fecha) {
        runCatching {
            LocalDate.parse(fecha).format(formatoFechaVisible)
        }.getOrDefault(fecha)
    }

    val horaVisible = remember(horario) {
        runCatching {
            LocalTime.parse(horario).format(formatoHoraVisible)
        }.getOrDefault(horario)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Fondo)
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

            Text(
                text = "Información de contacto",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Black
            )

            if (cliente != null) {

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Nombre: ${cliente.nombre}")
                        Text("Teléfono: ${cliente.telefono}")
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

            Text(
                text = "¿Cómo recibirás tu pedido?",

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
            // FECHA: CALENDARIO SIN DIAS PASADOS
            // ====================================

            Text(
                text = "Fecha de entrega o recolección",
                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            OutlinedButton(
                onClick = {
                    val hoy = LocalDate.now()
                    val fechaSeleccionada = runCatching {
                        LocalDate.parse(fecha)
                    }.getOrDefault(hoy)

                    val calendario = DatePickerDialog(
                        contextoSelector,
                        { _, anio, mes, dia ->
                            val elegida = LocalDate.of(anio, mes + 1, dia)
                            val ahora = LocalDateTime.now()

                            if (elegida.isBefore(ahora.toLocalDate())) {
                                validacion = "No puedes seleccionar una fecha anterior a hoy."
                            } else {
                                fecha = elegida.toString()

                                // Si se elige hoy y la hora ya pasó,
                                // sugerimos una nueva hora futura.
                                val horaActual = runCatching {
                                    LocalTime.parse(horario)
                                }.getOrDefault(ahora.toLocalTime())

                                if (!LocalDateTime.of(elegida, horaActual).isAfter(ahora)) {
                                    val proxima = ahora.plusMinutes(5)
                                    fecha = proxima.toLocalDate().toString()
                                    horario = proxima.format(formatoHora)
                                }
                                validacion = null
                            }
                        },
                        fechaSeleccionada.year,
                        fechaSeleccionada.monthValue - 1,
                        fechaSeleccionada.dayOfMonth
                    )

                    // El calendario solo permite hoy o días futuros.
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
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Oscuro
                )
            ) {
                Text("📅", modifier = Modifier.padding(end = 10.dp))
                Text(
                    text = fechaVisible.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.weight(1f)
                )
                Text("Cambiar", color = Vino)
            }

            // ====================================
            // HORA: RELOJ CON VALIDACION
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
                    }.getOrDefault(ahora.toLocalTime())

                    TimePickerDialog(
                        contextoSelector,
                        { _, hora, minuto ->
                            val nuevaHora = LocalTime.of(hora, minuto)
                            val fechaElegida = runCatching {
                                LocalDate.parse(fecha)
                            }.getOrDefault(ahora.toLocalDate())

                            // Para el día de hoy no se acepta una
                            // hora igual o anterior a la actual.
                            val fechaHoraElegida =
                                LocalDateTime.of(fechaElegida, nuevaHora)

                            if (!fechaHoraElegida.isAfter(LocalDateTime.now())) {
                                validacion =
                                    "Selecciona una hora posterior a la actual."
                            } else {
                                horario = nuevaHora.format(formatoHora)
                                validacion = null
                            }
                        },
                        seleccionada.hour,
                        seleccionada.minute,
                        false // Reloj de 12 horas (AM/PM)
                    ).show()
                },
                enabled = !enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Oscuro
                )
            ) {
                Text("🕒", modifier = Modifier.padding(end = 10.dp))
                Text(
                    text = horaVisible,
                    modifier = Modifier.weight(1f)
                )
                Text("Cambiar", color = Vino)
            }

            Text(
                text = "Selecciona cuándo quieres recibir o recoger tu pedido. " +
                        "No se permiten fechas ni horas pasadas.",
                color = Gris,
                style = MaterialTheme.typography.bodySmall
            )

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
            // AUTORIZACION DE WHATSAPP
            // ====================================

            Text(
                text = "Avisos por WhatsApp",
                fontWeight = FontWeight.Bold,
                color = Oscuro
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp)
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
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    ) {
                        Text(
                            text = "Autorizo recibir avisos de este pedido por WhatsApp.",
                            fontWeight = FontWeight.Medium,
                            color = Oscuro
                        )

                        Text(
                            text = "Opcional. La carnicería podrá enviarte " +
                                    "mensajes sobre el estado de tu pedido.",
                            color = Gris,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            HorizontalDivider()

            // ====================================
            // FORMA DE PAGO: SIN CAMBIAR REGLAS
            // ====================================
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Forma de pago", fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.titleMedium, color = Oscuro)
                    if (cliente != null) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pagar anticipo del 30 % ahora", fontWeight = FontWeight.Bold)
                                Text("Si no lo eliges, pagarás al recibir tu pedido.",
                                    color = Gris, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = elegirAnticipo,
                                onCheckedChange = { elegirAnticipo = it },
                                enabled = !enviando
                            )
                        }
                    } else {
                        Text("Pedido como invitado: el anticipo del 30 % es obligatorio.",
                            color = Vino, fontWeight = FontWeight.Medium)
                    }
                    HorizontalDivider(color = Borde)
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total de productos", color = Gris)
                        Text(dinero(total), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Anticipo por pagar", color = Gris)
                        Text(dinero(if (pagarAnticipo) total * .30 else 0.0),
                            color = Vino, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = Crema, shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Saldo después del anticipo", fontWeight = FontWeight.Bold)
                            Text(dinero(if (pagarAnticipo) total * .70 else total),
                                color = Vino, fontWeight = FontWeight.Black)
                        }
                    }
                    Text("El anticipo se acredita únicamente cuando Mercado Pago " +
                            "confirma la operación.", color = Gris,
                        style = MaterialTheme.typography.bodySmall)
                }
            }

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

            Button(
                onClick = {

                    // Se valida también al tocar Enviar.
                    // La hora pudo quedar atrás mientras
                    // el cliente llenaba el formulario.
                    val fechaHoraValida = runCatching {
                        val fechaPedido = LocalDate.parse(fecha)
                        val horaPedido = LocalTime.parse(horario)
                        LocalDateTime.of(fechaPedido, horaPedido)
                            .isAfter(LocalDateTime.now())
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
                            "Selecciona una fecha y hora posteriores a la actual."

                        else -> null
                    }

                    if (validacion == null) {

                        onEnviar(
                            ClientePedidoRequest(
                                nombre = nombreFinal.trim(),
                                telefono = telefonoFinal.trim(),
                                correo = correoFinal.trim(),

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

                                fecha_entrega =
                                    fecha.trim().ifBlank {
                                        null
                                    },

                                horario_entrega =
                                    horario.trim().ifBlank {
                                        null
                                    },

                                notas =
                                    notas.trim().ifBlank {
                                        null
                                    },

                                whatsapp_autorizado = autorizaWhatsapp
                            ),
                            pagarAnticipo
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

                    Text("Enviar pedido")
                }
            }
        }
    }
}
