package com.payswitch.momopos.Model

data class SearhedTransactionPulled (
    val pos_merchant_id: String? = null,
    val pos_terminal_id: String? =null,
    val merchant_id:String? =null,
    val app_phone_number : String?=null,
    val app_bind_status : String? = null,
    val app_phone_status : String?=null,
    val app_device_id : String?=null,
    val start_date : String?=null,
    val end_date : String?=null
)