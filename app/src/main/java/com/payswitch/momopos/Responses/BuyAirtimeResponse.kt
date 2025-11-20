package com.payswitch.momopos.Responses

data class BuyAirtimeResponse(
    val status: String? = null,
    val message: String? = null,
    val data: AirtimeData
)

data class AirtimeData(
    val amount: String? = null,
    val reference_id: String? = null
)