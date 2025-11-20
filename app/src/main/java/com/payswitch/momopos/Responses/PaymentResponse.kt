package com.payswitch.momopos.Responses


data class PaymentResponse(
    val status: String? = null,
    val message: String? = null,
    val data: Datas
)

data class Datas(
    val amount:String?=null,
    val percentage:String?=null,
    val total_amount:String? =null,
    val reference_id: String?=null

)