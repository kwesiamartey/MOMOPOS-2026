package com.payswitch.momopos.Model

data class MobileTransferVerificationData(
    var transfer_type: String? = null,
    var reference_id: String? = null,
    var authorized_code: String? = null,
    var authorized_key : String?=null

)