package com.taller.appahorcado

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etPalabraSecreta: EditText
    private lateinit var btnIniciar: Button
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Vincular vistas con sus IDs del XML
        etPalabraSecreta = findViewById(R.id.etPalabraSecreta)
        btnIniciar = findViewById(R.id.btnIniciar)
        tvError = findViewById(R.id.tvError)

        // Configurar el evento click del botón Iniciar
        btnIniciar.setOnClickListener {
            val palabra = etPalabraSecreta.text.toString().trim()

            // Validar la palabra ingresada
            when {
                // Validación 1: No esté vacío
                palabra.isEmpty() -> {
                    mostrarError("La palabra no puede estar vacía")
                }
                // Validación 2: Solo contenga letras (incluyendo ñ y vocales con tilde)
                !palabra.matches(Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ]+$")) -> {
                    mostrarError("La palabra solo puede contener letras (sin números, espacios ni símbolos)")
                }
                // Validación adicional: longitud mínima razonable
                palabra.length < 3 -> {
                    mostrarError("La palabra debe tener al menos 3 letras")
                }
                // Si pasa todas las validaciones, iniciar el juego
                else -> {
                    tvError.visibility = TextView.GONE
                    iniciarJuego(palabra.uppercase())
                }
            }
        }
    }

    /**
     * Muestra un mensaje de error tanto en TextView como en Toast
     */
    private fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = TextView.VISIBLE
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    /**
     * Inicia la actividad del juego pasando la palabra secreta
     */
    private fun iniciarJuego(palabra: String) {
        val intent = Intent(this, JuegoActivity::class.java)
        intent.putExtra("PALABRA_SECRETA", palabra)
        startActivity(intent)
    }
}