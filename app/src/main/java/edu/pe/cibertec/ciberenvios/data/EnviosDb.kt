package edu.pe.cibertec.ciberenvios.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate
import kotlin.random.Random

class EnviosDb(context: Context) : SQLiteOpenHelper(context, "ciberenvios.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE envios (
                codigo TEXT PRIMARY KEY,
                usuario TEXT NOT NULL,
                destinatario TEXT NOT NULL,
                dni TEXT NOT NULL,
                celular TEXT NOT NULL,
                destino TEXT NOT NULL,
                peso TEXT NOT NULL,
                servicio TEXT NOT NULL,
                entrega TEXT NOT NULL,
                direccion TEXT NOT NULL,
                pago TEXT NOT NULL,
                monto TEXT NOT NULL,
                estado TEXT NOT NULL,
                registrado TEXT NOT NULL,
                actualizado TEXT NOT NULL
            )
            """
        )
        enviosIniciales(LocalDate.now()).forEach { db.insertOrThrow("envios", null, it.aFila()) }
    }

    override fun onUpgrade(db: SQLiteDatabase, anterior: Int, nueva: Int) = recrear(db)

    fun reiniciar() = recrear(writableDatabase)

    fun listar(usuario: String): List<Envio> =
        consultar("usuario = ?", usuario)

    fun buscar(codigo: String, usuario: String): Envio? =
        consultar("codigo = ? AND usuario = ?", codigo, usuario).firstOrNull()

    fun registrar(solicitud: Solicitud): Envio {
        val hoy = LocalDate.now()
        val envio = Envio(codigoNuevo(), solicitud, Estado.REGISTRADO, hoy, hoy)
        writableDatabase.insertOrThrow("envios", null, envio.aFila())
        return envio
    }

    fun anular(envio: Envio): Envio {
        val anulado = envio.copy(estado = Estado.ANULADO, actualizado = LocalDate.now())
        writableDatabase.update("envios", anulado.aFila(), "codigo = ?", arrayOf(envio.codigo))
        return anulado
    }

    private fun recrear(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS envios")
        onCreate(db)
    }

    private fun codigoNuevo(): String {
        var codigo: String
        do {
            codigo = "ENV-${Random.nextInt(300_000, 1_000_000)}"
        } while (consultar("codigo = ?", codigo).isNotEmpty())
        return codigo
    }

    private fun consultar(filtro: String, vararg valores: String): List<Envio> =
        readableDatabase
            .query("envios", null, filtro, valores, null, null, "registrado DESC, rowid DESC")
            .use { cursor -> generateSequence { if (cursor.moveToNext()) cursor.aEnvio() else null }.toList() }

    private fun Envio.aFila() = ContentValues().apply {
        put("codigo", codigo)
        put("usuario", solicitud.usuario)
        put("destinatario", solicitud.destinatario)
        put("dni", solicitud.dni)
        put("celular", solicitud.celular)
        put("destino", solicitud.destino.name)
        put("peso", solicitud.peso.toPlainString())
        put("servicio", solicitud.servicio.name)
        put("entrega", solicitud.entrega.name)
        put("direccion", solicitud.direccion)
        put("pago", solicitud.pago.name)
        put("monto", solicitud.monto.toPlainString())
        put("estado", estado.name)
        put("registrado", registrado.toString())
        put("actualizado", actualizado.toString())
    }

    private fun Cursor.aEnvio() = Envio(
        codigo = texto("codigo"),
        solicitud = Solicitud(
            usuario = texto("usuario"),
            destinatario = texto("destinatario"),
            dni = texto("dni"),
            celular = texto("celular"),
            destino = Destino.valueOf(texto("destino")),
            peso = texto("peso").toBigDecimal(),
            servicio = Servicio.valueOf(texto("servicio")),
            entrega = Entrega.valueOf(texto("entrega")),
            direccion = texto("direccion"),
            pago = Pago.valueOf(texto("pago")),
            monto = texto("monto").toBigDecimal()
        ),
        estado = Estado.valueOf(texto("estado")),
        registrado = LocalDate.parse(texto("registrado")),
        actualizado = LocalDate.parse(texto("actualizado"))
    )

    private fun Cursor.texto(columna: String): String = getString(getColumnIndexOrThrow(columna))
}
