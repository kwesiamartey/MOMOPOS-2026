package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.UpdatePinCodeApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.UpdatePinCodeData
import com.payswitch.momopos.Responses.UpdatePinCodeResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityUpdatePinCodeBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityUpdatePinCode : AppCompatActivity(){
    val  db = DB(this)

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(UpdatePinCodeApi::class.java)


    lateinit var _bind: ActivityUpdatePinCodeBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityUpdatePinCodeBinding.inflate(layoutInflater)

        setContentView(bind.root)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)


       bind.apply {
           btnUpdateOldPin.setOnClickListener {
               dialog.show()
               val updatePinCodeData = UpdatePinCodeData()
               updatePinCodeData.app_user_old_pin = oldPinCode.text.toString()
               updatePinCodeData.app_user_new_pin = newPinCode.text.toString()
               updatePinCodeData.app_confirm_user_new_pin = confirmPinCode.text.toString()
               retrofitApi.updatePinCode(updatePinCodeData).enqueue(object :Callback<UpdatePinCodeResponse>{
                   override fun onFailure(call: Call<UpdatePinCodeResponse>, t: Throwable) {
                       dialog.hide()
                       Toast.makeText(this@ActivityUpdatePinCode, t.message, Toast.LENGTH_LONG).show()
                   }

                   override fun onResponse(
                       call: Call<UpdatePinCodeResponse>,
                       response: Response<UpdatePinCodeResponse>
                   ) {
                       val mResponse = response.body()
                       if (response.isSuccessful){
                           if(mResponse!!.status == 200.toString()){
                               dialog.hide()
                               Toast.makeText(this@ActivityUpdatePinCode, mResponse!!.message!!.toString() + ", The app will restart now",Toast.LENGTH_LONG).show()
                               val db = DB(this@ActivityUpdatePinCode)
                               db.updateDelete()
                               val intent = Intent(this@ActivityUpdatePinCode, MainActivity::class.java)
                               startActivity(intent)
                           }else if(mResponse!!.status ==  411.toString()){
                               dialog.hide()
                               Toast.makeText(this@ActivityUpdatePinCode, mResponse!!.message, Toast.LENGTH_LONG).show()
                           }
                       }
                   }

               })
           }
       }

    }
}