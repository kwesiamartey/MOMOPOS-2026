package com.payswitch.momopos.Model

data class CheckTransactionStatus(
   val transaction_id: String? =null,
   val pos_merchant_id: String? = null,
   val pos_terminal_id: String? = null,
   val merchant_id: String? = null,
   val app_phone_number: String? = null,
   val app_bind_status : Int? = null,
   val app_phone_status : Int? = null,
   val app_device_id : String? = null
)
