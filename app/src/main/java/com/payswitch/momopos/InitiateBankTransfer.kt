package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.BankTransferInitiateApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.BankTransferInitiateData
import com.payswitch.momopos.Responses.BankTransferInitiateResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityInitiateBankTransferBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class InitiateBankTransfer : AppCompatActivity() {
    val db = DB(this)

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(BankTransferInitiateApi::class.java)

    lateinit var _bind: ActivityInitiateBankTransferBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivityInitiateBankTransferBinding.inflate(layoutInflater)

        setContentView(bind.root)

        bind.apply {

            val bank = intent.getStringExtra("bank_type")
            val bank_fullname = intent.getStringExtra("fullname")
            txtInitiate.text = "Transfer money to $bank_fullname"


            btnMobileInitiateContinue.setOnClickListener {
                val dialog = Dialog(this@InitiateBankTransfer)
                dialog.setContentView(R.layout.activity_toast_progress_bar)
                dialog.show()
                var list = Random
                val newbankTransferInitiateData = BankTransferInitiateData()
                newbankTransferInitiateData!!.pin = txtPinCode.text.toString()
                newbankTransferInitiateData!!.recipient_bank_type = bank
                newbankTransferInitiateData!!.recipient_bank_account_number = txtAccountNumber.text.toString()
                newbankTransferInitiateData!!.transfer_type = "bank"
                newbankTransferInitiateData!!.transaction_id = list.nextLong(502578965428, 629873159624).toString()
                newbankTransferInitiateData!!.amount = txtAmt.text.toString()
                Toast.makeText(this@InitiateBankTransfer, newbankTransferInitiateData.toString(), Toast.LENGTH_LONG).show()

                retrofitApi.bankTransferInitiate(newbankTransferInitiateData).enqueue(object :Callback<BankTransferInitiateResponse>{
                    override fun onFailure(call: Call<BankTransferInitiateResponse>, t: Throwable) {
                        dialog.hide()
                        Toast.makeText(this@InitiateBankTransfer, t.message, Toast.LENGTH_LONG).show()
                    }

                    override fun onResponse(
                        call: Call<BankTransferInitiateResponse>,
                        response: Response<BankTransferInitiateResponse>
                    ) {
                        val mResponse = response.body()
                        if(response.isSuccessful){
                            if(mResponse!!.status == 201.toString()){
                                dialog.hide()
                                val intent = Intent(this@InitiateBankTransfer,ActivityPendingAuthorization :: class.java )
                                intent.putExtra("authorized_key", mResponse.data.authorized_key)
                                intent.putExtra("transfer_type",mResponse.data.transfer_type)
                                intent.putExtra("reference_id", mResponse.data.reference_id)

                                intent.putExtra("pin_code",txtPinCode.text.toString())
                                intent.putExtra("bank",bank)
                                intent.putExtra("account_number",txtAccountNumber.text.toString())
                                intent.putExtra("bank_initails", "bank")
                                intent.putExtra("amount",txtAmt.text.toString())
                                startActivity(intent)
                            }else{
                                val dialog3 = Dialog(this@InitiateBankTransfer)
                                dialog3.setContentView(R.layout.activity_general_message_toast)
                                dialog3.findViewById<TextView>(R.id.txt_general_message).text = mResponse.message
                                dialog3.show()

                                dialog3.findViewById<Button>(R.id.btn_fail_close).setOnClickListener {
                                    dialog3.hide()
                                    val inss = Intent(this@InitiateBankTransfer, ActivityHomePage::class.java)
                                    startActivity(inss)
                                }
                            }
                        }
                    }

                })
            }
        }
    }
}