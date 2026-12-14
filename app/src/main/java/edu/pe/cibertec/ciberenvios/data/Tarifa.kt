package edu.pe.cibertec.ciberenvios.data

import java.math.BigDecimal
import java.math.RoundingMode

enum class Servicio(val nombre: String, val dias: Long, val recargo: BigDecimal) {
    ESTANDAR("Estándar", 4, BigDecimal.ZERO),
    EXPRES("Exprés", 2, BigDecimal("10.00"))
}

enum class Entrega(val nombre: String, val recargo: BigDecimal) {
    AGENCIA("Recojo en agencia", BigDecimal.ZERO),
    DOMICILIO("Entrega a domicilio", BigDecimal("5.00"))
}

enum class Pago(val nombre: String) {
    YAPE("Yape"),
    TARJETA("Tarjeta"),
    EFECTIVO("Efectivo en agencia")
}

object Cupon {
    private const val CODIGO = "ENVIO10"
    private val PORCENTAJE = BigDecimal("0.10")

    fun esValido(texto: String): Boolean = texto.trim().equals(CODIGO, ignoreCase = true)

    fun descuento(monto: BigDecimal): BigDecimal =
        (monto * PORCENTAJE).setScale(2, RoundingMode.HALF_UP)
}

data class Cotizacion(
    val tarifa: BigDecimal,
    val servicio: BigDecimal,
    val entrega: BigDecimal,
    val descuento: BigDecimal
) {
    val total: BigDecimal get() = tarifa + servicio + entrega - descuento
}

fun cotizar(
    destino: Destino,
    peso: BigDecimal,
    servicio: Servicio,
    entrega: Entrega = Entrega.AGENCIA,
    conCupon: Boolean = false
): Cotizacion {
    val tarifa = tarifaPorPeso(destino, peso)
    val subtotal = tarifa + servicio.recargo + entrega.recargo
    return Cotizacion(
        tarifa = tarifa,
        servicio = servicio.recargo,
        entrega = entrega.recargo,
        descuento = if (conCupon) Cupon.descuento(subtotal) else BigDecimal.ZERO
    )
}

// después del primer kilo se cobra por kilo o fracción
private fun tarifaPorPeso(destino: Destino, peso: BigDecimal): BigDecimal {
    val kilosCobrados = peso.setScale(0, RoundingMode.CEILING)
    val adicionales = (kilosCobrados - BigDecimal.ONE).max(BigDecimal.ZERO)
    return destino.primerKilo + destino.kiloAdicional * adicionales
}
