package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.databinding.FragmentPerfilBinding
import edu.pe.cibertec.ciberenvios.sesion

class PerfilFragment : Fragment(R.layout.fragment_perfil) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vista = FragmentPerfilBinding.bind(view)
        val sesion = requireContext().sesion
        val usuario = sesion.usuario

        vista.lblIniciales.text = usuario.iniciales
        vista.lblPerfilNombre.text = usuario.nombre
        vista.lblPerfilUsuario.text = usuario.usuario
        vista.lblPerfilCorreo.text = usuario.correo
        vista.lblPerfilCelular.text = usuario.celular

        vista.swtNotificaciones.isChecked = sesion.notificaciones
        vista.swtNotificaciones.setOnCheckedChangeListener { _, activo -> sesion.notificaciones = activo }

        vista.btnCerrarSesion.setOnClickListener {
            sesion.cerrar()
            requireContext().abrir(LoginActivity::class.java)
            requireActivity().finish()
        }
    }
}
