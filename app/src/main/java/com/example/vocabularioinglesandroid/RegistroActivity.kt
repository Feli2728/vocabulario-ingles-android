package com.example.vocabularioinglesandroid

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etNombreRegistro: EditText
    private lateinit var etCorreoRegistro: EditText
    private lateinit var etClaveRegistro: EditText
    private lateinit var etConfirmarClave: EditText
    private lateinit var rgNivel: RadioGroup
    private lateinit var cbTerminos: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()
        etNombreRegistro = findViewById(R.id.etNombreRegistro)
        etCorreoRegistro = findViewById(R.id.etCorreoRegistro)
        etClaveRegistro = findViewById(R.id.etClaveRegistro)
        etConfirmarClave = findViewById(R.id.etConfirmarClave)
        rgNivel = findViewById(R.id.rgNivel)
        cbTerminos = findViewById(R.id.cbTerminos)
    }

    fun registrar(view: View) {
        val nombre = etNombreRegistro.text.toString().trim()
        val correo = etCorreoRegistro.text.toString().trim()
        val clave = etClaveRegistro.text.toString()
        val confirmarClave = etConfirmarClave.text.toString()

        if (nombre.isEmpty()) {
            etNombreRegistro.error = "Ingresa tu nombre"
            etNombreRegistro.requestFocus()
            return
        }

        if (nombre.length > 60) {
            etNombreRegistro.error = "El nombre no puede superar 60 caracteres"
            etNombreRegistro.requestFocus()
            return
        }

        if (correo.isEmpty() || correo.length > 20 || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreoRegistro.error = "Ingresa un correo válido (máx. 20 caracteres)"
            etCorreoRegistro.requestFocus()
            return
        }

        if (clave.length < 6) {
            etClaveRegistro.error = "La contraseña debe tener al menos 6 caracteres"
            etClaveRegistro.requestFocus()
            return
        }

        if (clave.length > 15) {
            etClaveRegistro.error = "La contraseña no puede superar 15 caracteres"
            etClaveRegistro.requestFocus()
            return
        }

        if (clave != confirmarClave) {
            etConfirmarClave.error = "Las contraseñas no coinciden"
            etConfirmarClave.requestFocus()
            return
        }

        if (!cbTerminos.isChecked) {
            Toast.makeText(
                this,
                "Debes aceptar los términos y condiciones",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val opcionSeleccionadaId = rgNivel.checkedRadioButtonId
        val nivelElegido = if (opcionSeleccionadaId != -1) {
            findViewById<RadioButton>(opcionSeleccionadaId).text.toString()
        } else {
            "Básico"
        }

        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.signOut()
                    Toast.makeText(
                        this,
                        "Cuenta creada: $nombre ($nivelElegido)",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    if (task.exception is FirebaseAuthUserCollisionException) {
                        etCorreoRegistro.error = "Este correo ya tiene una cuenta registrada"
                        etCorreoRegistro.requestFocus()
                    } else {
                        Toast.makeText(
                            this,
                            "Error al registrar: ${task.exception?.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
    }

    fun irALogin(view: View) {
        finish()
    }
}