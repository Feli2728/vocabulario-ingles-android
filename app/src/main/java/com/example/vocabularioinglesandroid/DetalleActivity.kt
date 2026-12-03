package com.example.vocabularioinglesandroid

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        val palabraEn = intent.getStringExtra("palabraEn") ?: "Sin palabra"
        val traduccionEs = intent.getStringExtra("traduccionEs") ?: "Sin traducción"
        val ejemploEn = intent.getStringExtra("ejemploEn") ?: "Sin ejemplo disponible."
        val categoria = intent.getStringExtra("categoria") ?: "General"
        val vecesPracticada = intent.getIntExtra("vecesPracticada", 0)

        findViewById<TextView>(R.id.tvDetallePalabra).text = palabraEn
        findViewById<TextView>(R.id.tvDetalleTraduccion).text = "Traducción: $traduccionEs"
        findViewById<TextView>(R.id.tvDetalleCategoria).text = "Categoría: $categoria"
        findViewById<TextView>(R.id.tvDetallePracticas).text = "Veces practicada: $vecesPracticada"
        findViewById<TextView>(R.id.tvDetalleEjemplo).text = "\"$ejemploEn\""
    }

    fun volverALista(view: View) {
        finish()
    }
}