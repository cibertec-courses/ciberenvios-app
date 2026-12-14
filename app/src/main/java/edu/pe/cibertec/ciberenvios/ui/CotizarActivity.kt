package edu.pe.cibertec.ciberenvios.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Servicio
import edu.pe.cibertec.ciberenvios.data.Validacion
import edu.pe.cibertec.ciberenvios.data.cotizar
import edu.pe.cibertec.ciberenvios.databinding.ActivityCotizarBinding

class CotizarActivity : AppCompatActivity() {

    private lateinit var vista: ActivityCotizarBinding
    private lateinit var servicio: Selector<Servicio>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityCotizarBinding.inflate(layoutInflater)
        setContentView(vista.root)
        prepararBarra(vista.barra, R.string.titulo_cotizar)

        servicio = Selector(
            mapOf(Servicio.ESTANDAR to vista.opcEstandar, Servicio.EXPRES to vista.opcExpres)
        )
        vista.ruta.cargarDestinos()
        vista.btnCotizar.setOnClickListener { calcular() }
        vista.btnContinuar.setOnClickListener { registrar() }
    }

    private fun calcular() {
        val error = Validacion.peso(vista.ruta.peso)
        vista.ruta.errPeso.mostrarError(error)
        vista.bloqueResultado.isVisible = error == null
        if (error != null) return

        val destino = vista.ruta.destino
        val kilos = vista.ruta.peso.toBigDecimal()
        fun precio(opcion: Servicio) = Formato.soles(cotizar(destino, kilos, opcion).total)

        vista.lblRuta.text = getString(R.string.ruta_desde_lima, destino.nombre, Formato.kilos(kilos))
        vista.opcEstandar.mostrar(this, Servicio.ESTANDAR, precio(Servicio.ESTANDAR))
        vista.opcExpres.mostrar(this, Servicio.EXPRES, precio(Servicio.EXPRES))
        servicio.elegir(Servicio.ESTANDAR)
    }

    private fun registrar() {
        startActivity(
            Intent(this, RegistrarActivity::class.java)
                .putExtra(RegistrarActivity.DESTINO, vista.ruta.destino)
                .putExtra(RegistrarActivity.PESO, vista.ruta.peso)
                .putExtra(RegistrarActivity.SERVICIO, servicio.elegido)
        )
    }
}
