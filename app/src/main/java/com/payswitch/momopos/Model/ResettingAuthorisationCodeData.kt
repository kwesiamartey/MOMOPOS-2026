package com.payswitch.momopos.Model

data class ResettingAuthorisationCodeData(
    var phone_number: String? = null,
    var key : String? = null,
    var code : String? = null
)