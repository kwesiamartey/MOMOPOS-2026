package com.payswitch.momopos.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.ActivityChectkHistoryStatus
import com.payswitch.momopos.ActivityFullHistory_Details
import com.payswitch.momopos.Adapter.utils.PullTransactionEntityDiffUtil
import com.payswitch.momopos.Adapter.utils.TransactioonHistoryDiffutil
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.PrinterClass.MainAct
import com.payswitch.momopos.R
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityPulledHistoryListviewBinding
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.Inflater

class PulledAdaper(val context: Context, val viewModelStoreOwner: ViewModelStoreOwner) :
    RecyclerView.Adapter<PulledAdaper.MyViewHolder>() {
    val db by lazy {
        DB(context)
    }
    val viewModelClass by lazy {
        ViewModelProvider(viewModelStoreOwner).get(ViewModelClass::class.java)
    }
    var pulledTransactionEntity = emptyList<PulledTransactionEntity>()

    inner class MyViewHolder(val bind: ActivityPulledHistoryListviewBinding) : RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = ActivityPulledHistoryListviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return pulledTransactionEntity.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val hold = pulledTransactionEntity[position]
        holder.bind.pullDataTransactionBinding = hold

        when (hold.response_status) {
            "Approved" -> {
                holder.bind.pulledTransactionImgFailed.visibility = View.GONE
                holder.bind.btnCheckStatus.visibility = View.GONE
                holder.bind.pulledTransactionImgSuccess.visibility = View.VISIBLE
            }
            "approved" -> {
                holder.bind.btnCheckStatus.visibility = View.GONE
                holder.bind.pulledTransactionImgFailed.visibility = View.GONE
                holder.bind.pulledTransactionImgSuccess.visibility = View.VISIBLE
            }
            "successful" -> {
                holder.bind.pulledTransactionImgFailed.visibility = View.VISIBLE
                holder.bind.pulledTransactionImgSuccess.visibility = View.GONE
                holder.bind.btnCheckStatus.visibility = View.VISIBLE
                holder.bind.btnCheckStatus.setOnClickListener {
                    val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                    intent.putExtra("transaction_id", hold.transaction_id)
                    context.startActivity(intent)
                }
            }
            else -> {
                holder.bind.pulledTransactionImgFailed.visibility = View.VISIBLE
                holder.bind.pulledTransactionImgSuccess.visibility = View.GONE
                holder.bind.btnCheckStatus.visibility = View.VISIBLE
                holder.bind.btnCheckStatus.setOnClickListener {
                    val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                    intent.putExtra("transaction_id", hold.transaction_id)
                    context.startActivity(intent)
                }
            }
        }
        holder.bind.printTer.setOnClickListener {
            val intent = Intent(context, MainAct::class.java).apply {
                this.putExtra("reason", hold.response_status).toString()
                this.putExtra("description", hold.description).toString()
                this.putExtra("netork_operator", hold.`r_switch`).toString()
                this.putExtra("subscriber_number", hold.subscriber_number).toString()
                this.putExtra("transaction_id", hold.transaction_id).toString()
                this.putExtra("amount", hold.amount).toString()
                this.putExtra("name", db.lstUser[0]!!.APP_USER_FULLNAME).toString()
            }
            context.startActivity(intent)
        }
        holder.bind.checkFullDetails.setOnClickListener {
            hold?.let {

                val intent = Intent(context, ActivityFullHistory_Details::class.java)
                intent.putExtra( "Full_name: ",db.lstUser[0]!!.APP_USER_FULLNAME).toString()
                intent.putExtra( "merchant_id: ",db.lstUser[0]!!.APP_USER_MERCHANTID).toString()
                intent.putExtra("transaction_id", it.transaction_id)
                intent.putExtra("myDate: ", it.creation_date!!.toString())
                intent.putExtra("reason", it.response_reason)
                intent.putExtra("desc", it.description)
                intent.putExtra("rSwitch", it.`r_switch`)
                intent.putExtra("subscriber_number", it.subscriber_number)
                intent.putExtra("status", it.response_status)
                intent.putExtra("code", it.response_code)
                intent.putExtra("amount", it.amount!!.toString())
                context.startActivity(intent)

            }

        }
    }

    /*fun convertTominor(amount: String): String {
        val amt = (Integer.parseInt(amount) / 100)
        return "$amt"
    }*/

    fun setData(pulledEntity: List<PulledTransactionEntity>){
         val pullTransactionDiffUtils = PullTransactionEntityDiffUtil(pulledTransactionEntity, pulledEntity)
         val pulledTransactionDiffUtilResult = DiffUtil.calculateDiff(pullTransactionDiffUtils)
         pulledTransactionEntity = pulledEntity
         pulledTransactionDiffUtilResult.dispatchUpdatesTo(this)
    }
}