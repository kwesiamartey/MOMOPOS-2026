package com.payswitch.momopos.Responses

data class BalanceRespons(
    val status: String? = null,
    val message: String? = null,
    val data: BalanceData

)

data class BalanceData(
    val balance: String? = null

)