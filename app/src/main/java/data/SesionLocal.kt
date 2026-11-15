
package com.carniceria7hermanos.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// ========================================
// ADMINISTRACION DE SESION DEL CLIENTE
// ========================================

object SesionLocal {

    // Archivo donde se guarda el token cifrado
    private const val ARCHIVO =
        "carniceria_sesion_segura"

    // Nombre del dato almacenado
    private const val CLAVE_PREF =
        "token_cifrado"

    // Nombre de la clave en Android Keystore
    private const val ALIAS =
        "carniceria_7h_token_aes"

    // Algoritmo de cifrado
    private const val TRANSFORMACION =
        "AES/GCM/NoPadding"

    // ====================================
    // OBTENER O GENERAR CLAVE SEGURA
    // ====================================

    private fun obtenerLlave(): SecretKey {

        val almacen = KeyStore.getInstance(
            "AndroidKeyStore"
        ).apply {
            load(null)
        }

        // Si ya existe una clave, reutilizarla
        val existente = almacen.getKey(
            ALIAS,
            null
        ) as? SecretKey

        if (existente != null) {
            return existente
        }

        // Crear nueva clave de cifrado
        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val configuracion =
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(
                    KeyProperties.BLOCK_MODE_GCM
                )
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .build()

        generador.init(configuracion)

        return generador.generateKey()
    }

    // ====================================
    // GUARDAR TOKEN DEL CLIENTE
    // ====================================

    fun guardar(
        contexto: Context,
        token: String
    ) {

        val cifrador = Cipher.getInstance(
            TRANSFORMACION
        )

        cifrador.init(
            Cipher.ENCRYPT_MODE,
            obtenerLlave()
        )

        // Convertir el token en bytes
        val datos = token.toByteArray(
            Charsets.UTF_8
        )

        // Cifrar token
        val tokenCifrado = cifrador.doFinal(
            datos
        )

        // Guardar IV junto al token cifrado
        val resultado =
            cifrador.iv + tokenCifrado

        val valorGuardado =
            Base64.encodeToString(
                resultado,
                Base64.NO_WRAP
            )

        // Guardar en preferencias privadas
        contexto.getSharedPreferences(
            ARCHIVO,
            Context.MODE_PRIVATE
        )
            .edit()
            .putString(
                CLAVE_PREF,
                valorGuardado
            )
            .apply()
    }

    // ====================================
    // LEER TOKEN GUARDADO
    // ====================================

    fun leer(
        contexto: Context
    ): String? {

        val preferencias =
            contexto.getSharedPreferences(
                ARCHIVO,
                Context.MODE_PRIVATE
            )

        val valorGuardado =
            preferencias.getString(
                CLAVE_PREF,
                null
            ) ?: return null

        return try {

            val datos = Base64.decode(
                valorGuardado,
                Base64.NO_WRAP
            )

            // Los primeros 12 bytes son el IV
            require(datos.size > 12)

            val iv = datos.copyOfRange(
                0,
                12
            )

            val tokenCifrado = datos.copyOfRange(
                12,
                datos.size
            )

            val descifrador = Cipher.getInstance(
                TRANSFORMACION
            )

            descifrador.init(
                Cipher.DECRYPT_MODE,
                obtenerLlave(),
                GCMParameterSpec(
                    128,
                    iv
                )
            )

            // Recuperar token original
            val tokenOriginal =
                descifrador.doFinal(
                    tokenCifrado
                )

            String(
                tokenOriginal,
                Charsets.UTF_8
            )

        } catch (e: Exception) {

            // Eliminar token que ya no pueda leerse
            borrar(contexto)

            null
        }
    }

    // ====================================
    // BORRAR SESION DEL CLIENTE
    // ====================================

    fun borrar(
        contexto: Context
    ) {

        contexto.getSharedPreferences(
            ARCHIVO,
            Context.MODE_PRIVATE
        )
            .edit()
            .remove(CLAVE_PREF)
            .apply()
    }
}
