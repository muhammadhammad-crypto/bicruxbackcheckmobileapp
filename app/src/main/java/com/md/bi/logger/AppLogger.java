package com.md.bi.logger;

import com.bosphere.filelogger.FL;
import com.google.gson.JsonElement;
import com.md.bi.MyApplication;


public class AppLogger {


    public static void i(String TAG, JsonElement json)
    {

        FL.i(TAG,json);
    }

    public static void i(String message)
    {
        String data =   Data.setData( MyApplication.getAppContext(),"","I",message);
        FL.i(data);
    }

    public static void i(String TAG, String message, Object obj)
    {

        FL.i(TAG,message,obj);
    }
    public static void i(String TAG, String message)
    {
      String data =   Data.setData( MyApplication.getAppContext(),TAG,"I",message);
        FL.i(TAG,data);
    }

    public static void e(String TAG, String message)
    {
        String data =   Data.setData( MyApplication.getAppContext(),TAG,"E",message);
        FL.e(TAG,data);
    }
    public static void e(String message)
    {
        String data =   Data.setData( MyApplication.getAppContext(),"","E",message);
        FL.e(data);
    }


}
