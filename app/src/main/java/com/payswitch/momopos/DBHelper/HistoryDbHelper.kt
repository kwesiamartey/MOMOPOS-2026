package com.payswitch.momopos.DBHelper

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import androidx.annotation.RequiresApi
import com.payswitch.momopos.Model.TransHistoryData
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.collections.ArrayList


class HistoryDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        val DATABASE_NAME = "history"
        val DATABASE_VERSION = 1

        val TABLE_NAME = "history_table"
        val COL_ID = "id"
        val COl_STATUS = "status"
        val COL_CODE = "code"
        val COL_REASON = "reason"
        val COL_AMOUNT = "amount"
        val COL_PROCESSING_CODE = "processing_code"
        val COL_TRANSACTION_ID = "transaction_id"
        val COL_DESC = "desc"
        val COL_SUBSCRBER_NUMBER= "subscriber_number"
        val COL_R_SWITCH = "rswitch"
        val COL_MERCHANT_ID = "merchant_id"
        val COL_DATE = "date"
        val COL_TIME = "time"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val CREATE_DATABASE =
            ("CREATE TABLE $TABLE_NAME ($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COl_STATUS TEXT, $COL_CODE TEXT, $COL_REASON TEXT, $COL_AMOUNT TEXT, $COL_PROCESSING_CODE TEXT," +
                    " $COL_TRANSACTION_ID TEXT, $COL_DESC TEXT, " +
                    "$COL_SUBSCRBER_NUMBER TEXT, $COL_R_SWITCH TEXT, $COL_MERCHANT_ID TEXT, $COL_DATE TEXT, $COL_TIME TEXT )")
        return db!!.execSQL(CREATE_DATABASE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db!!.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db!!)
    }

    val allHistory:List<TransHistoryData>
        get() {
            val historyList = ArrayList<TransHistoryData>()
            val db = this.writableDatabase
            val select = "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC"
            val cursor = db.rawQuery(select, null)
            if(cursor.moveToFirst()){
                do {
                    val transHistoryData = TransHistoryData()
                    transHistoryData.id = cursor.getString(cursor.getColumnIndex(COL_ID))
                    transHistoryData.amount = cursor.getString(cursor.getColumnIndex(COL_AMOUNT))
                    transHistoryData.code = cursor.getString(cursor.getColumnIndex(COL_CODE))
                    transHistoryData.desc = cursor.getString(cursor.getColumnIndex(COL_DESC))
                    transHistoryData.merchant_id = cursor.getString(cursor.getColumnIndex(COL_MERCHANT_ID))
                    transHistoryData.processing_code = cursor.getString(cursor.getColumnIndex(COL_PROCESSING_CODE))
                    transHistoryData.`r-switch` = cursor.getString(cursor.getColumnIndex(COL_R_SWITCH))
                    transHistoryData.reason = cursor.getString(cursor.getColumnIndex(COL_REASON))
                    transHistoryData.status = cursor.getString(cursor.getColumnIndex(COl_STATUS))
                    transHistoryData.subscriber_number = cursor.getString(cursor.getColumnIndex(COL_SUBSCRBER_NUMBER))
                    transHistoryData.transaction_id = cursor.getString(cursor.getColumnIndex(COL_TRANSACTION_ID))
                    transHistoryData.date = cursor.getString(cursor.getColumnIndex(COL_DATE))
                    transHistoryData.time = cursor.getString(cursor.getColumnIndex(COL_TIME))
                    historyList.add(transHistoryData)

                }while (cursor.moveToNext())
            }
            return historyList
        }

    val todayHistory:List<TransHistoryData>
        get() {
            /*val date = Calendar.getInstance()   // 19-01-2018
            date.add(Calendar.DAY_OF_YEAR, -1)*/

            val todayshistoryList = ArrayList<TransHistoryData>()
            val db = this.writableDatabase
            val s = SimpleDateFormat("dd/MM/yyyy")//,hh:mm:ss
            val format: String = s.format(Date())
            val timeStamp = format
            val select = "SELECT * FROM $TABLE_NAME  WHERE $COL_DATE = \"$timeStamp\" ORDER BY $COL_ID DESC"
            val cursor = db.rawQuery(select, null)
            if(cursor.moveToFirst()){
                do {
                    val transHistoryData = TransHistoryData()
                    transHistoryData.id = cursor.getString(cursor.getColumnIndex(COL_ID))
                    transHistoryData.amount = cursor.getString(cursor.getColumnIndex(COL_AMOUNT))
                    transHistoryData.code = cursor.getString(cursor.getColumnIndex(COL_CODE))
                    transHistoryData.desc = cursor.getString(cursor.getColumnIndex(COL_DESC))
                    transHistoryData.merchant_id = cursor.getString(cursor.getColumnIndex(COL_MERCHANT_ID))
                    transHistoryData.processing_code = cursor.getString(cursor.getColumnIndex(COL_PROCESSING_CODE))
                    transHistoryData.`r-switch` = cursor.getString(cursor.getColumnIndex(COL_R_SWITCH))
                    transHistoryData.reason = cursor.getString(cursor.getColumnIndex(COL_REASON))
                    transHistoryData.status = cursor.getString(cursor.getColumnIndex(COl_STATUS))
                    transHistoryData.subscriber_number = cursor.getString(cursor.getColumnIndex(COL_SUBSCRBER_NUMBER))
                    transHistoryData.transaction_id = cursor.getString(cursor.getColumnIndex(COL_TRANSACTION_ID))
                    transHistoryData.date = cursor.getString(cursor.getColumnIndex(COL_DATE))
                    transHistoryData.time = cursor.getString(cursor.getColumnIndex(COL_TIME))
                    todayshistoryList.add(transHistoryData)

                }while (cursor.moveToNext())
            }
            return todayshistoryList
        }

    val yesterdayHistory:List<TransHistoryData>
        @RequiresApi(Build.VERSION_CODES.O)
        get() {
            /*val date = Calendar.getInstance()   // 19-01-2018
            date.add(Calendar.DAY_OF_YEAR, -7)*/
            val thiweekshistoryList = ArrayList<TransHistoryData>()
            val db = this.writableDatabase

            val dateFormat = SimpleDateFormat("dd/MM/yyyy")
            val cal = Calendar.getInstance()
            cal.add(Calendar.DATE, -1)
            val timeStamp = dateFormat.format(cal.time)


            /*val s = SimpleDateFormat("dd/MM/yyyy")//,hh:mm:ss
            val cal = Calendar.getInstance()
            cal.add(Calendar.DATE, -1);
            val format: String = s.format(cal.get(-7))
            val timeStamp = format*/

            val select = "SELECT * FROM $TABLE_NAME  WHERE $COL_DATE = \"$timeStamp\" ORDER BY $COL_ID DESC"
            val cursor = db.rawQuery(select, null)
            if(cursor.moveToFirst()){
                do {
                    val transHistoryData = TransHistoryData()
                    transHistoryData.id = cursor.getString(cursor.getColumnIndex(COL_ID))
                    transHistoryData.amount = cursor.getString(cursor.getColumnIndex(COL_AMOUNT))
                    transHistoryData.code = cursor.getString(cursor.getColumnIndex(COL_CODE))
                    transHistoryData.desc = cursor.getString(cursor.getColumnIndex(COL_DESC))
                    transHistoryData.merchant_id = cursor.getString(cursor.getColumnIndex(COL_MERCHANT_ID))
                    transHistoryData.processing_code = cursor.getString(cursor.getColumnIndex(COL_PROCESSING_CODE))
                    transHistoryData.`r-switch` = cursor.getString(cursor.getColumnIndex(COL_R_SWITCH))
                    transHistoryData.reason = cursor.getString(cursor.getColumnIndex(COL_REASON))
                    transHistoryData.status = cursor.getString(cursor.getColumnIndex(COl_STATUS))
                    transHistoryData.subscriber_number = cursor.getString(cursor.getColumnIndex(COL_SUBSCRBER_NUMBER))
                    transHistoryData.transaction_id = cursor.getString(cursor.getColumnIndex(COL_TRANSACTION_ID))
                    transHistoryData.date = cursor.getString(cursor.getColumnIndex(COL_DATE))
                    transHistoryData.time = cursor.getString(cursor.getColumnIndex(COL_TIME))
                    thiweekshistoryList.add(transHistoryData)

                }while (cursor.moveToNext())
            }
            return thiweekshistoryList
        }

    val thisweekHistory:List<TransHistoryData>
        @RequiresApi(Build.VERSION_CODES.O)
        get() {
            /*val date = Calendar.getInstance()   // 19-01-2018
            date.add(Calendar.DAY_OF_YEAR, -7)*/
            val thiweekshistoryList = ArrayList<TransHistoryData>()
            val db = this.writableDatabase

            val dateFormat = SimpleDateFormat("dd/MM/yyyy")
            val cal = Calendar.getInstance()
            cal.add(Calendar.DATE, -7)
            val timeStamp = dateFormat.format(cal.time)

            val now: Instant = Instant.now()
            val yesterday: Instant = now.minus(1, ChronoUnit.DAYS)

            /*val s = SimpleDateFormat("dd/MM/yyyy")//,hh:mm:ss
            val cal = Calendar.getInstance()
            cal.add(Calendar.DATE, -1);
            val format: String = s.format(cal.get(-7))
            val timeStamp = format*/

            val select = "SELECT * FROM $TABLE_NAME  WHERE $COL_DATE = \"$timeStamp\" ORDER BY $COL_ID DESC"
            val cursor = db.rawQuery(select, null)
            if(cursor.moveToFirst()){
                do {
                    val transHistoryData = TransHistoryData()
                    transHistoryData.id = cursor.getString(cursor.getColumnIndex(COL_ID))
                    transHistoryData.amount = cursor.getString(cursor.getColumnIndex(COL_AMOUNT))
                    transHistoryData.code = cursor.getString(cursor.getColumnIndex(COL_CODE))
                    transHistoryData.desc = cursor.getString(cursor.getColumnIndex(COL_DESC))
                    transHistoryData.merchant_id = cursor.getString(cursor.getColumnIndex(COL_MERCHANT_ID))
                    transHistoryData.processing_code = cursor.getString(cursor.getColumnIndex(COL_PROCESSING_CODE))
                    transHistoryData.`r-switch` = cursor.getString(cursor.getColumnIndex(COL_R_SWITCH))
                    transHistoryData.reason = cursor.getString(cursor.getColumnIndex(COL_REASON))
                    transHistoryData.status = cursor.getString(cursor.getColumnIndex(COl_STATUS))
                    transHistoryData.subscriber_number = cursor.getString(cursor.getColumnIndex(COL_SUBSCRBER_NUMBER))
                    transHistoryData.transaction_id = cursor.getString(cursor.getColumnIndex(COL_TRANSACTION_ID))
                    transHistoryData.date = cursor.getString(cursor.getColumnIndex(COL_DATE))
                    transHistoryData.time = cursor.getString(cursor.getColumnIndex(COL_TIME))
                    thiweekshistoryList.add(transHistoryData)

                }while (cursor.moveToNext())
            }
            return thiweekshistoryList
        }

    fun insertHistory(transHistoryData: TransHistoryData){
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_AMOUNT, transHistoryData.amount )
        values.put(COL_CODE, transHistoryData.code )
        values.put(COL_DESC, transHistoryData.desc )
        values.put(COL_MERCHANT_ID, transHistoryData.merchant_id )
        values.put(COL_PROCESSING_CODE, transHistoryData.processing_code )
        values.put(COL_R_SWITCH, transHistoryData.`r-switch` )
        values.put(COL_REASON, transHistoryData.reason )
        values.put(COl_STATUS, transHistoryData.status )
        values.put(COL_SUBSCRBER_NUMBER, transHistoryData.subscriber_number )
        values.put(COL_TRANSACTION_ID, transHistoryData.transaction_id )
        values.put(COL_DATE, transHistoryData.date)
        values.put(COL_TIME, transHistoryData.time)

        db.insert(TABLE_NAME, null, values)
        db.close()
    }

    fun updateHistory(transHistoryData: TransHistoryData): Int{
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_AMOUNT, transHistoryData.amount )
        values.put(COL_CODE, transHistoryData.code )
        values.put(COL_DESC, transHistoryData.desc )
        values.put(COL_MERCHANT_ID, transHistoryData.merchant_id )
        values.put(COL_PROCESSING_CODE, transHistoryData.processing_code )
        values.put(COL_R_SWITCH, transHistoryData.`r-switch` )
        values.put(COL_REASON, transHistoryData.reason )
        values.put(COl_STATUS, transHistoryData.status )
        values.put(COL_SUBSCRBER_NUMBER, transHistoryData.subscriber_number )
        values.put(COL_TRANSACTION_ID, transHistoryData.transaction_id )
        values.put(COL_DATE, transHistoryData.date)
        values.put(COL_TIME, transHistoryData.time)

        return db.update(TABLE_NAME, values,"WHERE $COL_ID = ?", arrayOf(transHistoryData.id!!.toString()))
    }

    fun deleteHistory(transHistoryData: TransHistoryData){
        val db = this.writableDatabase
        /*val values = ContentValues()
        values.put(COL_ID, transHistoryData.id )
        values.put(COL_AMOUNT, transHistoryData.amount )
        values.put(COL_CODE, transHistoryData.code )
        values.put(COL_DESC, transHistoryData.desc )
        values.put(COL_MERCHANT_ID, transHistoryData.merchant_id )
        values.put(COL_PROCESSING_CODE, transHistoryData.processing_code )
        values.put(COL_R_SWITCH, transHistoryData.`r-switch` )
        values.put(COL_REASON, transHistoryData.reason )
        values.put(COl_STATUS, transHistoryData.status )
        values.put(COL_SUBSCRBER_NUMBER, transHistoryData.subscriber_number )
        values.put(COL_TRANSACTION_ID, transHistoryData.transaction_id )*/
        db.delete(TABLE_NAME, "WHERE $COL_ID = ?", arrayOf(transHistoryData.id!!.toString()))
    }
}