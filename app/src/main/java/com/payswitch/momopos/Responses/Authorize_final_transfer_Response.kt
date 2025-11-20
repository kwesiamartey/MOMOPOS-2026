package com.payswitch.momopos.Responses

class Authorize_final_transfer_Response(
    var status: String? = null,
    var message: String? = null,
    var data: AuthoriseFinalData
)

data class AuthoriseFinalData(
    var data: String? = null,
    var status: String? = null,
    var code: String? = null,
    var description: String? = null,
    var account_number: String? = null,
    var account_bank: String? = null,
    var account_issuer: String? = null,
    var transaction_id: String? = null,
    var processing_code: String? = null,
    var amount: String? = null,
    var `r-switch`: String? = null,
    var desc: String? = null,
    var pass_code: String? = null,
    var merchant_id: String? = null
)