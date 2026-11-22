package com.carniceria7hermanos.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// ========================================
// CATALOGO DE PRODUCTOS
// ========================================

data class CatalogoResponse(
    val ok: Boolean,
    val mensaje: String,
    val data: CatalogoData
)

data class CatalogoData(
    val categorias: List<CategoriaDto>,
    val productos: List<ProductoDto>
)

data class CategoriaDto(
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String?,
    val imagen_url: String?
)

data class ProductoDto(
    val id_producto: Int,
    val id_categoria: Int,
    val categoria: String,
    val nombre: String,
    val descripcion: String?,
    val precio: Double,
    val stock: Double,
    val stock_minimo: Double,
    val unidad_medida: String,
    val imagen_url: String?
)

// ========================================
// PEDIDOS DE CLIENTES
// ========================================

data class ClientePedidoRequest(
    val nombre: String,
    val telefono: String,
    val correo: String,
    val direccion_entrega: String?,
    val tipo_entrega: String,
    val fecha_entrega: String?,
    val horario_entrega: String?,
    val notas: String?,
    val whatsapp_autorizado: Boolean = false
)

data class ProductoPedidoRequest(
    val id_producto: Int,
    val cantidad_kg: Double,
    val observaciones: String?
)

data class PedidoInvitadoRequest(
    val cliente: ClientePedidoRequest,
    val productos: List<ProductoPedidoRequest>,
    // Laravel exige el flujo mercadopago al crear pedidos con anticipo.
    val flujo_pago: String? = null,
    // Para registrados: true = anticipo; false = pagar al recibir.
    val pagar_anticipo: Boolean = false
)

data class PedidoResponse(
    val ok: Boolean,
    val mensaje: String,
    val data: PedidoData?
)

data class PedidoData(
    val id_pedido_app: Int,
    val folio: String,
    val subtotal: Double,
    val porcentaje_anticipo: Double,
    val anticipo: Double,
    val restante: Double,
    val total: Double,
    val estado_pago: String,
    val estado_pedido: String,
    val pago_requerido: Boolean? = null,
    val tipo_cliente: String? = null,
    val anticipo_pagado: Double? = null,
    val saldo_pendiente: Double? = null,
    // Secreto solo para reabrir el pago de un pedido invitado.
    // No mostrar en pantalla ni escribir en logs.
    val token_seguimiento: String? = null
)

// ========================================
// MERCADO PAGO
// ========================================

data class IniciarPagoInvitadoRequest(
    val folio: String,
    val token_seguimiento: String
)

data class DatosInicioPago(
    val checkout_url: String? = null,
    val orden_id: String? = null
)

data class InicioPagoResponse(
    val ok: Boolean,
    val mensaje: String? = null,
    // Acepta ambas estructuras habituales de respuesta.
    val checkout_url: String? = null,
    val data: DatosInicioPago? = null
) {
    fun obtenerCheckoutUrl(): String? = data?.checkout_url ?: checkout_url
}

// ========================================
// RECUPERAR SEGUIMIENTO EN OTRO DISPOSITIVO
// ========================================

data class SolicitudCodigoInvitado(val folio: String)

data class VerificacionCodigoInvitado(
    val folio: String,
    val codigo: String
)

data class RespuestaCodigoInvitado(
    val ok: Boolean,
    val mensaje: String? = null
)

data class AccesoInvitadoRecuperado(
    val folio: String,
    val token_seguimiento: String
)

data class RespuestaRecuperarInvitado(
    val ok: Boolean,
    val mensaje: String? = null,
    val data: AccesoInvitadoRecuperado? = null
)

// ========================================
// CLIENTES REGISTRADOS
// ========================================

data class ClienteDto(
    val id_cliente_app: Int,
    val nombre: String,
    val telefono: String,
    val correo: String
)

data class RegistroRequest(
    val nombre: String,
    val telefono: String,
    val correo: String,
    val contrasena: String,
    val contrasena_confirmation: String
)

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class SesionData(
    val cliente: ClienteDto,
    val token: String,
    val tipo_token: String
)

data class SesionResponse(
    val ok: Boolean,
    val mensaje: String,
    val data: SesionData?
)

data class PerfilData(
    val cliente: ClienteDto
)

data class PerfilResponse(
    val ok: Boolean,
    val data: PerfilData
)

data class MensajeResponse(
    val ok: Boolean,
    val mensaje: String
)

// ========================================
// RECUPERACION DE CONTRASENA POR CORREO
// ========================================

data class SolicitarRecuperacionClienteRequest(
    val correo: String
)

data class RestablecerContrasenaClienteRequest(
    val correo: String,
    val codigo: String,
    val contrasena: String,
    val contrasena_confirmation: String
)

data class RecuperacionClienteResponse(
    val ok: Boolean,
    val mensaje: String
)

// ========================================
// HISTORIAL Y DETALLE DE PEDIDOS REGISTRADOS
// ========================================

data class MisPedidosResponse(
    val ok: Boolean,
    val mensaje: String? = null,
    val data: MisPedidosData? = null
)

data class MisPedidosData(
    val pedidos: List<PedidoHistorialDto> = emptyList(),
    val paginacion: PaginacionPedidosDto? = null
)

data class PaginacionPedidosDto(
    val pagina_actual: Int = 1,
    val total_paginas: Int = 1,
    val por_pagina: Int = 10,
    val total_registros: Int = 0,
    val hay_mas: Boolean = false
)

data class PedidoHistorialDto(
    val id_pedido_app: Int,
    val folio: String,
    val fecha_pedido: String? = null,
    val fecha_entrega: String? = null,
    val horario_entrega: String? = null,
    val tipo_entrega: String? = null,
    val direccion_entrega: String? = null,
    val notas_cliente: String? = null,
    val cantidad_productos: Int? = null,
    val subtotal: Double = 0.0,
    val porcentaje_anticipo: Double = 0.0,
    val anticipo: Double = 0.0,
    val anticipo_elegido: Boolean = false,
    val anticipo_pagado: Double = 0.0,
    val restante: Double = 0.0,
    val saldo_pendiente: Double = 0.0,
    val total: Double = 0.0,
    val estado_pago: String? = null,
    val estado_pedido: String? = null,
    val pago_requerido: Boolean = false,
    val pago_verificado_en: String? = null,
    val fecha_actualizacion_estado: String? = null,
    val productos: List<ProductoDetallePedidoDto>? = null
)

data class ProductoDetallePedidoDto(
    val id_producto: Int,
    val nombre_producto: String? = null,
    val cantidad_kg: Double = 0.0,
    val precio_unitario: Double = 0.0,
    val subtotal: Double = 0.0,
    val observaciones: String? = null
)

data class DetallePedidoResponse(
    val ok: Boolean,
    val mensaje: String? = null,
    val data: PedidoHistorialDto? = null
)

// ========================================
// SERVICIOS DE LA API DE LARAVEL
// ========================================

interface ApiService {
    @GET("api/app/catalogo")
    suspend fun obtenerCatalogo(): CatalogoResponse

    @POST("api/app/pedidos/invitado")
    suspend fun crearPedidoInvitado(
        @Body pedido: PedidoInvitadoRequest
    ): PedidoResponse

    @POST("api/app/pedidos/cliente")
    suspend fun crearPedidoCliente(
        @Header("Authorization") autorizacion: String,
        @Body pedido: PedidoInvitadoRequest
    ): PedidoResponse

    // Pedidos de la cuenta autenticada (Laravel/MySQL).
    @GET("api/app/pedidos/mis-pedidos")
    suspend fun obtenerMisPedidos(
        @Header("Authorization") autorizacion: String,
        @Query("page") pagina: Int = 1,
        @Query("por_pagina") porPagina: Int = 10
    ): MisPedidosResponse

    @GET("api/app/pedidos/mis-pedidos/{id}")
    suspend fun obtenerDetallePedido(
        @Header("Authorization") autorizacion: String,
        @Path("id") idPedido: Int
    ): DetallePedidoResponse

    // Seguimiento de invitado: exige folio y token privado.
    @POST("api/app/pedidos/invitado/seguimiento")
    suspend fun obtenerDetalleInvitado(
        @Body datos: IniciarPagoInvitadoRequest
    ): DetallePedidoResponse

    // Recuperar el token privado tras verificar el correo original del pedido.
    @POST("api/app/pedidos/invitado/correo/solicitar")
    suspend fun solicitarCodigoInvitado(
        @Body datos: SolicitudCodigoInvitado
    ): RespuestaCodigoInvitado

    @POST("api/app/pedidos/invitado/correo/verificar")
    suspend fun verificarCodigoInvitado(
        @Body datos: VerificacionCodigoInvitado
    ): RespuestaRecuperarInvitado

    @POST("api/app/pagos/invitado/iniciar")
    suspend fun iniciarPagoInvitado(
        @Body datos: IniciarPagoInvitadoRequest
    ): InicioPagoResponse

    @POST("api/app/pagos/cliente/{id}/iniciar")
    suspend fun iniciarPagoCliente(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): InicioPagoResponse

    // ====================================
    // CONSULTAR ESTADO REAL DESDE LARAVEL
    // ====================================

    // Solo el propietario registrado puede consultar el pedido.
    @GET("api/app/pagos/cliente/{id}/estado")
    suspend fun consultarEstadoPagoCliente(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): PedidoResponse

    // El invitado necesita el folio y su token privado.
    @POST("api/app/pagos/invitado/estado")
    suspend fun consultarEstadoPagoInvitado(
        @Body datos: IniciarPagoInvitadoRequest
    ): PedidoResponse

    @POST("api/app/clientes/registro")
    suspend fun registrarCliente(
        @Body datos: RegistroRequest
    ): SesionResponse

    // Recuperacion de contrasena: no requiere iniciar sesion.
    @POST("api/app/clientes/recuperar-contrasena/solicitar")
    suspend fun solicitarRecuperacionCliente(
        @Body datos: SolicitarRecuperacionClienteRequest
    ): RecuperacionClienteResponse

    @POST("api/app/clientes/recuperar-contrasena/restablecer")
    suspend fun restablecerContrasenaCliente(
        @Body datos: RestablecerContrasenaClienteRequest
    ): RecuperacionClienteResponse

    @POST("api/app/clientes/login")
    suspend fun iniciarSesion(
        @Body datos: LoginRequest
    ): SesionResponse

    @GET("api/app/clientes/perfil")
    suspend fun obtenerPerfil(
        @Header("Authorization") autorizacion: String
    ): PerfilResponse

    @POST("api/app/clientes/logout")
    suspend fun cerrarSesion(
        @Header("Authorization") autorizacion: String
    ): MensajeResponse
}

// ========================================
// CONEXION DE ANDROID CON LARAVEL
// ========================================

object ApiClient {
    // En emulador Android Studio, 10.0.2.2 apunta a la PC.
    // Para telefono fisico, colocar IP local accesible de la PC.
    private const val BASE_URL = "http://10.0.2.2:8000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
