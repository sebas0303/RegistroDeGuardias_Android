package com.example.registrodeguardias

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class PreferenciasActivity : AppCompatActivity() {

    companion object {
        // Identificador del archivo físico XML privado (RegistroGuardia.xml)
        private const val PREFS_FILE = "RegistroGuardia"

        // Claves técnicas obligatorias del diccionario
        private const val KEY_SOLDADO = "KEY_SOLDADO"
        private const val KEY_RANGO = "KEY_RANGO"
        private const val KEY_ESTADO = "KEY_ESTADO"
    }

    private lateinit var etNombreGuardia: EditText
    private lateinit var spRangoMilitar: Spinner
    private lateinit var swEstadoTurno: SwitchCompat
    private lateinit var btnGuardar: Button
    private lateinit var tvUltimoRegistro: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferencias)

        // 1. Vinculación gráfica de componentes
        etNombreGuardia = findViewById(R.id.etNombreGuardia)
        spRangoMilitar = findViewById(R.id.spRangoMilitar)
        swEstadoTurno = findViewById(R.id.swEstadoTurno)
        btnGuardar = findViewById(R.id.btnGuardarPref)
        tvUltimoRegistro = findViewById(R.id.tvUltimoRegistro)

        // 2. Listener de Guardado Defensivo
        btnGuardar.setOnClickListener {
            val soldado = etNombreGuardia.text.toString().trim()
            val rango = spRangoMilitar.selectedItemPosition
            val estado = swEstadoTurno.isChecked

            // Validación defensiva: Nombre no libre/vacío
            if (soldado.isNotEmpty()) {
                guardarPreferencia(soldado, rango, estado)
            } else {
                val msjError = "Especifica el nombre del efectivo"
                etNombreGuardia.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Persiste los datos tácticos de forma defensiva mediante .apply()
     * en el archivo XML RegistroGuardia.xml
     */
    private fun guardarPreferencia(soldado: String, rango: Int, estado: Boolean) {
        val prefs = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        
        editor.putString(KEY_SOLDADO, soldado)
        editor.putInt(KEY_RANGO, rango)
        editor.putBoolean(KEY_ESTADO, estado)
        
        // Transacción asíncrona en disco (Evita bloqueos de UI)
        editor.apply()

        Toast.makeText(this, "Datos guardados en $PREFS_FILE.xml", Toast.LENGTH_SHORT).show()
    }
}
