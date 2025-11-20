package com.payswitch.momopos.Responses

data class ProcessingAirTimeResponse(
    var status: String?=null,
    var message: String?=null,
    var data:ProcessData
)

data class ProcessData(
    var status: String? =null,
    var code: String?=null,
    var reason: String?=null,
    var amount: String?=null,
    var processing_code:String?=null,
    var transaction_id: String?=null,
    var desc: String?=null,
    var subscriber_number: String? =null,
    var `r-switch`: String?=null,
    var merchant_id: String?=null
)