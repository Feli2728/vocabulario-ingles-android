package com.example.vocabularioinglesandroid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PalabraAdapter(
    private val listaPalabras: MutableList<PalabraIngles>,
    private val onFilaClick: (PalabraIngles) -> Unit
) : RecyclerView.Adapter<PalabraAdapter.PalabraViewHolder>() {

    class PalabraViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPalabraEn: TextView = itemView.findViewById(R.id.tvPalabraEn)
        val tvTraduccionEs: TextView = itemView.findViewById(R.id.tvTraduccionEs)
        val tvMetaPracticas: TextView = itemView.findViewById(R.id.tvMetaPracticas)
        val btnSumarPractica: Button = itemView.findViewById(R.id.btnSumarPractica)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PalabraViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_palabra, parent, false)
        return PalabraViewHolder(vista)
    }

    @Suppress("DEPRECATION")
    override fun onBindViewHolder(holder: PalabraViewHolder, position: Int) {
        val item = listaPalabras[position]

        holder.tvPalabraEn.text = item.palabraEn
        holder.tvTraduccionEs.text = item.traduccionEs
        holder.tvMetaPracticas.text = "${item.categoria} · Prácticas: ${item.vecesPracticada}"

        holder.btnSumarPractica.setOnClickListener {
            val posActual = holder.adapterPosition
            if (posActual != RecyclerView.NO_POSITION) {
                listaPalabras[posActual].vecesPracticada += 1
                notifyItemChanged(posActual)
            }
        }

        holder.itemView.setOnClickListener {
            val posActual = holder.adapterPosition
            if (posActual != RecyclerView.NO_POSITION) {
                onFilaClick(listaPalabras[posActual])
            }
        }
    }

    override fun getItemCount(): Int = listaPalabras.size
}