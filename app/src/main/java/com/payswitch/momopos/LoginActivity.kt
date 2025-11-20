package com.payswitch.momopos

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.LoginApi
import com.payswitch.momopos.Model.LoginData
import com.payswitch.momopos.Responses.LoginResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityLoginBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class LoginActivity : Fragment() {

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
        .client(OkClient.okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val loginApi = retrofit.create(LoginApi::class.java)
    lateinit var country_code_spinner: Spinner
    lateinit var country_code_spinner_text: TextView

    val viewModelClass by lazy {
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }

    lateinit var _bind: ActivityLoginBinding
    val bind get() = _bind

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _bind = ActivityLoginBinding.inflate(layoutInflater)

        /* country_code_spinner = findViewById(R.id.country_code_spinner) as Spinner
 country_code_spinner_text = findViewById(R.id.country_code_spinner_text) as TextView
 var selectedSpinner: MutableList<Int> = mutableListOf<Int>()
 val country_code_spinners = arrayOf(
     "233"*//*, "93", "355", "213", "1-684", "376",
            "244", "1-264", "672", "1-268", "54", "374", "297",
            "61", "43", "994", "1-242", "973", "880", "1-246",
            "375",
            "32",
            "501",
            "229",
            "1-441",
            "975",
            "591",
            "387",
            "267",
            "3",
            "55",
            "246",
            "1-284",
            "673",
            "359",
            "226",
            "257",
            "855",
            "237",
            "1",
            "238",
            "1-345",
            "236",
            "235",
            "56",
            "86",
            "61",
            "61",
            "57",
            "269",
            "682",
            "506",
            "385",
            "53",
            "599",
            "357",
            "420",
            "243",
            "45",
            "253",
            "1-767",
            "1-849",
            "670",
            "593",
            "60",
            "20",
            "503",
            "240",
            "291",
            "372",
            "251",
            "500",
            "298",
            "679",
            "358",
            "33",
            "689",
            "241",
            "220",
            "995",
            "49",
            "233",
            "350",
            "30",
            "299",
            "1-473",
            "1-671",
            "502",
            "44-1481",
            "224",
            "245",
            "592",
            "509",
            "504",
            "852",
            "36",
            "354",
            "91",
            "62",
            "98",
            "964",
            "353",
            "44-1624",
            "972",
            "39",
            "225",
            "1-876",
            "81",
            "44-1534",
            "962",
            "7",
            "254",
            "686",
            "383",
            "965",
            "996",
            "856",
            "371",
            "38 ",
            "961",
            "266",
            "231",
            "218",
            "423",
            "370",
            "352",
            "853",
            "389",
            "261",
            "265",
            "60",
            "960",
            "223",
            "356",
            "692",
            "222",
            "230",
            "262",
            "52",
            "691",
            "373",
            "377",
            "976",
            "382",
            "1-664",
            "212",
            "258",
            "95",
            "264",
            "674",
            "977",
            "31",
            "599",
            "687",
            "64",
            "505",
            "227",
            "234",
            "683",
            "850",
            "1-670",
            "47",
            "968",
            "92",
            "680",
            "970",
            "507",
            "675",
            "595",
            "51",
            "63",
            "64",
            "48",
            "351",
            "1-787, 1-939",
            "974",
            "242",
            "262",
            "40",
            "7",
            "250",
            "590",
            "290",
            "1-869",
            "1-758",
            "590",
            "508",
            "1-784",
            "685",
            "378",
            "239",
            "966",
            "221",
            "381",
            "248",
            "232",
            "65",
            "1-721",
            "421",
            "386",
            "677",
            "252",
            "27",
            "82",
            "211",
            "34",
            "94",
            "249",
            "597",
            "47",
            "268",
            "46",
            "41",
            "963",
            "886",
            "992",
            "255",
            "66",
            "228",
            "690",
            "676",
            "1-868",
            "216",
            "90",
            "993",
            "1-649",
            "688",
            "1-340",
            "256",
            "380",
            "971",
            "44",
            "1",
            "598",
            "998",
            "678",
            "379",
            "58",
            "84",
            "681",
            "212",
            "967",
            "260",
            "263"*//*
        )
        country_code_spinner.adapter = ArrayAdapter<String>(
            this,
            R.layout.support_simple_spinner_dropdown_item,
            country_code_spinners
        )


        country_code_spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {
                country_code_spinner_text.text = "Zip Code"

            }

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                country_code_spinner_text.text = country_code_spinners.get(position)
                selectedSpinner.removeAll(selectedSpinner)
                selectedSpinner.add(country_code_spinners[position].toInt())

            }

        }*/


        bind.loginContinue.setOnClickListener {

            val alertDialog = AlertDialog.Builder(requireContext())
            alertDialog.setTitle(null)
            alertDialog.setMessage("Make Sure the number you provided is valid. A verification code will be sent to the number before you proceed.")
            alertDialog.setNegativeButton("Cancel") { _, _ -> }
            alertDialog.setPositiveButton("Continue") { _, _ ->
                if (bind.pNumber.text.toString() == "" || bind.pNumber.text.length < 10 || bind.pNumber.text.length > 10) {
                    Snackbar.make(bind.pNumber, "Enter a valid phone number", Snackbar.LENGTH_LONG)
                        .show()
                } else {

                    val stripNumber = bind.pNumber.text.removePrefix("0")
                    val newLoginData = LoginData()
                    bind.progressBarLogin.visibility = View.VISIBLE
                    newLoginData.phone_number = "233${stripNumber}"

                    val loginResponse = loginApi.loginUser(newLoginData)
                    //Toast.makeText(this, newLoginData.phone_number.toString().replaceFirst(0.toString(),selectedSpinner[0].toString()), Toast.LENGTH_LONG).show()


                    loginResponse.enqueue(object : Callback<LoginResponse> {
                        override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                            bind.progressBarLogin.visibility = View.INVISIBLE
                            Snackbar.make(bind.pNumber, t.message.toString(), Snackbar.LENGTH_LONG).show()
                            Log.i("loginDetails", t.message.toString())
                        }

                        override fun onResponse(
                            call: Call<LoginResponse>,
                            response: Response<LoginResponse>
                        ) {
                            bind.progressBarLogin.visibility = View.INVISIBLE
                            var mResponse = response.body()
                            Log.i("loginDetails", mResponse.toString())

                            if (response.isSuccessful) {
                                try {
                                    /*var intent = Intent(requireActivity(),
                                        VerificationCodeActivity::class.java)
                                    startActivity(intent)*/

                                    /*intent.putExtra(
                                        "my_phone_number",
                                        newLoginData.phone_number!!.toString()
                                    )
                                    intent.putExtra("key", mResponse!!.data!!.key!!.toString())*/

                                    viewModelClass.subscriber_number.value = "233${stripNumber}"
                                    viewModelClass.key.value = mResponse!!.data.key

                                    requireActivity().supportFragmentManager.beginTransaction()
                                        .replace(android.R.id.content, VerificationCodeActivity()).commit()


                                } catch (e: Exception) {
                                    Toast.makeText(
                                        requireContext(),
                                        mResponse!!.message,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                            } else {
                                Snackbar.make(bind.pNumber, "Login Failed", Snackbar.LENGTH_LONG).show()
                            }
                        }
                    })
                }
            }.show()
        }

        return bind.root
    }
}
