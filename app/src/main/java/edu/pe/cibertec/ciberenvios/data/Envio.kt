package edu.pe.cibertec.ciberenvios.data

import androidx.annotation.ColorRes
import edu.pe.cibertec.ciberenvios.R
import java.math.BigDecimal
import java.time.LocalDate

enum class Estado(val nombre: String, val avance: Int, @param:ColorRes val color: Int) {
    REGISTRADO("Registrado", 10, R.color.texto),
    EN_CAMINO("En camino", 55, R.color.naranja_oscuro),
    ENTREGADO("Entregado", 100, R.color.verde),
    ANULADO("Anulado", 0, R.color.rojo);

    val enCurso: Boolean get() = this == REGISTRADO || this == EN_CAMINO
}

// fecha null = todavía no pasa por ese punto
data class Hito(val estado: Estado, val lugar: Lugar, val fecha: LocalDate?)

data class Solicitud(
    val usuario: String,
    val destinatario: String,
    val dni: String,
    val celular: String,
    val destino: Destino,
    val peso: BigDecimal,
    val servicio: Servicio,
    val entrega: Entrega,
    val direccion: String,
    val pago: Pago,
    val monto: BigDecimal
)

data class Envio(
    val codigo: String,
    val solicitud: Solicitud,
    val estado: Estado,
    val registrado: LocalDate,
    val actualizado: LocalDate
) {
    val destino: Destino get() = solicitud.destino

    val llegada: LocalDate get() = registrado.plusDays(solicitud.servicio.dias)

    val ubicacion: Lugar
        get() = when (estado) {
            Estado.REGISTRADO, Estado.ANULADO -> ORIGEN
            Estado.EN_CAMINO -> destino.escala
            Estado.ENTREGADO -> destino.lugar
        }

    val historial: List<Hito>
        get() {
            val inicio = Hito(Estado.REGISTRADO, ORIGEN, registrado)
            if (estado == Estado.ANULADO) {
                return listOf(inicio, Hito(Estado.ANULADO, ORIGEN, actualizado))
            }
            val salida = registrado.plusDays(1).takeIf { estado != Estado.REGISTRADO }
            val entrega = actualizado.takeIf { estado == Estado.ENTREGADO }
            return listOf(
                inicio,
                Hito(Estado.EN_CAMINO, destino.escala, salida),
                Hito(Estado.ENTREGADO, destino.lugar, entrega)
            )
        }
}
