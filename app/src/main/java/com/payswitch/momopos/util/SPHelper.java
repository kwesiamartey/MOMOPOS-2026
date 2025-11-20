package com.payswitch.momopos.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SPHelper {

    public static SharedPreferences.Editor getEditor(Context appContext, String fileName){
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit();
    }

    public static String getSPString(Context appContext, String fileName, String name) {
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getString(name, "");
    }

    public static void setSPString(Context appContext, String fileName, String name, String value) {
        getEditor(appContext,fileName).putString(name, value).commit();
    }

    //默认返回false
    public static Boolean getSPBoolean(Context appContext, String fileName, String name) {
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getBoolean(name, false);
    }

    public static void setSPBoolean(Context appContext, String fileName, String name, Boolean value) {
        getEditor(appContext,fileName).putBoolean(name, value).apply();
    }

    //int类型默认返回-1
    public static int getSPInt(Context appContext, String fileName, String name) {
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getInt(name, -1);
    }

    public static void setSPInt(Context appContext, String fileName, String name, int value) {
        getEditor(appContext,fileName).putInt(name, value).apply();
    }

    //默认返回0
    public static Long getSPLong(Context appContext, String fileName, String name) {
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getLong(name, 0);
    }

    public static void setSPLong(Context appContext, String fileName, String name, Long value) {
        getEditor(appContext,fileName).putLong(name, value).apply();
    }

    public static Float getSPFloat(Context appContext, String fileName, String name) {
        return appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getFloat(name, 0F);
    }

    public static void setSPFloat(Context appContext, String fileName, String name, Float value) {
        getEditor(appContext,fileName).putFloat(name, value).apply();
    }

    public static List<String> getSPList(Context appContext, String fileName, String name) {
        Set<String> set = appContext.getSharedPreferences(fileName, Context.MODE_PRIVATE).getStringSet(name, new HashSet<String>());
        List list = new ArrayList<String>();
        for (String i : set) {
            list.add(i);
        }
        return list;
    }

    public static void setSPList(Context appContext,String fileName,String name,List<String> list) {
        Set set = new HashSet<String>();
        for(String i:list){
            set.add(i);
        }
        getEditor(appContext,fileName).putStringSet(name,set);
        getEditor(appContext,fileName).apply();
    }

    //清除SP中某个字段的值
    public static void removeKey(Context appContext, String fileName, String name) {
        getEditor(appContext,fileName).remove(name).apply();
    }

    // 清空 SP
    public static void clearSP(Context appContext, String fileName){
        getEditor(appContext,fileName).clear().apply();
    }
}