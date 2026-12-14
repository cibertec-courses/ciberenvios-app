package edu.pe.cibertec.ciberenvios

import edu.pe.cibertec.ciberenvios.data.Cupon
import edu.pe.cibertec.ciberenvios.data.Destino
import edu.pe.cibertec.ciberenvios.data.Entrega
import edu.pe.cibertec.ciberenvios.data.Estado
import edu.pe.cibertec.ciberenvios.data.Servicio
import edu.pe.cibertec.ciberenvios.data.Validacion
import edu.pe.cibertec.ciberenvios.data.cotizar
import edu.pe.cibertec.ciberenvios.data.enviosIniciales
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReglasTest {

    @Test
    fun `cobra solo el primer kilo hasta 1 kg`() {
        assertEquals("8.00", total(Destino.LIMA, "0.5"))
        assertEquals("8.00", total(Destino.LIMA, "1"))
    }

    @Test
    fun `cobra cada kilo adicional o fracción`() {
        assertEquals("10.00", total(Destino.LIMA, "1.01"))
        assertEquals("22.50", total(Destino.AREQUIPA, "3.5"))
        assertEquals("26.00", total(Destino.CUSCO, "4"))
        assertEquals("194.00", total(Destino.IQUITOS, "30"))
    }

    @Test
    fun `valida el peso`() {
        listOf("", ".", "0", "-1").forEach { assertEquals(R.string.error_peso_cero, Validacion.peso(it)) }
        assertEquals(R.string.error_peso_maximo, Validacion.peso("30.1"))
        assertNull(Validacion.peso("30"))
        assertNull(Validacion.peso("0.1"))
    }

    @Test
    fun `valida los datos del destinatario`() {
        assertEquals(R.string.error_destinatario, Validacion.destinatario("  "))
        assertNull(Validacion.destinatario("Luis Ramos"))
        listOf("", "1234567", "123456789", "1234567a").forEach {
            assertEquals(R.string.error_dni, Validacion.dni(it))
        }
        assertNull(Validacion.dni("45879632"))
    }

    @Test
    fun `valida celular y dirección`() {
        listOf("", "98765432", "887654321", "9876543210").forEach {
            assertEquals(R.string.error_celular, Validacion.celular(it))
        }
        assertNull(Validacion.celular("987654321"))
        assertEquals(R.string.error_direccion, Validacion.direccion("", Entrega.DOMICILIO))
        assertNull(Validacion.direccion("", Entrega.AGENCIA))
    }

    @Test
    fun `suma servicio y entrega y descuenta el cupón`() {
        val peso = "3.5".toBigDecimal()
        val sinCupon = cotizar(Destino.AREQUIPA, peso, Servicio.EXPRES, Entrega.DOMICILIO)
        val conCupon = cotizar(Destino.AREQUIPA, peso, Servicio.EXPRES, Entrega.DOMICILIO, conCupon = true)

        assertEquals("37.50", sinCupon.total.toPlainString())
        assertEquals("3.75", conCupon.descuento.toPlainString())
        assertEquals("33.75", conCupon.total.toPlainString())
    }

    @Test
    fun `reconoce el cupón sin importar mayúsculas`() {
        assertTrue(Cupon.esValido("ENVIO10"))
        assertTrue(Cupon.esValido(" envio10 "))
        assertFalse(Cupon.esValido("ENVIO20"))
        assertFalse(Cupon.esValido(""))
    }

    @Test
    fun `solo se anula un envío registrado`() {
        assertNull(Validacion.anulacion(Estado.REGISTRADO))
        assertEquals(R.string.error_no_anulable, Validacion.anulacion(Estado.EN_CAMINO))
        assertEquals(R.string.error_no_anulable, Validacion.anulacion(Estado.ENTREGADO))
        assertEquals(R.string.error_ya_anulado, Validacion.anulacion(Estado.ANULADO))
    }

    @Test
    fun `la ubicación y el historial dependen del estado`() {
        val envios = enviosIniciales(LocalDate.of(2026, 12, 14)).associateBy { it.estado }

        val enCamino = envios.getValue(Estado.EN_CAMINO)
        assertEquals("Ica", enCamino.ubicacion.nombre)
        assertEquals(listOf(true, true, false), enCamino.historial.map { it.fecha != null })

        val entregado = envios.getValue(Estado.ENTREGADO)
        assertEquals("Arequipa", entregado.ubicacion.nombre)
        assertEquals(3, entregado.historial.count { it.fecha != null })

        val anulado = envios.getValue(Estado.ANULADO)
        assertEquals(listOf(Estado.REGISTRADO, Estado.ANULADO), anulado.historial.map { it.estado })
    }

    private fun total(destino: Destino, peso: String) =
        cotizar(destino, peso.toBigDecimal(), Servicio.ESTANDAR).total.toPlainString()
}
