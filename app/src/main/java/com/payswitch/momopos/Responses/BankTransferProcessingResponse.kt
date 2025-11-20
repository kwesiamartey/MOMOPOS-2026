package com.payswitch.momopos.Responses

data class BankTransferProcessingResponse(
    val status: String? = null,
    val message: String? = null,
    val data: ProcessingData
)

data class ProcessingData(
    val status: String? = null,
    val code: String? = null,
    val reference_id: String? = null,
    val account_name: String? = null,
    val reason: String? = null
)