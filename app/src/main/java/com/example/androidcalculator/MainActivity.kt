package com.example.androidcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

class MainActivity : AppCompatActivity() {

    private lateinit var txtPantalla: TextView
    private lateinit var selectorAngulo: Switch

    private var entrada = ""
    private var acumulador = 0.0 // Guardar numeros temporalmente
    private var operador = "" // Para realizar las operaciones
    private var nuevaEntrada = true // para borrar despues de usar =

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Enlazamos variables con los ID del XML
        txtPantalla = findViewById(R.id.tvDisplay)
        selectorAngulo = findViewById(R.id.switchAngleMode)

        selectorAngulo.setOnCheckedChangeListener { _, estaActivado ->
            selectorAngulo.text = if (estaActivado) "Radianes" else "Grados"
        }
        configurarBotones()
    }

    private fun configurarBotones() {
        // Creamos una lista con los IDs de todos los botones de números y el punto
        val idsNumeros = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        )
        // Recorremos la lista y le asignamos la misma acción a todos
        for (id in idsNumeros) {
            findViewById<Button>(id).setOnClickListener { boton ->
                pulsarNumeros((boton as Button).text.toString())
            }
        }

        // Asignamos acciones a los operadores básicos enviando su símbolo correspondiente
        findViewById<Button>(R.id.btnAdd).setOnClickListener { pulsarOperador("+") }
        findViewById<Button>(R.id.btnSub).setOnClickListener { pulsarOperador("-") }
        findViewById<Button>(R.id.btnMul).setOnClickListener { pulsarOperador("*") }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { pulsarOperador("/") }

        // Asignamos acciones a trigonometría
        findViewById<Button>(R.id.btnSin).setOnClickListener { trigonometria("Sin") }
        findViewById<Button>(R.id.btnCos).setOnClickListener { trigonometria("Cos") }
        findViewById<Button>(R.id.btnTan).setOnClickListener { trigonometria("Tan") }

        // Acciones únicas
        findViewById<Button>(R.id.btnEq).setOnClickListener { igual() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { borrar() }
    }

    private fun pulsarNumeros(numero: String) {
        // Si acabamos de pulsar un operador o igual, limpiamos la pantalla para el nuevo número
        if (nuevaEntrada) {
            txtPantalla.text = ""
            nuevaEntrada = false // Ya no es nueva entrada, estamos escribiendo
        }
        txtPantalla.append(numero) // Añadimos el número al final de la pantalla
        entrada = txtPantalla.text.toString() // Guardamos lo que se ve en la variable
    }

    private fun pulsarOperador(nuevoOperador: String) {
        if (entrada.isNotEmpty()) {
            if (operador.isEmpty()) {
                // Es el primer operador que pulsamos, guardamos el número en el acumulador
                acumulador = entrada.toDouble()
            } else {
                // Si ya había una operación pendiente (ej. 1 + 2 y pulsamos *), resolvemos la anterior
                acumulador = calcular(acumulador, entrada.toDouble(), operador)
                txtPantalla.text = formatearResultado(acumulador)
            }
        }
        operador = nuevoOperador // Guardamos el nuevo operador que acabamos de pulsar
        nuevaEntrada = true // El próximo número que se teclee debe ir en una pantalla limpia
    }

    private fun trigonometria(funcion: String) {
        if (entrada.isEmpty()) entrada = "0"
        var valor = entrada.toDouble()

        // Verificamos en qué posición está el Switch
        val esRadianes = selectorAngulo.isChecked
        if (!esRadianes) {
            valor = Math.toRadians(valor) // Si está en Grados, lo convertimos a Radianes para la fórmula
        }

        // Ejecutamos la función matemática elegida
        val resultado = when (funcion) {
            "Sin" -> sin(valor)
            "Cos" -> cos(valor)
            "Tan" -> tan(valor)
            else -> 0.0
        }

        txtPantalla.text = formatearResultado(resultado)
        entrada = resultado.toString() // El resultado se vuelve la nueva entrada
        acumulador = resultado
        nuevaEntrada = true // Listo para empezar de nuevo
        operador = ""
    }

    private fun borrar() {
        entrada = ""
        acumulador = 0.0
        operador = ""
        nuevaEntrada = true
        txtPantalla.text = "0"
    }

    private fun calcular(operador1: Double, operador2: Double, signo: String): Double {
        return when (signo) {
            "+" -> operador1 + operador2
            "-" -> operador1 - operador2
            "*" -> operador1 * operador2
            "/" -> if (operador2 != 0.0) operador1 / operador2 else 0.0 // Evitar error si dividen por 0
            else -> operador1
        }
    }

    private fun formatearResultado(resultado: Double): String {
        return if (resultado % 1.0 == 0.0) {
            resultado.toLong().toString()
        } else {
            resultado.toString()
        }
    }

    private fun igual() {
        if (entrada.isNotEmpty() && operador.isNotEmpty()) {
            acumulador = calcular(acumulador, entrada.toDouble(), operador)
            txtPantalla.text = formatearResultado(acumulador) // Mostramos resultado

            // Reiniciamos las variables para permitir seguir operando sobre el resultado
            operador = ""
            entrada = acumulador.toString()
            nuevaEntrada = true
        }
    }
}
