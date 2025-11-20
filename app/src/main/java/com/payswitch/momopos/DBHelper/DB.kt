package com.payswitch.momopos.DBHelper

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.content.contentValuesOf
import com.payswitch.momopos.Model.UsersData


class DB(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private val DATABASE_NAME = "UserDB"
        private val DATABASE_VERSION = 1

        private val TABLE_NAME = "users"
        private val COL_ID = "Id"
        private val COL_APP_USER_MERCHANTID = "app_user_merchantid"
        private val COL_APP_USER_POS_MAERCHANTID = "app_user_pos_merchantid"
        private val COL_APP_USER_POS_TERMINALID = "app_user_pos_terminal"
        private val COL_APP_USER_FULLNAME = "app_user_fullname"
        private val COL_APP_USER_PHONE = "app_user_phone"
        private val COL_APP_USER_BIND = "app_user_bind"
        private val COL_APP_USER_STATUS = "app_user_status"
        private val COL_APP_USER_PIN = "app_user_pin"
        private val COL_APP_USER_SETTLEMENT = "app_user_settlement"
        private val COl_APP_USER_TRANSFER = "app_user_transfer"
        private val COL_APP_USER_DEVICEID = "app_user_devicedid"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val CREATE_TABLE =
            ("CREATE TABLE $TABLE_NAME ($COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COL_APP_USER_MERCHANTID TEXT, $COL_APP_USER_POS_MAERCHANTID TEXT, $COL_APP_USER_POS_TERMINALID TEXT, $COL_APP_USER_FULLNAME TEXT, $COL_APP_USER_PHONE TEXT, $COL_APP_USER_BIND TEXT, $COL_APP_USER_STATUS TEXT, $COL_APP_USER_PIN TEXT, $COL_APP_USER_SETTLEMENT TEXT, $COl_APP_USER_TRANSFER TEXT,$COL_APP_USER_DEVICEID TEXT ) ")
        return db!!.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        return db!!.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
    }
    val lstUser: List<UsersData>
        get() {
            val allUsers = ArrayList<UsersData>()
            val dbase = this.writableDatabase
            val select = "SELECT * FROM $TABLE_NAME"
            val cursor = dbase.rawQuery(select, null)

            if (cursor.moveToFirst()) {
                do {
                    val user = UsersData()
                    user.APP_USER_BIND = cursor.getString(cursor.getColumnIndex(COL_APP_USER_BIND))
                    user.APP_USER_FULLNAME =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_FULLNAME))

                    user.APP_USER_MERCHANTID =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_MERCHANTID))
                    user.APP_USER_PHONE = cursor.getString(cursor.getColumnIndex(COL_APP_USER_PHONE))
                    user.APP_USER_POS_MAERCHANTID =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_POS_MAERCHANTID))
                    user.APP_USER_POS_TERMINALID =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_POS_TERMINALID))
                    user.APP_USER_STATUS = cursor.getString(cursor.getColumnIndex(COL_APP_USER_STATUS))
                    user.APP_USER_DEVICEID =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_DEVICEID))
                    user.APP_USER_PIN = cursor.getString(cursor.getColumnIndex(COL_APP_USER_PIN))
                    user.APP_USER_SETTLEMENT =
                        cursor.getString(cursor.getColumnIndex(COL_APP_USER_SETTLEMENT))
                    user.APP_USER_TRANSFER =
                        cursor.getString(cursor.getColumnIndex(COl_APP_USER_TRANSFER))


                    allUsers.add(user)

                } while (cursor.moveToNext())
            }
            return allUsers

        }

    fun addUser(usersData: UsersData) {
        val db = this.writableDatabase
        val values = contentValuesOf()
        values.put(COL_APP_USER_BIND, usersData.APP_USER_BIND)
        values.put(COL_APP_USER_FULLNAME, usersData.APP_USER_FULLNAME)
        values.put(COL_APP_USER_MERCHANTID, usersData.APP_USER_MERCHANTID)
        values.put(COL_APP_USER_PHONE, usersData.APP_USER_PHONE)
        values.put(COL_APP_USER_POS_MAERCHANTID, usersData.APP_USER_POS_MAERCHANTID)
        values.put(COL_APP_USER_POS_TERMINALID, usersData.APP_USER_POS_TERMINALID)
        values.put(COL_APP_USER_STATUS, usersData.APP_USER_STATUS)
        values.put(COL_APP_USER_DEVICEID, usersData.APP_USER_DEVICEID)
        values.put(COL_APP_USER_PIN, usersData.APP_USER_PIN)
        values.put(COL_APP_USER_SETTLEMENT, usersData.APP_USER_SETTLEMENT)
        values.put(COl_APP_USER_TRANSFER, usersData.APP_USER_TRANSFER)
        db.insert(TABLE_NAME,null, values)
        db.close()
    }
    fun updateUser(usersData: UsersData) :Int{
        val db = this.writableDatabase
        val values = contentValuesOf()
        values.put(COL_APP_USER_BIND, usersData.APP_USER_BIND)
        values.put(COL_APP_USER_FULLNAME, usersData.APP_USER_FULLNAME)
        values.put(COL_APP_USER_MERCHANTID, usersData.APP_USER_MERCHANTID)
        values.put(COL_APP_USER_PHONE, usersData.APP_USER_PHONE)
        values.put(COL_APP_USER_POS_MAERCHANTID, usersData.APP_USER_POS_MAERCHANTID)
        values.put(COL_APP_USER_POS_TERMINALID, usersData.APP_USER_POS_TERMINALID)
        values.put(COL_APP_USER_STATUS, usersData.APP_USER_STATUS)
        values.put(COL_APP_USER_DEVICEID, usersData.APP_USER_DEVICEID)
        values.put(COL_APP_USER_PIN, usersData.APP_USER_PIN)
        values.put(COL_APP_USER_SETTLEMENT, usersData.APP_USER_SETTLEMENT)
        values.put(COl_APP_USER_TRANSFER, usersData.APP_USER_TRANSFER)
        return db.update(TABLE_NAME, values, "WHERE $COL_APP_USER_MERCHANTID = ?", arrayOf(COL_APP_USER_MERCHANTID))
    }
    fun updateDelete(){
        val db = this.writableDatabase
        val delete = "DELETE FROM $TABLE_NAME"
        db.execSQL(delete)
    }
}