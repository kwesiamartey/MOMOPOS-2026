package com.payswitch.momopos.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PulledTransactionEntity (
    @PrimaryKey(autoGenerate = true )
    var id: Int? = null,
    val transaction_id :String? =null,
    val amount: String? =null,
    val subscriber_number : String? =null,
    val subscriber_email : String? =null,
    val r_switch : String? = null,
    val description : String? =null,
    val response_transaction_id : String? =null,
    val response_status : String? =null,
    val response_reason : String? =null,
    val response_code : String? =null,
    val creation_date : String? =null
)