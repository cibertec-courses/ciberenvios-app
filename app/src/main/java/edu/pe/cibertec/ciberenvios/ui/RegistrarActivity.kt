package edu.pe.cibertec.ciberenvios.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Cotizacion
import edu.pe.cibertec.ciberenvios.data.Cupon
import edu.pe.cibertec.ciberenvios.data.Destino
import edu.pe.cibertec.ciberenvios.data.Entrega
import edu.pe.cibertec.ciberenvios.data.Pago
import edu.pe.cibertec.ciberenvios.data.Servicio
import edu.pe.cibertec.ciberenvios.data.Solicitud
import edu.pe.cibertec.ciberenvios.data.Validacion
import edu.pe.cibertec.ciberenvios.data.cotizar
import edu.pe.cibertec.ciberenvios.databinding.ActivityRegistrarBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class RegistrarActivity : AppCompatActivity() {

    private lateinit var vista: ActivityRegistrarBinding
    private lateinit var servicio: Selector<Servicio>
    private lateinit var entrega: Selector<Entrega>
    private lateinit var pago: Selector<Pago>
    private var conCupon = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityRegistrarBinding.inflate(layoutInflater)
        setContentView(vista.root)
        prepararBarra(vista.barra, R.string.titulo_registrar)

        prepararOpciones()
        copiarCotizacion()
        vista.btnAplicar.setOnClickListener { aplicarCupon() }
        vista.btnContinuar.setOnClickListener { continuar() }
        onBackPressedDispatcher.addCallback(this) {
            if (vista.pasos.displayedChild == PAQUETE) finish() else irAlPaso(vista.pasos.displayedChild - 1)
        }
        irAlPaso(PAQUETE)
    }

    private fun prepararOpciones() {
        vista.ruta.cargarDestinos()
        vista.opcEstandar.mostrar(this, Servicio.ESTANDAR, getString(R.string.sin_recargo))
        vista.opcExpres.mostrar(this, Servicio.EXPRES, Formato.recargo(Servicio.EXPRES.recargo))
        servicio = Selector(
            mapOf(Servicio.ESTANDAR to vista.opcEstandar, Servicio.EXPRES to vista.opcExpres)
        )

        vista.opcAgencia.mostrar(
            R.drawable.ic_store, Entrega.AGENCIA.nombre, precio = getString(R.string.sin_recargo)
        )
        vista.opcDomicilio.mostrar(
            R.drawable.ic_house, Entrega.DOMICILIO.nombre, precio = Formato.recargo(Entrega.DOMICILIO.recargo)
        )
        entrega = Selector(
            mapOf(Entrega.AGENCIA to vista.opcAgencia, Entrega.DOMICILIO to vista.opcDomicilio)
        ) {
            vista.bloqueDireccion.isVisible = it == Entrega.DOMICILIO
            if (it == Entrega.DOMICILIO) bajarAlFinal()
        }
        entrega.elegir(Entrega.AGENCIA)

        vista.opcYape.mostrar(R.drawable.ic_smartphone, Pago.YAPE.nombre)
        vista.opcTarjeta.mostrar(R.drawable.ic_credit_card, Pago.TARJETA.nombre)
        vista.opcEfectivo.mostrar(R.drawable.ic_banknote, Pago.EFECTIVO.nombre)
        pago = Selector(
            mapOf(
                Pago.YAPE to vista.opcYape,
                Pago.TARJETA to vista.opcTarjeta,
                Pago.EFECTIVO to vista.opcEfectivo
            )
        ) { vista.errPago.mostrarError(null) }
    }

    private fun copiarCotizacion() {
        val destino = IntentCompat.getSerializableExtra(intent, DESTINO, Destino::class.java)
        val elegido = IntentCompat.getSerializableExtra(intent, SERVICIO, Servicio::class.java)
        vista.ruta.spnDestino.setSelection(destino?.ordinal ?: 0)
        vista.ruta.inpPeso.setText(intent.getStringExtra(PESO))
        servicio.elegir(elegido ?: Servicio.ESTANDAR)
    }

    private fun irAlPaso(paso: Int) {
        vista.pasos.displayedChild = paso
        vista.scroll.scrollTo(0, 0)
        vista.lblPaso.text = getString(R.string.paso, paso + 1)
        vista.barraPasos.progress = paso + 1
        vista.btnContinuar.setText(R.string.continuar)
        if (paso == PAGO) mostrarResumen()
    }

    private fun bajarAlFinal() {
        vista.scroll.post { vista.scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun continuar() {
        when (vista.pasos.displayedChild) {
            PAQUETE -> if (paqueteValido()) irAlPaso(DESTINATARIO)
            DESTINATARIO -> if (destinatarioValido()) irAlPaso(PAGO)
            PAGO -> pagar()
        }
    }

    private fun paqueteValido(): Boolean {
        val error = Validacion.peso(vista.ruta.peso)
        vista.ruta.errPeso.mostrarError(error)
        return error == null
    }

    private fun destinatarioValido(): Boolean {
        val errores = listOf(
            vista.errDestinatario to Validacion.destinatario(vista.inpDestinatario.text.toString()),
            vista.errDni to Validacion.dni(vista.inpDni.text.toString()),
            vista.errCelular to Validacion.celular(vista.inpCelular.text.toString()),
            vista.errDireccion to Validacion.direccion(vista.inpDireccion.text.toString(), entregaElegida())
        )
        errores.forEach { (texto, error) -> texto.mostrarError(error) }
        return errores.all { (_, error) -> error == null }
    }

    private fun aplicarCupon() {
        conCupon = Cupon.esValido(vista.inpCupon.text.toString())
        vista.errCupon.mostrarError(R.string.error_cupon.takeIf { !conCupon })
        vista.lblCuponAplicado.isVisible = conCupon
        mostrarResumen()
    }

    private fun mostrarResumen() {
        val precio = cotizacion()
        vista.lblResumenRuta.text = getString(
            R.string.ruta_desde_lima, vista.ruta.destino.nombre, Formato.kilos(vista.ruta.peso.toBigDecimal())
        )
        vista.lblResumenTarifa.text = Formato.soles(precio.tarifa)
        vista.lblResumenServicio.text = Formato.soles(precio.servicio)
        vista.lblResumenEntrega.text = Formato.soles(precio.entrega)
        vista.filaDescuento.isVisible = conCupon
        vista.lblResumenDescuento.text = getString(R.string.menos, Formato.soles(precio.descuento))
        vista.lblResumenTotal.text = Formato.soles(precio.total)
        vista.btnContinuar.text = getString(R.string.pagar, Formato.soles(precio.total))
    }

    private fun pagar() {
        val metodo = pago.elegido
        if (metodo == null) {
            vista.errPago.mostrarError(R.string.error_pago)
            bajarAlFinal()
            return
        }

        val solicitud = solicitud(metodo)
        confirmar(
            titulo = R.string.confirmar_registro,
            detalle = getString(
                R.string.resumen_registro,
                solicitud.destinatario, solicitud.destino.nombre, Formato.soles(solicitud.monto), metodo.nombre
            )
        ) {
            val envio = envios.registrar(solicitud)
            startActivity(
                Intent(this, ConstanciaActivity::class.java)
                    .putExtra(ConstanciaActivity.CODIGO, envio.codigo)
            )
            finish()
        }
    }

    private fun solicitud(metodo: Pago) = Solicitud(
        usuario = sesion.usuario.usuario,
        destinatario = vista.inpDestinatario.text.toString().trim(),
        dni = vista.inpDni.text.toString(),
        celular = vista.inpCelular.text.toString(),
        destino = vista.ruta.destino,
        peso = vista.ruta.peso.toBigDecimal(),
        servicio = servicioElegido(),
        entrega = entregaElegida(),
        direccion = if (entregaElegida() == Entrega.DOMICILIO) vista.inpDireccion.text.toString().trim() else "",
        pago = metodo,
        monto = cotizacion().total
    )

    private fun cotizacion(): Cotizacion = cotizar(
        vista.ruta.destino, vista.ruta.peso.toBigDecimal(), servicioElegido(), entregaElegida(), conCupon
    )

    private fun servicioElegido() = servicio.elegido ?: Servicio.ESTANDAR

    private fun entregaElegida() = entrega.elegido ?: Entrega.AGENCIA

    companion object {
        const val DESTINO = "destino"
        const val PESO = "peso"
        const val SERVICIO = "servicio"

        private const val PAQUETE = 0
        private const val DESTINATARIO = 1
        private const val PAGO = 2
    }
}
