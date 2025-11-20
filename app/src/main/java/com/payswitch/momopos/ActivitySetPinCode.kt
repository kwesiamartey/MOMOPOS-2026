package com.payswitch.momopos

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.SetPinCodeApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.SetPinCodeData
import com.payswitch.momopos.Responses.SetPinCodeResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivitySetPincodeBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivitySetPinCode : AppCompatActivity(){
    val  db = DB(this)

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(SetPinCodeApi::class.java)


    lateinit var _bind: ActivitySetPincodeBinding

    val bind get() = _bind




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind=  ActivitySetPincodeBinding.inflate(layoutInflater)
        setContentView(bind.root)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)


        bind.btnSetPin.setOnClickListener {
            dialog.show()
            val newSetPinCodeData = SetPinCodeData()
                newSetPinCodeData.app_confirm_user_pin = bind.newPinCode.text.toString()
                newSetPinCodeData.app_user_pin = bind.confirmPinCode.text.toString()

            retrofitApi.setPinCode(newSetPinCodeData).enqueue(object : Callback<SetPinCodeResponse> {
                override fun onFailure(call: Call<SetPinCodeResponse>, t: Throwable) {
                    dialog.hide()
                    Toast.makeText(this@ActivitySetPinCode, t.message, Toast.LENGTH_LONG).show()
                }

                @SuppressLint("WrongConstant")
                override fun onResponse(
                    call: Call<SetPinCodeResponse>,
                    response: Response<SetPinCodeResponse>
                ) {
                    val mResponse = response.body()
                    if(response.isSuccessful){
                        if(mResponse!!.status == 200.toString())
                            dialog.hide()
                            Toast.makeText(this@ActivitySetPinCode, mResponse!!.message!!.toString() + ", The app will restart now",Toast.LENGTH_LONG).show()
                        val db = DB(this@ActivitySetPinCode)
                        db.updateDelete()
                        val intent = Intent(this@ActivitySetPinCode, MainActivity::class.java)
                        startActivity(intent)
                    }else{
                        dialog.hide()
                        Toast.makeText(this@ActivitySetPinCode, mResponse!!.message, Toast.LENGTH_LONG).show()
                    }
                }

            })
        }

    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val back = Intent(this, ActivityHomePage::class.java)
        startActivity(back)
    }
}