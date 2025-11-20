package com.payswitch.momopos.app;

import android.app.Application;
import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;


import com.payswitch.momopos.util.DataBaseOpenHelper;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class App extends Application {
    private static Context context;
    private List<AppCompatActivity> list=new LinkedList<AppCompatActivity>();
    private static App instance;

    @Override
    public void onCreate() {
        super.onCreate();
        context = this;
        initSqlLite();
    }

    public static Context appContext() {
        return context;
    }

    public static App getInstance(){
        if(null==instance){
            instance=new App();
        }
        return instance;
    }

    public void addActivity(AppCompatActivity activity){
        list.add(activity);
    }

    public void exit(){
        for(AppCompatActivity activity:list){
            activity.finish();
        }
        System.exit(0);
    }

    private void initSqlLite() {
        List<String> sqlList = new ArrayList<>();
        sqlList.add(DataBaseOpenHelper.SQL_CREATE_TABLE_REPORT);
        DataBaseOpenHelper.getInstance(getApplicationContext(), DataBaseOpenHelper.DB_NAME,1,sqlList);
    }

}
