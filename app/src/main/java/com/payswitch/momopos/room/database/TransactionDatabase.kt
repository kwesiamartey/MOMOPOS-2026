package com.payswitch.momopos.room.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.payswitch.momopos.room.dao.entity.database.TransactionDao
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.room.entity.TransactionEntity

@Database(entities = [TransactionEntity::class, PulledTransactionEntity::class] , exportSchema = false, version = 1)
abstract class TransactionDatabase : RoomDatabase(){
    abstract fun getDao() : TransactionDao

    companion object{
        private var INSTANCE:TransactionDatabase? = null
        private val LOCK = Any()

        fun invoke(context: Context) = INSTANCE
            ?: synchronized(LOCK) {
                INSTANCE
                    ?: roomBuilder(
                        context
                    ).also {
                        INSTANCE = it
                    }
            }

        fun roomBuilder(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            TransactionDatabase::class.java,
            "momopose_database"
        ).build()
    }
}