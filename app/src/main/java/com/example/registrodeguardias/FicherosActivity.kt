package com.example.registrodeguardias

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.FileNotFoundException

class FicherosActivity : AppCompatActivity() {

    private lateinit var etNombreArchivo: EditText
    private lateinit var etContenido: EditText
    private lateinit var btnEscribir: Button
    private lateinit var btnLeer: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ficheros)

        // 1. Vinculación de componentes gráficos de almacenamiento interno
        etNombreArchivo = findViewById(R.id.etNombreArchivo)
        etContenido = findViewById(R.id.etContenidoFichero)
        btnEscribir = findViewById(R.id.btnEscribirFichero)
        btnLeer = findViewById(R.id.btnLeerFichero)

        // 2. Operación de ESCRITURA en almacenamiento interno privado
        btnEscribir.setOnClickListener {
            val nombre = etNombreArchivo.text.toString().trim()
            val texto = etContenido.text.toString()

            if (nombre.isNotEmpty()) {
                try {
                    // Requisito 1: MODE_PRIVATE y función de extensión .use { ... } para cierre seguro del buffer
                    openFileOutput(nombre, MODE_PRIVATE).use { flujoSalida ->
                        flujoSalida.write(texto.toByteArray())
                    }
                    Toast.makeText(this, "Pergamino guardado en el almacenamiento interno (files/)", Toast.LENGTH_SHORT).show()
                    etContenido.text.clear() // Limpieza de la memoria gráfica intermedia
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al escribir el pergamino: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                val msjError = "Especifica un nombre para el pergamino (ej: cronica.txt)"
                etNombreArchivo.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Operación de LECTURA desde almacenamiento interno privado
        btnLeer.setOnClickListener {
            val nombre = etNombreArchivo.text.toString().trim()

            if (nombre.isNotEmpty()) {
                try {
                    // Requisito 1: Cierre seguro del buffer mediante .use { ... }
                    val textoLeido = openFileInput(nombre).bufferedReader().use { lector ->
                        lector.readText()
                    }
                    etContenido.setText(textoLeido)
                    Toast.makeText(this, "Pergamino leído correctamente de la memoria interna", Toast.LENGTH_SHORT).show()
                } catch (e: FileNotFoundException) {
                    // Requisito 3: Captura explícita de FileNotFoundException
                    val msjError = "El pergamino especificado no existe en la ciudadela"
                    etNombreArchivo.error = msjError
                    Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error de E/S al leer: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                val msjError = "Introduce el nombre del pergamino a consultar"
                etNombreArchivo.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
