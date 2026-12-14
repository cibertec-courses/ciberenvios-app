package edu.pe.cibertec.ciberenvios.ui

import android.content.Context
import android.widget.ArrayAdapter
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Destino
import edu.pe.cibertec.ciberenvios.data.Servicio
import edu.pe.cibertec.ciberenvios.databinding.FormularioRutaBinding
import edu.pe.cibertec.ciberenvios.databinding.OpcionBinding

fun FormularioRutaBinding.cargarDestinos() {
    spnDestino.adapter = ArrayAdapter(
        root.context, R.layout.item_spinner, Destino.entries.map { it.nombre }
    ).apply { setDropDownViewResource(R.layout.item_spinner_opcion) }
}

val FormularioRutaBinding.destino: Destino
    get() = Destino.entries[spnDestino.selectedItemPosition]

val FormularioRutaBinding.peso: String
    get() = inpPeso.text.toString().trim()

fun OpcionBinding.mostrar(context: Context, servicio: Servicio, precio: String) = mostrar(
    icono = if (servicio == Servicio.EXPRES) R.drawable.ic_zap else R.drawable.ic_truck,
    titulo = servicio.nombre,
    detalle = context.getString(R.string.llega_en_dias, servicio.dias),
    precio = precio
)
