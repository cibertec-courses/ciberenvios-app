package edu.pe.cibertec.ciberenvios.data

import androidx.annotation.StringRes
import edu.pe.cibertec.ciberenvios.R
import java.math.BigDecimal

object Validacion {

    private val PESO_MAXIMO = BigDecimal("30")
    private val DNI = Regex("[0-9]{8}")
    private val CELULAR = Regex("9[0-9]{8}")

    @StringRes
    fun peso(texto: String): Int? {
        val peso = texto.toBigDecimalOrNull() ?: BigDecimal.ZERO
        return when {
            peso <= BigDecimal.ZERO -> R.string.error_peso_cero
            peso > PESO_MAXIMO -> R.string.error_peso_maximo
            else -> null
        }
    }

    @StringRes
    fun destinatario(texto: String): Int? =
        if (texto.isBlank()) R.string.error_destinatario else null

    @StringRes
    fun dni(texto: String): Int? =
        if (DNI.matches(texto)) null else R.string.error_dni

    @StringRes
    fun celular(texto: String): Int? =
        if (CELULAR.matches(texto)) null else R.string.error_celular

    @StringRes
    fun direccion(texto: String, entrega: Entrega): Int? =
        if (entrega == Entrega.DOMICILIO && texto.isBlank()) R.string.error_direccion else null

    @StringRes
    fun anulacion(estado: Estado): Int? = when (estado) {
        Estado.REGISTRADO -> null
        Estado.ANULADO -> R.string.error_ya_anulado
        Estado.EN_CAMINO, Estado.ENTREGADO -> R.string.error_no_anulable
    }
}
