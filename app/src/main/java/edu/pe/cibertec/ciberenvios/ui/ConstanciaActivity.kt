package edu.pe.cibertec.ciberenvios.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import edu.pe.cibertec.ciberenvios.databinding.ActivityConstanciaBinding
import edu.pe.cibertec.ciberenvios.envios
import edu.pe.cibertec.ciberenvios.sesion

class ConstanciaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vista = ActivityConstanciaBinding.inflate(layoutInflater)
        setContentView(vista.root)

        val codigo = intent.getStringExtra(CODIGO).orEmpty()
        val envio = envios.buscar(codigo, sesion.usuario.usuario) ?: return finish()

        vista.lblCodigo.text = envio.codigo
        vista.imgQr.setImageBitmap(codigoQr(envio.codigo))
        vista.lblDestinatario.text = envio.solicitud.destinatario
        vista.lblDestino.text = envio.destino.nombre
        vista.lblLlegada.text = Formato.fecha(envio.llegada)
        vista.lblMonto.text = Formato.soles(envio.solicitud.monto)

        vista.btnVerEnvio.setOnClickListener { verDetalle(envio.codigo) }
        vista.btnIrInicio.setOnClickListener { irAInicio() }
        onBackPressedDispatcher.addCallback(this) { irAInicio() }
    }

    private fun irAInicio() {
        startActivity(
            Intent(this, PrincipalActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }

    private fun codigoQr(texto: String): Bitmap {
        val matriz = QRCodeWriter().encode(
            texto, BarcodeFormat.QR_CODE, LADO_QR, LADO_QR, mapOf(EncodeHintType.MARGIN to 0)
        )
        val imagen = createBitmap(LADO_QR, LADO_QR)
        for (x in 0 until LADO_QR) {
            for (y in 0 until LADO_QR) {
                imagen[x, y] = if (matriz[x, y]) Color.BLACK else Color.WHITE
            }
        }
        return imagen
    }

    companion object {
        const val CODIGO = "codigo"
        private const val LADO_QR = 420
    }
}
