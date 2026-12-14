package edu.pe.cibertec.ciberenvios.data

data class Agencia(
    val ciudad: Destino,
    val lugar: Lugar,
    val direccion: String,
    val horario: String
)

private const val LUNES_A_SABADO = "Lunes a sábado, 8:00 a 20:00"
private const val TODOS_LOS_DIAS = "Todos los días, 7:00 a 21:00"

val AGENCIAS = listOf(
    Agencia(Destino.LIMA, Lugar("La Victoria", -12.0631, -77.0286), "Av. 28 de Julio 1565", TODOS_LOS_DIAS),
    Agencia(Destino.LIMA, Lugar("Miraflores", -12.1266, -77.0296), "Av. José Larco 812", LUNES_A_SABADO),
    Agencia(Destino.LIMA, Lugar("Los Olivos", -11.9917, -77.0707), "Av. Carlos Izaguirre 1120", LUNES_A_SABADO),
    Agencia(Destino.AREQUIPA, Lugar("Cercado", -16.4022, -71.5312), "Av. Goyeneche 310", TODOS_LOS_DIAS),
    Agencia(Destino.AREQUIPA, Lugar("Cayma", -16.3895, -71.5486), "Av. Ejército 704", LUNES_A_SABADO),
    Agencia(Destino.CUSCO, Lugar("Centro", -13.5236, -71.9737), "Av. El Sol 602", TODOS_LOS_DIAS),
    Agencia(Destino.IQUITOS, Lugar("Centro", -3.7502, -73.2466), "Jr. Próspero 745", LUNES_A_SABADO)
)
