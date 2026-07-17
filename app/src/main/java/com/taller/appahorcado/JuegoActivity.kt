package com.taller.appahorcado

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class JuegoActivity : AppCompatActivity() {

    // Variables del estado del juego
    private lateinit var palabraSecreta: String
    private val letrasAdivinadas = mutableSetOf<Char>()
    private val letrasUsadas = mutableSetOf<Char>()
    private var errores = 0
    private val maxErrores = 6

    // Vistas
    private lateinit var ivAhorcado: ImageView
    private lateinit var tvPalabraOculta: TextView
    private lateinit var tvErrores: TextView
    private lateinit var tvLetrasUsadas: TextView
    private lateinit var gridLetras: GridLayout

    // Array de imágenes del ahorcado (0 = inicial, 6 = perdiste)
    private val imagenesAhorcado = intArrayOf(
        R.drawable.ahorcado_0,
        R.drawable.ahorcado_1,
        R.drawable.ahorcado_2,
        R.drawable.ahorcado_3,
        R.drawable.ahorcado_4,
        R.drawable.ahorcado_5,
        R.drawable.ahorcado_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)

        // Recibir la palabra secreta desde MainActivity
        palabraSecreta = intent.getStringExtra("PALABRA_SECRETA")?.uppercase() ?: "ANDROID"

        // Vincular vistas
        ivAhorcado = findViewById(R.id.ivAhorcado)
        tvPalabraOculta = findViewById(R.id.tvPalabraOculta)
        tvErrores = findViewById(R.id.tvErrores)
        tvLetrasUsadas = findViewById(R.id.tvLetrasUsadas)
        gridLetras = findViewById(R.id.gridLetras)

        // Inicializar la pantalla del juego
        actualizarPalabraOculta()
        actualizarContadorErrores()
        ivAhorcado.setImageResource(imagenesAhorcado[0])
        crearBotonesAlfabeto()
    }

    /**
     * Crea dinámicamente los botones del alfabeto A-Z
     */
    private fun crearBotonesAlfabeto() {
        val alfabeto = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ"
        gridLetras.columnCount = 7

        for (letra in alfabeto) {
            val btn = Button(this).apply {
                text = letra.toString()
                textSize = 16f
                setTextColor(ContextCompat.getColor(this@JuegoActivity, android.R.color.white))
                setBackgroundColor(ContextCompat.getColor(this@JuegoActivity, R.color.colorPrimary))
                gravity = Gravity.CENTER

                // Configurar layout dentro del GridLayout
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(4, 4, 4, 4)
                }
                layoutParams = params

                // Click: procesar la letra presionada
                setOnClickListener {
                    procesarLetra(letra, this)
                }
            }
            gridLetras.addView(btn)
        }
    }

    /**
     * Procesa cuando el usuario presiona una letra
     */
    private fun procesarLetra(letra: Char, boton: Button) {
        // Si ya se usó esa letra, no hacer nada
        if (letrasUsadas.contains(letra)) return

        letrasUsadas.add(letra)
        boton.isEnabled = false
        boton.alpha = 0.4f

        if (palabraSecreta.contains(letra)) {
            // Letra correcta: revelar todas sus posiciones
            letrasAdivinadas.add(letra)
            boton.setBackgroundColor(ContextCompat.getColor(this, R.color.colorAcierto))
            actualizarPalabraOculta()

            // Verificar victoria
            if (palabraGanada()) {
                mostrarVictoria()
            }
        } else {
            // Letra incorrecta: aumentar contador y dibujar parte del ahorcado
            errores++
            boton.setBackgroundColor(ContextCompat.getColor(this, R.color.colorError))
            actualizarContadorErrores()
            actualizarImagenAhorcado()

            // Verificar derrota
            if (errores >= maxErrores) {
                mostrarDerrota()
            }
        }

        actualizarLetrasUsadas()
    }

    /**
     * Actualiza la palabra mostrada con guiones bajos y letras adivinadas
     */
    private fun actualizarPalabraOculta() {
        val display = palabraSecreta.map { letra ->
            if (letrasAdivinadas.contains(letra)) letra else '_'
        }.joinToString(" ")
        tvPalabraOculta.text = display
    }

    /**
     * Actualiza el texto del contador de errores
     */
    private fun actualizarContadorErrores() {
        tvErrores.text = "Errores: $errores / $maxErrores"
    }

    /**
     * Cambia la imagen del ahorcado según los errores
     */
    private fun actualizarImagenAhorcado() {
        if (errores in imagenesAhorcado.indices) {
            ivAhorcado.setImageResource(imagenesAhorcado[errores])
        }
    }

    /**
     * Muestra las letras que ya se intentaron
     */
    private fun actualizarLetrasUsadas() {
        tvLetrasUsadas.text = "Letras usadas: ${letrasUsadas.sorted().joinToString(", ")}"
    }

    /**
     * Verifica si el usuario adivinó todas las letras de la palabra
     */
    private fun palabraGanada(): Boolean {
        return palabraSecreta.all { letrasAdivinadas.contains(it) }
    }

    /**
     * Muestra mensaje de victoria
     */
    private fun mostrarVictoria() {
        deshabilitarTodosLosBotones()
        AlertDialog.Builder(this)
            .setTitle("🎉 ¡Felicidades!")
            .setMessage("¡Ganaste!\n\nLa palabra era: $palabraSecreta")
            .setCancelable(false)
            .setPositiveButton("Jugar de nuevo") { _, _ ->
                reiniciarJuego()
            }
            .setNegativeButton("Salir") { _, _ ->
                finish()
            }
            .show()
    }

    /**
     * Muestra mensaje de derrota
     */
    private fun mostrarDerrota() {
        deshabilitarTodosLosBotones()
        AlertDialog.Builder(this)
            .setTitle("💀 Perdiste")
            .setMessage("¡Perdiste!\n\nLa palabra correcta era: $palabraSecreta")
            .setCancelable(false)
            .setPositiveButton("Intentar otra vez") { _, _ ->
                reiniciarJuego()
            }
            .setNegativeButton("Salir") { _, _ ->
                finish()
            }
            .show()
    }

    /**
     * Deshabilita todos los botones cuando el juego termina
     */
    private fun deshabilitarTodosLosBotones() {
        for (i in 0 until gridLetras.childCount) {
            gridLetras.getChildAt(i).isEnabled = false
        }
    }

    /**
     * Vuelve a la pantalla inicial para ingresar nueva palabra
     */
    private fun reiniciarJuego() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}