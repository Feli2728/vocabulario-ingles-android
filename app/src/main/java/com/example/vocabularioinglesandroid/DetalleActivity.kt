package com.example.vocabularioinglesandroid

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var palabraId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        palabraId = intent.getStringExtra("id") ?: ""

        val palabraEn =
            intent.getStringExtra("palabraEn") ?: "Sin palabra"

        val traduccionEs =
            intent.getStringExtra("traduccionEs") ?: "Sin traducción"

        val ejemploEn =
            intent.getStringExtra("ejemploEn")
                ?: "Sin ejemplo disponible."

        val categoria =
            intent.getStringExtra("categoria") ?: "General"

        val vecesPracticada =
            intent.getIntExtra("vecesPracticada", 0)

        findViewById<TextView>(R.id.tvDetallePalabra).text =
            palabraEn

        findViewById<TextView>(R.id.tvDetalleTraduccion).text =
            "Traducción: $traduccionEs"

        findViewById<TextView>(R.id.tvDetalleCategoria).text =
            "Categoría: $categoria"

        findViewById<TextView>(R.id.tvDetallePracticas).text =
            "Veces practicada: $vecesPracticada"

        findViewById<TextView>(R.id.tvDetalleEjemplo).text =
            "\"$ejemploEn\""
    }

    fun eliminarPalabra(view: View) {

        AlertDialog.Builder(this)
            .setTitle("Eliminar palabra")
            .setMessage(
                "¿Estás seguro de que deseas eliminar esta palabra?"
            )
            .setPositiveButton("Eliminar") { _, _ ->

                eliminarDeFirestore(view)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarDeFirestore(view: View) {

        val uid = auth.currentUser?.uid

        if (uid == null || palabraId.isBlank()) {

            Toast.makeText(
                this,
                "No se pudo identificar la palabra",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        view.isEnabled = false

        db.collection("usuarios")
            .document(uid)
            .collection("palabras")
            .document(palabraId)
            .delete()
            .addOnCompleteListener { tarea ->

                view.isEnabled = true

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Palabra eliminada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Error al eliminar la palabra",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun volverALista(view: View) {
        finish()
    }
}