package edu.pe.cibertec.ciberenvios.ui

import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Locale.US para que siempre salga 22.50 y no 22,50
object Formato {

    private val FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

    fun soles(monto: BigDecimal): String = String.format(Locale.US, "S/ %,.2f", monto)

    fun recargo(monto: BigDecimal): String = "+ ${soles(monto)}"

    fun kilos(peso: BigDecimal): String = "${peso.stripTrailingZeros().toPlainString()} kg"

    fun fecha(fecha: LocalDate): String = fecha.format(FECHA)
}
