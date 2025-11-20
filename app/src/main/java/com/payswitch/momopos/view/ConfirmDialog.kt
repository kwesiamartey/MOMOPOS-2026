package com.payswitch.momopos.view

import android.app.DialogFragment
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.payswitch.momopos.R

class ConfirmDialog : DialogFragment(), View.OnClickListener {
    private var view: View? = null
    private var tvPositiveBtn: TextView? = null
    private var tvNegetiveBtn: TextView? = null
    private var tvTitle: TextView? = null
    private var titleText: String? = null
    private var positiveBtnText: String? = null
    private var negetiveBtnText: String? = null
    @Deprecated("Deprecated in Java")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.DialogStyle)
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle
    ): View? {
        view = inflater.inflate(R.layout.layout_dialog_confirm, null)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return view
    }

    @Deprecated("Deprecated in Java")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = false
        tvPositiveBtn = view.findViewById(R.id.tvPositiveBtn)
        tvNegetiveBtn = view.findViewById(R.id.tvNegetiveBtn)
        tvTitle = view.findViewById(R.id.tvTitle)
        tvPositiveBtn!!.setOnClickListener(this)
        tvNegetiveBtn!!.setOnClickListener(this)
        tvTitle!!.setText(titleText)
        tvNegetiveBtn!!.setText(negetiveBtnText)
        tvPositiveBtn!!.setText(positiveBtnText)
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.tvNegetiveBtn -> onDialogButtonClick!!.onNegetiveBtnClick()
            R.id.tvPositiveBtn -> onDialogButtonClick!!.onPositiveBtnClick()
        }
    }

    interface OnDialogButtonClick {
        fun onPositiveBtnClick()
        fun onNegetiveBtnClick()
    }

    var onDialogButtonClick: OnDialogButtonClick? = null
    fun setOnDialogBtnClick(onDialogButtonClick: OnDialogButtonClick?) {
        this.onDialogButtonClick = onDialogButtonClick
    }

    fun setTitleText(title: String?): ConfirmDialog {
        titleText = title
        return this
    }

    fun setNegetiveBtnText(text: String?): ConfirmDialog {
        negetiveBtnText = text
        return this
    }

    fun setPositiveBtnText(text: String?): ConfirmDialog {
        positiveBtnText = text
        return this
    }
}