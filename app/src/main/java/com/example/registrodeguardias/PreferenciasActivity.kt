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

    // 3. Requisito Obligatorio: Carga automatizada dentro del callback onResume()
    override fun onResume() {
        super.onResume()
        restaurarInterfaz()
    }

    /**
     * Persiste los datos tácticos de forma defensiva mediante .apply()
     * y limpia la memoria intermedia del EditText únicamente tras confirmar
     * la transacción asíncrona en disco.
     */
    private fun guardarPreferencia(soldado: String, rango: Int, estado: Boolean) {
        val prefs = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        
        editor.putString(KEY_SOLDADO, soldado)
        editor.putInt(KEY_RANGO, rango)
        editor.putBoolean(KEY_ESTADO, estado)
        
        // Transacción asíncrona en disco (Evita bloqueos de UI)
        editor.apply()

        // Control defensivo: Limpiar la memoria gráfica intermedia (EditText)
        // tras procesar .apply()
        etNombreGuardia.text.clear()

        Toast.makeText(this, "Datos guardados en $PREFS_FILE.xml", Toast.LENGTH_SHORT).show()

        // Actualizamos la pantalla restaurando los datos persistidos desde SharedPreferences
        restaurarInterfaz()
    }

    /**
     * Recupera el estado persistido desde RegistroGuardia.xml
     * y restaura los componentes de la interfaz de usuario.
     */
    private fun restaurarInterfaz() {
        val prefs = getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

        val soldado = prefs.getString(KEY_SOLDADO, null)
        val rango = prefs.getInt(KEY_RANGO, 0)
        val estado = prefs.getBoolean(KEY_ESTADO, false)

        if (!soldado.isNullOrEmpty()) {
            etNombreGuardia.setText(soldado)
            spRangoMilitar.setSelection(rango)
            swEstadoTurno.isChecked = estado

            val textoRango = when (rango) {
                0 -> "0 (Recluta)"
                1 -> "1 (Capitán)"
                2 -> "2 (Veterano)"
                else -> "$rango (Desconocido)"
            }
            val textoEstado = if (estado) "En Guardia (true)" else "En Reposo (false)"

            tvUltimoRegistro.text = "Efectivo: $soldado | Rango: $textoRango | Estado: $textoEstado"
        } else {
            tvUltimoRegistro.text = "Sin registros tácticos en $PREFS_FILE.xml"
        }
    }
}
