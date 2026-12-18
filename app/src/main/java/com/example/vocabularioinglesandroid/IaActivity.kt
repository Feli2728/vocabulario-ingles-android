package com.example.vocabularioinglesandroid

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class IaActivity : AppCompatActivity() {

    private lateinit var etOracionIa: EditText
    private lateinit var tvResultadoIa: TextView
    private lateinit var btnEvaluarIa: Button

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        etOracionIa = findViewById(R.id.etOracionIa)
        tvResultadoIa = findViewById(R.id.tvResultadoIa)
        btnEvaluarIa = findViewById(R.id.btnEvaluarIa)
    }

    fun evaluarOracion(view: View) {

        val oracion = etOracionIa.text.toString().trim()

        if (oracion.isEmpty()) {
            etOracionIa.error =
                getString(R.string.ia_campo_vacio)

            etOracionIa.requestFocus()
            return
        }

        etOracionIa.error = null
        btnEvaluarIa.isEnabled = false

        tvResultadoIa.text =
            getString(R.string.ia_espera)

        consultarPalabras(oracion)
    }

    private fun consultarPalabras(oracion: String) {

        val uid = auth.currentUser?.uid

        if (uid == null) {

            tvResultadoIa.text =
                getString(R.string.ia_error_firestore)

            btnEvaluarIa.isEnabled = true
            return
        }

        db.collection("usuarios")
            .document(uid)
            .collection("palabras")
            .orderBy("palabraEn")
            .get(Source.SERVER)
            .addOnCompleteListener { tarea ->

                if (isFinishing || isDestroyed) {
                    return@addOnCompleteListener
                }

                if (tarea.isSuccessful) {

                    val documentos = tarea.result

                    if (documentos.isEmpty) {

                        tvResultadoIa.text =
                            getString(R.string.ia_sin_registros)

                        btnEvaluarIa.isEnabled = true

                        return@addOnCompleteListener
                    }

                    val vocabulario = StringBuilder()

                    for (documento in documentos) {

                        val palabra =
                            documento.getString("palabraEn") ?: ""

                        val traduccion =
                            documento.getString("traduccionEs") ?: ""

                        vocabulario.append(
                            "- Inglés: $palabra | Español: $traduccion\n"
                        )
                    }

                    consultarGemini(
                        oracion,
                        vocabulario.toString()
                    )

                } else {

                    tvResultadoIa.text =
                        getString(R.string.ia_error_firestore)

                    btnEvaluarIa.isEnabled = true
                }
            }
    }

    private fun consultarGemini(
        oracion: String,
        vocabulario: String
    ) {

        val prompt = getString(
            R.string.ia_prompt,
            oracion,
            vocabulario
        )

        lifecycleScope.launch {

            try {

                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    modelName = getString(R.string.gemini_model)
                )

                val respuesta = modelo.generateContent(prompt)

                tvResultadoIa.text =
                    respuesta.text
                        ?: getString(R.string.ia_error)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                tvResultadoIa.text =
                    getString(R.string.ia_error)

            } finally {

                btnEvaluarIa.isEnabled = true
            }
        }
    }

    fun volverDesdeIa(view: View) {
        finish()
    }
}