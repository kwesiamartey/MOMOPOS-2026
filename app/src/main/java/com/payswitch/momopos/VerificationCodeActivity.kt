package com.payswitch.momopos

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.Api.VerificationApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.UsersData
import com.payswitch.momopos.Model.VerifyData
import com.payswitch.momopos.Responses.VerifyResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityVerificationBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.Exception
import java.util.concurrent.TimeUnit

class VerificationCodeActivity : Fragment() {


    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
        .client(OkClient.okHttpClient).addConverterFactory(GsonConverterFactory.create()).build()

    private val verificationApi = retrofit.create(VerificationApi::class.java)

    val viewModelClass: ViewModelClass by lazy {
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }

    lateinit var db: DB

    lateinit var _bind: ActivityVerificationBinding

    val bind get() = _bind

    var my_phone_number: String? = null
    var key: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {

        _bind = ActivityVerificationBinding.inflate(layoutInflater)

        viewModelClass.subscriber_number!!.observe(viewLifecycleOwner, Observer {
            my_phone_number = it
            bind.verificationCodeSent.text =
                "A verification code has been sent to this number +${my_phone_number} Please check your phone"
        })/*intent.getStringExtra("my_phone_number")*/

        viewModelClass.key!!.observe(viewLifecycleOwner, Observer { key = it }) /*intent.getStringExtra("key")*/

        val intentVerify = Intent(requireActivity(), ActivityHomePage::class.java)

        db = DB(requireActivity())

        bind.verifyResendBtn.visibility = View.VISIBLE

        bind.verifyResendBtn.setOnClickListener {
            val newVerifyData = VerifyData()
            /* revert=> var my_phone_number: String = intent.getStringExtra("my_phone_number")
             var key: String = intent.getStringExtra("key")*/

            bind.verifyProgressBar.visibility = View.VISIBLE
            newVerifyData.code = bind.verificationCodeTxt.text.toString()
            newVerifyData.key = key
            newVerifyData.phone_number = my_phone_number
            verificationApi.resendCodeAgain(newVerifyData)
                .enqueue(object : Callback<VerifyResponse> {
                    override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                        bind.verifyProgressBar.visibility = View.INVISIBLE
                        Toast.makeText(requireContext(), t.message, Toast.LENGTH_LONG)
                            .show()
                    }

                    override fun onResponse(
                        call: Call<VerifyResponse>,
                        response: Response<VerifyResponse>,
                    ) {
                        val mResponse = response.body()
                        bind.verifyProgressBar.visibility = View.INVISIBLE
                        if (response.isSuccessful) {
                            mResponse?.let {
                                Toast.makeText(
                                    requireContext(),
                                    "Code Successfully Sent",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }

                })
        }

        bind.verifyBtn.setOnClickListener {
            val newVerifyData = VerifyData()
            val my_phone_number: String = my_phone_number!! // revert=>  intent.getStringExtra("my_phone_number")
            var key: String = key!! /*revert =>   intent.getStringExtra("key")*/
            Log.i("Verification_code", key)

            var code_here = bind.verificationCodeTxt.text.toString()
            if (code_here == "") {
                Toast.makeText(requireContext(), "Enter the code you received", Toast.LENGTH_LONG).show()
            } else {
                bind.verifyProgressBar.visibility = View.VISIBLE
                newVerifyData.code = code_here
                newVerifyData.key = key!!
                newVerifyData.phone_number = my_phone_number!!

                verificationApi.verifyCode(newVerifyData).enqueue(object : Callback<VerifyResponse> {

                        override fun onFailure(call: Call<VerifyResponse>, t: Throwable) {
                            bind.verifyProgressBar.visibility = View.INVISIBLE
                            Toast.makeText(
                                requireContext(),
                                t.toString(),
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        override fun onResponse( call: Call<VerifyResponse>, response: Response<VerifyResponse> ) {
                            val mResponse = response.body()
                            response.body()?.let {
                                if (response.isSuccessful) {
                                    bind.verifyProgressBar.visibility = View.INVISIBLE
                                    when (mResponse!!.message) {
                                        "success" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, mResponse.data.toString(), Toast.LENGTH_LONG).show()
                                            try {
                                                if (mResponse!!.data.app_user_deviceid == "${Build.MODEL + Build.ID + my_phone_number + "momopos"}"
                                                    && mResponse.data.app_user_bind == 1.toString()
                                                ) {
                                                    val usersHere = UsersData()
                                                    usersHere.APP_USER_MERCHANTID =
                                                        mResponse.data.app_user_merchantid!!
                                                    usersHere.APP_USER_POS_MAERCHANTID =
                                                        mResponse.data.app_user_pos_merchantid!!
                                                    usersHere.APP_USER_POS_TERMINALID =
                                                        mResponse.data.app_user_pos_terminalid!!
                                                    usersHere.APP_USER_FULLNAME =
                                                        mResponse.data.app_user_fullname!!
                                                    usersHere.APP_USER_PHONE =
                                                        mResponse.data.app_user_phone!!
                                                    usersHere.APP_USER_BIND =
                                                        mResponse.data.app_user_bind!!
                                                    usersHere.APP_USER_STATUS =
                                                        mResponse.data.app_user_status!!
                                                    usersHere.APP_USER_PIN =
                                                        mResponse.data.app_user_pin!!
                                                    usersHere.APP_USER_SETTLEMENT =
                                                        mResponse.data.app_user_settlement!!
                                                    usersHere.APP_USER_TRANSFER =
                                                        mResponse.data.app_user_transfer!!
                                                    usersHere.APP_USER_DEVICEID =
                                                        mResponse.data.app_user_deviceid!!
                                                    db.addUser(usersHere)

                                                    intentVerify.putExtra(
                                                        "phone_number",
                                                        my_phone_number!!)
                                                    startActivity(intentVerify)
                                                } else if (mResponse.data.app_user_deviceid != "${Build.MODEL + Build.ID + my_phone_number + "momopos"}" && mResponse.data.app_user_bind == 1.toString()) {
                                                    //Toast.makeText(this@VerificationCodeActivity,"${Build.MODEL+Build.ID+db.lstUser[0].APP_USER_PHONE+"momopos"}", Toast.LENGTH_LONG).show()
                                                    requireActivity().supportFragmentManager.beginTransaction()
                                                        .replace(android.R.id.content,
                                                            UnAuthorizedDeviced()).commit()
                                                } else if (mResponse.data.app_user_bind == 0.toString()) {
                                                    //Toast.makeText(requireContext(), mResponse.data.toString(), Toast.LENGTH_LONG).show()
                                                    requireActivity().supportFragmentManager.beginTransaction()
                                                        .replace(android.R.id.content,
                                                            ActivityBindDevicePage()).commit()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.message!!.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Account not completed" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, "${Build.MODEL+Build.ID+my_phone_number+"momopos"}", Toast.LENGTH_LONG).show()
                                            try {
                                                val intentN = Intent(
                                                    requireContext(),
                                                    AccountNotCompleted::class.java
                                                )
                                                startActivity(intentN)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Account not completed" -> {
                                            Toast.makeText(
                                                requireContext(),
                                                mResponse.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        "Registration" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, "${Build.MODEL+Build.ID+my_phone_number+"momopos"}", Toast.LENGTH_LONG).show()
                                            try {
                                                val registration = Intent(
                                                    requireContext(),
                                                    Registration::class.java
                                                )
                                                registration.putExtra(
                                                    "phone_number",
                                                    my_phone_number
                                                )
                                                startActivity(registration)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Device/Terminal, user has been blocked" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, "${Build.MODEL+Build.ID+my_phone_number+"momopos"}", Toast.LENGTH_LONG).show()
                                            try {
                                                val accountBlocked = Intent(
                                                    requireContext(),
                                                    AccountBlocked::class.java
                                                )
                                                accountBlocked.putExtra(
                                                    "phone_number",
                                                    my_phone_number
                                                )
                                                startActivity(accountBlocked)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Account has been disabled" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, "${Build.MODEL+Build.ID+my_phone_number+"momopos"}", Toast.LENGTH_LONG).show()
                                            try {
                                                val accountBlocked = Intent(
                                                    requireContext(),
                                                    AccountBlocked::class.java
                                                )
                                                accountBlocked.putExtra(
                                                    "phone_number",
                                                    my_phone_number
                                                )
                                                startActivity(accountBlocked)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Account may exist on Theteller but not on MPOS" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, "${Build.MODEL+Build.ID+my_phone_number+"momopos"}", Toast.LENGTH_LONG).show()
                                            try {
                                                val existingAccountButNotOnMpos = Intent(
                                                    requireContext(),
                                                    ExistingAccountButNotOnMpos::class.java
                                                )
                                                existingAccountButNotOnMpos.putExtra(
                                                    "phone_number", my_phone_number
                                                )
                                                startActivity(existingAccountButNotOnMpos)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Account may exist on Theteller but not on MPOS" -> {
                                            //Toast.makeText(this@VerificationCodeActivity, mResponse.message, Toast.LENGTH_LONG).show()
                                            try {
                                                val existingAccountButNotOnMpos = Intent(
                                                    requireContext(),
                                                    ExistingAccountButNotOnMpos::class.java
                                                )
                                                existingAccountButNotOnMpos.putExtra(
                                                    "phone_number",
                                                    my_phone_number
                                                )
                                                startActivity(existingAccountButNotOnMpos)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    requireContext(),
                                                    e.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Network error. Please try again " -> {
                                            Toast.makeText(
                                                requireContext(),
                                                mResponse.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        else -> {
                                            try{
                                                Toast.makeText(
                                                    requireContext(),
                                                    mResponse.message!!.toString(),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }catch (e:Exception){}
                                        }
                                    }

                                }
                            }
                        }

                    }
                )
            }
        }

        return bind.root
    }
}