package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.SearhedTransactionPulled
import com.payswitch.momopos.Model.TransactionHistoryPalyload
import com.payswitch.momopos.Responses.TransactionResponses
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST


interface PulledTransactions {
    @POST("momopos/transaction/today")
    suspend fun getTodaysTransaction(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>

    @POST("momopos/transaction/yesterday")
    fun getYesterdayTransaction(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>

    @POST("momopos/transaction/thisweek")
    fun getThisWeekTransaction(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>

    @POST("momopos/transaction/lastweek")
    fun getLastWeekTransaction(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>

    @POST("momopos/transaction/thismonth")
    fun getThisMonthTransaction(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>

    @POST("momopos/transaction/range")
    fun getTransactionRange(@Body transactionHistoryPalyload: TransactionHistoryPalyload) : Call<TransactionResponses>
}