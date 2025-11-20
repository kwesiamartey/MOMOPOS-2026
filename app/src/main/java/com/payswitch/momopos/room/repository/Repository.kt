package com.payswitch.momopos.room.repository

import androidx.lifecycle.LiveData
import com.payswitch.momopos.room.dao.entity.database.TransactionDao
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.room.entity.TransactionEntity

class Repository(val transactionDao: TransactionDao) {

    val gettransactionDao = transactionDao.getTransaction()
    val gettransactionDaoPulled = transactionDao.getTransactionPulled()

    suspend fun insertDao(transactionEntity: TransactionEntity){
        transactionDao.insert(transactionEntity)
    }

    suspend fun insertDaoPulled(pulledTransactionEntity: PulledTransactionEntity){
        transactionDao.insertPulled(pulledTransactionEntity)
    }

    suspend fun deleteDao(){
        transactionDao.delete()
    }

    suspend fun deleteDaoPulled(){
        transactionDao.deletePulled()
    }

    suspend fun updateDao(transactionEntity: TransactionEntity){
        transactionDao.update(transactionEntity)
    }

    suspend fun updateDaoPulled(pulledTransactionEntity: PulledTransactionEntity){
        transactionDao.updatePulled(pulledTransactionEntity)
    }

    fun searchDatabase(searchQuery:String) : LiveData<List<PulledTransactionEntity>>{
        return transactionDao.searchDatabase(searchQuery)
    }

    fun searchDatabaseToday(searchQuery:String) :LiveData<List<TransactionEntity>>{
        return transactionDao.searchDatabaseToday(searchQuery)
    }

    suspend fun updateRecord(pulledTransactionEntity: PulledTransactionEntity){
        transactionDao.updateRecord(pulledTransactionEntity)
    }
}