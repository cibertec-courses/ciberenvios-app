package edu.pe.cibertec.ciberenvios.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.pe.cibertec.ciberenvios.data.Envio
import edu.pe.cibertec.ciberenvios.databinding.ItemEnvioBinding

class EnviosAdapter : ListAdapter<Envio, EnviosAdapter.Fila>(Diferencias) {

    class Fila(val vista: ItemEnvioBinding) : RecyclerView.ViewHolder(vista.root)

    override fun onCreateViewHolder(padre: ViewGroup, tipo: Int) =
        Fila(ItemEnvioBinding.inflate(LayoutInflater.from(padre.context), padre, false))

    override fun onBindViewHolder(fila: Fila, posicion: Int) = fila.vista.mostrar(getItem(posicion))

    private object Diferencias : DiffUtil.ItemCallback<Envio>() {
        override fun areItemsTheSame(a: Envio, b: Envio) = a.codigo == b.codigo
        override fun areContentsTheSame(a: Envio, b: Envio) = a == b
    }
}
