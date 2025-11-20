package com.payswitch.momopos.Model

data class PaymentData(

    var amount: String? = null,
    var transaction_id: String? = null,
    var subscriber_number: String? = null,
    var rswitch: String? = null,
    var voucher_code: String? = null
)