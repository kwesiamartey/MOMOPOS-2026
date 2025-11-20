package com.payswitch.momopos.Model

data class SettleData(
    var id: String? = null,
    var message: String? = null,
    var total_value: String? = null,
    var total_volume: String? = null,
    var total_charge: String? = null,
    var total_net: String? = null,
    var date: String? = null,
    var time: String? = null
)