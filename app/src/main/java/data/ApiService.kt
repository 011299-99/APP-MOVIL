package com.carniceria7hermanos.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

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

data class ClientePedidoRequest(
    val nombre: String,
    val telefono: String,
    val correo: String,
    val direccion_entrega: String?,
    val tipo_entrega: String,
    val fecha_entrega: String?,
    val horario_entrega: String?,
    val notas: String?
)

data class ProductoPedidoRequest(
    val id_producto: Int,
    val cantidad_kg: Double,
    val observaciones: String?
)

data class PedidoInvitadoRequest(
    val cliente: ClientePedidoRequest,
    val productos: List<ProductoPedidoRequest>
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
    val estado_pedido: String
)

interface ApiService {
    @GET("api/app/catalogo")
    suspend fun obtenerCatalogo(): CatalogoResponse

    @POST("api/app/pedidos/invitado")
    suspend fun crearPedidoInvitado(
        @Body pedido: PedidoInvitadoRequest
    ): PedidoResponse
}

object ApiClient {
    private const val BASE_URL = "http://192.168.1.103:8000/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}