package com.example.vocabularioinglesandroid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PalabraAdapter(
    private val listaPalabras: MutableList<PalabraIngles>,
    private val onFilaClick: (PalabraIngles) -> Unit
) : RecyclerView.Adapter<PalabraAdapter.PalabraViewHolder>() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val actualizando = mutableSetOf<String>()

    class PalabraViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvPalabraEn: TextView =
            itemView.findViewById(R.id.tvPalabraEn)

        val tvTraduccionEs: TextView =
            itemView.findViewById(R.id.tvTraduccionEs)

        val tvMetaPracticas: TextView =
            itemView.findViewById(R.id.tvMetaPracticas)

        val btnSumarPractica: Button =
            itemView.findViewById(R.id.btnSumarPractica)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PalabraViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_palabra, parent, false)

        return PalabraViewHolder(vista)
    }

    @Suppress("DEPRECATION")
    override fun onBindViewHolder(
        holder: PalabraViewHolder,
        position: Int
    ) {

        val item = listaPalabras[position]

        holder.tvPalabraEn.text = item.palabraEn
        holder.tvTraduccionEs.text = item.traduccionEs

        holder.tvMetaPracticas.text =
            "${item.categoria} · Prácticas: ${item.vecesPracticada}"

        holder.btnSumarPractica.isEnabled =
            item.id !in actualizando

        holder.btnSumarPractica.setOnClickListener {

            val posActual = holder.adapterPosition

            if (posActual != RecyclerView.NO_POSITION) {

                val palabra = listaPalabras[posActual]

                sumarPractica(palabra, holder.itemView)
            }
        }

        holder.itemView.setOnClickListener {

            val posActual = holder.adapterPosition

            if (posActual != RecyclerView.NO_POSITION) {

                onFilaClick(listaPalabras[posActual])
            }
        }
    }

    private fun sumarPractica(
        palabra: PalabraIngles,
        vista: View
    ) {

        val uid = auth.currentUser?.uid ?: return

        if (palabra.id in actualizando) {
            return
        }

        val nuevoTotal = palabra.vecesPracticada + 1

        actualizando.add(palabra.id)

        val posicionInicial = listaPalabras.indexOfFirst {
            it.id == palabra.id
        }

        if (posicionInicial >= 0) {
            notifyItemChanged(posicionInicial)
        }

        db.collection("usuarios")
            .document(uid)
            .collection("palabras")
            .document(palabra.id)
            .update("vecesPracticada", nuevoTotal)
            .addOnCompleteListener { tarea ->

                actualizando.remove(palabra.id)

                val posicion = listaPalabras.indexOfFirst {
                    it.id == palabra.id
                }

                if (tarea.isSuccessful) {

                    if (posicion >= 0) {

                        listaPalabras[posicion].vecesPracticada =
                            nuevoTotal
                    }

                    Toast.makeText(
                        vista.context,
                        "Práctica registrada",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        vista.context,
                        "Error al registrar la práctica",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                if (posicion >= 0) {
                    notifyItemChanged(posicion)
                }
            }
    }

    override fun getItemCount(): Int = listaPalabras.size
}