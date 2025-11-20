package com.payswitch.momopos.Model


import com.google.gson.annotations.SerializedName

data class TransactionHistoryPalyload(
    var pos_merchant_id: String?=null,
    var pos_terminal_id: String?=null,
    var merchant_id: String?=null,
    var app_phone_number: String?=null,
    var app_bind_status: Int?=null,
    var app_phone_status: Int?=null,
    var app_device_id: String?=null,
    var start_date : String?=null,
    var end_date : String?=null
)