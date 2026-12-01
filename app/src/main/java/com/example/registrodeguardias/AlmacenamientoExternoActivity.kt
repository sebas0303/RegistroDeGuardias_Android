package com.example.registrodeguardias

import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileNotFoundException

class AlmacenamientoExternoActivity : AppCompatActivity() {

    private lateinit var etNombreMapa: EditText
    private lateinit var etCoordenadas: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnLeer: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_externo)

        etNombreMapa = findViewById(R.id.etNombreMapa)
        etCoordenadas = findViewById(R.id.etCoordenadasMapa)
        btnGuardar = findViewById(R.id.btnEscribirExterno)
        btnLeer = findViewById(R.id.btnLeerExterno)

        // 1. Escritura en Almacenamiento Externo Privado (DIRECTORY_DOCUMENTS)
        btnGuardar.setOnClickListener {
            val nombre = etNombreMapa.text.toString().trim()
            val contenido = etCoordenadas.text.toString()

            // Requisito 2: Comprobación defensiva del estado del medio externo
            if (!esAlmacenamientoExternoEscribible()) {
                Toast.makeText(this, "Error: El almacenamiento externo no está montado", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (nombre.isNotEmpty()) {
                try {
                    // Requisito 2: Persistir dentro de getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivoTarget = File(rutaDirectorio, nombre)

                    // Requisito 1: Cierre seguro del flujo mediante .use { ... }
                    archivoTarget.outputStream().use { flujoSalida ->
                        flujoSalida.write(contenido.toByteArray())
                    }

                    Toast.makeText(this, "Mapa guardado en Android/data/.../files/Documents/", Toast.LENGTH_SHORT).show()
                    etCoordenadas.text.clear()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al escribir en el mapa externo: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                val msjError = "Introduce el nombre del plano cartográfico"
                etNombreMapa.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Lectura desde Almacenamiento Externo Privado
        btnLeer.setOnClickListener {
            val nombre = etNombreMapa.text.toString().trim()

            // Requisito 2: Comprobación defensiva del estado del medio externo
            if (!esAlmacenamientoExternoLeible()) {
                Toast.makeText(this, "Error: El almacenamiento externo no está disponible para lectura", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (nombre.isNotEmpty()) {
                try {
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivoTarget = File(rutaDirectorio, nombre)

                    if (!archivoTarget.exists()) {
                        throw FileNotFoundException("El archivo $nombre no existe en la carpeta Documents")
                    }

                    // Requisito 1: Cierre seguro mediante .use { ... }
                    val textoRecuperado = archivoTarget.bufferedReader().use { lector ->
                        lector.readText()
                    }
                    etCoordenadas.setText(textoRecuperado)
                    Toast.makeText(this, "Mapa cargado correctamente", Toast.LENGTH_SHORT).show()
                } catch (e: FileNotFoundException) {
                    // Requisito 3: Captura explícita de FileNotFoundException
                    val msjError = "El plano especificado no existe en el almacenamiento externo"
                    etNombreMapa.error = msjError
                    Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al acceder al mapa: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                val msjError = "Especifica qué plano deseas consultar"
                etNombreMapa.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Métodos auxiliares para la verificación física del estado del medio
    private fun esAlmacenamientoExternoEscribible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado
    }

    private fun esAlmacenamientoExternoLeible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado || Environment.MEDIA_MOUNTED_READ_ONLY == estado
    }
}
