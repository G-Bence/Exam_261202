package com.example.exam_261202

import android.content.ContentValues
import  android.database.sqlite.SQLiteDatabase
import  android.database.sqlite.SQLiteOpenHelper
import  android.content.Context


class Parking_DB_Helper(context: Context): SQLiteOpenHelper(context, "parking.db", null, 1 ) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
                CREATE TABLE parking(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT NOT NULL,
                arrival_time INTEGER,
                departure_time INTEGER,
                fee INTEGER
                )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }

    fun addParking(plate: String, arrival_time: Int, departure_time: Int, fee: Int){
        val values = ContentValues().apply{
            put("plate", plate)
            put("arrival_time", arrival_time)
            put("departure_time", departure_time)
            put("fee", fee)
        }
        writableDatabase.insert("parking", null, values)
    }

    fun getAllParkings(): List<Parking>{
        val parkings = mutableListOf<Parking>()

        val cursor = readableDatabase.rawQuery("SELECT * FROM parking ORDER BY id DESC", null)

        cursor.use {
            while (it.moveToNext()){
                parkings.add(
                    Parking(
                        id = it.getInt(it.getColumnIndexOrThrow("id")),
                        plate = it.getString(it.getColumnIndexOrThrow("plate")),
                        arrival_time = it.getInt(it.getColumnIndexOrThrow("arrival_time")),
                        departure_time = it.getInt(it.getColumnIndexOrThrow("departure_time")),
                        fee = it.getInt(it.getColumnIndexOrThrow("fee"))
                    )
                )
            }
        }

        return parkings;
    }

    fun isPlateInUse(plate: String): Boolean{
        val platesInUse =mutableListOf<String>()

        val cursor = readableDatabase.rawQuery("SELECT * FROM parking WHERE plate == ?", arrayOf(plate))

        cursor.use {
            while (it.moveToNext()){
                platesInUse.add(
                    it.getString(it.getColumnIndexOrThrow("plate"))
                )
            }
        }

        return (if(platesInUse.size > 1) true else false);
    }

    fun updateParking(id: Int, plate: String, arrival_time: Int, departure_time: Int, fee: Int){
        val values = ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrival_time)
            put("departure_time", departure_time)
            put("fee", fee)
        }

        writableDatabase.update("parking", values, "id=?", arrayOf(id.toString()))
    }
}