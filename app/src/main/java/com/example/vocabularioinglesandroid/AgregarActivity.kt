package com.example.vocabularioinglesandroid

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AgregarActivity : AppCompatActivity() {

    private lateinit var etPalabraEn: EditText
    private lateinit var etTraduccionEs: EditText
    private lateinit var spCategoria: Spinner
    private lateinit var etNuevaCategoria: EditText
    private lateinit var etEjemploEn: EditText
    private lateinit var spinnerAdapter: ArrayAdapter<String>

    private val opcionNuevaCategoria = "+ Nueva categoría..."

    private val categorias = mutableListOf(
        "Metas",
        "Crecimiento",
        "Trabajo",
        "Organización",
        "Estudio",
        "Viajes",
        opcionNuevaCategoria
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        etPalabraEn = findViewById(R.id.etPalabraEn)
        etTraduccionEs = findViewById(R.id.etTraduccionEs)
        spCategoria = findViewById(R.id.spCategoria)
        etNuevaCategoria = findViewById(R.id.etNuevaCategoria)
        etEjemploEn = findViewById(R.id.etEjemploEn)

        spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categorias
        )
        spCategoria.adapter = spinnerAdapter

        spCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val seleccionada = categorias[position]
                if (seleccionada == opcionNuevaCategoria) {
                    etNuevaCategoria.visibility = View.VISIBLE
                    etNuevaCategoria.requestFocus()
                } else {
                    etNuevaCategoria.visibility = View.GONE
                    etNuevaCategoria.text.clear()
                    etNuevaCategoria.error = null
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    fun guardarPalabra(view: View) {
        val palabra = etPalabraEn.text.toString().trim()
        val traduccion = etTraduccionEs.text.toString().trim()
        val seleccionada = spCategoria.selectedItem?.toString() ?: "General"
        val ejemplo = etEjemploEn.text.toString().trim()

        if (palabra.isEmpty()) {
            etPalabraEn.error = "Ingresa la palabra en inglés"
            etPalabraEn.requestFocus()
            return
        }

        if (traduccion.isEmpty()) {
            etTraduccionEs.error = "Ingresa la traducción en español"
            etTraduccionEs.requestFocus()
            return
        }

        val categoriaFinal = if (seleccionada == opcionNuevaCategoria) {
            val nuevaCat = etNuevaCategoria.text.toString().trim()
            if (nuevaCat.isEmpty()) {
                etNuevaCategoria.error = "Escribe el nombre de la nueva categoría"
                etNuevaCategoria.requestFocus()
                return
            }
            agregarCategoriaSiNoExiste(nuevaCat)
            nuevaCat
        } else {
            seleccionada
        }

        if (ejemplo.isEmpty()) {
            etEjemploEn.error = "Ingresa un ejemplo de uso en inglés"
            etEjemploEn.requestFocus()
            return
        }

        Toast.makeText(
            this,
            "Guardando '$palabra' en $categoriaFinal",
            Toast.LENGTH_SHORT
        ).show()

        val resultIntent = Intent().apply {
            putExtra("palabraEn", palabra)
            putExtra("traduccionEs", traduccion)
            putExtra("categoria", categoriaFinal)
            putExtra("ejemploEn", ejemplo)
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    private fun agregarCategoriaSiNoExiste(nuevaCategoria: String) {
        val existe = categorias.any { it.equals(nuevaCategoria, ignoreCase = true) }
        if (!existe) {
            val indiceAntesDeAgregar = (categorias.size - 1).coerceAtLeast(0)
            categorias.add(indiceAntesDeAgregar, nuevaCategoria)
            spinnerAdapter.notifyDataSetChanged()
        }
    }

    fun cancelarAgregar(view: View) {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }
}