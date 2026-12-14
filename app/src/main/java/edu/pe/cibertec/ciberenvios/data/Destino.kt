package edu.pe.cibertec.ciberenvios.data

import java.math.BigDecimal

data class Lugar(val nombre: String, val latitud: Double, val longitud: Double)

val ORIGEN = Lugar("Lima", -12.0464, -77.0428)

enum class Destino(
    val lugar: Lugar,
    val escala: Lugar,
    val primerKilo: BigDecimal,
    val kiloAdicional: BigDecimal
) {
    LIMA(
        Lugar("Lima", -12.1211, -77.0297), Lugar("San Isidro", -12.0975, -77.0365),
        BigDecimal("8.00"), BigDecimal("2.00")
    ),
    AREQUIPA(
        Lugar("Arequipa", -16.4090, -71.5375), Lugar("Nasca", -14.8294, -74.9431),
        BigDecimal("12.00"), BigDecimal("3.50")
    ),
    CUSCO(
        Lugar("Cusco", -13.5320, -71.9675), Lugar("Ica", -14.0678, -75.7286),
        BigDecimal("14.00"), BigDecimal("4.00")
    ),
    IQUITOS(
        Lugar("Iquitos", -3.7437, -73.2516), Lugar("Tarapoto", -6.4870, -76.3597),
        BigDecimal("20.00"), BigDecimal("6.00")
    );

    val nombre: String get() = lugar.nombre
}
