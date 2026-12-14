package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.data.Usuarios
import edu.pe.cibertec.ciberenvios.databinding.ActivityLoginBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class LoginActivity : AppCompatActivity() {

    private lateinit var vista: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(vista.root)

        vista.btnIngresar.setOnClickListener { ingresar() }
        vista.btnReiniciarDatos.setOnClickListener { reiniciarDatos() }
    }

    private fun ingresar() {
        val usuario = vista.inpUsuario.text.toString().trim()
        val clave = vista.inpClave.text.toString()

        limpiarMensajes()
        vista.errUsuario.mostrarError(R.string.error_usuario.takeIf { usuario.isEmpty() })
        vista.errClave.mostrarError(R.string.error_clave.takeIf { clave.isEmpty() })
        if (usuario.isEmpty() || clave.isEmpty()) return

        val encontrado = Usuarios.autenticar(usuario, clave)
        if (encontrado == null) {
            vista.errLogin.mostrarError(R.string.error_credenciales)
            return
        }
        sesion.abrir(encontrado)
        abrir(PrincipalActivity::class.java)
        finish()
    }

    private fun reiniciarDatos() {
        envios.reiniciar()
        sesion.reiniciar()
        vista.inpUsuario.text.clear()
        vista.inpClave.text.clear()
        limpiarMensajes()
        vista.lblDatosReiniciados.isVisible = true
    }

    private fun limpiarMensajes() {
        vista.errUsuario.mostrarError(null)
        vista.errClave.mostrarError(null)
        vista.errLogin.mostrarError(null)
        vista.lblDatosReiniciados.isVisible = false
    }
}
