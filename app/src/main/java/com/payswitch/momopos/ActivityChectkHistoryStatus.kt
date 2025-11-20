package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.*
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.CheckStatusApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.CheckStatusData
import com.payswitch.momopos.Responses.CheckStatusDataResponse
import com.payswitch.momopos.Responses.CheckStatusResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityCheckHsitoryStatusBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.*
import java.util.concurrent.TimeUnit

class ActivityChectkHistoryStatus : AppCompatActivity() {
    val db = DB(this)
    val checkStatusDataResponse = CheckStatusDataResponse()

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/transaction/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(CheckStatusApi::class.java)

    lateinit var viewModelClass : ViewModelClass

    lateinit var _bind:ActivityCheckHsitoryStatusBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        _bind = ActivityCheckHsitoryStatusBinding.inflate(layoutInflater)

        super.onCreate(savedInstanceState)

        setContentView(bind.root)

        viewModelClass = ViewModelProvider(this).get(ViewModelClass::class.java)

        getCheckStatus()

        bind.apply {
            btnArrowBack.setOnClickListener {
                val intent = Intent(this@ActivityChectkHistoryStatus, ActivityHistory::class.java)
                startActivity(intent)
            }
        }
    }


    fun getCheckStatus() {
        var progressBar = Dialog(this@ActivityChectkHistoryStatus)
        progressBar.setContentView(R.layout.activity_toast_progress_bar)
        progressBar.show()

        val newChectkHistoryStatus = CheckStatusData()
        newChectkHistoryStatus.transaction_id = intent.getStringExtra("transaction_id")

        retrofitApi.getCheckStatus(newChectkHistoryStatus).enqueue(object : Callback<CheckStatusResponse> {
            override fun onResponse(
                call: Call<CheckStatusResponse>,
                response: Response<CheckStatusResponse>,
            ) {
                val mResponse = response.body()!!
                Log.i("getCheckStatus", mResponse.toString())
                if(response.isSuccessful){
                    if(response.code() == 200){
                        progressBar.hide()

                        mResponse.let {
                            try {
                                bind.transAmount.text ="Amount: "+ it!!.data.amount.toString()
                                bind.transDescription.text ="Description: "+  it.data.reason
                                bind.transId.text ="Transaction Id: "+  it.data.transaction_id
                                bind.transStatus.text ="Status: "+  it.data.status
                                bind.transOperator.text ="Operator: "+  it.data.r_switch
                                bind.transNumber.text ="Phone number: "+  it.data.subscriber_number.toString()
                            }catch (e:Exception){}

                            it.data.status?.let{
                               when(it){
                                   "Approved" -> {
                                       bind.transactionImgSuccess.visibility = View.VISIBLE
                                       bind.transactionImgFailed.visibility = View.GONE
                                   }
                                   "approved" -> {
                                       bind.transactionImgSuccess.visibility = View.VISIBLE
                                       bind.transactionImgFailed.visibility = View.GONE
                                   }
                                   "successful" -> {
                                       bind.transactionImgSuccess.visibility = View.VISIBLE
                                       bind.transactionImgFailed.visibility = View.GONE
                                   }
                                   else  -> {
                                       bind.transactionImgSuccess.visibility = View.GONE
                                       bind.transactionImgFailed.visibility = View.VISIBLE
                                   }
                               }

                            }
                        }
                    }
                }
            }
            override fun onFailure(call: Call<CheckStatusResponse>, t: Throwable) {
                Snackbar.make(bind.transAmount, t.message.toString(), Snackbar.LENGTH_INDEFINITE).show()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.title = "Transaction Status"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
                onBackPressed()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}