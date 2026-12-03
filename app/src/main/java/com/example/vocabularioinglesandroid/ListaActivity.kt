package com.example.vocabularioinglesandroid

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListaActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var rvPalabras: RecyclerView
    private lateinit var tvUsuarioActual: TextView
    private lateinit var adapter: PalabraAdapter

    private val palabras = mutableListOf(
        PalabraIngles(
            id = 1,
            palabraEn = "Achievement",
            traduccionEs = "Logro",
            ejemploEn = "Finishing the project on time was a great achievement.",
            categoria = "Metas",
            vecesPracticada = 2
        ),
        PalabraIngles(
            id = 2,
            palabraEn = "Challenge",
            traduccionEs = "Desafío",
            ejemploEn = "Learning a new programming language is a fun challenge.",
            categoria = "Crecimiento",
            vecesPracticada = 1
        ),
        PalabraIngles(
            id = 3,
            palabraEn = "Reliable",
            traduccionEs = "Confiable",
            ejemploEn = "She is a very reliable teammate.",
            categoria = "Trabajo",
            vecesPracticada = 0
        ),
        PalabraIngles(
            id = 4,
            palabraEn = "Schedule",
            traduccionEs = "Horario / Agenda",
            ejemploEn = "My study schedule is organized every Sunday.",
            categoria = "Organización",
            vecesPracticada = 3
        ),
        PalabraIngles(
            id = 5,
            palabraEn = "Feedback",
            traduccionEs = "Retroalimentación",
            ejemploEn = "Constructive feedback helps us improve our app.",
            categoria = "Estudio",
            vecesPracticada = 1
        ),
        PalabraIngles(
            id = 6,
            palabraEn = "Journey",
            traduccionEs = "Trayecto / Viaje",
            ejemploEn = "Every learning journey starts with a single step.",
            categoria = "Viajes",
            vecesPracticada = 4
        )
    )

    private val agregarPalabraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val palabraEn = data?.getStringExtra("palabraEn").orEmpty()
            val traduccionEs = data?.getStringExtra("traduccionEs").orEmpty()
            val categoria = data?.getStringExtra("categoria").orEmpty()
            val ejemploEn = data?.getStringExtra("ejemploEn").orEmpty()

            if (palabraEn.isNotBlank() && traduccionEs.isNotBlank()) {
                val nuevaPalabra = PalabraIngles(
                    id = palabras.size + 1,
                    palabraEn = palabraEn,
                    traduccionEs = traduccionEs,
                    ejemploEn = ejemploEn,
                    categoria = categoria.ifBlank { "General" },
                    vecesPracticada = 0
                )
                palabras.add(nuevaPalabra)
                adapter.notifyItemInserted(palabras.size - 1)
                rvPalabras.scrollToPosition(palabras.size - 1)
                Toast.makeText(this, "Palabra '$palabraEn' agregada", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

        tvUsuarioActual.text = "Usuario: ${usuario.email ?: "Sin correo"}"

        adapter = PalabraAdapter(palabras) { palabraSeleccionada ->
            val intent = Intent(this, DetalleActivity::class.java).apply {
                putExtra("palabraEn", palabraSeleccionada.palabraEn)
                putExtra("traduccionEs", palabraSeleccionada.traduccionEs)
                putExtra("ejemploEn", palabraSeleccionada.ejemploEn)
                putExtra("categoria", palabraSeleccionada.categoria)
                putExtra("vecesPracticada", palabraSeleccionada.vecesPracticada)
            }
            startActivity(intent)
        }

        rvPalabras.layoutManager = LinearLayoutManager(this)
        rvPalabras.adapter = adapter
    }

    fun irAAgregar(view: View) {
        agregarPalabraLauncher.launch(Intent(this, AgregarActivity::class.java))
    }

    fun irAIa(view: View) {
        startActivity(Intent(this, IaActivity::class.java))
    }

    fun cerrarSesion(view: View) {
        auth.signOut()
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}