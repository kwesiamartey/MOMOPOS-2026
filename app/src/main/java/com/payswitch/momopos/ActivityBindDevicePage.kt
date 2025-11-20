package com.payswitch.momopos

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.BindDeviceApi
import com.payswitch.momopos.Model.BindData
import com.payswitch.momopos.Responses.BindResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityBindDevicePageBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityBindDevicePage : Fragment() {
    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
        .client(OkClient.okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val bindApi = retrofit.create(BindDeviceApi::class.java)

    lateinit var _bind:ActivityBindDevicePageBinding
    val bind get() = _bind

    val viewModelClass: ViewModelClass by lazy{
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }

    var my_phone_number:String? = null
    var key:String?=null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _bind = ActivityBindDevicePageBinding.inflate(layoutInflater)

        viewModelClass.subscriber_number!!.observe(viewLifecycleOwner, Observer {
            my_phone_number = it
        })/*intent.getStringExtra("my_phone_number")*/

        viewModelClass.key!!.observe(viewLifecycleOwner, Observer {
            key = it
        })

        bind.btnBind.setOnClickListener {
            bind.bindProgressBar.visibility = View.VISIBLE
            var newBindData = BindData()
            newBindData!!.device_id = "${Build.MODEL + Build.ID + my_phone_number + "momopos"}"
            newBindData!!.phone_number = my_phone_number


            bindApi.bind(newBindData).enqueue(object : Callback<BindResponse> {
                override fun onFailure(call: Call<BindResponse>, t: Throwable) {
                    Snackbar.make(
                        bind.bindProgressBar,
                        t.message!!.toString(),
                        Snackbar.LENGTH_LONG
                    ).show()
                }

                override fun onResponse(
                    call: Call<BindResponse>,
                    response: Response<BindResponse>
                ) {
                    val mResponse = response.body()
                    if (response.isSuccessful) {
                        when{
                            mResponse!!.status!! == 200 -> {
                                bind.bindProgressBar.visibility = View.INVISIBLE

                                Snackbar.make(
                                    bind.bindProgressBar,
                                    "Bind success! Enjoy using momoPos, Sign in now.",
                                    Snackbar.LENGTH_LONG
                                ).show()

                                requireActivity().supportFragmentManager.beginTransaction().replace(android.R.id.content, LoginActivity()).commit()
                            }
                            else->{
                                bind.bindProgressBar.visibility = View.INVISIBLE

                                Snackbar.make(
                                    bind.bindProgressBar,
                                    mResponse.message.toString(),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                        }
                     }
                   }
                }
            )
        }
        return bind.root
    }
}