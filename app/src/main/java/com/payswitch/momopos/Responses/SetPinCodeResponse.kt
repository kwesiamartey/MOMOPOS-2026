package com.payswitch.momopos.Responses

data class SetPinCodeResponse(
    var status: String? = null,
    var message: String? = null,
    var data:DataPinCode
)

data class DataPinCode(
    var app_phone_number:String
)