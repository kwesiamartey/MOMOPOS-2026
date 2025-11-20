package com.payswitch.momopos.Model

data class UpdatePinCodeData(
    var app_user_old_pin: String? = null,
    var app_user_new_pin: String? = null,
    var app_confirm_user_new_pin: String? = null
)