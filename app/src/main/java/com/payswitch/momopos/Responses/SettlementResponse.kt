package com.payswitch.momopos.Responses

data class SettlementResponse(
    var status: String? = null,
    var message: String? = null,
    var data: SettlementData
)

data class SettlementData(
    var total_value: String? = null,
    var total_volume: String? = null,
    var total_charge: String? = null,
    var total_net: String? = null
)