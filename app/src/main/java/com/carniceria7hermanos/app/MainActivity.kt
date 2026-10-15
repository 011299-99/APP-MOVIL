package com.carniceria7hermanos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.carniceria7hermanos.app.data.ApiClient
import com.carniceria7hermanos.app.data.ClientePedidoRequest
import com.carniceria7hermanos.app.data.PedidoData
import com.carniceria7hermanos.app.data.PedidoInvitadoRequest
import com.carniceria7hermanos.app.data.ProductoDto
import com.carniceria7hermanos.app.data.ProductoPedidoRequest
import com.carniceria7hermanos.app.ui.theme.Carniceria7HermanosTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

enum class PantallaApp {
    BIENVENIDA,
    CATALOGO,
    CARRITO,
    DATOS_CLIENTE,
    CONFIRMACION
}

data class ItemCarrito(
    val producto: ProductoDto,
    val cantidadKg: Double = 1.0,
    val observaciones: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Carniceria7HermanosTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CarniceriaApp()
                }
            }
        }
    }
}

@Composable
fun CarniceriaApp() {
    var pantalla by remember { mutableStateOf(PantallaApp.BIENVENIDA) }
    var productos by remember { mutableStateOf<List<ProductoDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var enviandoPedido by remember { mutableStateOf(false) }
    var pedidoConfirmado by remember { mutableStateOf<PedidoData?>(null) }

    val carrito = remember { mutableStateMapOf<Int, ItemCarrito>() }

    suspend fun cargarCatalogo() {
        cargando = true
        error = null

        try {
            val respuesta = withContext(Dispatchers.IO) {
                ApiClient.api.obtenerCatalogo()
            }

            productos = respuesta.data.productos
        } catch (e: Exception) {
            error = "No se pudo conectar con el catalogo. Revisa que Laravel este encendido."
        } finally {
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarCatalogo()
    }

    val totalCarrito = carrito.values.sumOf { it.producto.precio * it.cantidadKg }

    Scaffold(
        bottomBar = {
            if (pantalla == PantallaApp.CATALOGO || pantalla == PantallaApp.CARRITO) {
                CarritoBar(
                    cantidad = carrito.size,
                    total = totalCarrito,
                    textoBoton = if (pantalla == PantallaApp.CATALOGO) "Ver carrito" else "Continuar",
                    onContinuar = {
                        if (carrito.isNotEmpty()) {
                            pantalla = if (pantalla == PantallaApp.CATALOGO) {
                                PantallaApp.CARRITO
                            } else {
                                PantallaApp.DATOS_CLIENTE
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFF8EF))
                .padding(padding)
        ) {
            when (pantalla) {
                PantallaApp.BIENVENIDA -> BienvenidaScreen(
                    onVerCatalogo = {
                        pantalla = PantallaApp.CATALOGO
                    },
                    onInvitado = {
                        pantalla = PantallaApp.CATALOGO
                    },
                    onLogin = {
                        pantalla = PantallaApp.CATALOGO
                    }
                )
                PantallaApp.CATALOGO -> CatalogoScreen(
                    productos = productos,
                    cargando = cargando,
                    error = error,
                    cantidadCarrito = carrito.size,
                    onRecargar = {
                        cargando = true
                        error = null
                    },
                    onCargarCatalogo = { cargarCatalogo() },
                    onAgregar = { producto ->
                        val existente = carrito[producto.id_producto]
                        carrito[producto.id_producto] = existente?.copy(
                            cantidadKg = existente.cantidadKg + 1.0
                        ) ?: ItemCarrito(producto = producto)
                    }
                )

                PantallaApp.CARRITO -> CarritoScreen(
                    items = carrito.values.toList(),
                    onVolver = { pantalla = PantallaApp.CATALOGO },
                    onSumar = { productoId ->
                        val item = carrito[productoId]
                        if (item != null) {
                            val nuevaCantidad = (item.cantidadKg + 0.5).coerceAtMost(item.producto.stock)
                            carrito[productoId] = item.copy(cantidadKg = nuevaCantidad)
                        }
                    },
                    onRestar = { productoId ->
                        val item = carrito[productoId]
                        if (item != null) {
                            val nuevaCantidad = item.cantidadKg - 0.5
                            if (nuevaCantidad <= 0) {
                                carrito.remove(productoId)
                            } else {
                                carrito[productoId] = item.copy(cantidadKg = nuevaCantidad)
                            }
                        }
                    },
                    onEliminar = { productoId ->
                        carrito.remove(productoId)
                    }
                )

                PantallaApp.DATOS_CLIENTE -> DatosClienteScreen(
                    enviando = enviandoPedido,
                    onVolver = { pantalla = PantallaApp.CARRITO },
                    onEnviarPedido = { cliente ->
                        enviandoPedido = true
                        error = null

                        try {
                            val request = PedidoInvitadoRequest(
                                cliente = cliente,
                                productos = carrito.values.map { item ->
                                    ProductoPedidoRequest(
                                        id_producto = item.producto.id_producto,
                                        cantidad_kg = item.cantidadKg,
                                        observaciones = item.observaciones.ifBlank { null }
                                    )
                                }
                            )

                            val respuesta = withContext(Dispatchers.IO) {
                                ApiClient.api.crearPedidoInvitado(request)
                            }

                            if (respuesta.ok && respuesta.data != null) {
                                pedidoConfirmado = respuesta.data
                                carrito.clear()
                                pantalla = PantallaApp.CONFIRMACION
                            } else {
                                error = respuesta.mensaje
                            }
                        } catch (e: Exception) {
                            error = "No se pudo enviar el pedido. Revisa Laravel e intenta de nuevo."
                        } finally {
                            enviandoPedido = false
                        }
                    },
                    error = error
                )

                PantallaApp.CONFIRMACION -> ConfirmacionScreen(
                    pedido = pedidoConfirmado,
                    onNuevoPedido = {
                        pedidoConfirmado = null
                        pantalla = PantallaApp.CATALOGO
                    }
                )
            }
        }
    }
}

@Composable
fun CatalogoScreen(
    productos: List<ProductoDto>,
    cargando: Boolean,
    error: String?,
    cantidadCarrito: Int,
    onRecargar: () -> Unit,
    onCargarCatalogo: suspend () -> Unit,
    onAgregar: (ProductoDto) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Header7H(
            titulo = "Carniceria 7 Hermanos",
            subtitulo = "Calidad y servicio en tus manos",
            cantidadCarrito = cantidadCarrito,
            onRecargar = onRecargar
        )

        when {
            cargando -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFFB20D12))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando productos...",
                            color = Color(0xFF6C625B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                LaunchedEffect(cargando) {
                    if (cargando) onCargarCatalogo()
                }
            }

            error != null -> {
                EstadoError(
                    mensaje = error,
                    onReintentar = onRecargar
                )
            }

            productos.isEmpty() -> {
                EstadoVacio()
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = "Catalogo disponible",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF211815)
                        )
                        Text(
                            text = "Selecciona los cortes y productos para tu pedido.",
                            color = Color(0xFF6C625B),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    items(productos) { producto ->
                        ProductoCard(
                            producto = producto,
                            onAgregar = { onAgregar(producto) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Header7H(
    titulo: String,
    subtitulo: String,
    cantidadCarrito: Int,
    onRecargar: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF7A0B0B),
                        Color(0xFF211815)
                    )
                )
            )
            .padding(start = 18.dp, end = 14.dp, top = 48.dp, bottom = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "7H",
                    color = Color(0xFF7A0B0B),
                    fontWeight = FontWeight.Black
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = titulo,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = subtitulo,
                    color = Color(0xFFF3C27C),
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (onRecargar != null) {
                IconButton(onClick = onRecargar) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Recargar",
                        tint = Color.White
                    )
                }
            }

            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Carrito",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )

                if (cantidadCarrito > 0) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE33445)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cantidadCarrito.toString(),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductoCard(
    producto: ProductoDto,
    onAgregar: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF8F1E8)),
                contentAlignment = Alignment.Center
            ) {
                if (producto.imagen_url != null) {
                    AsyncImage(
                        model = producto.imagen_url,
                        contentDescription = producto.nombre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = "7H",
                        color = Color(0xFFB20D12),
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = producto.categoria,
                    color = Color(0xFFB8894A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = producto.nombre,
                    color = Color(0xFF211815),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = formatoMoneda.format(producto.precio) + " / " + producto.unidad_medida,
                    color = Color(0xFFB20D12),
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Disponible: ${producto.stock} ${producto.unidad_medida}",
                    color = Color(0xFF6C625B),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onAgregar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB20D12),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Agregar",
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun CarritoScreen(
    items: List<ItemCarrito>,
    onVolver: () -> Unit,
    onSumar: (Int) -> Unit,
    onRestar: (Int) -> Unit,
    onEliminar: (Int) -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    Column(modifier = Modifier.fillMaxSize()) {
        PantallaHeaderSimple(
            titulo = "Tu carrito",
            subtitulo = "Ajusta las cantidades por kilogramo",
            onVolver = onVolver
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items) { item ->
                val subtotal = item.producto.precio * item.cantidadKg

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.producto.nombre,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF211815),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = formatoMoneda.format(item.producto.precio) + " / " + item.producto.unidad_medida,
                                    color = Color(0xFFB20D12),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(onClick = { onEliminar(item.producto.id_producto) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color(0xFFB20D12)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onRestar(item.producto.id_producto) }) {
                                    Text(
                                        text = "-",
                                        color = Color(0xFFB20D12),
                                        fontWeight = FontWeight.Black,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }

                                Text(
                                    text = "${item.cantidadKg} kg",
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF211815)
                                )

                                IconButton(onClick = { onSumar(item.producto.id_producto) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Sumar")
                                }
                            }

                            Text(
                                text = formatoMoneda.format(subtotal),
                                color = Color(0xFFB20D12),
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DatosClienteScreen(
    enviando: Boolean,
    onVolver: () -> Unit,
    onEnviarPedido: suspend (ClientePedidoRequest) -> Unit,
    error: String?
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var fechaEntrega by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var horario by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var validacion by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        PantallaHeaderSimple(
            titulo = "Datos del pedido",
            subtitulo = "Continuar como invitado",
            onVolver = onVolver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Informacion del cliente",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color(0xFF211815)
            )

            CampoTexto(valor = nombre, etiqueta = "Nombre completo") { nombre = it }
            CampoTexto(valor = telefono, etiqueta = "Telefono", tipo = KeyboardType.Phone) { telefono = it }
            CampoTexto(valor = correo, etiqueta = "Correo electronico", tipo = KeyboardType.Email) { correo = it }
            CampoTexto(valor = direccion, etiqueta = "Direccion o referencia de entrega") { direccion = it }
            CampoTexto(valor = fechaEntrega, etiqueta = "Fecha de entrega AAAA-MM-DD") { fechaEntrega = it }
            CampoTexto(valor = horario, etiqueta = "Horario preferido") { horario = it }
            CampoTexto(valor = notas, etiqueta = "Notas del pedido") { notas = it }

            if (validacion != null) {
                Text(
                    text = validacion ?: "",
                    color = Color(0xFFB20D12),
                    fontWeight = FontWeight.Bold
                )
            }

            if (error != null) {
                Text(
                    text = error,
                    color = Color(0xFFB20D12),
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    validacion = when {
                        nombre.isBlank() -> "Escribe tu nombre."
                        telefono.isBlank() -> "Escribe tu telefono."
                        correo.isBlank() -> "Escribe tu correo."
                        else -> null
                    }

                    if (validacion == null) {
                        val cliente = ClientePedidoRequest(
                            nombre = nombre.trim(),
                            telefono = telefono.trim(),
                            correo = correo.trim(),
                            direccion_entrega = direccion.ifBlank { null },
                            tipo_entrega = "Recoger en tienda",
                            fecha_entrega = fechaEntrega.ifBlank { null },
                            horario_entrega = horario.ifBlank { null },
                            notas = notas.ifBlank { null }
                        )

                        kotlinx.coroutines.MainScope().launch {
                            onEnviarPedido(cliente)
                        }
                    }
                },
                enabled = !enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB20D12),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (enviando) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Enviar pedido",
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun CampoTexto(
    valor: String,
    etiqueta: String,
    tipo: KeyboardType = KeyboardType.Text,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = etiqueta != "Notas del pedido",
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        shape = RoundedCornerShape(14.dp)
    )
}

@Composable
fun ConfirmacionScreen(
    pedido: PedidoData?,
    onNuevoPedido: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF7A0B0B), Color(0xFF211815))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pedido recibido",
                    color = Color(0xFF211815),
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tu pedido fue enviado a Carniceria 7 Hermanos.",
                    color = Color(0xFF6C625B)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = pedido?.folio ?: "Sin folio",
                    color = Color(0xFFB20D12),
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text("Total: ${formatoMoneda.format(pedido?.total ?: 0.0)}")
                Text("Anticipo sugerido: ${formatoMoneda.format(pedido?.anticipo ?: 0.0)}")
                Text("Restante: ${formatoMoneda.format(pedido?.restante ?: 0.0)}")

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onNuevoPedido,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB20D12)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Hacer otro pedido",
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaHeaderSimple(
    titulo: String,
    subtitulo: String,
    onVolver: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF7A0B0B), Color(0xFF211815))
                )
            )
            .padding(start = 8.dp, end = 18.dp, top = 48.dp, bottom = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White
                )
            }

            Column {
                Text(
                    text = titulo,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = subtitulo,
                    color = Color(0xFFF3C27C),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun CarritoBar(
    cantidad: Int,
    total: Double,
    textoBoton: String,
    onContinuar: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    Surface(
        color = Color(0xFF211815),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$cantidad productos en carrito",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total estimado: ${formatoMoneda.format(total)}",
                    color = Color(0xFFF3C27C),
                    fontWeight = FontWeight.Black
                )
            }

            Button(
                onClick = onContinuar,
                enabled = cantidad > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE33445),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF6C625B),
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = textoBoton,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun BienvenidaScreen(
    onVerCatalogo: () -> Unit,
    onInvitado: () -> Unit,
    onLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF211815),
                        Color(0xFF7A0B0B),
                        Color(0xFFB20D12)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.logo_7h_bull),
                    contentDescription = "Logo Carniceria 7 Hermanos",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Carniceria 7 Hermanos",
                color = Color.White,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Calidad y servicio en tus manos",
                color = Color(0xFFF3C27C),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Haz tu pedido desde casa y recoge en tienda con anticipo seguro.",
                color = Color.White.copy(alpha = 0.86f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(34.dp))

            Button(
                onClick = onInvitado,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF7A0B0B)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Continuar como invitado",
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE33445),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Iniciar sesion",
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onVerCatalogo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Ver catalogo",
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun EstadoError(
    mensaje: String,
    onReintentar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No se pudo cargar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color(0xFF211815)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensaje,
                color = Color(0xFF6C625B)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onReintentar,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB20D12))
            ) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
fun EstadoVacio() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Sin productos disponibles",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color(0xFF211815)
            )
            Text(
                text = "Cuando haya inventario disponible aparecera aqui.",
                color = Color(0xFF6C625B)
            )
        }
    }
}