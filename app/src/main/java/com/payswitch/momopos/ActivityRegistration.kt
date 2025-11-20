package com.payswitch.momopos

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.RegisterApi
import com.payswitch.momopos.Model.RegisterData
import com.payswitch.momopos.Responses.ResgisterResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityRegistrationBinding
import com.payswitch.momopos.databinding.ActivityRegistrationFinishedBinding
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityRegistration : AppCompatActivity() {

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
            //.client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val registerApi = retrofit.create(RegisterApi::class.java)

    lateinit var _bind: ActivityRegistrationBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityRegistrationBinding.inflate(layoutInflater)

        setContentView(bind.root)

        bind.apply {

            registerBtn.setOnClickListener {
                var phone_number = intent.getStringExtra("phone_number")
                registerProgressBar.visibility = View.VISIBLE
                val newRegisterData = RegisterData()
                newRegisterData!!.fullname = txtFullname.text.toString()
                newRegisterData.phone_number = phone_number
                registerApi.resgister(newRegisterData)
                    .enqueue(object : Callback<ResgisterResponse> {
                        override fun onFailure(call: Call<ResgisterResponse>, t: Throwable) {
                            Toast.makeText(this@ActivityRegistration, t.message, Toast.LENGTH_LONG)
                                .show()
                        }

                        override fun onResponse(
                            call: Call<ResgisterResponse>,
                            response: Response<ResgisterResponse>,
                        ) {
                            val mResponse = response.body()
                            if (response.isSuccessful) {
                                when {
                                    mResponse!!.message!! == "Registration successfully" -> {

                                    }
                                }
                            }
                        }

                    }

                    )
            }


        }


    }
}