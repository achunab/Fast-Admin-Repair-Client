package com.tecnobyte.fastrepairclient.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.tecnobyte.fastrepairclient.R
import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia

class IncidenciaAdapter(private val lista: List<Incidencia>) : RecyclerView.Adapter<IncidenciaAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDesc: TextView = itemView.findViewById(R.id.tvDesc)
        val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_incidencia, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val inc = lista[position]
        holder.tvDesc.text = inc.descripcion
        holder.tvEstado.text = inc.estado
        holder.tvFecha.text = inc.fecha

        val color = when(inc.estado) {
            "pendiente" -> Color.RED
            "en revision" -> Color.parseColor("#FFC107")
            "finalizada" -> Color.parseColor("#4CAF50")
            else -> Color.BLACK
        }
        holder.tvDesc.setTextColor(color)
        holder.tvEstado.setTextColor(color)
        holder.tvFecha.setTextColor(color)
    }
}
//android:background="#20000000"