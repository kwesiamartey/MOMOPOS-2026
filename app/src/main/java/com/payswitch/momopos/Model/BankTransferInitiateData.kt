package com.payswitch.momopos.Model

data class BankTransferInitiateData (
    var pin: String? = null,
    var transfer_type: String? = null,
    var recipient_bank_account_number: String? = null,
    var recipient_bank_type: String?=null,
    var transaction_id: String? = null,
    var amount: String? = null
)