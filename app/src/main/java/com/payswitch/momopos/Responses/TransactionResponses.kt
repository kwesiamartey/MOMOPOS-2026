package com.payswitch.momopos.Responses

data class TransactionResponses(
    val status:String? =null,
    val message :String?=null,
    val data: List<myData>
)
data class myData(
    val transaction_id :String? =null,
    val amount: String? =null,
    val subscriber_number : String? =null,
    val subscriber_email : String? =null,
    val r_switch : String? = null,
    val description : String? =null,
    val response_transaction_id : String? =null,
    val response_status : String? =null,
    val response_reason : String? =null,
    val response_code : String? =null,
    val creation_date : String? =null
)
