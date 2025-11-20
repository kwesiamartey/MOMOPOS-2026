package com.payswitch.momopos.DBHelper

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.payswitch.momopos.Model.SettleData


class SettlementDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        val DATABASE_NAME = "settlement"
        val DATABASE_VERSION = 1
        val TABLE_NAME = "settlement_table"
        val COL_ID = "id"
        val COL_MESSAGE = "message"
        val COl_TOTAL_VALUE = "total_value"
        val COL_TOTAL_VOLUME = "total_volume"
        val COL_TOTAL_CHARGE = "total_charge"
        val COL_TOTAL_NET = "total_net"
        val COL_DATE = "date"
        val COL_TIME = "time"
    }

    override fun onCreate(db: SQLiteDatabase?) {

        val CREATE_TABLE =
            ("CREATE TABLE $TABLE_NAME ($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COl_TOTAL_VALUE TEXT, $COL_TOTAL_VOLUME TEXT, $COL_TOTAL_CHARGE TEXT, $COL_TOTAL_NET TEXT, $COL_MESSAGE TEXT, $COL_DATE TEXT, $COL_TIME TEXT)")
        return db!!.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        return db!!.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
    }

    val allSettlement: List<SettleData>
        get() {
            val listSettlemet = ArrayList<SettleData>()
            val db = this.writableDatabase
            val select = "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC"
            val cursor = db.rawQuery(select, null)
            if (cursor.moveToFirst()) {
                do {
                    val settleData = SettleData()
                    settleData.id = cursor.getString(cursor.getColumnIndex(COL_ID))
                    settleData.message = cursor.getString(cursor.getColumnIndex(COL_MESSAGE))
                    settleData.total_volume =
                        cursor.getString(cursor.getColumnIndex(COL_TOTAL_VOLUME))
                    settleData.total_charge =
                        cursor.getString(cursor.getColumnIndex(COL_TOTAL_CHARGE))
                    settleData.total_net = cursor.getString(cursor.getColumnIndex(COL_TOTAL_NET))
                    settleData.total_value =
                        cursor.getString(cursor.getColumnIndex(COl_TOTAL_VALUE))
                    settleData.message = cursor.getString(cursor.getColumnIndex(COL_MESSAGE))
                    settleData.date = cursor.getString(cursor.getColumnIndex(COL_DATE))
                    settleData.time = cursor.getString(cursor.getColumnIndex(COL_TIME))
                    listSettlemet.add(settleData)
                } while (cursor.moveToNext())
            }
            return listSettlemet
        }


    fun insertIntoSettlementDatabase(settleData: SettleData) {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_ID, settleData.id)
        values.put(COL_MESSAGE, settleData.message)
        values.put(COL_TOTAL_VOLUME, settleData.total_volume)
        values.put(COl_TOTAL_VALUE, settleData.total_value)
        values.put(COL_TOTAL_NET, settleData.total_net)
        values.put(COL_TOTAL_CHARGE, settleData.total_charge)
        values.put(COL_DATE, settleData.date)
        values.put(COL_TIME, settleData.time)
        db.insert(TABLE_NAME, null, values)
        db.close()
    }
}