package com.payswitch.momopos.base;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.gyf.barlibrary.ImmersionBar;

import com.payswitch.momopos.R;

import java.util.List;

public class BaseActivity extends AppCompatActivity {
    private RelativeLayout toolBar;
    private ImageView imgBack;
    private TextView tvPageTitle;
    private ImageView imgTitleRight;
    private FrameLayout flContent;
    private View view;
    private TextView tvTitleRight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base);
        initBaseView();
        initBaseListener();
    }

    private void initBaseListener() {
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        imgTitleRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRightImgClickListener.onTitleRightImgClicked();
            }
        });
    }

    private void initBaseView() {

        toolBar = findViewById(R.id.toolBar);
        imgBack = findViewById(R.id.imgBack);
        tvPageTitle = findViewById(R.id.tvPageTitle);
        imgTitleRight = findViewById(R.id.imgSetting);
        flContent = findViewById(R.id.flContent);
        view = findViewById(R.id.fillView);
        tvTitleRight = findViewById(R.id.tvTitleRight);

        int statusBarHeight = getStatusBarHeight(this);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, statusBarHeight);
        view.setLayoutParams(lp);
        ImmersionBar.with(this).statusBarColor(R.color.color_ff9d00).statusBarView(view).init();
    }

    public void setContentLayout(int layoutId, Context activityContext){
        View view = LayoutInflater.from(activityContext).inflate(layoutId, flContent, false);
        flContent.addView(view);
    }

    public void setTitleText(String titleText){
        tvPageTitle.setText(titleText);
    }

    public void setToolBarVisibility(int visibility){
        toolBar.setVisibility(visibility);
    }

    public void setTitleRightImgVisibility(int visibility){
        imgTitleRight.setVisibility(visibility);
    }

    public void setBackMenuVisibility(int visibility){
        imgBack.setVisibility(visibility);
    }

    public void setTitleRightText(String text){
        tvTitleRight.setText(text);
    }

    public void setTitleRightVisibility(int visibility){
        tvTitleRight.setVisibility(visibility);
    }

    public void setTitleRightImg(int resId){
        imgTitleRight.setImageResource(resId);
    }

    public static int getStatusBarHeight(Context context) {
        Resources resources = context.getResources();
        int resourceId = resources.getIdentifier("status_bar_height", "dimen", "android");
        return resources.getDimensionPixelSize(resourceId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ImmersionBar.with(this).destroy();
    }

    public void titleRightClicked(View view) {
        onTitleRightClickListener.onRightTitleClicked();
    }

    public interface OnTitleRightClickListener{
        void onRightTitleClicked();
    }

    private OnTitleRightClickListener onTitleRightClickListener;

    public void setOnTitleRightClick(OnTitleRightClickListener onTitleRightClickListener){
        this.onTitleRightClickListener = onTitleRightClickListener;
    }

    public void hideSoftKeyboard(Context context, List<View> viewList) {
        if (viewList == null) return;

        InputMethodManager inputMethodManager = (InputMethodManager) context.getSystemService(AppCompatActivity.INPUT_METHOD_SERVICE);

        for (View v : viewList) {
            inputMethodManager.hideSoftInputFromWindow(v.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    public interface OnRightImgClickListener {
        void onTitleRightImgClicked();
    }
    private OnRightImgClickListener onRightImgClickListener;

    public void setOnRightImgClickListener(OnRightImgClickListener onRightImgClickListener) {
        this.onRightImgClickListener = onRightImgClickListener;
    }

}
