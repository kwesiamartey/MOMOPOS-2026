package com.payswitch.momopos.Responses

data class CheckStatusDataResponse(
    var code: String? = null,
    var status: String? = null,
    var reason: String? = null,
    var transaction_id: String? = null,
    var r_switch: String? = null,
    var subscriber_number: String? = null,
    var amount: String? = null
)