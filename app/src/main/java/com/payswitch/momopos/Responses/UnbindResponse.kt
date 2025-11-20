package com.payswitch.momopos.Responses

data class UnbindResponse(
    val status: String? = null,
    val message: String? = null,
    val data: UnbindingData
)

data class UnbindingData(
    val app_phone_number: String? = null,
    val app_bind_status: String? = null,
    val app_device_id: String? = null
)