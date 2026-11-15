
package com.carniceria7hermanos.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

// ========================================
// CATALOGO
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
// PEDIDOS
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
    val flujo_pago: String? = null,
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
    val checkout_url: String? = null,
    val data: DatosInicioPago? = null
) {
    fun obtenerCheckoutUrl(): String? {
        return data?.checkout_url ?: checkout_url
    }
}

// ========================================
// CLIENTES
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
// API DE LARAVEL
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

    // ====================================
    // INICIAR PAGOS
    // ====================================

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
    // CONSULTAR ESTADO DE PAGO
    // ====================================

    @GET("api/app/pagos/cliente/{id}/estado")
    suspend fun consultarEstadoPagoCliente(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Int
    ): PedidoResponse

    @POST("api/app/pagos/invitado/estado")
    suspend fun consultarEstadoPagoInvitado(
        @Body datos: IniciarPagoInvitadoRequest
    ): PedidoResponse

    // ====================================
    // AUTENTICACION
    // ====================================

    @POST("api/app/clientes/registro")
    suspend fun registrarCliente(
        @Body datos: RegistroRequest
    ): SesionResponse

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
// CONEXION DESDE ANDROID
// ========================================

object ApiClient {

    // Para el emulador de Android Studio.
    private const val BASE_URL =
        "http://10.0.2.2:8000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(ApiService::class.java)
    }
}
