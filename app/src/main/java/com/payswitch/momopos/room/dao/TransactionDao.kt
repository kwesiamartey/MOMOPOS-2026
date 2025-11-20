package com.payswitch.momopos.room.dao.entity.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.room.entity.TransactionEntity

@Dao
interface TransactionDao {

     @Query("SELECT * FROM transactionentity ORDER BY id DESC")
     fun getTransaction() : LiveData<List<TransactionEntity>>

     @Query("SELECT * FROM pulledtransactionentity ORDER BY id DESC")
     fun getTransactionPulled() : LiveData<List<PulledTransactionEntity>>

     @Insert(onConflict = OnConflictStrategy.REPLACE)
     suspend fun insert(transactionEntity: TransactionEntity)

     @Insert(onConflict = OnConflictStrategy.REPLACE)
     suspend fun insertPulled(pulledTransactionEntity: PulledTransactionEntity)

     @Query("DELETE FROM transactionentity")
     suspend fun delete()

     @Query("DELETE FROM pulledtransactionentity")
     suspend fun deletePulled()

     @Update
     suspend fun update(transactionEntity: TransactionEntity)

     @Update(entity = PulledTransactionEntity::class,onConflict = OnConflictStrategy.REPLACE)
     suspend fun updatePulled(pulledTransactionEntity: PulledTransactionEntity)

     @Query("SELECT * FROM pulledtransactionentity WHERE transaction_id LIKE :searchQuery ")
     fun searchDatabase(searchQuery:String) : LiveData<List<PulledTransactionEntity>>

     @Query("SELECT * FROM transactionentity WHERE transaction_id LIKE :searchQuery ")
     fun searchDatabaseToday(searchQuery:String) : LiveData<List<TransactionEntity>>

     @Update
     suspend fun updateRecord(pulledTransactionEntity: PulledTransactionEntity)

}