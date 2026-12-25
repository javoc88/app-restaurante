package com.example.apprestaurante

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.widget.SwitchCompat
import android.widget.TextView
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.apprestaurante.modelo.CuentaMesa
import com.example.apprestaurante.modelo.ItemMenu
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Platos
    private val pastelChoclo = ItemMenu("Pastel de Choclo", 12000)
    private val cazuela = ItemMenu("Cazuela", 10000)

    // Cuenta
    private val cuentaMesa = CuentaMesa(mesa = 1, aceptaPropina = true)

    // Formato para pesos chilenos
    private val formatoCLP: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale("es", "CL")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
    }

    // Componentes de la interfaz
    private lateinit var etCantidadPastel: EditText
    private lateinit var etCantidadCazuela: EditText
    private lateinit var tvSubtotalPastel: TextView
    private lateinit var tvSubtotalCazuela: TextView
    private lateinit var tvTotalSinPropina: TextView
    private lateinit var tvMontoPropina: TextView
    private lateinit var tvTotalFinal: TextView
    private lateinit var swPropina: SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        configurarBarrasDelSistema()

        etCantidadPastel = findViewById(R.id.etCantidadPastel)
        etCantidadCazuela = findViewById(R.id.etCantidadCazuela)
        tvSubtotalPastel = findViewById(R.id.tvSubtotalPastel)
        tvSubtotalCazuela = findViewById(R.id.tvSubtotalCazuela)
        tvTotalSinPropina = findViewById(R.id.tvTotalSinPropina)
        tvMontoPropina = findViewById(R.id.tvMontoPropina)
        tvTotalFinal = findViewById(R.id.tvTotalFinal)
        swPropina = findViewById(R.id.swPropina)

        // Inicializa cuenta en 0
        cuentaMesa.agregarItem(pastelChoclo, 0)
        cuentaMesa.agregarItem(cazuela, 0)

        // Sincroniza el estado inicial del Switch
        cuentaMesa.aceptaPropina = swPropina.isChecked

        configurarListeners()
        actualizarInterfaz()
    }

    // Configura eventos de la interfaz
    private fun configurarListeners() {

        val watcher = object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) = Unit

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                sincronizarCantidadesYCalcular()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        }

        // Detecta cambios en cantidades
        etCantidadPastel.addTextChangedListener(watcher)
        etCantidadCazuela.addTextChangedListener(watcher)

        // Detecta cambios en opción de propina
        swPropina.setOnCheckedChangeListener { _, isChecked ->
            cuentaMesa.aceptaPropina = isChecked
            actualizarInterfaz()
        }
    }

    // Obtiene cantidades y actualiza la cuenta
    private fun sincronizarCantidadesYCalcular() {

        val cantPastel = obtenerCantidad(etCantidadPastel)
        val cantCazuela = obtenerCantidad(etCantidadCazuela)

        cuentaMesa.agregarItem(pastelChoclo, cantPastel)
        cuentaMesa.agregarItem(cazuela, cantCazuela)

        actualizarInterfaz()
    }

    // Convierte a un número entero
    private fun obtenerCantidad(campo: EditText): Int {
        return campo.text.toString().toIntOrNull() ?: 0
    }

    // Actualiza subtotales y totales de la pantalla
    private fun actualizarInterfaz() {

        val cantPastel = obtenerCantidad(etCantidadPastel)
        val cantCazuela = obtenerCantidad(etCantidadCazuela)

        val subtotalPastel = pastelChoclo.precio * cantPastel
        val subtotalCazuela = cazuela.precio * cantCazuela

        tvSubtotalPastel.text = formatoCLP.format(subtotalPastel)
        tvSubtotalCazuela.text = formatoCLP.format(subtotalCazuela)

        tvTotalSinPropina.text =
            formatoCLP.format(cuentaMesa.calcularTotalSinPropina())

        tvMontoPropina.text =
            formatoCLP.format(cuentaMesa.calcularPropina())

        tvTotalFinal.text =
            formatoCLP.format(cuentaMesa.calcularTotalConPropina())
    }

    private fun configurarBarrasDelSistema() {
        val vistaPrincipal = findViewById<View>(R.id.mainLayout)

        val paddingInicialIzquierdo = vistaPrincipal.paddingLeft
        val paddingInicialSuperior = vistaPrincipal.paddingTop
        val paddingInicialDerecho = vistaPrincipal.paddingRight
        val paddingInicialInferior = vistaPrincipal.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(vistaPrincipal) { vista, insets ->

            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            vista.setPadding(
                paddingInicialIzquierdo + barras.left,
                paddingInicialSuperior + barras.top,
                paddingInicialDerecho + barras.right,
                paddingInicialInferior + barras.bottom
            )

            insets
        }
    }
}
