package com.payswitch.momopos.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TransactionEntity (
    @PrimaryKey(autoGenerate = true )
    var id: Int? = null,
    var fName:String?=null,
    var status: String? = null,
    var code: String? = null,
    var reason: String? = null,
    var amount: String? = null,
    var processing_code: String? = null,
    var transaction_id: String? = null,
    var desc: String? = null,
    var subscriber_number: String? = null,
    var r_switch: String? = null,
    var merchant_id: String? = null,
    var date: String? = null,
    var time: String? = null
)