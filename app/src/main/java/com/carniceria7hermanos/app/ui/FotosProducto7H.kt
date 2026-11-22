package com.carniceria7hermanos.app.ui

import com.carniceria7hermanos.app.R
import com.carniceria7hermanos.app.data.ProductoDto

// Las fotos son las mismas que ya instalaste en drawable-nodpi.
// Se usa id_producto, no el orden de la lista ni la URL de Laravel.
internal fun fotoProducto7H(producto: ProductoDto): Int = when (producto.id_producto) {
    1 -> R.drawable.mp_bistec_de_res
    2 -> R.drawable.mp_carne_molida_de_res
    3 -> R.drawable.mp_diezmillo_de_res
    4 -> R.drawable.mp_arrachera_marinada
    5 -> R.drawable.mp_rib_eye
    6 -> R.drawable.mp_new_york_steak
    7 -> R.drawable.mp_chuleta_de_cerdo
    8 -> R.drawable.mp_costilla_de_cerdo
    9 -> R.drawable.mp_pierna_de_cerdo
    10 -> R.drawable.mp_lomo_de_cerdo
    11 -> R.drawable.mp_pechuga_de_pollo
    12 -> R.drawable.mp_pierna_y_muslo_de_pollo
    13 -> R.drawable.mp_pollo_entero
    14 -> R.drawable.mp_chorizo
    15 -> R.drawable.mp_tocino
    16 -> R.drawable.mp_salchicha_para_asar
    17 -> R.drawable.mp_alitas_marinadas
    18 -> R.drawable.mp_costilla_adobada
    19 -> R.drawable.mp_higado_de_res
    20 -> R.drawable.mp_molleja_de_pollo
    21 -> R.drawable.mp_hamburguesa_congelada
    22 -> R.drawable.mp_nuggets_de_pollo
    23 -> R.drawable.mp_paquete_parrillero_familiar
    24 -> R.drawable.mp_paquete_economico_semanal
    25 -> R.drawable.mp_carbon_para_asador
    26 -> R.drawable.mp_salsa_para_carne_asada
    else -> R.drawable.mp_producto_generico
}
