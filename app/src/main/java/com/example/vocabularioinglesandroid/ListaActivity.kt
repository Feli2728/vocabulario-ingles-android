package com.example.vocabularioinglesandroid

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var rvPalabras: RecyclerView
    private lateinit var tvUsuarioActual: TextView
    private lateinit var adapter: PalabraAdapter

    private val db = FirebaseFirestore.getInstance()

    private val palabras = mutableListOf<PalabraIngles>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        auth = FirebaseAuth.getInstance()

        tvUsuarioActual = findViewById(R.id.tvUsuarioActual)
        rvPalabras = findViewById(R.id.rvPalabras)

        val usuario = auth.currentUser

        if (usuario == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        tvUsuarioActual.text =
            "Usuario: ${usuario.email ?: "Sin correo"}"

        adapter = PalabraAdapter(palabras) { palabraSeleccionada ->

            val intent = Intent(
                this,
                DetalleActivity::class.java
            ).apply {

                putExtra("id", palabraSeleccionada.id)
                putExtra("palabraEn", palabraSeleccionada.palabraEn)
                putExtra("traduccionEs", palabraSeleccionada.traduccionEs)
                putExtra("ejemploEn", palabraSeleccionada.ejemploEn)
                putExtra("categoria", palabraSeleccionada.categoria)
                putExtra(
                    "vecesPracticada",
                    palabraSeleccionada.vecesPracticada
                )
            }

            startActivity(intent)
        }

        rvPalabras.layoutManager = LinearLayoutManager(this)
        rvPalabras.adapter = adapter
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            cargarPalabras()
        }
    }

    private fun cargarPalabras() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("usuarios")
            .document(uid)
            .collection("palabras")
            .orderBy("palabraEn")
            .get()
            .addOnCompleteListener { tarea ->

                if (isFinishing || isDestroyed ||
                    auth.currentUser?.uid != uid
                ) {
                    return@addOnCompleteListener
                }

                if (tarea.isSuccessful) {

                    palabras.clear()

                    val documentos = tarea.result

                    for (documento in documentos) {

                        val palabra = PalabraIngles(
                            id = documento.id,

                            palabraEn =
                                documento.getString("palabraEn") ?: "",

                            traduccionEs =
                                documento.getString("traduccionEs") ?: "",

                            ejemploEn =
                                documento.getString("ejemploEn") ?: "",

                            categoria =
                                documento.getString("categoria") ?: "General",

                            vecesPracticada =
                                (documento.getLong("vecesPracticada") ?: 0L)
                                    .toInt()
                        )

                        palabras.add(palabra)
                    }

                    adapter.notifyDataSetChanged()

                } else {

                    Toast.makeText(
                        this,
                        "Error al cargar las palabras",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun irAAgregar(view: View) {
        startActivity(Intent(this, AgregarActivity::class.java))
    }

    fun irAIa(view: View) {
        startActivity(Intent(this, IaActivity::class.java))
    }

    fun cerrarSesion(view: View) {

        auth.signOut()

        palabras.clear()
        adapter.notifyDataSetChanged()

        Toast.makeText(
            this,
            "Sesión cerrada",
            Toast.LENGTH_SHORT
        ).show()

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}