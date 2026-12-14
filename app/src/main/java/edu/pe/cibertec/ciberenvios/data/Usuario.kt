package edu.pe.cibertec.ciberenvios.data

data class Usuario(
    val usuario: String,
    val clave: String,
    val nombre: String,
    val correo: String,
    val celular: String
) {
    val iniciales: String get() = nombre.split(" ").joinToString("") { it.take(1) }
}

object Usuarios {

    private val todos = listOf(
        Usuario("ana", "Cibertec123", "Ana Flores", "ana.flores@ciberenvios.pe", "987654321"),
        Usuario("nuevo", "Cibertec123", "Diego Rojas", "diego.rojas@ciberenvios.pe", "912345678")
    )

    fun autenticar(usuario: String, clave: String): Usuario? =
        todos.find { it.usuario == usuario && it.clave == clave }

    fun buscar(usuario: String): Usuario? = todos.find { it.usuario == usuario }
}
