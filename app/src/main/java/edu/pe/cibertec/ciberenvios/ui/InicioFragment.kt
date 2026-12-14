package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Envio
import edu.pe.cibertec.ciberenvios.databinding.FragmentInicioBinding
import edu.pe.cibertec.ciberenvios.databinding.ItemEnvioBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class InicioFragment : Fragment(R.layout.fragment_inicio) {

    private val envios by lazy { requireContext().envios }
    private val usuario by lazy { requireContext().sesion.usuario }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vista = FragmentInicioBinding.bind(view)
        vista.lblBienvenida.text = getString(R.string.saludo, usuario.nombre)
        vista.btnRastrear.setOnClickListener { rastrear(vista) }
        vista.btnEnviar.setOnClickListener { requireContext().abrir(RegistrarActivity::class.java) }
        vista.btnCotizar.setOnClickListener { requireContext().abrir(CotizarActivity::class.java) }
        vista.btnVerTodos.setOnClickListener {
            (requireActivity() as PrincipalActivity).irA(R.id.nav_envios)
        }
    }

    override fun onResume() {
        super.onResume()
        val vista = FragmentInicioBinding.bind(requireView())
        val lista = envios.listar(usuario.usuario)
        val enCurso = lista.firstOrNull { it.estado.enCurso }

        mostrarEnCurso(vista, enCurso)
        mostrarRecientes(vista, lista.filter { it != enCurso }.take(RECIENTES))
        vista.lblSinEnvios.isVisible = lista.isEmpty()
    }

    private fun mostrarEnCurso(vista: FragmentInicioBinding, envio: Envio?) {
        vista.bloqueEnCurso.isVisible = envio != null
        if (envio == null) return

        vista.lblActivoDestino.text = envio.destino.nombre
        vista.lblActivoDetalle.text =
            getString(R.string.codigo_y_destinatario, envio.codigo, envio.solicitud.destinatario)
        vista.barraActivo.progress = envio.estado.avance
        vista.lblActivoEstado.mostrarEstado(envio.estado)
        vista.lblActivoLlegada.text = getString(R.string.llega_el, Formato.fecha(envio.llegada))
        vista.tarjetaActivo.setOnClickListener { requireContext().verDetalle(envio.codigo) }
    }

    private fun mostrarRecientes(vista: FragmentInicioBinding, recientes: List<Envio>) {
        vista.bloqueRecientes.isVisible = recientes.isNotEmpty()
        vista.lstRecientes.removeAllViews()
        recientes.forEach {
            ItemEnvioBinding.inflate(layoutInflater, vista.lstRecientes, true).mostrar(it)
        }
    }

    private fun rastrear(vista: FragmentInicioBinding) {
        val codigo = vista.inpCodigo.text.toString().trim().uppercase()
        val error = when {
            codigo.isEmpty() -> R.string.error_codigo_vacio
            envios.buscar(codigo, usuario.usuario) == null -> R.string.error_no_encontrado
            else -> null
        }
        vista.errRastreo.mostrarError(error)
        if (error == null) requireContext().verDetalle(codigo)
    }

    private companion object {
        const val RECIENTES = 3
    }
}
