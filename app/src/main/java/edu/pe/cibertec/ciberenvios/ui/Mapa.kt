package edu.pe.cibertec.ciberenvios.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebView
import edu.pe.cibertec.ciberenvios.data.Envio
import edu.pe.cibertec.ciberenvios.data.Estado
import edu.pe.cibertec.ciberenvios.data.Lugar
import edu.pe.cibertec.ciberenvios.data.ORIGEN
import org.json.JSONArray
import org.json.JSONObject

// OpenStreetMap bloquea las peticiones con el user agent por defecto
private const val NOMBRE_APP = "CiberEnvios/1.0 (Android)"

@SuppressLint("SetJavaScriptEnabled")
fun WebView.prepararMapa() {
    settings.javaScriptEnabled = true
    settings.userAgentString = NOMBRE_APP
    // para poder cambiar al contexto WEBVIEW desde Appium
    WebView.setWebContentsDebuggingEnabled(true)
}

fun WebView.dibujarRuta(envio: Envio) {
    val actual = when (envio.estado) {
        Estado.EN_CAMINO -> 1
        Estado.ENTREGADO -> 2
        else -> 0
    }
    cargar("ruta", listOf(ORIGEN, envio.destino.escala, envio.destino.lugar)) { put("actual", actual) }
}

fun WebView.dibujarAgencias(lugares: List<Lugar>) = cargar("agencias", lugares)

private fun WebView.cargar(tipo: String, lugares: List<Lugar>, extra: JSONObject.() -> Unit = {}) {
    val puntos = lugares.map {
        JSONObject().put("nombre", it.nombre).put("lat", it.latitud).put("lng", it.longitud)
    }
    val datos = JSONObject().put("tipo", tipo).put("puntos", JSONArray(puntos)).apply(extra)
    // si solo cambia el hash, el WebView no recarga; por eso va también el hashCode
    loadUrl("file:///android_asset/mapa/mapa.html?${lugares.hashCode()}#${Uri.encode(datos.toString())}")
}
