package com.payswitch.momopos.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.Model.GetAllTransaction.Today.TodayTransactionsData
import com.payswitch.momopos.R
import java.text.SimpleDateFormat
import java.util.*

class AllTransactionAdapter(val context: Context, val allTransactionResponse: List<TodayTransactionsData>) :
    RecyclerView.Adapter<AllTransactionAdapter.MyViewHolder>() {
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val s = SimpleDateFormat("dd/MM/yyyy, hh:mm:ss")
        val format: String = s.format(Date())
        val timeStamp = format

        fun setData(allTransactionResponse:TodayTransactionsData, position: Int) {
            itemView.findViewById<TextView>(R.id.trans_id).text = allTransactionResponse.transactionId
            itemView.findViewById<TextView>(R.id.trans_amount).text = allTransactionResponse.amount.toString()
            itemView.findViewById<TextView>(R.id.trans_date).text = allTransactionResponse.creationDate
            itemView.findViewById<TextView>(R.id.trans_description).text = allTransactionResponse.description
            itemView.findViewById<TextView>(R.id.trans_operator).text = allTransactionResponse.rSwitch
            itemView.findViewById<TextView>(R.id.trans_number).text = allTransactionResponse.subscriberNumber
            itemView.findViewById<TextView>(R.id.trans_date).text = allTransactionResponse.responseStatus


                when (allTransactionResponse.responseCode) {
                    "Declined" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.GONE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.VISIBLE
                    }
                    "Approved" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.VISIBLE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.GONE
                    }
                    "successful" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.VISIBLE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.GONE
                    }
                    "failed" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.GONE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.VISIBLE
                    }
                    "Access Denied" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.GONE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.VISIBLE
                    }
                    "error" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.GONE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.VISIBLE
                    }
                    "error" -> {
                        itemView.findViewById<ImageView>(R.id.transaction_img_success).visibility = View.GONE
                        itemView.findViewById<ImageView>(R.id.transaction_img_failed).visibility = View.VISIBLE
                    }
                }
        }


        /*fun clickHistory(allTransationData: AllTransactionResponse, position: Int) {

            itemView.setOnClickListener {
                allTransationData?.let {
                    val intent = Intent(context, ActivityFullHistory_Details::class.java)
                    intent.putExtra("transaction_id", allTransationData.data.get(0).transaction_id)
                    intent.putExtra("date: ", timeStamp)
                    intent.putExtra("reason", allTransationData.data.get(0).response_reason)
                    intent.putExtra("desc", allTransationData.desc)
                    intent.putExtra("rSwitch", allTransationData.`r-switch`)
                    intent.putExtra("merchant_id", allTransationData.merchant_id)
                    intent.putExtra("subscriber_number", allTransationData.subscriber_number)
                    intent.putExtra("status", allTransationData.status)
                    intent.putExtra("code", allTransationData.code)
                    intent.putExtra(
                        "amount",
                        (Integer.parseInt(allTransationData.amount!!) / 100).toString()
                    )
                    intent.putExtra("processing_code", allTransationData!!.processing_code)
                    context.startActivity(intent)
                }
            }

        }*/

        /*fun checkStatus(transHistoryData: AllTransactionResponse, position: Int) {

            itemView.btn_check_status.setOnClickListener {
                val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                intent.putExtra("transaction_id", transHistoryData.transaction_id)
                context.startActivity(intent)
            }

        }*/

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view =
            LayoutInflater.from(context)
                .inflate(R.layout.activity_check_all_transaction_list_view, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return allTransactionResponse.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val hold = allTransactionResponse[position]
        holder?.setData(hold, position)
        /*holder.clickHistory(hold, position)
        holder.checkStatus(hold, position)*/
    }
}