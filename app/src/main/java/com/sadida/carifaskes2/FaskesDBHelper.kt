package com.sadida.carifaskes2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class FaskesDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "carifaskes.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_NAME = "faskes"
        private const val COL_ID = "id"
        private const val COL_NAMA = "nama"
        private const val COL_JENIS = "jenis"
        private const val COL_LAT = "lat"
        private const val COL_LON = "lon"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT,
                $COL_JENIS TEXT,
                $COL_LAT REAL,
                $COL_LON REAL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // ================= INSERT =================
    fun insertFaskes(nama: String, jenis: String, lat: Double, lon: Double) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, nama)
            put(COL_JENIS, jenis)
            put(COL_LAT, lat)
            put(COL_LON, lon)
        }
        db.insert(TABLE_NAME, null, values)
    }

    // ================= CHECK EMPTY =================
    fun isDataEmpty(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_NAME", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count == 0
    }

    // ================= GET ALL =================
    fun getAllFaskes(): List<Faskes> {
        val list = mutableListOf<Faskes>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Faskes(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JENIS)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LON))
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    // ================= FILTER BY JENIS =================
    fun getFaskesByJenis(jenis: String): List<Faskes> {
        val list = mutableListOf<Faskes>()
        val db = readableDatabase

        val cursor = if (jenis.isEmpty()) {
            db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        } else {
            db.rawQuery(
                "SELECT * FROM $TABLE_NAME WHERE LOWER($COL_JENIS) LIKE ?",
                arrayOf("%${jenis.lowercase()}%")
            )
        }

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Faskes(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_JENIS)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LON))
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }
}
