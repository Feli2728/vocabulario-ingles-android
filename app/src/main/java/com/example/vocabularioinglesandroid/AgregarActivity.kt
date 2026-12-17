package com.example.vocabularioinglesandroid

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AgregarActivity : AppCompatActivity() {

    private lateinit var etPalabraEn: EditText
    private lateinit var etTraduccionEs: EditText
    private lateinit var spCategoria: Spinner
    private lateinit var etNuevaCategoria: EditText
    private lateinit var etEjemploEn: EditText
    private lateinit var spinnerAdapter: ArrayAdapter<String>

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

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

        spCategoria.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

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

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }

    fun guardarPalabra(view: View) {

        val palabra = etPalabraEn.text.toString().trim()
        val traduccion = etTraduccionEs.text.toString().trim()
        val seleccionada =
            spCategoria.selectedItem?.toString() ?: "General"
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

        val categoriaFinal = if (
            seleccionada == opcionNuevaCategoria
        ) {
            val nuevaCat =
                etNuevaCategoria.text.toString().trim()

            if (nuevaCat.isEmpty()) {
                etNuevaCategoria.error =
                    "Escribe el nombre de la nueva categoría"
                etNuevaCategoria.requestFocus()
                return
            }

            nuevaCat
        } else {
            seleccionada
        }

        if (ejemplo.isEmpty()) {
            etEjemploEn.error = "Ingresa un ejemplo de uso en inglés"
            etEjemploEn.requestFocus()
            return
        }

        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val datos = hashMapOf(
            "palabraEn" to palabra,
            "traduccionEs" to traduccion,
            "categoria" to categoriaFinal,
            "ejemploEn" to ejemplo,
            "vecesPracticada" to 0
        )

        view.isEnabled = false

        db.collection("usuarios")
            .document(uid)
            .collection("palabras")
            .add(datos)
            .addOnCompleteListener { tarea ->

                view.isEnabled = true

                if (tarea.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Palabra guardada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(Activity.RESULT_OK)
                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Error al guardar la palabra",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun cancelarAgregar(view: View) {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }
}