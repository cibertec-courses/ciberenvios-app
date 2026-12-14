package edu.pe.cibertec.ciberenvios.ui

import androidx.annotation.DrawableRes
import androidx.core.view.isVisible
import edu.pe.cibertec.ciberenvios.databinding.OpcionBinding

class Selector<T>(
    private val opciones: Map<T, OpcionBinding>,
    private val alElegir: (T) -> Unit = {}
) {
    var elegido: T? = null
        private set

    init {
        opciones.forEach { (valor, vista) -> vista.root.setOnClickListener { elegir(valor) } }
    }

    fun elegir(valor: T) {
        elegido = valor
        opciones.forEach { (opcion, vista) -> vista.root.isSelected = opcion == valor }
        alElegir(valor)
    }
}

fun OpcionBinding.mostrar(
    @DrawableRes icono: Int, titulo: String, detalle: String = "", precio: String = ""
) {
    imgOpcion.setImageResource(icono)
    lblOpcionTitulo.text = titulo
    lblOpcionDetalle.text = detalle
    lblOpcionDetalle.isVisible = detalle.isNotEmpty()
    lblOpcionPrecio.text = precio
}
