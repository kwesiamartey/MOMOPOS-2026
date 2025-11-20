package com.payswitch.momopos.Responses

data class VerifyResponse (
    val status: Int? = null,
    val message: String? =null,
    val data: VerifyResponseData
)

data class VerifyResponseData(
    var app_user_merchantid : String? = null,
    var app_user_pos_merchantid : String? = null,
    var app_user_pos_terminalid : String? = null,
    var app_user_fullname : String? = null,
    var app_user_email : String? = null,
    var app_user_phone : String? = null,
    var app_user_bind : String? = null,
    var app_user_status : String? = null,
    var app_user_pin : String? = null,
    var app_user_settlement : String? = null,
    var app_user_transfer : String? = null,
    var app_user_deviceid : String? = null
)