package com.example.registrodeguardias

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(
    context: Context,
    name: String = "ejercito.db",
    factory: SQLiteDatabase.CursorFactory? = null,
    version: Int = 1
) : SQLiteOpenHelper(context, name, factory, version) {

    // Se ejecuta automáticamente al crear por primera vez ejercito.db en la app
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE batallones (" +
                    "nombre TEXT PRIMARY KEY, " +
                    "soldados INTEGER NOT NULL)"
        )
    }

    // Maneja la actualización de versión del esquema relacional
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS batallones")
        onCreate(db)
    }
}
