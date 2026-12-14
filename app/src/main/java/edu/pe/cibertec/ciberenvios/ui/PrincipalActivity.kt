package edu.pe.cibertec.ciberenvios.ui

import android.os.Bundle
import androidx.activity.addCallback
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import edu.pe.cibertec.ciberenvios.R
import edu.pe.cibertec.ciberenvios.databinding.ActivityPrincipalBinding

class PrincipalActivity : AppCompatActivity() {

    private lateinit var vista: ActivityPrincipalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityPrincipalBinding.inflate(layoutInflater)
        setContentView(vista.root)

        vista.navegacion.setOnItemSelectedListener { opcion ->
            mostrar(opcion.itemId)
            true
        }
        if (savedInstanceState == null) irA(R.id.nav_inicio)

        onBackPressedDispatcher.addCallback(this) {
            if (vista.navegacion.selectedItemId == R.id.nav_inicio) finish() else irA(R.id.nav_inicio)
        }
    }

    fun irA(@IdRes seccion: Int) {
        vista.navegacion.selectedItemId = seccion
    }

    private fun mostrar(@IdRes seccion: Int) {
        val fragmento = when (seccion) {
            R.id.nav_envios -> EnviosFragment()
            R.id.nav_agencias -> AgenciasFragment()
            R.id.nav_perfil -> PerfilFragment()
            else -> InicioFragment()
        }
        supportFragmentManager.commit { replace(R.id.contenido, fragmento) }
    }
}
