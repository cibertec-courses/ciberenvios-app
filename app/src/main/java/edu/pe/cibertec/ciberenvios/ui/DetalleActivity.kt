package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Envio
import edu.pe.cibertec.ciberenvios.data.Estado
import edu.pe.cibertec.ciberenvios.data.Hito
import edu.pe.cibertec.ciberenvios.data.Validacion
import edu.pe.cibertec.ciberenvios.databinding.ActivityDetalleBinding
import edu.pe.cibertec.ciberenvios.databinding.ItemHitoBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class DetalleActivity : AppCompatActivity() {

    private lateinit var vista: ActivityDetalleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(vista.root)
        prepararBarra(vista.barra, R.string.titulo_detalle)
        vista.webMapa.prepararMapa()

        val codigo = intent.getStringExtra(CODIGO).orEmpty()
        val envio = envios.buscar(codigo, sesion.usuario.usuario) ?: return finish()
        mostrar(envio)
    }

    private fun mostrar(envio: Envio) {
        mostrarAvance(envio)
        mostrarDatos(envio)
        vista.bloqueHistorial.removeAllViews()
        envio.historial.forEach(::agregarHito)
        vista.btnAnular.setOnClickListener { anular(envio) }
    }

    private fun mostrarAvance(envio: Envio) {
        val anulado = envio.estado == Estado.ANULADO
        vista.bloqueMapa.isVisible = !anulado
        if (!anulado) vista.webMapa.dibujarRuta(envio)

        vista.lblCodigo.text = envio.codigo
        vista.lblEstado.mostrarEstado(envio.estado)
        vista.lblUbicacion.text = envio.ubicacion.nombre
        vista.lblLlegada.isVisible = envio.estado.enCurso
        vista.lblLlegada.text = getString(R.string.llega_el, Formato.fecha(envio.llegada))
        vista.barraAvance.isVisible = !anulado
        vista.barraAvance.progress = envio.estado.avance
    }

    private fun mostrarDatos(envio: Envio) = with(envio.solicitud) {
        vista.lblDestinatario.text = destinatario
        vista.lblDni.text = dni
        vista.lblCelular.text = celular
        vista.lblDestino.text = destino.nombre
        vista.lblEntrega.text = direccion.ifEmpty { entrega.nombre }
        vista.lblPeso.text = Formato.kilos(peso)
        vista.lblServicio.text = servicio.nombre
        vista.lblPago.text = pago.nombre
        vista.lblMonto.text = Formato.soles(monto)
    }

    private fun agregarHito(hito: Hito) {
        val fila = ItemHitoBinding.inflate(layoutInflater, vista.bloqueHistorial, true)
        val ocurrio = hito.fecha != null
        fila.lblHitoFecha.text = hito.fecha?.let(Formato::fecha) ?: getString(R.string.pendiente)
        fila.lblHitoEstado.text = hito.estado.nombre
        fila.lblHitoLugar.text = hito.lugar.nombre
        fila.lblHitoEstado.isEnabled = ocurrio
        fila.puntoHito.isEnabled = ocurrio
    }

    private fun anular(envio: Envio) {
        val error = Validacion.anulacion(envio.estado)
        vista.errAnular.mostrarError(error)
        if (error != null) return

        confirmar(R.string.confirmar_anulacion, envio.codigo) { mostrar(envios.anular(envio)) }
    }

    companion object {
        const val CODIGO = "codigo"
    }
}
