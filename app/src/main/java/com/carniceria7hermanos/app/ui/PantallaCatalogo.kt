package com.carniceria7hermanos.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as elementosFila
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as elementosCuadricula
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.CategoriaDto
import com.carniceria7hermanos.app.data.ClienteDto
import com.carniceria7hermanos.app.data.ProductoDto
import java.text.Normalizer
import java.util.Locale

// =====================================================
// CATALOGO RENOVADO - CARNICERIA 7 HERMANOS
// Mantiene las mismas funciones y callbacks existentes.
// Las fotografias se cargan desde drawable-nodpi por id_producto.
// Los nombres, precios y existencias vienen de la API de Laravel.
// =====================================================

@Composable
internal fun PantallaCatalogo(
    productos: List<ProductoDto>,
    categorias: List<CategoriaDto>,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    categoriaSeleccionada: Int?,
    onCategoria: (Int?) -> Unit,
    cliente: ClienteDto?,
    cargando: Boolean,
    error: String?,
    cantidadesEnCarrito: Map<Int, Double>,
    onRecargar: () -> Unit,
    onCuenta: () -> Unit,
    onDetalle: (ProductoDto) -> Unit,
    onAgregar: (ProductoDto, Double) -> Unit,
    mostrarPortada: Boolean = true,
    onExplorar: () -> Unit = {}
) {
    var productoParaAgregar by remember {
        mutableStateOf<ProductoDto?>(null)
    }

    val filtrados = remember(productos, busqueda, categoriaSeleccionada) {
        productos.filter { producto ->
            val coincideBusqueda = busqueda.isBlank() ||
                    producto.nombre.contains(busqueda.trim(), ignoreCase = true) ||
                    producto.categoria.contains(busqueda.trim(), ignoreCase = true)

            val coincideCategoria = categoriaSeleccionada == null ||
                    producto.id_categoria == categoriaSeleccionada

            coincideBusqueda && coincideCategoria
        }
    }

    val fondo = Color(0xFFF8F3EE)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
    ) {
        Encabezado(
            titulo = "Carnicería 7 Hermanos",
            subtitulo = "MeatPoint · Calidad en tu mesa",
            onCuenta = onCuenta
        )

        if (cargando) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Rojo)
                    Spacer(Modifier.height(12.dp))
                    Text("Cargando productos...", color = Gris)
                }
            }
        } else if (error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("No pudimos cargar el catálogo", fontWeight = FontWeight.Bold, color = Oscuro)
                    Text(error, color = Gris)
                    Button(
                        onClick = onRecargar,
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                    ) {
                        Text("Intentar de nuevo")
                    }
                }
            }
        } else {
            // Banner corto para conservar espacio para las fotos.
            if (mostrarPortada) {
                BannerCatalogo7H(onExplorar = onExplorar)
            }

            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onBusqueda,
                    modifier = Modifier.weight(1f)
                        .padding(top = 12.dp),
                    label = { Text("Buscar productos") },
                    placeholder = { Text("Bistec, pollo, arrachera...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Vino,
                        focusedLabelColor = Vino,
                        cursorColor = Vino,
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )

                OutlinedButton(
                    onClick = onRecargar,
                    modifier = Modifier.padding(top = 12.dp).size(55.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Vino
                    )
                ) { Text("↻", fontSize = 24.sp) }
            }

            LazyRow(
                modifier = Modifier.padding(top = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoriaFiltro7H(
                        nombre = "Todos",
                        seleccionado = categoriaSeleccionada == null,
                        onClick = { onCategoria(null) }
                    )
                }

                elementosFila(categorias, key = { it.id_categoria }) { categoria ->
                    CategoriaFiltro7H(
                        nombre = categoria.nombre,
                        seleccionado = categoriaSeleccionada == categoria.id_categoria,
                        onClick = { onCategoria(categoria.id_categoria) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Nuestros productos",
                    fontWeight = FontWeight.ExtraBold,
                    color = Oscuro,
                    fontSize = 17.sp
                )
                Text(
                    "${filtrados.size} productos",
                    color = Gris,
                    fontSize = 11.sp
                )
            }

            if (filtrados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No encontramos productos", fontWeight = FontWeight.Bold, color = Oscuro)
                        Spacer(Modifier.height(6.dp))
                        Text("Prueba otra búsqueda o categoría.", color = Gris)
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = {
                            onBusqueda("")
                            onCategoria(null)
                        }) {
                            Text("Ver todos los productos", color = Rojo)
                        }
                    }
                }
            } else {
                // Dos columnas en la mayoria de telefonos.
                // Una columna en pantallas muy estrechas.
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 3.dp,
                        bottom = 22.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    elementosCuadricula(
                        items = filtrados,
                        key = { it.id_producto }
                    ) { producto ->
                        val cantidadCarrito = cantidadesEnCarrito[producto.id_producto] ?: 0.0
                        TarjetaProducto7H(
                            producto = producto,
                            cantidadEnCarrito = cantidadCarrito,
                            onDetalle = { onDetalle(producto) },
                            onAgregar = { productoParaAgregar = producto }
                        )
                    }
                }
            }
        }
    }

    // Mantiene el mismo selector de cantidad del proyecto.
    productoParaAgregar?.let { producto ->
        DialogoAgregarAlCarrito(
            producto = producto,
            cantidadEnCarrito = cantidadesEnCarrito[producto.id_producto] ?: 0.0,
            onCancelar = { productoParaAgregar = null },
            onConfirmar = { cantidad ->
                onAgregar(producto, cantidad)
                productoParaAgregar = null
            }
        )
    }
}

@Composable
private fun BannerCatalogo7H(onExplorar: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(202.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.mp_banner_premium),
            contentDescription = "Selección de carne de Carnicería 7 Hermanos",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.fillMaxHeight().fillMaxWidth(.70f)
                .padding(17.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("CALIDAD PREMIUM", color = Dorado,
                fontSize = 10.sp, fontWeight = FontWeight.Black,
                letterSpacing = 1.sp)
            Spacer(Modifier.height(5.dp))
            Text("Calidad premium\nen tu mesa", color = Color.White,
                fontSize = 25.sp, lineHeight = 28.sp,
                fontWeight = FontWeight.Black)
            Spacer(Modifier.height(6.dp))
            Text("Cortes frescos, seleccionados y listos para ti.",
                color = Color.White.copy(alpha = .92f),
                fontSize = 11.sp, lineHeight = 14.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onExplorar,
                modifier = Modifier.height(35.dp),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Dorado,
                    contentColor = VinoProfundo
                )
            ) { Text("Explorar cortes  ›", fontSize = 11.sp,
                fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun CategoriaFiltro7H(
    nombre: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = {
            Text(
                nombre,
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
            )
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            labelColor = Oscuro,
            selectedContainerColor = Vino,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun TarjetaProducto7H(
    producto: ProductoDto,
    cantidadEnCarrito: Double,
    onDetalle: () -> Unit,
    onAgregar: () -> Unit
) {
    val disponible = (producto.stock - cantidadEnCarrito).coerceAtLeast(0.0)
    val permiteAgregar = if (esUnidadEntera(producto)) {
        disponible >= 1.0
    } else {
        disponible >= 0.01
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(modifier = Modifier.clickable(onClick = onDetalle)) {
                FotoProducto7H(
                    producto = producto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.15f)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(9.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color.White.copy(alpha = 0.94f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        producto.categoria,
                        color = Vino,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!permiteAgregar) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC3B2624))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sin disponibilidad", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    producto.nombre,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 43.dp)
                        .clickable(onClick = onDetalle),
                    color = Oscuro,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "${dinero(producto.precio)} / ${producto.unidad_medida}",
                    color = Rojo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "Stock: ${cantidadTexto(disponible)} ${producto.unidad_medida}",
                    color = Gris,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Button(
                    onClick = onAgregar,
                    enabled = permiteAgregar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(41.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rojo,
                        disabledContainerColor = Color(0xFFD6C9C5)
                    )
                ) {
                    Text(
                        if (permiteAgregar) "Agregar +" else "Agotado",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// =====================================================
// FOTOS LOCALES CON NOMBRES EXACTOS DE MYSQL
// Cada producto tiene su propia imagen: 26 de 26.
// Si se crea un producto nuevo, se muestra una imagen
// neutral, nunca una foto de otra carne.
// =====================================================

@Composable
private fun FotoProducto7H(
    producto: ProductoDto,
    modifier: Modifier = Modifier
) {
    val foto = remember(producto.id_producto, producto.nombre) {
        fotoProducto7H(producto)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(Color(0xFFF0E4DA)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = foto),
            contentDescription = "Imagen de ${producto.nombre}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
