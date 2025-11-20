package com.payswitch.momopos.Model

data class SettleListData(
    var id:String?=null,
    var status: String? = null,
    var message: String? = null,
    var data: SttlementData
)

data class SttlementData(
    var total_value: String? = null,
    var total_volume: String? = null,
    var total_charge: String? = null,
    var total_net: String? = null
)