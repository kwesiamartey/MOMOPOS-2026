package com.payswitch.momopos.Responses

data class CheckStatusResponse(
    val status: String? = null,
    val message: String? = null,
    val data: CheckStatusDataResponse
)

