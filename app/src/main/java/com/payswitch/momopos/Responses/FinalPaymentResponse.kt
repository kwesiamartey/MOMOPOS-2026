package com.payswitch.momopos.Responses

data class FinalPaymentResponse(

    val status: String? = null,
    val message: String? = null,
    val data: FinalData
)

data class FinalData(
    val status: String? = null,
    val code: String? = null,
    val reason: String? = null,
    val amount: String? = null,
    val processing_code: String? = null,
    val transaction_id: String? = null,
    val desc: String? = null,
    val subscriber_number: String? = null,
    val `r-switch`: String? = null,
    val merchant_id: String? = null
)