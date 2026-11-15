
package com.carniceria7hermanos.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.carniceria7hermanos.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

// ========================================
// APLICACION PRINCIPAL
// ========================================

@Composable
internal fun AplicacionCarniceria() {

    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var pantalla by remember {
        mutableStateOf(Pantalla.BIENVENIDA)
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

    // ====================================
    // MERCADO PAGO
    // ====================================

    var iniciandoPago by remember {
        mutableStateOf(false)
    }

    var errorPago by remember {
        mutableStateOf<String?>(null)
    }

    var consultandoEstado by remember {
        mutableStateOf(false)
    }

    var errorConsulta by remember {
        mutableStateOf<String?>(null)
    }

    // ====================================
    // CONSULTAR ESTADO REAL DEL PEDIDO
    // ====================================

    fun verificarPago() {

        val original = pedidoTerminado ?: return

        if (consultandoEstado || iniciandoPago) {
            return
        }

        scope.launch {

            consultandoEstado = true
            errorConsulta = null

            try {

                val respuesta = withContext(
                    Dispatchers.IO
                ) {

                    val esInvitado =
                        original.tipo_cliente?.equals(
                            "Invitado",
                            ignoreCase = true
                        ) ?: token.isNullOrBlank()

                    if (esInvitado) {

                        val secreto =
                            original.token_seguimiento

                        if (secreto.isNullOrBlank()) {
                            throw IllegalStateException(
                                "No se encontró el token privado " +
                                        "del pedido invitado. " +
                                        "No vuelvas a crear el pedido."
                            )
                        }

                        ApiClient.api
                            .consultarEstadoPagoInvitado(
                                IniciarPagoInvitadoRequest(
                                    folio = original.folio,
                                    token_seguimiento = secreto
                                )
                            )

                    } else {

                        val actual = token
                            ?: throw IllegalStateException(
                                "Inicia sesión nuevamente " +
                                        "para consultar tu pedido."
                            )

                        ApiClient.api
                            .consultarEstadoPagoCliente(
                                "Bearer $actual",
                                original.id_pedido_app
                            )
                    }
                }

                val datos = respuesta.data

                if (!respuesta.ok || datos == null) {
                    throw IllegalStateException(
                        respuesta.mensaje.ifBlank {
                            "No se pudo consultar el pedido."
                        }
                    )
                }

                // Actualizar solamente el pedido
                // que sigue abierto en pantalla.

                if (
                    pedidoTerminado?.id_pedido_app ==
                    original.id_pedido_app
                ) {

                    // Conservar el token del invitado
                    // para permitir reintentos.
                    // No mostrarlo ni guardarlo en logs.

                    pedidoTerminado = datos.copy(
                        token_seguimiento =
                            original.token_seguimiento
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

    // ====================================
    // DETECTAR REGRESO DESDE MERCADO PAGO
    // ====================================

    val comprobarAlVolver by rememberUpdatedState(
        newValue = {

            if (
                pantalla == Pantalla.CONFIRMACION &&
                pedidoTerminado?.estado_pedido ==
                "Pendiente de pago"
            ) {
                verificarPago()
            }
        }
    )

    DisposableEffect(contexto) {

        val propietario =
            contexto as? LifecycleOwner

        val observador = LifecycleEventObserver {
                _, evento ->

            if (evento == Lifecycle.Event.ON_RESUME) {
                comprobarAlVolver()
            }
        }

        propietario?.lifecycle?.addObserver(
            observador
        )

        onDispose {
            propietario?.lifecycle?.removeObserver(
                observador
            )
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

                // Actualizar productos del carrito.

                carrito.keys.toList().forEach { id ->

                    val nuevo = productos.firstOrNull {
                        it.id_producto == id
                    }

                    val anterior = carrito[id]

                    if (
                        nuevo != null &&
                        anterior != null
                    ) {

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

                    ApiClient.api.registrarCliente(
                        datos
                    )
                }

                val sesion = respuesta.data

                if (
                    !respuesta.ok ||
                    sesion == null
                ) {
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

                if (
                    !respuesta.ok ||
                    sesion == null
                ) {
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
                pantalla = Pantalla.BIENVENIDA

            } catch (e: HttpException) {

                if (e.code() == 401) {

                    withContext(Dispatchers.IO) {
                        SesionLocal.borrar(contexto)
                    }

                    token = null
                    cliente = null
                    pantalla = Pantalla.BIENVENIDA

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

        val anterior =
            carrito[producto.id_producto]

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
    // NAVEGACION
    // ====================================

    fun volver() {

        if (
            enviandoPedido ||
            iniciandoPago ||
            consultandoEstado
        ) return

        pantalla = when (pantalla) {

            Pantalla.LOGIN ->
                Pantalla.BIENVENIDA

            Pantalla.REGISTRO ->
                Pantalla.LOGIN

            Pantalla.PERFIL ->
                Pantalla.CATALOGO

            Pantalla.CATALOGO ->
                Pantalla.BIENVENIDA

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
            pantalla != Pantalla.BIENVENIDA
    ) {
        volver()
    }

    // ====================================
    // PANTALLA DE CARGA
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
    // INTERFAZ PRINCIPAL
    // ====================================

    Scaffold(

        bottomBar = {

            if (
                pantalla == Pantalla.CATALOGO ||
                pantalla == Pantalla.CARRITO
            ) {

                BarraCarrito(
                    total = total,
                    cantidad = carrito.size,

                    texto = if (
                        pantalla == Pantalla.CATALOGO
                    ) {
                        "Ver carrito"
                    } else {
                        "Continuar"
                    },

                    habilitado = if (
                        pantalla == Pantalla.CATALOGO
                    ) {
                        carrito.isNotEmpty()
                    } else {
                        carritoCorrecto
                    },

                    onClick = {

                        pantalla = if (
                            pantalla == Pantalla.CATALOGO
                        ) {
                            Pantalla.CARRITO
                        } else {
                            Pantalla.PEDIDO
                        }
                    }
                )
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

                // ====================================
                // BIENVENIDA
                // ====================================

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
                        }
                    )
                }

                // ====================================
                // LOGIN
                // ====================================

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

                        onLogin = {
                                correo, contrasena ->

                            iniciarSesion(
                                correo,
                                contrasena
                            )
                        }
                    )
                }

                // ====================================
                // REGISTRO
                // ====================================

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

                // ====================================
                // PERFIL
                // ====================================

                Pantalla.PERFIL -> {

                    val cuenta = cliente

                    if (
                        cuenta != null &&
                        token != null
                    ) {

                        PantallaPerfil(
                            cliente = cuenta,
                            cargando = procesandoCuenta,
                            error = errorCuenta,

                            onVolver = {
                                volver()
                            },

                            onCerrarSesion = {
                                cerrarSesion()
                            }
                        )

                    } else {

                        PantallaBienvenida(
                            cliente = null,

                            onCatalogo = {
                                pantalla = Pantalla.CATALOGO
                            },

                            onLogin = {
                                pantalla = Pantalla.LOGIN
                            },

                            onRegistro = {
                                pantalla = Pantalla.REGISTRO
                            }
                        )
                    }
                }

                // ====================================
                // CATALOGO
                // ====================================

                Pantalla.CATALOGO -> {

                    PantallaCatalogo(
                        productos = productos,
                        categorias = categorias,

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

                            pantalla = if (
                                token != null &&
                                cliente != null
                            ) {
                                Pantalla.PERFIL
                            } else {
                                Pantalla.LOGIN
                            }
                        },

                        onDetalle = { producto ->

                            seleccionado = producto
                            pantalla = Pantalla.DETALLE
                        },

                        // El popup devuelve la cantidad
                        // elegida por el cliente.

                        onAgregar = {
                                producto, cantidad ->

                            agregarCarrito(
                                producto,
                                cantidad
                            )
                        }
                    )
                }

                // ====================================
                // DETALLE DEL PRODUCTO
                // ====================================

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

                            onAgregar = { cantidad ->

                                agregarCarrito(
                                    producto,
                                    cantidad
                                )
                            },

                            onCarrito = {
                                pantalla = Pantalla.CARRITO
                            }
                        )
                    }
                }

                // ====================================
                // CARRITO
                // ====================================

                Pantalla.CARRITO -> {

                    PantallaCarrito(
                        productos =
                            carrito.values.toList(),

                        onVolver = {
                            volver()
                        },

                        onCantidad = {
                                id, nueva ->

                            val anterior = carrito[id]

                            if (
                                anterior != null &&
                                validarCantidad(
                                    anterior.producto,
                                    nueva
                                ) == null
                            ) {

                                carrito[id] = anterior.copy(
                                    cantidad = nueva
                                )
                            }
                        },

                        onObservaciones = {
                                id, texto ->

                            val anterior = carrito[id]

                            if (anterior != null) {

                                carrito[id] = anterior.copy(
                                    observaciones = texto
                                )
                            }
                        },

                        onEliminar = { id ->
                            carrito.remove(id)
                        }
                    )
                }

                // ====================================
                // CREAR PEDIDO
                // ====================================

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

                            onEnviar = {
                                    datos, pagarAnticipo ->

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

                                                    productos =
                                                        carrito.values.map {
                                                                item ->

                                                            ProductoPedidoRequest(
                                                                id_producto =
                                                                    item.producto.id_producto,

                                                                cantidad_kg =
                                                                    item.cantidad,

                                                                observaciones =
                                                                    item.observaciones.ifBlank {
                                                                        null
                                                                    }
                                                            )
                                                        },

                                                    flujo_pago =
                                                        if (pagarAnticipo) {
                                                            "mercadopago"
                                                        } else {
                                                            null
                                                        },

                                                    pagar_anticipo =
                                                        pagarAnticipo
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

                                                pedidoTerminado =
                                                    respuesta.data

                                                errorPago = null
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
                                                        " Comprueba en Laravel si " +
                                                        "el pedido ya se registró " +
                                                        "antes de intentarlo nuevamente."

                                        } finally {

                                            enviandoPedido = false
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                // ====================================
                // CONFIRMACION Y MERCADO PAGO
                // ====================================

                Pantalla.CONFIRMACION -> {

                    PantallaConfirmacion(
                        pedido = pedidoTerminado,

                        cargandoPago = iniciandoPago,
                        errorPago = errorPago,

                        consultandoEstado =
                            consultandoEstado,

                        errorConsulta = errorConsulta,

                        // Consultar directamente a Laravel.
                        onConsultarEstado = {
                            verificarPago()
                        },

                        // =================================
                        // ABRIR MERCADO PAGO
                        // =================================

                        onPagar = {

                            if (!iniciandoPago) {

                                val pedido = pedidoTerminado

                                if (pedido != null) {

                                    scope.launch {

                                        iniciandoPago = true
                                        errorPago = null

                                        try {

                                            val respuesta =
                                                withContext(
                                                    Dispatchers.IO
                                                ) {

                                                    val esInvitado =
                                                        pedido.tipo_cliente
                                                            ?.equals(
                                                                "Invitado",
                                                                ignoreCase = true
                                                            )
                                                            ?: token.isNullOrBlank()

                                                    if (esInvitado) {

                                                        val secreto =
                                                            pedido.token_seguimiento

                                                        if (
                                                            secreto.isNullOrBlank()
                                                        ) {

                                                            throw IllegalStateException(
                                                                "No se encontró el token " +
                                                                        "del pedido invitado. " +
                                                                        "No crees otro pedido."
                                                            )
                                                        }

                                                        ApiClient.api
                                                            .iniciarPagoInvitado(
                                                                IniciarPagoInvitadoRequest(
                                                                    folio =
                                                                        pedido.folio,

                                                                    token_seguimiento =
                                                                        secreto
                                                                )
                                                            )

                                                    } else {

                                                        val actual = token
                                                            ?: throw IllegalStateException(
                                                                "Debes iniciar sesión " +
                                                                        "para realizar este pago."
                                                            )

                                                        ApiClient.api
                                                            .iniciarPagoCliente(
                                                                "Bearer $actual",
                                                                pedido.id_pedido_app
                                                            )
                                                    }
                                                }

                                            val enlace =
                                                respuesta.obtenerCheckoutUrl()

                                            if (
                                                !respuesta.ok ||
                                                enlace.isNullOrBlank()
                                            ) {

                                                throw IllegalStateException(
                                                    respuesta.mensaje
                                                        ?: "Mercado Pago no devolvió " +
                                                        "un enlace de pago."
                                                )
                                            }

                                            // =================================
                                            // VALIDAR ENLACE HTTPS
                                            // =================================

                                            val uri = Uri.parse(enlace)

                                            val host =
                                                uri.host?.lowercase() ?: ""

                                            val dominioSeguro =
                                                listOf(
                                                    "mercadopago.com.mx",
                                                    "mercadopago.com"
                                                ).any { dominio ->

                                                    host == dominio ||
                                                            host.endsWith(".$dominio")
                                                }

                                            if (
                                                uri.scheme != "https" ||
                                                !dominioSeguro
                                            ) {

                                                throw IllegalStateException(
                                                    "El enlace de Mercado Pago " +
                                                            "no es válido."
                                                )
                                            }

                                            // =================================
                                            // ABRIR NAVEGADOR
                                            // =================================

                                            val intent = Intent(
                                                Intent.ACTION_VIEW,
                                                uri
                                            ).addCategory(
                                                Intent.CATEGORY_BROWSABLE
                                            )

                                            contexto.startActivity(intent)

                                        } catch (
                                            e: IllegalStateException
                                        ) {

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

                        // =================================
                        // VOLVER AL CATALOGO
                        // =================================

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
