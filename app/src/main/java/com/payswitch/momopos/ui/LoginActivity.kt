package com.payswitch.momopos.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.method.DigitsKeyListener
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import com.payswitch.momopos.R
import com.payswitch.momopos.app.App
import com.payswitch.momopos.base.BaseActivity
import com.payswitch.momopos.constants.Constants
import com.payswitch.momopos.util.KeyBoardUtils
import com.payswitch.momopos.util.SmartPosGuideSP
import com.payswitch.momopos.view.ConfirmDialog
import com.payswitch.momopos.view.ConfirmDialog.OnDialogButtonClick

class LoginActivity : BaseActivity(), View.OnClickListener {
    private var tvExit: TextView? = null
    private var tvLogin: TextView? = null
    private var rootLayout: ConstraintLayout? = null
    private var etUserName: EditText? = null
    private var etPassword: EditText? = null
    private var userName: String? = null
    private var password: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentLayout(R.layout.activity_logins, this)
        initView()
        initListener()
        initSP()
    }

    private fun initListener() {
        tvExit!!.setOnClickListener(this)
        tvLogin!!.setOnClickListener(this)
        etUserName!!.keyListener = object : DigitsKeyListener() {
            override fun getInputType(): Int {
                return InputType.TYPE_TEXT_VARIATION_PASSWORD
            }

            override fun getAcceptedChars(): CharArray {
                return regular.toCharArray()
            }
        }
    }

    private fun initView() {
        setToolBarVisibility(View.GONE)
        rootLayout = findViewById(R.id.rootLayout)
        tvExit = findViewById(R.id.tvExit)
        tvLogin = findViewById(R.id.tvLogin)
        etUserName = findViewById(R.id.etUserName)
        etPassword = findViewById(R.id.etPassword)
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.tvExit -> onExitClicked()
            R.id.tvLogin -> onLoginClicked()
        }
    }

    private fun onLoginClicked() {
        val userNameText = etUserName!!.text.toString()
        val passwordText = etPassword!!.text.toString()
        if (userNameText == "") {
            Toast.makeText(App.appContext(), "User name can not be empty", Toast.LENGTH_SHORT)
                .show()
            return
        }
        if (passwordText == "") {
            Toast.makeText(App.appContext(), "Password can not be empty", Toast.LENGTH_SHORT).show()
            return
        }
        if (userName != userNameText) {
            SmartPosGuideSP.setString(Constants.KEY_USERNAME, userNameText)
        }
        if (password != passwordText) {
            SmartPosGuideSP.setString(Constants.KEY_PASSWORD, passwordText)
        }
        SmartPosGuideSP.setString(Constants.KEY_MERCHANT_NAME, "Aisino")
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    private fun onExitClicked() {
        val confirmDialog = ConfirmDialog()
        confirmDialog.setTitleText("Are you sure to exit app ?")
            .setPositiveBtnText("Confirm")
            .setNegetiveBtnText("Cancel")
            .show(fragmentManager, "ConfirmDialog")
        confirmDialog.setOnDialogBtnClick(object : OnDialogButtonClick {
            override fun onPositiveBtnClick() {
                finish()
            }

            override fun onNegetiveBtnClick() {
                confirmDialog.dismiss()
            }
        })
    }

    private fun initSP() {
        userName = SmartPosGuideSP.getString(Constants.KEY_USERNAME)
        password = SmartPosGuideSP.getString(Constants.KEY_PASSWORD)
        if (!userName!!.isEmpty()) {
            etUserName!!.setText(userName)
        }
        if (!password!!.isEmpty()) {
            etPassword!!.setText(password)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        KeyBoardUtils.controlKeyboardLayout(rootLayout, tvLogin)
    }

    companion object {
        private const val regular =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890@."
    }
}