package edu.pe.cibertec.ciberenvios

import android.app.Application
import android.content.Context
import edu.pe.cibertec.ciberenvios.data.EnviosDb
import edu.pe.cibertec.ciberenvios.data.Sesion

class CiberEnviosApp : Application() {
    val envios by lazy { EnviosDb(this) }
    val sesion by lazy { Sesion(this) }
}

val Context.envios: EnviosDb get() = (applicationContext as CiberEnviosApp).envios
val Context.sesion: Sesion get() = (applicationContext as CiberEnviosApp).sesion
