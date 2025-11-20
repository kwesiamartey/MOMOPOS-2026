package com.payswitch.momopos.Responses

data class BankTransferInitiateResponse(
    val status: String? = null,
    val message: String? = null,
    val data: IniateTransferDatata
)

data class IniateTransferDatata(
    val transfer_type: String? = null,
    val reference_id: String? = null,
    val authorized_key: String? = null
)