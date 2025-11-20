package com.payswitch.momopos.Adapter

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.ActivityChectkHistoryStatus
import com.payswitch.momopos.ActivityFullHistory_Details
import com.payswitch.momopos.Adapter.utils.TransactioonHistoryDiffutil
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.PrinterClass.MainAct
import com.payswitch.momopos.R
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityHistoryListviewBinding
import com.payswitch.momopos.room.entity.TransactionEntity

class HistoryAdapter(val context: Context, val viewModelStoreOwner: ViewModelStoreOwner) :
    RecyclerView.Adapter<HistoryAdapter.MyViewHolder>() {
    var db = DB(context)
    var transHistoryData = emptyList<TransactionEntity>()
    val viewModelClass by lazy {
        ViewModelProvider(viewModelStoreOwner).get(ViewModelClass::class.java)
    }

    inner class MyViewHolder(val binding: ActivityHistoryListviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(ActivityHistoryListviewBinding.inflate(LayoutInflater.from(parent.context),
            parent, false))
    }

    override fun getItemCount(): Int {
        return transHistoryData.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val hold = transHistoryData[position]
        holder.binding.sHistory = hold
        when (hold.status) {
            "Approved" -> {
                holder.binding.btnCheckStatus.visibility = View.GONE
                holder.binding.transactionImgSuccess.visibility = View.VISIBLE
                holder.binding.transactionImgFailed.visibility = View.GONE
            }
            "approved" -> {
                holder.binding.btnCheckStatus.visibility = View.GONE
                holder.binding.transactionImgSuccess.visibility = View.VISIBLE
                holder.binding.transactionImgFailed.visibility = View.GONE
            }
            "declined" -> {
                holder.binding.transactionImgFailed.visibility = View.VISIBLE
                holder.binding.transactionImgSuccess.visibility = View.GONE
                holder.binding.btnCheckStatus.visibility = View.VISIBLE
                holder.binding.btnCheckStatus.setOnClickListener {
                    val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                    intent.putExtra("transaction_id", hold.transaction_id)
                    context.startActivity(intent)
                }
            }
            "null" -> {}

            else -> {
                holder.binding.transactionImgFailed.visibility = View.VISIBLE
                holder.binding.transactionImgSuccess.visibility = View.GONE
                holder.binding.btnCheckStatus.visibility = View.VISIBLE
                holder.binding.btnCheckStatus.setOnClickListener {
                    if(hold.transaction_id == "000000000"){
                        Toast.makeText(context, "This transaction ID is incorrect and cannot be found in the records.", Toast.LENGTH_LONG).show()
                    }else{
                        val intent = Intent(context, ActivityChectkHistoryStatus::class.java)
                        intent.putExtra("transaction_id", hold.transaction_id)
                        context.startActivity(intent)
                    }
                }
            }
        }

        holder.binding.printTer.setOnClickListener {

            try{
                val mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                if (mBluetoothAdapter == null) {
                    val alertDialog = AlertDialog.Builder(context)
                    alertDialog.setTitle("Bluetooth device not found")
                    alertDialog.setMessage("Make sure the bluetooth device is turned on")
                    alertDialog.setNegativeButton("close"){_,_ -> }
                    alertDialog.show()
                } else if (!mBluetoothAdapter.isEnabled) {
                    val alertDialog = AlertDialog.Builder(context)
                    alertDialog.setTitle("Bluetooth device not found")
                    alertDialog.setMessage("Make sure the bluetooth device is turned on")
                    alertDialog.setNegativeButton("close"){_,_ -> }
                    alertDialog.show()
                } else {
                    // Bluetooth is enabled
                    val intent = Intent(context, MainAct::class.java).apply {
                        this.putExtra("reason", hold.reason).toString()
                        this.putExtra("description", hold.desc).toString()
                        this.putExtra("merchant_id", hold.merchant_id).toString()
                        this.putExtra("netork_operator", hold.`r_switch`).toString()
                        this.putExtra("subscriber_number", hold.subscriber_number).toString()
                        this.putExtra("transaction_id", hold.transaction_id)
                        this.putExtra("amount", hold.amount).toString()
                        this.putExtra("name", db.lstUser[0]!!.APP_USER_FULLNAME).toString()
                    }
                    context.startActivity(intent)
                }
            }catch (e:Exception){ }

        }

        holder.binding.checkFullDetails.setOnClickListener {

                 hold?.let {
                    val intent = Intent(context, ActivityFullHistory_Details::class.java)
                    intent.putExtra( "Full_name: ",db.lstUser[0]!!.APP_USER_FULLNAME).toString()
                    intent.putExtra("transaction_id", it.transaction_id)
                    intent.putExtra("myDate: ", it.date!!.toString())
                    intent.putExtra("reason", it.reason)
                    intent.putExtra("desc", it.desc)
                    intent.putExtra("rSwitch", it.`r_switch`)
                    intent.putExtra("merchant_id", it.merchant_id)
                    intent.putExtra("subscriber_number", it.subscriber_number)
                    intent.putExtra("status", it.status)
                    intent.putExtra("code", it.code)
                    intent.putExtra("time", it.time)
                    intent.putExtra("amount", it.amount!!.toString())
                    intent.putExtra("processing_code", it!!.processing_code)
                    context.startActivity(intent)
                }
        }

        viewModelClass.pulledId = hold.id
    }

    /* fun convertTominor(amount: String): String {
         val amt = (Integer.parseInt(amount) / 100)
         return "$amt"
     }
    */

    fun setData(transHistoryDatas: List<TransactionEntity>) {
        val transactionhistoryDiffUtil = TransactioonHistoryDiffutil(transHistoryData, transHistoryDatas)
        val transactionHistoryDiffutilResult = DiffUtil.calculateDiff(transactionhistoryDiffUtil)
        transHistoryData = transHistoryDatas
        transactionHistoryDiffutilResult.dispatchUpdatesTo(this)
    }

}