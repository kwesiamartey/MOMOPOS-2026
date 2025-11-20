package com.payswitch.momopos.Responses

data class Authorize_Device_response(
    val status:Int? = null,
    val message:String?,
    val data:Authorise_Data
)

data class Authorise_Data(
    val key: String? = null
)