package com.payswitch.momopos.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.ActivityChectkHistoryStatus
import com.payswitch.momopos.ActivityFullHistory_Details
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.PrinterClass.MainAct
import com.payswitch.momopos.R
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import java.text.SimpleDateFormat
import java.util.*

class SearchPulledAdaper(val context: Context, val pulledTransactionEntity: List<PulledTransactionEntity>) :
    RecyclerView.Adapter<SearchPulledAdaper.MyViewHolder>() {
    lateinit var db:DB
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun setData(pulledTransactionEntity: PulledTransactionEntity, position: Int) {
            pulledTransactionEntity?.let {
                itemView.findViewById<TextView>(R.id.trans_id).text = "Transaction Id: "+it.transaction_id
                itemView.findViewById<TextView>(R.id.trans_status).text = "Status: " + it!!.response_status
                itemView.findViewById<TextView>(R.id.subcriber_number).text = "Subscriber Number " + it!!.subscriber_number!!.toString()
                itemView.findViewById<TextView>(R.id.r_switch).text = "Operator: " + it!!.r_switch
                itemView.findViewById<TextView>(R.id.desc).text =  "Desc: "+it!!.description
                itemView.findViewById<TextView>(R.id.response_reason).text = "Response: "+ it.response_reason
                itemView.findViewById<TextView>(R.id.creation_date).text = "Date created: "+ it.creation_date



                if (pulledTransactionEntity.response_status == "Declined") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                } else if (pulledTransactionEntity.response_status == "Approved") {
                    itemView.findViewById<ImageView>(R.id.btn_check_status).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.VISIBLE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.GONE
                }else if (pulledTransactionEntity.response_status == "approved") {
                    itemView.findViewById<ImageView>(R.id.btn_check_status).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.VISIBLE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.GONE
                } else if (pulledTransactionEntity.response_status == "successful") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.VISIBLE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.GONE
                } else if (pulledTransactionEntity.response_status == "failed") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                } else if (pulledTransactionEntity.response_status == "Access Denied") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                } else if (pulledTransactionEntity.response_status == "error") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                } else if (pulledTransactionEntity.response_status == "error") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                } else if (pulledTransactionEntity.response_status == "declined") {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                }else if (pulledTransactionEntity.response_status == null) {
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_success).visibility = View.GONE
                    itemView.findViewById<ImageView>(R.id.pulled_transaction_img_failed).visibility = View.VISIBLE
                }
            }
        }

        fun printer(pulledTransactionEntity: PulledTransactionEntity, position: Int){
            db = DB(context)
            itemView.findViewById<TextView>(R.id.printTer).setOnClickListener {
                val intent = Intent(context, MainAct::class.java).apply {

                    this.putExtra("reason", pulledTransactionEntity.response_reason).toString()
                    this.putExtra("description", pulledTransactionEntity.description).toString()
                    this.putExtra("merchant_id", pulledTransactionEntity.creation_date).toString()
                    this.putExtra("netork_operator", pulledTransactionEntity.r_switch).toString()
                    this.putExtra("subscriber_number", pulledTransactionEntity.subscriber_number).toString()
                    this.putExtra("transaction_id", pulledTransactionEntity.transaction_id).toString()
                    this.putExtra("amount",pulledTransactionEntity.amount).toString()
                    this.putExtra("name",db.lstUser[0]!!.APP_USER_FULLNAME).toString()
                }
                context.startActivity(intent)
            }
        }

        fun clickHistory(pulledTransactionEntity: PulledTransactionEntity, position: Int) {

            itemView.findViewById<LinearLayout>(R.id.check_full_details).setOnClickListener {
                pulledTransactionEntity?.let {
                    val intent = Intent(context, ActivityFullHistory_Details::class.java)
                    intent.putExtra( "Full_name: ",db.lstUser[0]!!.APP_USER_FULLNAME).toString()
                    intent.putExtra("transaction_id", it.transaction_id)
                    intent.putExtra("myDate: ", it.creation_date!!.toString())
                    intent.putExtra("reason", it.response_reason)
                    intent.putExtra("desc", it.description)
                    intent.putExtra("rSwitch", it.r_switch)
                    intent.putExtra("merchant_id", it.creation_date)
                    intent.putExtra("subscriber_number", it.subscriber_number)
                    intent.putExtra("status", it.response_status)
                    intent.putExtra("code", it.response_code)
                    intent.putExtra("time", it.creation_date)
                    intent.putExtra("amount", it.amount!!.toString())
                    intent.putExtra("processing_code", it!!.response_code)
                    context.startActivity(intent)
                }
            }
        }

        fun checkStatus(pulledTransactionEntity: PulledTransactionEntity, position: Int) {
            itemView.findViewById<Button>(R.id.btn_check_status).setOnClickListener {
                val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                intent.putExtra("transaction_id", pulledTransactionEntity.transaction_id)
                context.startActivity(intent)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.activity_pulled_history_listview, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return pulledTransactionEntity.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val hold = pulledTransactionEntity[position]
        holder.setData(hold, position)
        holder.clickHistory(hold, position)
        holder.checkStatus(hold, position)
        holder.printer(hold, position)
    }

    fun convertTominor(amount: String): String {
        val amt = (Integer.parseInt(amount) / 100)
        return "$amt"
    }
}