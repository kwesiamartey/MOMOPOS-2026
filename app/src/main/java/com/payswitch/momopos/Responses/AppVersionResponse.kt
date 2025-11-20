package com.payswitch.momopos.Responses

data class AppVersionResponse(
    val status: String? = null,
    val message: String? = null,
    val data: AppData
)

data class AppData(
    val app_version_code: String? = null
)