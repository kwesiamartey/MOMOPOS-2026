package com.payswitch.momopos.Responses

data class TodaysSaleResponse(
    val status: String? = null,
    val message: String? = null,
    val data: TodaysSalesData
)

data class TodaysSalesData(
    val total_sales: String? = null
)