package com.payswitch.momopos.Adapter

/*import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.church.kotlin_momopos.Model.TransHistoryData
import com.church.kotlin_momopos.Model.UsersData
import com.church.kotlin_momopos.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.android.synthetic.main.activity_history_listview.view.*
import kotlinx.android.synthetic.main.activity_home_header.view.*
import kotlinx.android.synthetic.main.activity_transfer_list_view.view.*

class MyAdapter(val context: Context,val transHistoryData: List<TransHistoryData> ) : RecyclerView.Adapter<MyAdapter.MyViewHolder>() {
    inner class MyViewHolder(itemsView: View) : RecyclerView.ViewHolder(itemsView){
        fun setData(transHistoryData: TransHistoryData?, position: Int){
            itemView.trans_id.text = transHistoryData!!.data.transaction_id
            itemView.trans_date.text = transHistoryData!!.data.creation_date
            itemView.trans_amount.text = transHistoryData!!.data.amount
            itemView.trans_description.text = transHistoryData!!.data.description
            itemView.trans_number.text = transHistoryData!!.data.subscriber_number
            itemView.trans_operator.text = transHistoryData!!.data.r_switch
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.activity_transfer_list_view, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return transHistoryData.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var hold = transHistoryData[position]
        holder.setData(hold, position)

    }
}*/