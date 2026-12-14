package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Estado
import edu.pe.cibertec.ciberenvios.databinding.FragmentEnviosBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class EnviosFragment : Fragment(R.layout.fragment_envios) {

    private val adaptador = EnviosAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vista = FragmentEnviosBinding.bind(view)
        vista.lstEnvios.adapter = adaptador
        vista.inpBuscar.doAfterTextChanged { filtrar(vista) }
        vista.filtros.setOnCheckedStateChangeListener { _, _ -> filtrar(vista) }
    }

    // al volver del detalle el envío puede estar anulado
    override fun onResume() {
        super.onResume()
        filtrar(FragmentEnviosBinding.bind(requireView()))
    }

    private fun filtrar(vista: FragmentEnviosBinding) {
        val texto = vista.inpBuscar.text.toString().trim()
        val estado = when (vista.filtros.checkedChipId) {
            R.id.chip_registrado -> Estado.REGISTRADO
            R.id.chip_en_camino -> Estado.EN_CAMINO
            R.id.chip_entregado -> Estado.ENTREGADO
            R.id.chip_anulado -> Estado.ANULADO
            else -> null
        }
        val contexto = requireContext()
        val encontrados = contexto.envios.listar(contexto.sesion.usuario.usuario).filter {
            (estado == null || it.estado == estado) &&
                (it.codigo.contains(texto, ignoreCase = true) ||
                    it.solicitud.destinatario.contains(texto, ignoreCase = true))
        }
        adaptador.submitList(encontrados)
        vista.lblSinEnvios.isVisible = encontrados.isEmpty()
    }
}
