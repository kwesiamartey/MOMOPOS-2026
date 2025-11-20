package com.payswitch.momopos.Model

data class BankTransferProcessData (
    var transfer_type:String?=null,
    var reference_id:String?=null,
    var authorized_code:String?=null,
    var authorized_key :String?=null
)