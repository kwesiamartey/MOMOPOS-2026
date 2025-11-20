package com.payswitch.momopos.util;


import com.payswitch.momopos.app.App;
import com.payswitch.momopos.constants.Constants;

import java.util.List;

public class SmartPosGuideSP {
    public static String getString(String key){
        return SPHelper.getSPString(App.appContext(), Constants.GUIDE_SP,key);
    }

    public static void setString(String key,String value){
        SPHelper.setSPString(App.appContext(), Constants.GUIDE_SP, key, value);
    }


    public static boolean getBoolean(String key){
        return SPHelper.getSPBoolean(App.appContext(), Constants.GUIDE_SP, key);
    }

    public static void setBoolean(String key,boolean value){
        SPHelper.setSPBoolean(App.appContext(), Constants.GUIDE_SP,key,value);
    }
    public static int getInt(String key){
        return SPHelper.getSPInt(App.appContext(), Constants.GUIDE_SP, key);
    }

    public static void setInt(String key,int value){
        SPHelper.setSPInt(App.appContext(), Constants.GUIDE_SP,key,value);
    }

    public static long getLong(String key){
        return SPHelper.getSPLong(App.appContext(), Constants.GUIDE_SP, key);
    }

    public static void setLong(String key, long value){
        SPHelper.setSPLong(App.appContext(), Constants.GUIDE_SP,key,value);
    }

    public static float getFloat(String key){
        return SPHelper.getSPFloat(App.appContext(), Constants.GUIDE_SP, key);
    }

    public static void setFloat(String key, float value){
        SPHelper.setSPFloat(App.appContext(), Constants.GUIDE_SP,key,value);
    }

    public static List<String> getList(String key){
        return SPHelper.getSPList(App.appContext(), Constants.GUIDE_SP, key);
    }

    public static void setList(String key, List<String> value){
        SPHelper.setSPList(App.appContext(), Constants.GUIDE_SP,key,value);
    }

    public static void remoneKey(String key){
        SPHelper.removeKey(App.appContext(), Constants.GUIDE_SP,key);
    }

    public static void clearSP(){
        SPHelper.clearSP(App.appContext(), Constants.GUIDE_SP);
    }
}