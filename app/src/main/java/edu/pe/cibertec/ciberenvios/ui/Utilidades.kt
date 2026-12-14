package edu.pe.cibertec.ciberenvios.ui

import android.content.Context
import android.content.Intent
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Envio
import edu.pe.cibertec.ciberenvios.data.Estado
import edu.pe.cibertec.ciberenvios.databinding.BarraBinding
import edu.pe.cibertec.ciberenvios.databinding.ItemEnvioBinding

fun AppCompatActivity.prepararBarra(barra: BarraBinding, @StringRes titulo: Int) {
    barra.lblTituloPantalla.setText(titulo)
    barra.btnAtras.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
}

fun TextView.mostrarError(@StringRes mensaje: Int?) {
    isVisible = mensaje != null
    if (mensaje != null) setText(mensaje)
}

fun TextView.mostrarEstado(estado: Estado) {
    text = estado.nombre
    setTextColor(context.getColor(estado.color))
}

fun ItemEnvioBinding.mostrar(envio: Envio) {
    lblItemDestinatario.text = envio.solicitud.destinatario
    lblItemCodigo.text = envio.codigo
    lblItemDestino.text = envio.destino.nombre
    lblItemEstado.mostrarEstado(envio.estado)
    root.setOnClickListener { root.context.verDetalle(envio.codigo) }
}

fun Context.abrir(pantalla: Class<*>) = startActivity(Intent(this, pantalla))

fun Context.verDetalle(codigo: String) =
    startActivity(Intent(this, DetalleActivity::class.java).putExtra(DetalleActivity.CODIGO, codigo))

fun Context.confirmar(@StringRes titulo: Int, detalle: String, alAceptar: () -> Unit) {
    MaterialAlertDialogBuilder(this)
        .setTitle(titulo)
        .setMessage(detalle)
        .setPositiveButton(R.string.aceptar) { _, _ -> alAceptar() }
        .setNegativeButton(R.string.cancelar, null)
        .show()
}
