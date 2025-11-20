package com.payswitch.momopos.Model

data class VerifyData(
    var phone_number : String? = null,
    var key: String? = null,
    var code: String? = null
)