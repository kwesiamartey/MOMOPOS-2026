package com.payswitch.momopos.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.Model.SettleData
import com.payswitch.momopos.R


class SettlementHistoryAdapter(val context: Context, val settleData: List<SettleData>) :
    RecyclerView.Adapter<SettlementHistoryAdapter.MyViewHolder>() {
    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun setData(settleData: SettleData?, position: Int) {
            settleData?.let {
                itemView.findViewById<TextView>(R.id.sett_messages_goes_here).text = "Message: " + it.message!!.toString()
                itemView.findViewById<TextView>(R.id.sett_total_volume).text = "Volume: "+ it.total_volume!!.toString()
                itemView.findViewById<TextView>(R.id.sett_total_value).text = "Value:GHS "+ it?.total_value!!.toString()
                itemView.findViewById<TextView>(R.id.sett_total_net).text = "Net:GHS "+ it.total_net!!.toString()
                itemView.findViewById<TextView>(R.id.sett_total_charge).text = "Charge:GHS "+ it.total_charge!!.toString()
                itemView.findViewById<TextView>(R.id.sett_date).text = "Date "+ it.date!!.toString()
                itemView.findViewById<TextView>(R.id.sett_time).text = "Time "+ it.time!!.toString()
            }

            if (settleData!!.message == "Settlement has been successful") {
                itemView.findViewById<ImageView>(R.id.settlement_img_success).visibility = View.GONE
                itemView.findViewById<ImageView>(R.id.settlement_img_failed).visibility = View.VISIBLE
            } else if (settleData!!.message != "Settlement has been successful") {
                itemView.findViewById<ImageView>(R.id.settlement_img_success).visibility = View.VISIBLE
                itemView.findViewById<ImageView>(R.id.settlement_img_failed).visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.activity_settlement_list_view, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return settleData.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val hold = settleData[position]
        holder.setData(hold, position)
    }
}