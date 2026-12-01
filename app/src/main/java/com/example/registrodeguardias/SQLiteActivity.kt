package com.example.registrodeguardias

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SQLiteActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etSoldados: EditText
    private lateinit var btnInsertar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnConsultar: Button
    private lateinit var tvConsola: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sqlite)

        etNombre = findViewById(R.id.etNombreBatallon)
        etSoldados = findViewById(R.id.etNumeroSoldados)
        btnInsertar = findViewById(R.id.btnInsertarBD)
        btnEliminar = findViewById(R.id.btnEliminarBD)
        btnConsultar = findViewById(R.id.btnConsultarBD)
        tvConsola = findViewById(R.id.tvConsolaBD)

        // Instanciamos el Helper para la base de datos ejercito.db (Versión 1)
        val helper = AdminSQLiteOpenHelper(this, "ejercito.db", null, 1)

        // 1. OPERACIÓN: ALTA / ACTUALIZACIÓN (insertWithOnConflict + CONFLICT_REPLACE)
        btnInsertar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val soldadosStr = etSoldados.text.toString().trim()

            if (nombre.isNotEmpty() && soldadosStr.isNotEmpty()) {
                val numSoldados = soldadosStr.toIntOrNull()
                if (numSoldados != null && numSoldados >= 0) {
                    val db = helper.writableDatabase
                    try {
                        val registro = ContentValues().apply {
                            put("nombre", nombre)
                            put("soldados", numSoldados)
                        }

                        // Requisito 2: Inserción o actualización segura en caso de conflicto de Primary Key
                        val resultado = db.insertWithOnConflict(
                            "batallones",
                            null,
                            registro,
                            SQLiteDatabase.CONFLICT_REPLACE
                        )

                        if (resultado != -1L) {
                            Toast.makeText(this, "Tropa registrada en el censo real (ejercito.db)", Toast.LENGTH_SHORT).show()
                            etNombre.text.clear()
                            etSoldados.text.clear()
                            btnConsultar.performClick() // Refresco automático de la consola
                        } else {
                            Toast.makeText(this, "Error de escritura en la base de datos", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this, "Error al insertar batallón: ${e.message}", Toast.LENGTH_SHORT).show()
                    } finally {
                        // Requisito 3: Gestión defensiva de recursos (db.close())
                        db.close()
                    }
                } else {
                    etSoldados.error = "Ingresa un número entero válido de efectivos"
                    Toast.makeText(this, "Error: Número de efectivos inválido", Toast.LENGTH_SHORT).show()
                }
            } else {
                val msjError = "Por favor, completa el nombre del batallón y número de efectivos"
                if (nombre.isEmpty()) etNombre.error = "Especifica el nombre del batallón"
                if (soldadosStr.isEmpty()) etSoldados.error = "Especifica la cantidad de efectivos"
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. OPERACIÓN: BAJA (delete parametrizado contra SQL Injection)
        btnEliminar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()

            if (nombre.isNotEmpty()) {
                val db = helper.writableDatabase
                try {
                    // Requisito 2: Borrado seguro filtrado por clave primaria con argumentos parametrizados
                    val cantidadAfectada = db.delete("batallones", "nombre = ?", arrayOf(nombre))

                    etNombre.text.clear()
                    etSoldados.text.clear()

                    if (cantidadAfectada > 0) {
                        Toast.makeText(this, "Batallón '$nombre' licenciado del ejército", Toast.LENGTH_SHORT).show()
                        btnConsultar.performClick()
                    } else {
                        Toast.makeText(this, "No existe el batallón '$nombre' en el censo", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al eliminar batallón: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    // Requisito 3: Gestión defensiva de recursos (db.close())
                    db.close()
                }
            } else {
                val msjError = "Especifica el nombre del batallón a dar de baja"
                etNombre.error = msjError
                Toast.makeText(this, "Error: $msjError", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. OPERACIÓN: CONSULTA (rawQuery + ORDER BY soldados DESC + cursor.close() + db.close())
        btnConsultar.setOnClickListener {
            val db = helper.readableDatabase
            var cursor: android.database.Cursor? = null
            try {
                // Requisito 2: Lectura ordenada por efectivos descendente
                cursor = db.rawQuery("SELECT nombre, soldados FROM batallones ORDER BY soldados DESC", null)

                val sb = StringBuilder()
                sb.append("📋 REPORTE DE FUERZAS OPERATIVAS (ejercito.db):\n")
                sb.append("===============================================\n\n")

                if (cursor.moveToFirst()) {
                    do {
                        val nombreBatallon = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                        val efectivos = cursor.getInt(cursor.getColumnIndexOrThrow("soldados"))
                        sb.append("• $nombreBatallon -> 👤 Efectivos: $efectivos\n")
                    } while (cursor.moveToNext())
                } else {
                    sb.append("Las tierras están en calma. No hay batallones registrados.")
                }

                tvConsola.text = sb.toString()
            } catch (e: Exception) {
                Toast.makeText(this, "Error al consultar censo: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                // Requisito 3: Cierre explícito obligatorio de cursor y db
                cursor?.close()
                db.close()
            }
        }
    }
}
