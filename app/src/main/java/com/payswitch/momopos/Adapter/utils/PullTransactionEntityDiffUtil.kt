package com.payswitch.momopos.Adapter.utils

import androidx.recyclerview.widget.DiffUtil
import com.payswitch.momopos.room.entity.PulledTransactionEntity


class PullTransactionEntityDiffUtil(
    private val oldTransactionEntity: List<PulledTransactionEntity>,
    private val newTransactionEntity: List<PulledTransactionEntity>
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
                && oldTransactionEntity[oldItemPosition].response_status === newTransactionEntity[newItemPosition].response_status
                && oldTransactionEntity[oldItemPosition].response_reason === newTransactionEntity[newItemPosition].response_reason
                && oldTransactionEntity[oldItemPosition].amount === newTransactionEntity[newItemPosition].amount
                && oldTransactionEntity[oldItemPosition].response_code === newTransactionEntity[newItemPosition].response_code
                && oldTransactionEntity[oldItemPosition].transaction_id === newTransactionEntity[newItemPosition].transaction_id
                && oldTransactionEntity[oldItemPosition].description === newTransactionEntity[newItemPosition].description
                && oldTransactionEntity[oldItemPosition].subscriber_number === newTransactionEntity[newItemPosition].subscriber_number
                && oldTransactionEntity[oldItemPosition].r_switch === newTransactionEntity[newItemPosition].r_switch
                && oldTransactionEntity[oldItemPosition].creation_date === newTransactionEntity[newItemPosition].creation_date

    }
}