package com.payswitch.momopos.Model

data class UnbindData (
    var id:String?=null,
    var merchant_id:String?=null,
    var pos_terminal_id:String?=null,
    var pos_merchant_id: String?=null,
    var app_phone_number: String?=null,
    var app_device_id:String?=null,
    var app_bind_status:String?=null,
    var app_phone_status:String?=null
)