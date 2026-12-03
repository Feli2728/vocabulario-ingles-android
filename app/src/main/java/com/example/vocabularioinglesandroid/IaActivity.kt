package com.example.vocabularioinglesandroid

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class IaActivity : AppCompatActivity() {

    private lateinit var etOracionIa: EditText
    private lateinit var tvResultadoIa: TextView

    private val palabrasClave = listOf(
        "achievement",
        "challenge",
        "reliable",
        "schedule",
        "feedback",
        "journey"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)

        etOracionIa = findViewById(R.id.etOracionIa)
        tvResultadoIa = findViewById(R.id.tvResultadoIa)
    }

    fun evaluarOracion(view: View) {
        val oracion = etOracionIa.text.toString().trim()

        if (oracion.isEmpty()) {
            etOracionIa.error = "Escribe una oración en inglés primero"
            etOracionIa.requestFocus()
            return
        }

        val palabras = oracion.split("\\s+".toRegex())
        val cantidadPalabras = palabras.size
        val comienzaMayuscula = oracion.first().isUpperCase()
        val terminaPuntuacion = oracion.endsWith(".") || oracion.endsWith("!") || oracion.endsWith("?")
        val minuscula = oracion.lowercase()
        val detectadas = palabrasClave.filter { minuscula.contains(it) }

        val nivelEstimado = when {
            cantidadPalabras >= 8 && comienzaMayuscula && terminaPuntuacion -> "Fluido / Intermedio"
            cantidadPalabras >= 5 -> "En desarrollo"
            else -> "Básico / Inicial"
        }

        val retroalimentacion = buildString {
            appendLine("Tu oración: \"$oracion\"")
            appendLine("Palabras: $cantidadPalabras · Nivel estimado: $nivelEstimado")
            appendLine()

            if (detectadas.isNotEmpty()) {
                appendLine("Vocabulario detectado: ${detectadas.joinToString(", ")}")
            } else {
                appendLine("Tip: intenta incluir una palabra de tu lista como 'achievement' o 'schedule'.")
            }

            if (!comienzaMayuscula) {
                appendLine("Corrección: inicia la oración con mayúscula.")
            }
            if (!terminaPuntuacion) {
                appendLine("Corrección: termina la oración con punto (.), ! o ?.")
            }

            appendLine()
            appendLine("Ejemplo modelo:")
            appendLine("\"Completing this app on time is a great achievement for our team.\"")
            appendLine()
            appendLine("Mini reto: traduce al español tu oración y dilo en voz alta.")
        }

        tvResultadoIa.text = retroalimentacion
    }

    fun volverDesdeIa(view: View) {
        finish()
    }
}