package com.carniceria7hermanos.app.ui

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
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
// NAVEGACION, SESION, CATALOGO, CARRITO Y PEDIDOS
// ========================================

@Composable
internal fun AplicacionCarniceria() {

    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    // Inicio en catálogo moderno: la bienvenida deja de ser la pantalla inicial.
    // Clientes sin sesión pueden explorar productos y entrar al login desde el catálogo.
    var pantalla by remember {
        mutableStateOf(Pantalla.CATALOGO)
    }

    // ====================================
    // SESION
    // ====================================

    var token by remember {
        mutableStateOf<String?>(null)
    }

    var cliente by remember {
        mutableStateOf<ClienteDto?>(null)
    }

    var revisandoSesion by remember {
        mutableStateOf(true)
    }

    var procesandoCuenta by remember {
        mutableStateOf(false)
    }

    var errorCuenta by remember {
        mutableStateOf<String?>(null)
    }

    // ====================================
    // CATALOGO
    // ====================================

    var productos by remember {
        mutableStateOf<List<ProductoDto>>(emptyList())
    }

    var categorias by remember {
        mutableStateOf<List<CategoriaDto>>(emptyList())
    }

    var cargandoCatalogo by remember {
        mutableStateOf(true)
    }

    var errorCatalogo by remember {
        mutableStateOf<String?>(null)
    }

    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    var categoriaSeleccionada by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // Inicio muestra la portada; Catalogo abre directamente los productos.
    var catalogoConPortada by rememberSaveable {
        mutableStateOf(true)
    }


    var seleccionado by remember {
        mutableStateOf<ProductoDto?>(null)
    }

    // ====================================
    // CARRITO Y PEDIDOS
    // ====================================

    val carrito = remember {
        mutableStateMapOf<Int, ProductoCarrito>()
    }

    var enviandoPedido by remember {
        mutableStateOf(false)
    }

    var errorPedido by remember {
        mutableStateOf<String?>(null)
    }

    var pedidoTerminado by remember {
        mutableStateOf<PedidoData?>(null)
    }

    var iniciandoPago by remember { mutableStateOf(false) }
    var errorPago by remember { mutableStateOf<String?>(null) }
    var consultandoEstado by remember { mutableStateOf(false) }
    var errorConsulta by remember { mutableStateOf<String?>(null) }

    // ====================================
    // HISTORIAL REMOTO DEL CLIENTE REGISTRADO
    // ====================================

    var historial by remember {
        mutableStateOf<List<PedidoHistorialDto>>(emptyList())
    }
    var cargandoHistorial by remember { mutableStateOf(false) }
    var errorHistorial by remember { mutableStateOf<String?>(null) }
    var paginaHistorial by remember { mutableIntStateOf(0) }
    var hayMasHistorial by remember { mutableStateOf(false) }

    var detallePedidoId by remember { mutableStateOf<Int?>(null) }
    var detallePedido by remember { mutableStateOf<PedidoHistorialDto?>(null) }
    var cargandoDetalle by remember { mutableStateOf(false) }
    var errorDetalle by remember { mutableStateOf<String?>(null) }

    // Seguimiento de invitados: accesos locales CIFRADOS, datos oficiales en Laravel.
    var referenciasInvitados by remember {
        mutableStateOf<List<ReferenciaPedidoInvitado>>(emptyList())
    }
    var cargandoInvitados by remember { mutableStateOf(false) }
    var errorInvitados by remember { mutableStateOf<String?>(null) }
    var detalleEsInvitado by remember { mutableStateOf(false) }
    var accesoInvitadoActual by remember { mutableStateOf<ReferenciaPedidoInvitado?>(null) }
    var folioEsperandoCodigo by remember { mutableStateOf<String?>(null) }


    fun abrirSeguimientoInvitado() {
        errorInvitados = null
        folioEsperandoCodigo = null
        pantalla = Pantalla.SEGUIMIENTO_INVITADO
        scope.launch {
            cargandoInvitados = true
            try {
                referenciasInvitados = withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.listar(contexto)
                }
            } catch (_: Exception) {
                errorInvitados = "No se pudieron leer los accesos guardados. " +
                        "Puedes recuperar el acceso verificando el correo del pedido."
            } finally {
                cargandoInvitados = false
            }
        }
    }

    fun consultarInvitado(referencia: ReferenciaPedidoInvitado) {
        if (cargandoInvitados) return
        scope.launch {
            cargandoInvitados = true
            errorInvitados = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.obtenerDetalleInvitado(
                        IniciarPagoInvitadoRequest(
                            folio = referencia.folio,
                            token_seguimiento = referencia.token_seguimiento
                        )
                    )
                }
                val datos = respuesta.data
                if (!respuesta.ok || datos == null) {
                    throw IllegalStateException(
                        respuesta.mensaje ?: "No fue posible consultar el pedido."
                    )
                }
                // Guardar el acceso solo despues de validarlo con Laravel.
                withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.guardar(contexto, referencia)
                }
                referenciasInvitados = withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.listar(contexto)
                }
                if (pantalla == Pantalla.SEGUIMIENTO_INVITADO ||
                    pantalla == Pantalla.DETALLE_PEDIDO && detalleEsInvitado
                ) {
                    accesoInvitadoActual = referencia
                    detalleEsInvitado = true
                    detallePedidoId = null
                    detallePedido = datos
                    errorDetalle = null
                    pantalla = Pantalla.DETALLE_PEDIDO
                }
            } catch (e: Exception) {
                errorInvitados = if (e is IllegalStateException) e.message
                else errorServidor(e)
            } finally {
                cargandoInvitados = false
            }
        }
    }

    // ========================================
    // BUSCAR UN PEDIDO USANDO SOLO EL FOLIO
    // ========================================

    fun buscarInvitadoPorFolio(folio: String) {
        val folioLimpio = folio.trim().uppercase()
        if (folioLimpio.isBlank() || cargandoInvitados) return

        // Si este celular ya tiene el acceso cifrado, no pedir código.
        val guardado = referenciasInvitados.firstOrNull {
            it.folio.equals(folioLimpio, ignoreCase = true)
        }
        if (guardado != null) {
            consultarInvitado(guardado)
            return
        }

        // Dispositivo diferente o acceso perdido: solicitar verificación por correo.
        scope.launch {
            cargandoInvitados = true
            errorInvitados = null
            folioEsperandoCodigo = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.solicitarCodigoInvitado(
                        SolicitudCodigoInvitado(folioLimpio)
                    )
                }
                if (respuesta.ok) {
                    folioEsperandoCodigo = folioLimpio
                } else {
                    errorInvitados = respuesta.mensaje ?: "No se pudo solicitar el código."
                }
            } catch (e: Exception) {
                errorInvitados = errorServidor(e)
            } finally {
                cargandoInvitados = false
            }
        }
    }

    // ========================================
    // VERIFICAR CORREO DEL PEDIDO INVITADO
    // ========================================

    fun verificarCorreoInvitado(folio: String, codigo: String) {
        val folioLimpio = folio.trim().uppercase()
        if (cargandoInvitados || codigo.length != 6 ||
            folioEsperandoCodigo != folioLimpio) return

        scope.launch {
            cargandoInvitados = true
            errorInvitados = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.verificarCodigoInvitado(
                        VerificacionCodigoInvitado(folioLimpio, codigo)
                    )
                }
                val datos = respuesta.data
                if (!respuesta.ok || datos == null ||
                    datos.token_seguimiento.length != 64) {
                    throw IllegalStateException(
                        respuesta.mensaje ?: "El código no fue aceptado."
                    )
                }
                val referencia = ReferenciaPedidoInvitado(
                    datos.folio, datos.token_seguimiento
                )

                // Antes de abrir el detalle, comprobar la autorización en Laravel.
                val detalle = withContext(Dispatchers.IO) {
                    ApiClient.api.obtenerDetalleInvitado(
                        IniciarPagoInvitadoRequest(
                            referencia.folio, referencia.token_seguimiento
                        )
                    )
                }
                if (!detalle.ok || detalle.data == null) {
                    throw IllegalStateException(
                        detalle.mensaje ?: "No se pudo consultar el pedido."
                    )
                }
                withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.guardar(contexto, referencia)
                }
                referenciasInvitados = withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.listar(contexto)
                }
                accesoInvitadoActual = referencia
                detalleEsInvitado = true
                detallePedidoId = null
                detallePedido = detalle.data
                errorDetalle = null
                folioEsperandoCodigo = null
                pantalla = Pantalla.DETALLE_PEDIDO
            } catch (e: retrofit2.HttpException) {
                errorInvitados = if (e.code() == 422) {
                    "El código es incorrecto o ya venció. Solicita uno nuevo si es necesario."
                } else {
                    errorServidor(e)
                }
            } catch (e: Exception) {
                errorInvitados = if (e is IllegalStateException) e.message
                else errorServidor(e)
            } finally {
                cargandoInvitados = false
            }
        }
    }

    // Si el invitado salio de Mercado Pago sin pagar, puede retomarlo
    // usando la misma solicitud; nunca se registra un nuevo pedido.
    fun retomarPagoInvitado(referencia: ReferenciaPedidoInvitado) {
        if (iniciandoPago) return
        scope.launch {
            iniciandoPago = true
            errorInvitados = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.iniciarPagoInvitado(
                        IniciarPagoInvitadoRequest(
                            folio = referencia.folio,
                            token_seguimiento = referencia.token_seguimiento
                        )
                    )
                }
                val url = respuesta.obtenerCheckoutUrl()
                if (!respuesta.ok || url.isNullOrBlank()) {
                    throw IllegalStateException(
                        respuesta.mensaje ?: "No se pudo iniciar el pago."
                    )
                }
                val uri = Uri.parse(url)
                val host = uri.host?.lowercase().orEmpty()
                val permitido = listOf("mercadopago.com", "mercadopago.com.mx")
                    .any { host == it || host.endsWith(".$it") }
                if (uri.scheme != "https" || !permitido) {
                    throw IllegalStateException("Enlace de pago no válido.")
                }
                contexto.startActivity(
                    Intent(Intent.ACTION_VIEW, uri)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                )
            } catch (e: Exception) {
                errorInvitados = if (e is IllegalStateException) e.message
                else errorServidor(e)
            } finally {
                iniciandoPago = false
            }
        }
    }

    fun olvidarInvitado(folio: String) {
        scope.launch {
            try {
                referenciasInvitados = withContext(Dispatchers.IO) {
                    SeguimientoInvitadoLocal.eliminar(contexto, folio)
                    SeguimientoInvitadoLocal.listar(contexto)
                }
            } catch (_: Exception) {
                errorInvitados = "No se pudo quitar el acceso de este teléfono."
            }
        }
    }

    fun cargarHistorial(pagina: Int) {
        val acceso = token ?: return
        if (cargandoHistorial) return

        scope.launch {
            cargandoHistorial = true
            errorHistorial = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.obtenerMisPedidos(
                        autorizacion = "Bearer $acceso",
                        pagina = pagina,
                        porPagina = 10
                    )
                }
                // No mezclar datos de otra sesión.
                if (token != acceso) return@launch
                val datos = respuesta.data
                if (!respuesta.ok || datos == null) {
                    throw IllegalStateException(
                        respuesta.mensaje ?: "No se pudo consultar el historial."
                    )
                }
                historial = if (pagina == 1) {
                    datos.pedidos
                } else {
                    (historial + datos.pedidos)
                        .distinctBy { it.id_pedido_app }
                }
                paginaHistorial = datos.paginacion?.pagina_actual ?: pagina
                hayMasHistorial = datos.paginacion?.hay_mas ?: false
            } catch (e: Exception) {
                if (token == acceso) errorHistorial = errorServidor(e)
            } finally {
                cargandoHistorial = false
            }
        }
    }

    fun cargarDetallePedido(id: Int) {
        val acceso = token ?: return

        scope.launch {
            cargandoDetalle = true
            errorDetalle = null
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    ApiClient.api.obtenerDetallePedido(
                        "Bearer $acceso", id
                    )
                }
                if (token != acceso || detallePedidoId != id) return@launch
                val datos = respuesta.data
                if (!respuesta.ok || datos == null) {
                    throw IllegalStateException(
                        respuesta.mensaje ?: "No se pudo consultar el pedido."
                    )
                }
                detallePedido = datos
            } catch (e: Exception) {
                if (token == acceso && detallePedidoId == id) {
                    errorDetalle = errorServidor(e)
                }
            } finally {
                cargandoDetalle = false
            }
        }
    }

    // Consulta el estado desde Laravel, nunca desde el navegador.
    // El token privado del invitado no se imprime ni se comparte.
    fun verificarPago() {
        val original = pedidoTerminado ?: return
        if (consultandoEstado || iniciandoPago) return

        scope.launch {
            consultandoEstado = true
            errorConsulta = null
            try {
                val resultado = withContext(Dispatchers.IO) {
                    val esInvitado = original.tipo_cliente
                        ?.equals("Invitado", ignoreCase = true)
                        ?: token.isNullOrBlank()

                    if (esInvitado) {
                        val secreto = original.token_seguimiento
                        if (secreto.isNullOrBlank()) {
                            throw IllegalStateException(
                                "Falta el acceso privado del pedido invitado. " +
                                        "No crees otro pedido para comprobarlo."
                            )
                        }
                        ApiClient.api.consultarEstadoPagoInvitado(
                            IniciarPagoInvitadoRequest(
                                folio = original.folio,
                                token_seguimiento = secreto
                            )
                        )
                    } else {
                        val actual = token ?: throw IllegalStateException(
                            "Inicia sesión nuevamente para consultar tu pedido."
                        )
                        ApiClient.api.consultarEstadoPagoCliente(
                            "Bearer $actual", original.id_pedido_app
                        )
                    }
                }

                val datos = resultado.data
                if (!resultado.ok || datos == null) {
                    throw IllegalStateException(
                        resultado.mensaje.ifBlank { "No se pudo consultar el pedido." }
                    )
                }
                if (pedidoTerminado?.id_pedido_app == original.id_pedido_app) {
                    // Laravel no devuelve el token secreto en la respuesta.
                    // Mantenerlo únicamente en memoria para reintentar el pago.
                    pedidoTerminado = datos.copy(
                        token_seguimiento = original.token_seguimiento
                    )
                }
            } catch (e: IllegalStateException) {
                errorConsulta = e.message
            } catch (e: Exception) {
                errorConsulta = errorServidor(e)
            } finally {
                consultandoEstado = false
            }
        }
    }

    // Al regresar de Chrome / Mercado Pago se realiza una consulta.
    // Solo actuamos si la pantalla actual sigue pendiente de pago.
    val comprobarAlVolver by rememberUpdatedState(newValue = {
        if (pantalla == Pantalla.CONFIRMACION &&
            pedidoTerminado?.estado_pedido == "Pendiente de pago") {
            verificarPago()
        } else if (pantalla == Pantalla.DETALLE_PEDIDO && detalleEsInvitado &&
            detallePedido?.estado_pedido == "Pendiente de pago") {
            accesoInvitadoActual?.let { consultarInvitado(it) }
        }
    })

    DisposableEffect(contexto) {
        val owner = contexto as? LifecycleOwner
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) comprobarAlVolver()
        }
        owner?.lifecycle?.addObserver(observador)
        onDispose {
            owner?.lifecycle?.removeObserver(observador)
        }
    }

    // ====================================
    // RECUPERAR SESION GUARDADA
    // ====================================

    LaunchedEffect(Unit) {

        try {

            val guardado = withContext(
                Dispatchers.IO
            ) {
                SesionLocal.leer(contexto)
            }

            if (!guardado.isNullOrBlank()) {

                try {

                    val respuesta = withContext(
                        Dispatchers.IO
                    ) {

                        ApiClient.api.obtenerPerfil(
                            "Bearer $guardado"
                        )
                    }

                    if (respuesta.ok) {

                        token = guardado
                        cliente = respuesta.data.cliente
                    }

                } catch (e: HttpException) {

                    if (
                        e.code() == 401 ||
                        e.code() == 403
                    ) {

                        withContext(Dispatchers.IO) {
                            SesionLocal.borrar(contexto)
                        }
                    }
                }
            }

        } catch (_: Exception) {

        } finally {

            revisandoSesion = false
        }
    }

    // ====================================
    // CARGAR CATALOGO
    // ====================================

    suspend fun cargarCatalogo() {

        cargandoCatalogo = true
        errorCatalogo = null

        try {

            val respuesta = withContext(
                Dispatchers.IO
            ) {
                ApiClient.api.obtenerCatalogo()
            }

            if (respuesta.ok) {

                productos = respuesta.data.productos
                categorias = respuesta.data.categorias

                // Actualizar información de los
                // productos existentes en el carrito
                carrito.keys.toList().forEach { id ->

                    val nuevo = productos.firstOrNull {
                        it.id_producto == id
                    }

                    val anterior = carrito[id]

                    if (nuevo != null && anterior != null) {

                        carrito[id] = anterior.copy(
                            producto = nuevo
                        )
                    }
                }

            } else {

                errorCatalogo = respuesta.mensaje
            }

        } catch (e: Exception) {

            errorCatalogo = errorServidor(e)

        } finally {

            cargandoCatalogo = false
        }
    }

    LaunchedEffect(Unit) {
        cargarCatalogo()
    }

    // ====================================
    // REGISTRAR CLIENTE
    // ====================================

    fun registrarCliente(datos: RegistroRequest) {

        if (procesandoCuenta) return

        scope.launch {

            procesandoCuenta = true
            errorCuenta = null

            try {

                val respuesta = withContext(
                    Dispatchers.IO
                ) {
                    ApiClient.api.registrarCliente(datos)
                }

                val sesion = respuesta.data

                if (!respuesta.ok || sesion == null) {
                    throw IllegalStateException(
                        respuesta.mensaje
                    )
                }

                withContext(Dispatchers.IO) {

                    SesionLocal.guardar(
                        contexto,
                        sesion.token
                    )
                }

                historial = emptyList()
                detallePedido = null
                detallePedidoId = null
                paginaHistorial = 0
                hayMasHistorial = false
                token = sesion.token
                cliente = sesion.cliente

                pantalla = Pantalla.CATALOGO

            } catch (e: Exception) {

                errorCuenta = if (
                    e is IllegalStateException
                ) {
                    e.message
                } else {
                    errorServidor(e)
                }

            } finally {

                procesandoCuenta = false
            }
        }
    }

    // ====================================
    // INICIAR SESION
    // ====================================

    fun iniciarSesion(
        correo: String,
        contrasena: String
    ) {

        if (procesandoCuenta) return

        scope.launch {

            procesandoCuenta = true
            errorCuenta = null

            try {

                val respuesta = withContext(
                    Dispatchers.IO
                ) {

                    ApiClient.api.iniciarSesion(
                        LoginRequest(
                            correo = correo.trim(),
                            contrasena = contrasena
                        )
                    )
                }

                val sesion = respuesta.data

                if (!respuesta.ok || sesion == null) {
                    throw IllegalStateException(
                        respuesta.mensaje
                    )
                }

                withContext(Dispatchers.IO) {

                    SesionLocal.guardar(
                        contexto,
                        sesion.token
                    )
                }

                historial = emptyList()
                detallePedido = null
                detallePedidoId = null
                paginaHistorial = 0
                hayMasHistorial = false
                token = sesion.token
                cliente = sesion.cliente

                pantalla = Pantalla.CATALOGO

            } catch (e: Exception) {

                errorCuenta = if (
                    e is IllegalStateException
                ) {
                    e.message
                } else {
                    errorServidor(e)
                }

            } finally {

                procesandoCuenta = false
            }
        }
    }

    // ====================================
    // CERRAR SESION
    // ====================================

    fun cerrarSesion() {

        val actual = token ?: return

        if (procesandoCuenta) return

        scope.launch {

            procesandoCuenta = true
            errorCuenta = null

            try {

                withContext(Dispatchers.IO) {

                    ApiClient.api.cerrarSesion(
                        "Bearer $actual"
                    )

                    SesionLocal.borrar(contexto)
                }

                token = null
                cliente = null
                historial = emptyList()
                detallePedido = null
                detallePedidoId = null
                pantalla = Pantalla.CATALOGO

            } catch (e: HttpException) {

                if (e.code() == 401) {

                    withContext(Dispatchers.IO) {
                        SesionLocal.borrar(contexto)
                    }

                    token = null
                    cliente = null
                    historial = emptyList()
                    detallePedido = null
                    detallePedidoId = null
                    pantalla = Pantalla.CATALOGO

                } else {

                    errorCuenta = errorServidor(e)
                }

            } catch (e: Exception) {

                errorCuenta = errorServidor(e)

            } finally {

                procesandoCuenta = false
            }
        }
    }

    // ====================================
    // AGREGAR AL CARRITO
    // ====================================

    fun agregarCarrito(
        producto: ProductoDto,
        cantidad: Double
    ) {

        val anterior = carrito[producto.id_producto]

        val acumulado = cantidadRedondeada(
            (anterior?.cantidad ?: 0.0) + cantidad
        )

        if (
            validarCantidad(
                producto,
                acumulado
            ) == null
        ) {

            carrito[producto.id_producto] =
                ProductoCarrito(
                    producto = producto,
                    cantidad = acumulado,
                    observaciones =
                        anterior?.observaciones ?: ""
                )
        }
    }

    // ====================================
    // TOTALES
    // ====================================

    val total = carrito.values.sumOf {

        it.producto.precio * it.cantidad
    }

    val carritoCorrecto =
        carrito.isNotEmpty() &&
                carrito.values.all {

                    validarCantidad(
                        it.producto,
                        it.cantidad
                    ) == null
                }

    // ====================================
    // VOLVER ATRAS
    // ====================================

    fun volver() {

        if (enviandoPedido) return

        pantalla = when (pantalla) {

            Pantalla.LOGIN ->
                Pantalla.PERFIL

            Pantalla.RECUPERAR_CONTRASENA ->
                Pantalla.LOGIN

            Pantalla.REGISTRO ->
                Pantalla.LOGIN

            Pantalla.PERFIL ->
                Pantalla.CATALOGO

            Pantalla.SEGUIMIENTO_INVITADO ->
                Pantalla.CATALOGO

            Pantalla.MIS_PEDIDOS ->
                Pantalla.PERFIL

            Pantalla.DETALLE_PEDIDO ->
                if (detalleEsInvitado) Pantalla.SEGUIMIENTO_INVITADO
                else Pantalla.MIS_PEDIDOS

            Pantalla.CATALOGO ->
                Pantalla.CATALOGO

            Pantalla.DETALLE ->
                Pantalla.CATALOGO

            Pantalla.CARRITO ->
                Pantalla.CATALOGO

            Pantalla.PEDIDO ->
                Pantalla.CARRITO

            Pantalla.CONFIRMACION ->
                Pantalla.CATALOGO

            Pantalla.BIENVENIDA ->
                Pantalla.BIENVENIDA
        }
    }

    BackHandler(
        enabled =
            pantalla != Pantalla.BIENVENIDA &&
                    pantalla != Pantalla.CATALOGO
    ) {

        volver()
    }

    // ====================================
    // INICIO DE LA APLICACION
    // ====================================

    if (revisandoSesion) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                color = Rojo
            )
        }

        return
    }

    // ====================================
    // INTERFAZ
    // ====================================

    Scaffold(

        bottomBar = {
            // Mantener la barra de navegacion en todas las secciones
            // de consulta, incluso sin iniciar sesion.
            // El formulario de compra y el pago permanecen sin barra
            // para evitar cambios de pantalla durante una transaccion.
            val seccionPrincipal = pantalla in listOf(
                Pantalla.CATALOGO,
                Pantalla.CARRITO,
                Pantalla.MIS_PEDIDOS,
                Pantalla.SEGUIMIENTO_INVITADO,
                Pantalla.DETALLE_PEDIDO,
                Pantalla.PERFIL,
                Pantalla.LOGIN,
                Pantalla.REGISTRO,
                Pantalla.RECUPERAR_CONTRASENA
            )
            if (seccionPrincipal) {
                Column {
                    // El pie de compra sigue siendo el que controla la
                    // navegación real al carrito y a confirmar el pedido.
                    if (pantalla == Pantalla.CARRITO) {
                        BarraCarrito(
                            total = total,
                            cantidad = carrito.size,
                            texto = "Continuar con mi pedido",
                            habilitado = carritoCorrecto,
                            onClick = { pantalla = Pantalla.PEDIDO }
                        )
                    }
                    NavegacionPremium7H(
                        pantalla = pantalla,
                        catalogoConPortada = catalogoConPortada,
                        cantidadCarrito = carrito.size,
                        onInicio = {
                            catalogoConPortada = true
                            busqueda = ""
                            categoriaSeleccionada = null
                            pantalla = Pantalla.CATALOGO
                        },
                        onCatalogo = {
                            catalogoConPortada = false
                            pantalla = Pantalla.CATALOGO
                        },
                        onCarrito = { pantalla = Pantalla.CARRITO },
                        onPedidos = {
                            if (token != null && cliente != null) {
                                historial = emptyList()
                                paginaHistorial = 0
                                hayMasHistorial = false
                                pantalla = Pantalla.MIS_PEDIDOS
                                cargarHistorial(1)
                            } else {
                                abrirSeguimientoInvitado()
                            }
                        },
                        onCuenta = {
                            errorCuenta = null
                            pantalla = Pantalla.PERFIL
                        }
                    )
                }
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Fondo)
                .padding(padding)
        ) {

            when (pantalla) {

                // =========================
                // BIENVENIDA
                // =========================

                Pantalla.BIENVENIDA -> {

                    PantallaBienvenida(
                        cliente = cliente,

                        onCatalogo = {
                            pantalla = Pantalla.CATALOGO
                        },

                        onLogin = {
                            errorCuenta = null
                            pantalla = Pantalla.LOGIN
                        },

                        onRegistro = {
                            errorCuenta = null
                            pantalla = Pantalla.REGISTRO
                        },

                        onSeguimientoInvitado = { abrirSeguimientoInvitado() }
                    )
                }

                // =========================
                // LOGIN
                // =========================

                Pantalla.LOGIN -> {

                    PantallaLogin(
                        cargando = procesandoCuenta,
                        error = errorCuenta,

                        onVolver = {
                            volver()
                        },

                        onRegistro = {
                            errorCuenta = null
                            pantalla = Pantalla.REGISTRO
                        },

                        onRecuperarContrasena = {
                            errorCuenta = null
                            pantalla = Pantalla.RECUPERAR_CONTRASENA
                        },

                        onLogin = { correo, contrasena ->

                            iniciarSesion(
                                correo,
                                contrasena
                            )
                        }
                    )
                }

                // =========================
                // RECUPERAR CONTRASENA
                // =========================

                Pantalla.RECUPERAR_CONTRASENA -> {
                    PantallaRecuperarContrasena(
                        onVolver = {
                            errorCuenta = null
                            pantalla = Pantalla.LOGIN
                        }
                    )
                }

                // =========================
                // REGISTRO
                // =========================

                Pantalla.REGISTRO -> {

                    PantallaRegistro(
                        cargando = procesandoCuenta,
                        error = errorCuenta,

                        onVolver = {
                            volver()
                        },

                        onRegistrar = { datos ->

                            registrarCliente(datos)
                        }
                    )
                }

                // =========================
                // PERFIL
                // =========================

                Pantalla.PERFIL -> {

                    val cuenta = cliente

                    if (cuenta != null && token != null) {

                        PantallaPerfil(
                            cliente = cuenta,

                            cargando = procesandoCuenta,
                            error = errorCuenta,

                            onVolver = {
                                volver()
                            },

                            onMisPedidos = {
                                if (token != null && cliente != null) {
                                    historial = emptyList()
                                    paginaHistorial = 0
                                    hayMasHistorial = false
                                    pantalla = Pantalla.MIS_PEDIDOS
                                    cargarHistorial(1)
                                }
                            },

                            onCerrarSesion = {
                                cerrarSesion()
                            }
                        )

                    } else {
                        PantallaCuentaInvitado(
                            onVolver = { pantalla = Pantalla.CATALOGO },
                            onIniciarSesion = {
                                errorCuenta = null
                                pantalla = Pantalla.LOGIN
                            },
                            onCrearCuenta = {
                                errorCuenta = null
                                pantalla = Pantalla.REGISTRO
                            },
                            onSeguimiento = { abrirSeguimientoInvitado() }
                        )
                    }
                }

                // =========================
                // SEGUIMIENTO DE INVITADO
                // =========================

                Pantalla.SEGUIMIENTO_INVITADO -> {
                    PantallaSeguimientoInvitado(
                        referencias = referenciasInvitados,
                        cargando = cargandoInvitados,
                        error = errorInvitados,
                        onVolver = { volver() },
                        folioEsperandoCodigo = folioEsperandoCodigo,
                        onConsultar = { referencia -> consultarInvitado(referencia) },
                        onBuscarFolio = { folio -> buscarInvitadoPorFolio(folio) },
                        onVerificarCorreo = { folio, codigo ->
                            verificarCorreoInvitado(folio, codigo)
                        },
                        onOlvidar = { folio -> olvidarInvitado(folio) }
                    )
                }

                // =========================
                // HISTORIAL DEL CLIENTE
                // =========================

                Pantalla.MIS_PEDIDOS -> {
                    PantallaMisPedidos(
                        pedidos = historial,
                        cargando = cargandoHistorial,
                        error = errorHistorial,
                        hayMas = hayMasHistorial,
                        onVolver = { volver() },
                        onActualizar = { cargarHistorial(1) },
                        onCargarMas = { cargarHistorial(paginaHistorial + 1) },
                        onDetalle = { id ->
                            detalleEsInvitado = false
                            accesoInvitadoActual = null
                            detallePedidoId = id
                            detallePedido = null
                            errorDetalle = null
                            pantalla = Pantalla.DETALLE_PEDIDO
                            cargarDetallePedido(id)
                        }
                    )
                }

                // =========================
                // DETALLE Y SEGUIMIENTO
                // =========================

                Pantalla.DETALLE_PEDIDO -> {
                    PantallaDetallePedido(
                        pedido = detallePedido,
                        cargando = if (detalleEsInvitado)
                            (cargandoInvitados || iniciandoPago) else cargandoDetalle,
                        error = if (detalleEsInvitado) errorInvitados else errorDetalle,
                        onPagarAnticipo = if (detalleEsInvitado &&
                            detallePedido?.estado_pedido == "Pendiente de pago") {
                            { accesoInvitadoActual?.let { retomarPagoInvitado(it) } }
                        } else null,
                        onVolver = { volver() },
                        onActualizar = {
                            if (detalleEsInvitado) {
                                accesoInvitadoActual?.let { consultarInvitado(it) }
                            } else {
                                detallePedidoId?.let { cargarDetallePedido(it) }
                            }
                        }
                    )
                }

                // =========================
                // CATALOGO
                // =========================

                Pantalla.CATALOGO -> {

                    PantallaCatalogo(
                        productos = productos,
                        categorias = categorias,
                        mostrarPortada = catalogoConPortada,
                        onExplorar = { catalogoConPortada = false },

                        busqueda = busqueda,

                        onBusqueda = {
                            busqueda = it
                        },

                        categoriaSeleccionada =
                            categoriaSeleccionada,

                        onCategoria = {
                            categoriaSeleccionada = it
                        },

                        cliente = cliente,

                        cargando = cargandoCatalogo,
                        error = errorCatalogo,

                        cantidadesEnCarrito =
                            carrito.mapValues {
                                it.value.cantidad
                            },

                        onRecargar = {

                            scope.launch {
                                cargarCatalogo()
                            }
                        },

                        onCuenta = {
                            errorCuenta = null
                            pantalla = Pantalla.PERFIL
                        },

                        onDetalle = {

                            seleccionado = it

                            pantalla = Pantalla.DETALLE
                        },

                        // La cantidad se elige primero en el popup.
                        // Ya no se agrega el minimo automaticamente.
                        onAgregar = { producto, cantidad ->
                            agregarCarrito(producto, cantidad)
                        }
                    )
                }

                // =========================
                // DETALLE
                // =========================

                Pantalla.DETALLE -> {

                    val producto = seleccionado

                    if (producto != null) {

                        PantallaDetalle(
                            producto = producto,

                            cantidadCarrito =
                                carrito[
                                    producto.id_producto
                                ]?.cantidad ?: 0.0,

                            onVolver = {
                                volver()
                            },

                            onAgregar = {

                                agregarCarrito(
                                    producto,
                                    it
                                )
                            },

                            onCarrito = {
                                pantalla = Pantalla.CARRITO
                            }
                        )
                    }
                }

                // =========================
                // CARRITO
                // =========================

                Pantalla.CARRITO -> {

                    PantallaCarrito(
                        productos =
                            carrito.values.toList(),

                        onVolver = {
                            volver()
                        },

                        onCantidad = { id, nueva ->

                            val anterior = carrito[id]

                            if (anterior != null) {

                                if (
                                    validarCantidad(
                                        anterior.producto,
                                        nueva
                                    ) == null
                                ) {

                                    carrito[id] =
                                        anterior.copy(
                                            cantidad = nueva
                                        )
                                }
                            }
                        },

                        onObservaciones = { id, texto ->

                            val anterior = carrito[id]

                            if (anterior != null) {

                                carrito[id] =
                                    anterior.copy(
                                        observaciones = texto
                                    )
                            }
                        },

                        onEliminar = {

                            carrito.remove(it)
                        }
                    )
                }

                // =========================
                // ENVIAR PEDIDO
                // =========================

                Pantalla.PEDIDO -> {

                    key(cliente?.id_cliente_app ?: 0) {

                        PantallaDatosPedido(
                            cliente = if (
                                token != null
                            ) {
                                cliente
                            } else {
                                null
                            },

                            total = total,
                            enviando = enviandoPedido,
                            error = errorPedido,

                            onVolver = {
                                volver()
                            },

                            onEnviar = { datos, pagarAnticipo ->

                                if (
                                    !enviandoPedido &&
                                    carritoCorrecto
                                ) {

                                    scope.launch {

                                        enviandoPedido = true
                                        errorPedido = null

                                        try {

                                            val solicitud =
                                                PedidoInvitadoRequest(

                                                    cliente = datos,
                                                    flujo_pago = if (pagarAnticipo) "mercadopago" else null,
                                                    pagar_anticipo = pagarAnticipo,

                                                    productos =
                                                        carrito.values.map {
                                                                item ->

                                                            ProductoPedidoRequest(
                                                                id_producto =
                                                                    item.producto.id_producto,

                                                                cantidad_kg =
                                                                    item.cantidad,

                                                                observaciones =
                                                                    item.observaciones
                                                                        .ifBlank {
                                                                            null
                                                                        }
                                                            )
                                                        }
                                                )

                                            val actual = token

                                            val respuesta =
                                                withContext(
                                                    Dispatchers.IO
                                                ) {

                                                    if (
                                                        !actual.isNullOrBlank()
                                                    ) {

                                                        ApiClient.api
                                                            .crearPedidoCliente(
                                                                "Bearer $actual",
                                                                solicitud
                                                            )

                                                    } else {

                                                        ApiClient.api
                                                            .crearPedidoInvitado(
                                                                solicitud
                                                            )
                                                    }
                                                }

                                            if (
                                                respuesta.ok &&
                                                respuesta.data != null
                                            ) {

                                                val creado = respuesta.data
                                                var avisoAlGuardar: String? = null
                                                if (actual.isNullOrBlank() &&
                                                    !creado.token_seguimiento.isNullOrBlank()
                                                ) {
                                                    try {
                                                        withContext(Dispatchers.IO) {
                                                            SeguimientoInvitadoLocal.guardar(
                                                                contexto,
                                                                ReferenciaPedidoInvitado(
                                                                    creado.folio,
                                                                    creado.token_seguimiento
                                                                )
                                                            )
                                                        }
                                                    } catch (_: Exception) {
                                                        avisoAlGuardar =
                                                            "El pedido se registró, pero no se guardó " +
                                                                    "su acceso en el teléfono. Copia el código privado."
                                                    }
                                                }
                                                pedidoTerminado = creado
                                                errorPago = avisoAlGuardar
                                                errorConsulta = null
                                                carrito.clear()

                                                pantalla =
                                                    Pantalla.CONFIRMACION

                                            } else {

                                                errorPedido =
                                                    respuesta.mensaje
                                            }

                                        } catch (e: Exception) {

                                            errorPedido =
                                                errorServidor(e) +
                                                        " Verifica en Laravel si el pedido llegó antes de volver a enviarlo."

                                        } finally {

                                            enviandoPedido = false
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                // =========================
                // CONFIRMACION
                // =========================

                Pantalla.CONFIRMACION -> {

                    PantallaConfirmacion(
                        pedido = pedidoTerminado,
                        cargandoPago = iniciandoPago,
                        errorPago = errorPago,
                        consultandoEstado = consultandoEstado,
                        errorConsulta = errorConsulta,
                        onConsultarEstado = { verificarPago() },
                        onPagar = {
                            if (!iniciandoPago) {
                                val pedido = pedidoTerminado
                                if (pedido != null) {
                                    scope.launch {
                                        iniciandoPago = true
                                        errorPago = null
                                        try {
                                            val respuesta = withContext(Dispatchers.IO) {
                                                val esInvitado = pedido.tipo_cliente
                                                    ?.equals("Invitado", ignoreCase = true)
                                                    ?: token.isNullOrBlank()

                                                if (esInvitado) {
                                                    val secreto = pedido.token_seguimiento
                                                    if (secreto.isNullOrBlank()) {
                                                        throw IllegalStateException(
                                                            "No se recibió el token de seguimiento. " +
                                                                    "Revisa este pedido en Laravel; " +
                                                                    "no vuelvas a crearlo."
                                                        )
                                                    }
                                                    ApiClient.api.iniciarPagoInvitado(
                                                        IniciarPagoInvitadoRequest(
                                                            folio = pedido.folio,
                                                            token_seguimiento = secreto
                                                        )
                                                    )
                                                } else {
                                                    val actual = token ?: throw IllegalStateException(
                                                        "Inicia sesión nuevamente para pagar este pedido."
                                                    )
                                                    ApiClient.api.iniciarPagoCliente(
                                                        "Bearer $actual", pedido.id_pedido_app
                                                    )
                                                }
                                            }

                                            val enlace = respuesta.obtenerCheckoutUrl()
                                            if (!respuesta.ok || enlace.isNullOrBlank()) {
                                                throw IllegalStateException(
                                                    respuesta.mensaje
                                                        ?: "Mercado Pago no devolvió un enlace de pago."
                                                )
                                            }

                                            val uri = Uri.parse(enlace)
                                            val host = uri.host?.lowercase() ?: ""
                                            val dominioSeguro = listOf(
                                                "mercadopago.com.mx",
                                                "mercadopago.com"
                                            ).any { host == it || host.endsWith(".$it") }

                                            if (uri.scheme != "https" || !dominioSeguro) {
                                                throw IllegalStateException(
                                                    "El enlace de pago no tiene un dominio válido."
                                                )
                                            }

                                            contexto.startActivity(
                                                Intent(Intent.ACTION_VIEW, uri)
                                                    .addCategory(Intent.CATEGORY_BROWSABLE)
                                            )
                                        } catch (e: IllegalStateException) {
                                            errorPago = e.message
                                        } catch (e: Exception) {
                                            errorPago = errorServidor(e)
                                        } finally {
                                            iniciandoPago = false
                                        }
                                    }
                                }
                            }
                        },
                        onCopiarAccesoInvitado = {
                            val pedido = pedidoTerminado
                            if (pedido != null &&
                                !pedido.token_seguimiento.isNullOrBlank()
                            ) {
                                val portapapeles = contexto.getSystemService(
                                    android.content.Context.CLIPBOARD_SERVICE
                                ) as android.content.ClipboardManager
                                val texto = "Folio: ${pedido.folio}\n" +
                                        "Código privado: ${pedido.token_seguimiento}"
                                portapapeles.setPrimaryClip(
                                    android.content.ClipData.newPlainText(
                                        "Seguimiento privado Carnicería 7 Hermanos", texto
                                    )
                                )
                            }
                        },
                        onContinuar = {
                            pedidoTerminado = null
                            errorPago = null
                            errorConsulta = null
                            pantalla = Pantalla.CATALOGO
                        }
                    )
                }
            }
        }
    }
}
