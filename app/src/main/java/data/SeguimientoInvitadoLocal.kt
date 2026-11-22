package com.carniceria7hermanos.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Solo conserva accesos privados cifrados, nunca pedidos ni estados. */
data class ReferenciaPedidoInvitado(
    val folio: String,
    val token_seguimiento: String
)

object SeguimientoInvitadoLocal {
    private const val ALIAS = "carniceria7h.seguimiento.aes.v1"
    private const val ARCHIVO = "accesos_invitado.dat"

    @Synchronized
    fun listar(context: Context): List<ReferenciaPedidoInvitado> = leer(context)

    @Synchronized
    fun guardar(context: Context, referencia: ReferenciaPedidoInvitado) {
        require(referencia.folio.isNotBlank() && referencia.folio.length <= 40)
        require(referencia.token_seguimiento.length == 64)
        val lista = leer(context).filterNot { it.folio == referencia.folio }
        escribir(context, listOf(referencia) + lista)
    }

    @Synchronized
    fun eliminar(context: Context, folio: String) {
        escribir(context, leer(context).filterNot { it.folio == folio })
    }

    private fun archivo(context: Context): AtomicFile = AtomicFile(
        File(context.noBackupFilesDir, ARCHIVO)
    )

    private fun clave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore")
        almacen.load(null)
        (almacen.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
        )
        val parametros = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generador.init(parametros)
        return generador.generateKey()
    }

    private fun leer(context: Context): List<ReferenciaPedidoInvitado> {
        val file = File(context.noBackupFilesDir, ARCHIVO)
        if (!file.exists()) return emptyList()
        val bytes = archivo(context).openRead().use { it.readBytes() }
        require(bytes.size >= 14 && bytes[0] == 1.toByte()) {
            "Formato de seguimiento no reconocido"
        }
        val iv = bytes.copyOfRange(1, 13)
        val cifrado = bytes.copyOfRange(13, bytes.size)
        val aes = Cipher.getInstance("AES/GCM/NoPadding")
        aes.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, iv))
        val json = JSONArray(String(aes.doFinal(cifrado), Charsets.UTF_8))
        return (0 until json.length()).map { i ->
            val item = json.getJSONObject(i)
            ReferenciaPedidoInvitado(
                folio = item.getString("folio"),
                token_seguimiento = item.getString("token")
            )
        }
    }

    private fun escribir(context: Context, lista: List<ReferenciaPedidoInvitado>) {
        val json = JSONArray()
        lista.forEach { ref ->
            json.put(JSONObject().put("folio", ref.folio)
                .put("token", ref.token_seguimiento))
        }
        val aes = Cipher.getInstance("AES/GCM/NoPadding")
        aes.init(Cipher.ENCRYPT_MODE, clave())
        val cifrado = aes.doFinal(json.toString().toByteArray(Charsets.UTF_8))
        val bytes = byteArrayOf(1) + aes.iv + cifrado
        val destino = archivo(context)
        val salida = destino.startWrite()
        try {
            salida.write(bytes)
            destino.finishWrite(salida)
        } catch (e: Exception) {
            destino.failWrite(salida)
            throw e
        }
    }
}
