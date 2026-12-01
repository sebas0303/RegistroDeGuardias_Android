# 📜 Guía de Auditoría Táctica - Puestos de Guardia de Gondor

## 1. Persistencia de Preferencias (RegistroGuardia.xml)
- **Ruta privada:** `/data/data/com.example.registrodeguardias/shared_prefs/RegistroGuardia.xml`
- **Diccionario de Claves:**
  - `KEY_SOLDADO` (`String`): Nombre del efectivo.
  - `KEY_RANGO` (`Int`): `0` (Recluta), `1` (Capitán), `2` (Veterano).
  - `KEY_ESTADO` (`Boolean`): `true` (En Guardia) / `false` (En Reposo).

## 2. Almacenamiento Interno Privatizado (files/)
- **Ruta interna:** `data ➔ data ➔ com.example.registrodeguardias ➔ files ➔ (cronica.txt)`
- **Mecanismo:** `openFileOutput` / `openFileInput` con `Context.MODE_PRIVATE` y `.use { ... }`.

## 3. Almacenamiento Externo Privado (Documents/)
- **Ruta externa:** `sdcard ➔ Android ➔ data ➔ com.example.registrodeguardias ➔ files ➔ Documents ➔ (mapa_este.txt)`
- **Mecanismo:** `getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)` previa comprobación con `Environment.getExternalStorageState()`.
