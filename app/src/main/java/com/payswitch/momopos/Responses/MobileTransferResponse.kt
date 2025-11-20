package com.payswitch.momopos.Responses

data class MobileTransferResponse(
    val status: String? = null,
    val message: String? = null,
    val data: MobiData
)

data class MobiData(
    val transfer_type: String? = null,
    val reference_id: String? = null,
    val authorized_key: String? = null
)