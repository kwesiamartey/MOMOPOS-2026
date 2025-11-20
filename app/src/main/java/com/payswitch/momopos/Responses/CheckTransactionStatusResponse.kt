package com.payswitch.momopos.Responses

data class CheckTransactionStatusResponse(
    val status: String? = null,
    val code: Int? = null,
    val reason: String? = null,
    val amount: Int ? =null,
    val processing_code: Int? = null,
    val transaction_id: Int? = null ,
    val desc:String? =  null,
    val subscriber_number: Int? = null,
    val `r-switch`: String? = null,
    val merchant_id: String? = null
)