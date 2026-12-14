package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.AGENCIAS
import edu.pe.cibertec.ciberenvios.data.Destino
import edu.pe.cibertec.ciberenvios.databinding.FragmentAgenciasBinding
import edu.pe.cibertec.ciberenvios.databinding.ItemAgenciaBinding

class AgenciasFragment : Fragment(R.layout.fragment_agencias) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vista = FragmentAgenciasBinding.bind(view)
        vista.webMapa.prepararMapa()
        vista.ciudades.setOnCheckedStateChangeListener { _, _ -> mostrarCiudad(vista) }
        mostrarCiudad(vista)
    }

    private fun mostrarCiudad(vista: FragmentAgenciasBinding) {
        val ciudad = when (vista.ciudades.checkedChipId) {
            R.id.chip_arequipa -> Destino.AREQUIPA
            R.id.chip_cusco -> Destino.CUSCO
            R.id.chip_iquitos -> Destino.IQUITOS
            else -> Destino.LIMA
        }
        val agencias = AGENCIAS.filter { it.ciudad == ciudad }
        vista.webMapa.dibujarAgencias(agencias.map { it.lugar })
        vista.lstAgencias.removeAllViews()
        agencias.forEach { agencia ->
            with(ItemAgenciaBinding.inflate(layoutInflater, vista.lstAgencias, true)) {
                lblAgenciaNombre.text = agencia.lugar.nombre
                lblAgenciaDireccion.text = agencia.direccion
                lblAgenciaHorario.text = agencia.horario
            }
        }
    }
}
