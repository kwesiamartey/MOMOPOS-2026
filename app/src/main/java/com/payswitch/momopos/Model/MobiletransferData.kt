package com.payswitch.momopos.Model

data class MobiletransferData(
    var pin: String? = null,
    var transfer_type: String? = null,
    var recipient_mobile_number: String? = null,
    var rswitch: String? = null,
    var transaction_id: String? = null,
    var amount: String? = null
)

