package com.payswitch.momopos.Adapter.utils

import androidx.recyclerview.widget.DiffUtil
import com.payswitch.momopos.room.entity.TransactionEntity

class TransactioonHistoryDiffutil(
    private val oldTransactionEntity: List<TransactionEntity>,
    private val newTransactionEntity: List<TransactionEntity>
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int {
       return oldTransactionEntity.size
    }

    override fun getNewListSize(): Int {
       return newTransactionEntity.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldTransactionEntity[oldItemPosition] === newTransactionEntity[newItemPosition]
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldTransactionEntity[oldItemPosition].id === newTransactionEntity[newItemPosition].id
                && oldTransactionEntity[oldItemPosition].fName === newTransactionEntity[newItemPosition].fName
                && oldTransactionEntity[oldItemPosition].status === newTransactionEntity[newItemPosition].status
                && oldTransactionEntity[oldItemPosition].code === newTransactionEntity[newItemPosition].code
                && oldTransactionEntity[oldItemPosition].reason === newTransactionEntity[newItemPosition].reason
                && oldTransactionEntity[oldItemPosition].amount === newTransactionEntity[newItemPosition].amount
                && oldTransactionEntity[oldItemPosition].processing_code === newTransactionEntity[newItemPosition].processing_code
                && oldTransactionEntity[oldItemPosition].transaction_id === newTransactionEntity[newItemPosition].transaction_id
                && oldTransactionEntity[oldItemPosition].desc === newTransactionEntity[newItemPosition].desc
                && oldTransactionEntity[oldItemPosition].subscriber_number === newTransactionEntity[newItemPosition].subscriber_number
                && oldTransactionEntity[oldItemPosition].r_switch === newTransactionEntity[newItemPosition].r_switch
                && oldTransactionEntity[oldItemPosition].merchant_id === newTransactionEntity[newItemPosition].merchant_id
                && oldTransactionEntity[oldItemPosition].date === newTransactionEntity[newItemPosition].date
                && oldTransactionEntity[oldItemPosition].time === newTransactionEntity[newItemPosition].time
    }
}