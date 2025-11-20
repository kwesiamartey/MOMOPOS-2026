package com.payswitch.momopos.Model.GetAllTransaction.Today


import com.google.gson.annotations.SerializedName

data class TodayTransactionsData(
    @SerializedName("transaction_id")
    val transactionId: String,
    val amount: Double,
    @SerializedName("subscriber_number")
    val subscriberNumber: String,
    @SerializedName("subscriber_email")
    val subscriberEmail: String,
    @SerializedName("r_switch")
    val rSwitch: String,
    val description: String,
    @SerializedName("response_transaction_id")
    val responseTransactionId: String,
    @SerializedName("response_status")
    val responseStatus: String,
    @SerializedName("response_reason")
    val responseReason: String,
    @SerializedName("response_code")
    val responseCode: String,
    @SerializedName("creation_date")
    val creationDate: String
)