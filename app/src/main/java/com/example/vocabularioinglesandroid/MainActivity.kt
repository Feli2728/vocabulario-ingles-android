package com.example.vocabularioinglesandroid

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etCorreoLogin: EditText
    private lateinit var etClaveLogin: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // Si ya hay una sesión activa, entra directo a la Lista
        if (auth.currentUser != null) {
            irALista()
            return
        }

        etCorreoLogin = findViewById(R.id.etCorreoLogin)
        etClaveLogin = findViewById(R.id.etClaveLogin)
    }

    fun ingresar(view: View) {
        val correo = etCorreoLogin.text.toString().trim()
        val clave = etClaveLogin.text.toString()

        if (correo.isEmpty()) {
            etCorreoLogin.error = "Ingresa tu correo electrónico"
            etCorreoLogin.requestFocus()
            return
        }

        if (correo.length > 20) {
            etCorreoLogin.error = "El correo no puede superar 20 caracteres"
            etCorreoLogin.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoLogin.error = "Ingresa un correo válido"
            etCorreoLogin.requestFocus()
            return
        }

        if (clave.length < 6) {
            etClaveLogin.error = "La contraseña debe tener al menos 6 caracteres"
            etClaveLogin.requestFocus()
            return
        }

        if (clave.length > 15) {
            etClaveLogin.error = "La contraseña no puede superar 15 caracteres"
            etClaveLogin.requestFocus()
            return
        }

        auth.signInWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "¡Bienvenido/a!", Toast.LENGTH_SHORT).show()
                    irALista()
                } else {
                    Toast.makeText(
                        this,
                        "Correo o contraseña incorrectos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    fun irARegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }

    private fun irALista() {
        startActivity(Intent(this, ListaActivity::class.java))
        finish()
    }
}