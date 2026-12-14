package edu.pe.cibertec.ciberenvios.data

import java.math.BigDecimal
import java.time.LocalDate

fun enviosIniciales(hoy: LocalDate): List<Envio> = listOf(
    Envio(
        codigo = "ENV-198342",
        solicitud = solicitud("Luis Ramos", "45879632", "956321478", Destino.AREQUIPA, "2"),
        estado = Estado.ENTREGADO,
        registrado = hoy.minusDays(9),
        actualizado = hoy.minusDays(5)
    ),
    Envio(
        codigo = "ENV-201877",
        solicitud = solicitud("Rosa Quispe", "40215768", "945876321", Destino.IQUITOS, "5.2"),
        estado = Estado.ANULADO,
        registrado = hoy.minusDays(5),
        actualizado = hoy.minusDays(5)
    ),
    Envio(
        codigo = "ENV-204518",
        solicitud = solicitud("Maria Torres", "71234567", "934567812", Destino.CUSCO, "3.5"),
        estado = Estado.EN_CAMINO,
        registrado = hoy.minusDays(2),
        actualizado = hoy.minusDays(1)
    )
)

private fun solicitud(
    destinatario: String, dni: String, celular: String, destino: Destino, peso: String
): Solicitud {
    val kilos = BigDecimal(peso)
    return Solicitud(
        usuario = "ana",
        destinatario = destinatario,
        dni = dni,
        celular = celular,
        destino = destino,
        peso = kilos,
        servicio = Servicio.ESTANDAR,
        entrega = Entrega.AGENCIA,
        direccion = "",
        pago = Pago.YAPE,
        monto = cotizar(destino, kilos, Servicio.ESTANDAR).total
    )
}
