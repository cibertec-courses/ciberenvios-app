package edu.pe.cibertec.ciberenvios.data

import android.content.Context
import androidx.core.content.edit

class Sesion(context: Context) {

    private val preferencias = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    val usuario: Usuario
        get() = checkNotNull(preferencias.getString(USUARIO, null)?.let(Usuarios::buscar)) {
            "No hay una sesión abierta"
        }

    var notificaciones: Boolean
        get() = preferencias.getBoolean(NOTIFICACIONES, false)
        set(valor) = preferencias.edit { putBoolean(NOTIFICACIONES, valor) }

    fun abrir(usuario: Usuario) = preferencias.edit { putString(USUARIO, usuario.usuario) }

    fun cerrar() = preferencias.edit { remove(USUARIO) }

    fun reiniciar() = preferencias.edit { clear() }

    private companion object {
        const val USUARIO = "usuario"
        const val NOTIFICACIONES = "notificaciones"
    }
}
